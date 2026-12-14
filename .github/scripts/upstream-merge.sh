#!/usr/bin/env bash
# Merge the upstream branch into the checked-out branch, keeping this
# fork's changes wherever the two sides collide:
#   - conflicting hunks keep our lines (git merge -X ours),
#   - a file this fork deleted stays deleted,
#   - any other conflicted file keeps our version whole.
# Non-conflicting upstream changes come in as usual.
#
# Upstream changes to paths in .github/upstream-ignore.txt are dropped,
# so parts this fork removed stay removed. Without
# KEEP_UPSTREAM_WORKFLOWS=true, .github/workflows is dropped too: the
# default GITHUB_TOKEN may not push workflow changes, and this fork
# keeps its own CI. Dropped paths are listed in the report.
#
# Files listed in .github/fork-fixes.txt carry this fork's own fixes.
# When upstream changed one of them, the fork's whole file is kept rather
# than a mix of both sides, and the file is listed in the report so
# someone checks whether upstream now covers the fix.
#
# Env: UPSTREAM_URL, UPSTREAM_BRANCH, SYNC_REPORT (Markdown output),
#      GITHUB_OUTPUT (step outputs), KEEP_UPSTREAM_WORKFLOWS.
set -euo pipefail

: "${UPSTREAM_URL:?}" "${UPSTREAM_BRANCH:?}"
report=${SYNC_REPORT:-sync-report.md}
out=${GITHUB_OUTPUT:-/dev/null}
theirs="upstream/$UPSTREAM_BRANCH"

git remote get-url upstream >/dev/null 2>&1 || git remote add upstream "$UPSTREAM_URL"
# Fetch only: this job must never push to the upstream project.
git remote set-url --push upstream no-push
git fetch --quiet --no-tags upstream "$UPSTREAM_BRANCH"
base=$(git rev-parse HEAD)
head=$(git rev-parse "$theirs")
fork_point=$(git merge-base HEAD "$theirs")
{
  echo "base=$base"
  echo "upstream=$head"
} >> "$out"

count=$(git rev-list --count --no-merges "HEAD..$theirs")
if [ "$count" -eq 0 ]; then
  echo "changed=false" >> "$out"
  echo "Already in step with $theirs (${head:0:9})."
  exit 0
fi

git merge --no-ff --no-commit -X ours "$theirs" >/dev/null 2>&1 || true

# Read each list in full before changing the index: a git command still
# writing the list holds the index lock.
resolved=()
mapfile -t conflicted < <(git diff --name-only --diff-filter=U)
for path in "${conflicted[@]}"; do
  [ -n "$path" ] || continue
  ours=$(git ls-files --stage -- "$path" | awk '$3 == 2 { print $1 " " $2 }')
  if [ -n "$ours" ]; then
    read -r mode sha <<< "$ours"
    git update-index --cacheinfo "$mode,$sha,$path"
    [ "$mode" = 160000 ] || git checkout -- "$path"
    resolved+=("$path: kept ours")
  else
    git rm --quiet --cached --ignore-unmatch -- "$path"
    rm -rf -- "$path"
    resolved+=("$path: kept deleted")
  fi
done

if [ -n "$(git diff --name-only --diff-filter=U)" ]; then
  echo "::error::Unresolved conflicts remain after keeping our side"
  git diff --name-only --diff-filter=U
  exit 1
fi

# Paths this fork never takes from upstream: .github/upstream-ignore.txt
# (git pathspecs, one per line) and, without KEEP_UPSTREAM_WORKFLOWS,
# .github/workflows.
ignore=()
if [ -f .github/upstream-ignore.txt ]; then
  mapfile -t ignore < <(grep -v '^[[:space:]]*\(#\|$\)' .github/upstream-ignore.txt)
fi
[ "${KEEP_UPSTREAM_WORKFLOWS:-false}" = true ] || ignore+=(.github/workflows)

skipped=()
if [ ${#ignore[@]} -gt 0 ]; then
  mapfile -t ignored < <(git diff --cached --name-only "$base" -- "${ignore[@]}")
  for path in "${ignored[@]}"; do
    [ -n "$path" ] || continue
    if git cat-file -e "$base:$path" 2>/dev/null; then
      git checkout "$base" -- "$path"
    else
      git rm --quiet --force -- "$path"
    fi
    skipped+=("$path")
  done
fi

# This fork's own fixes: keep the whole file when upstream changed it.
held=()
if [ -f .github/fork-fixes.txt ]; then
  while IFS= read -r line; do
    path=${line%%#*}
    path=${path//[[:space:]]/}
    [ -n "$path" ] || continue
    note=${line#*#}
    [ "$note" != "$line" ] || note=""
    git diff --quiet "$fork_point" "$theirs" -- "$path" && continue
    if git cat-file -e "$base:$path" 2>/dev/null; then
      git checkout "$base" -- "$path"
    fi
    held+=("$path${note:+ (${note# })}")
  done < .github/fork-fixes.txt
fi

message=$(mktemp)
{
  echo "chore: Merge upstream $UPSTREAM_BRANCH"
  echo
  echo "Brings in $count upstream commit(s) up to ${head:0:9}."
  if [ ${#resolved[@]} -gt 0 ]; then
    echo
    echo "Conflicts resolved in favour of this fork:"
    printf -- '- %s\n' "${resolved[@]}"
  fi
  if [ ${#skipped[@]} -gt 0 ]; then
    echo
    echo "Upstream changes left out (ignored paths):"
    printf -- '- %s\n' "${skipped[@]}"
  fi
  if [ ${#held[@]} -gt 0 ]; then
    echo
    echo "Fork fixes kept whole although upstream changed the file:"
    printf -- '- %s\n' "${held[@]}"
  fi
} > "$message"
git commit --quiet --no-verify -F "$message"
rm -f "$message"

{
  echo "changed=true"
  echo "count=$count"
  echo "merged=$(git rev-parse HEAD)"
  echo "held=${#held[@]}"
} >> "$out"

{
  echo "Merged **$count** upstream commit(s) from \`$UPSTREAM_URL\` up to \`${head:0:9}\`."
  echo
  echo "### Upstream commits"
  # shellcheck disable=SC2016
  git log --no-merges --format='- `%h` %s (%an)' "$base..$head"
  if [ ${#resolved[@]} -gt 0 ]; then
    echo
    echo "### Conflicts resolved in favour of this fork"
    printf -- '- %s\n' "${resolved[@]}"
  fi
  if [ ${#skipped[@]} -gt 0 ]; then
    echo
    echo "### Upstream changes left out (ignored paths)"
    printf -- '- %s\n' "${skipped[@]}"
  fi
  if [ ${#held[@]} -gt 0 ]; then
    echo
    echo "### Fixes kept: upstream changed these files"
    echo
    echo "Upstream changed files that carry this fork's own fixes, so the fork's"
    echo "version was kept. Check whether upstream now fixes the same thing: if it"
    echo "does, take upstream's file and remove its line from"
    echo "\`.github/fork-fixes.txt\`; if not, bring upstream's other changes in by hand."
    echo
    printf -- '- %s\n' "${held[@]}"
  fi
} > "$report"
