<p align="center">
  <img alt="southstar21.dev: patches for Instagram, with real Liquid Glass refracted by AGSL shaders. Patched with Morphe, tuned from a menu inside the app." src=".github/readme/banner.webp" width="100%">
</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=southstar21dev/southstar21-patches"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/readme/button-add-to-morphe-dark.svg"><img alt="Add to Morphe" src=".github/readme/button-add-to-morphe-light.svg" height="70"></picture></a>
  <a href="CHANGELOG.md"><picture><source media="(prefers-color-scheme: dark)" srcset=".github/readme/button-changelog-dark.svg"><img alt="Changelog" src=".github/readme/button-changelog-light.svg" height="70"></picture></a>
  <a href="https://ko-fi.com/southstar21dev"><img alt="Buy me a coffee on Ko-fi" src=".github/readme/button-kofi.svg" height="66"></a>
</p>

<p align="center">
  <a href="https://github.com/southstar21dev/southstar21-patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/southstar21dev/southstar21-patches?sort=semver&label=Release&style=flat&labelColor=30363d&color=0B0B0F"></a>
  <a href="https://github.com/southstar21dev/southstar21-patches/releases"><img alt="Downloads" src="https://img.shields.io/github/downloads/southstar21dev/southstar21-patches/total?label=Downloads&style=flat&labelColor=30363d&color=0B0B0F"></a>
  <a href="https://github.com/southstar21dev/southstar21-patches/actions/workflows/release.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/southstar21dev/southstar21-patches/release.yml?branch=main&label=Build&style=flat&labelColor=30363d"></a>
  <a href="LICENSE"><img alt="License GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-0B0B0F?style=flat&labelColor=30363d"></a>
  <br>
  <!-- APP_BADGES_START -->
  <img alt="Instagram 457.0.0.55.73" src="https://img.shields.io/badge/457.0.0.55.73-0B0B0F?style=flat&labelColor=30363d&logo=instagram&logoColor=white">
  <!-- APP_BADGES_END -->
</p>

## What you get

<table>
  <tr>
    <th>Instagram</th>
  </tr>
  <tr>
    <td valign="top">
      <ul>
        <li>Liquid Glass tab bar in two styles</li>
        <li>Community: glass bar themes shared by other people, and bug reports from the app</li>
        <li>Conscious gate: a daily scroll budget</li>
        <li>Reels out of the feed and Explore</li>
        <li>No ads, full size profile pictures</li>
        <li>A little mascot on the tab bar</li>
      </ul>
    </td>
  </tr>
  <tr>
    <td align="center" valign="middle"><img alt="The Instagram Liquid Glass tab bar over scrolling text, bending and mirroring the lines at its rim and under the selected tab" src=".github/readme/instagram-bar.png" width="100%"></td>
  </tr>
</table>

## Install

1. Install [Morphe Manager](https://morphe.software) 2.10.2 or newer, then tap **Add to Morphe** above, or add `https://github.com/southstar21dev/southstar21-patches` as a patch source by hand.
2. Download the app's **APKM** bundle from APKMirror, in the version listed under [Patches](#patches).
3. Patch it in Morphe Manager, choose your patches and install. Uninstall the Play Store version first: the patched app is signed with a different key.

> [!NOTE]
> **Instagram with HushGram:** both can be patched in together, but a few HushGram settings break these patches (Glass tab bar, for one, makes the navigation bar disappear). **Compatibility** in the patches menu on your profile lists the ones you have on and turns them off for you. Turning one on in HushGram's settings shows a warning, and you can keep it on or turn it straight back off. While Glass tab bar hides the bar, a badge at the bottom of the screen takes you there.

> [!WARNING]
> The terms of Instagram don't allow modified clients. Use these patches at your own risk.

## Patches

<!-- PATCHES_START -->
**[v1.7.3](https://github.com/georgearn/instanavbar_patch/releases/tag/v1.7.3)**, 10 patches. Click a patch for its settings and how it works.

<details open>
<summary><b>Instagram</b>&nbsp;&nbsp;10 patches, 457.0.0.55.73</summary>
<br>

| Patch | What it does | Selected |
|-------|--------------|:--------:|
| [Bypass signature check](#bypass-signature-check) | Stops Instagram rejecting apps by their signature, which a patched app no longer matches. | Yes |
| [Community](#community) | Beta. Adds Community, Liquid Glass bar themes shared by other people, and Bug reports, to report a bug from the app without a GitHub account. It talks to the southstar21 Patches server, but only after you open one of them and agree. Your Instagram account is never used. Privacy policy: github.com/southstar21dev/southstar21-patches-community/blob/main/PRIVACY.md | Yes |
| [Conscious gate](#conscious-gate) | Gives the home feed, Reels, Explore and stories a daily time budget. In the last 15 seconds they frost over and can only be scrolled, then a gate closes them until the next day. Searching for people, messages and profiles keep working. Off until you switch it on in the settings. | Yes |
| [Disable Reels](#disable-reels) | Removes reels from the home feed and Explore, and stops scrolling from one reel to the next. Each part is off until you switch it on in the settings. | Yes |
| [Hide ads](#hide-ads) | Removes sponsored posts, stories and reels, and ad units in the home feed. Each part can be switched off in the settings. | Yes |
| [Hide navigation buttons](#hide-navigation-buttons) | Adds settings to hide Search, Reels, Create, Messages and other tabs from the bottom bar. Every tab stays until you hide it in the settings. | Yes |
| [Liquid Glass navigation bar](#liquid-glass-navigation-bar) | Turns the bottom tab bar into a floating iOS 26 style Liquid Glass pill with live background blur and edge refraction. Refraction needs Android 13+, blur needs Android 12+, older versions get a tinted pill. | Yes |
| [Mascot](#mascot) | Beta. Adds a little drawn friend to the tab bar. It follows your finger, naps when you stop, catches your likes and can be petted, thrown and tucked away. Off until you switch it on in the settings. | Yes |
| [Remove build expired popup](#remove-build-expired-popup) | Removes the popup that appears after a while, when the app version ages. | Yes |
| [View profile picture](#view-profile-picture) | Adds a button on the profile picture of profile pages that shows the profile picture in full resolution and saves it to the gallery. | Yes |

</details>

<!-- PATCHES_END -->

### Liquid Glass navigation bar (Instagram)

Instagram's iOS 26 Liquid Glass design on Android, matched against screen recordings of the iOS app.

- **Two styles.** The *Navigation bar* entry in the settings menu opens with two cards: *Solid*, a plain pill floating over the page and the lightest on the phone (nothing behind it is recorded, blurred or bent), and *Liquid Glass*. Each has its own customize page.
- **Floating glass tab bar.** A frosted pill with live background blur, a subtle refracting rim and a grey capsule behind the selected tab.
- **Shrinks while scrolling.** Scrolling down scales the whole bar down (every tab stays visible and tappable), scrolling up brings it back.
- **Gliding selection.** Drag along the bar to slide the grey selection capsule between tabs, as on iOS, with a haptic tick per tab; let go to open the tab underneath. Switch on *Glass while dragging* to turn the capsule into clear glass while it moves.
- **Switch after the glide.** A tapped tab opens once the selection has glided to it, so the moment Instagram spends building the page doesn't stutter the glide (on by default).
- **Adaptive tint.** The glass frosts more when what's behind it would make the icons hard to read, and turns dark on Reels and in dark mode.
- **Frosted header.** On Home and Explore the feed runs up under the header and the status bar, blurred and faded towards the top edge of the screen, like the blur behind the bar at the bottom. When the header slides away the status bar stays frosted. As on iOS, the header's buttons (new post, notifications, saved, more) blend into it at rest and get glass circles while the feed scrolls fast. These and the glass sheets live in their own *Liquid Glass* entry of the settings menu (*Blur under the header*, *Glass header buttons* and *Glass share menu* are on by default; *Glass comments*, which turns the comments on Reels and posts into the same frosted glass sheet as the share menu, with a glass field to type in, is off until you switch it on).
- **Videos blur too.** Instagram normally plays videos in a separate layer apps can't see, which would leave the glass solid over them. *Blur videos behind the bar* (on by default) switches the player to Instagram's other way of drawing video, so the glass and the blur at the bottom of the screen blur videos like the rest of the feed.
- **southstar21 style.** An optional switch in the settings menu (off by default) gives the bar thicker glass that bends what's behind it towards the edges. A press swells the selection into a drop of clear glass that bends what's under its rim outward, with rainbow fringes at the edge; it wobbles, stretches as you drag it and ticks over each tab. The bar shrinks back behind the drop, leans and glows under your finger.
- **Customize pages.** Each style's page has a live preview of the bar pinned at the top: tap and drag along it, scroll the sample feed under it, and it changes as you move each slider.
  - **Under the preview:** light or dark, three backdrops (photos, text, colors), pause, hold to compare with the default look, and on the glass page one-tap presets (iOS, Clear, Frosted, Bold, Minimal, Neon).
  - **A "?" on every setting** opens a short demo of what it changes: the bar sweeping that setting while it acts out a drag, taps or scrolling, or a small mock screen for the header blur, header buttons, share menu, comments and videos. The demos are drawn live, so they add no files.
  - **Solid:** color, rim, shadow, shape and selection.
  - **Liquid Glass:** blur, refraction, opacity, vibrancy, clear edge, rim, end glare, shadow, tint, tilt light, shape, selection (shade, width, inset, 3D pill, edge colors, drop size) and blur videos.
  - **Shape:** height, side margin, bottom gap, roundness and tab inset.
- Taps, double taps and long presses on the tabs still go to Instagram untouched.

Android 13+ gets the full effect, Android 12 gets blur without refraction, and older versions get a translucent tinted pill.

| Option | Default | |
|---|---|---|
| Blur radius | 4 dp | How frosted the glass is (0 to 40). iOS Instagram barely blurs. |
| Refraction strength | 60 | How strongly the edge bends what's behind it (0 to 100). |
| Extend content behind bar | on | Lets feeds scroll under the bar so there's something to see through the glass. |

<details>
<summary>How it works</summary>

A hook in `InstagramMainActivity.onWindowFocusChanged` (an unobfuscated method, so it should survive app updates) starts the extension, which finds the tab bar by its resource name and gives it a background drawable that re-records the views behind it into a `RenderNode` each frame, then runs that through a blur and an AGSL refraction shader.

</details>

### Conscious gate

A daily time budget for the parts of Instagram made for endless scrolling, so you can still check in every day but stop where you chose to. Off by default: select it in Morphe Manager to include it, then switch it on from its page in the [settings menu](#settings-menu).

- **One shared budget.** The home feed, Reels, Explore, stories and post feeds share one daily budget, counted only while one of them is on screen. Messages, searching for people and profiles keep working the whole time.
- **Frost, then the gate.** In the last 15 seconds the gated screens frost over and can only be scrolled, with a badge counting down. Then a gate closes them until the new day starts and pauses Reels and stories. The tab bar stays usable, and swiping to Create or Messages still works.
- **Extra time, on purpose.** The gate can give you a few more minutes, but its button counts down first, so taking more time is a choice rather than a reflex.
- **Schedules.** Quiet hours keep the screens closed overnight, and a morning start keeps them closed until a set time.

| Setting | Default | |
|---|---|---|
| Gated screens | all on | Home feed, Reels, Explore, Stories and Post feeds, each with its own switch. Your own posts and saved posts stay open. |
| Weekday / weekend time | 20 / 30 min | The budget for Monday to Friday and for the weekend. |
| New day starts at | 4:00 | Scrolling after midnight still counts towards the night before. |
| Quiet hours | off | Closed from 23:00 until 07:00, both adjustable. |
| Morning start | off | Closed each morning until 09:00, adjustable. |
| Extra minutes | 5 min, once a day | How much the gate's button adds and how often; 0 times turns it off. |
| Wait before extending | 10 s | How long the button counts down before it can be used. |
| Gate message | | Your own words on the gate, instead of "That's the feed for today". |

<details>
<summary>How it works</summary>

The extension runs from the same main activity hook as the rest of the patches and counts time on a timer while the app is in focus. Each gated screen's largest list (or the whole screen for stories) is found by walking the view tree of its fragment; it is frosted with a `RenderEffect` blur on Android 12+ plus a tint, and a gate view placed over it lets drags through to the list while frosting, swallows taps once closed, and hands sideways swipes to Instagram's swipe navigation.

</details>

### Disable Reels

Takes Reels out of Instagram. Each part has its own switch on the patch's page in the [settings menu](#settings-menu), and the Reels tab itself is hidden with [Hide navigation buttons](#hide-navigation-buttons).

| Setting | Default | |
|---|---|---|
| Home feed | off | Drops reel posts and "Suggested reels" style units as the feed loads. |
| Explore | off | Drops Explore grid sections that contain a reel. Whole sections go, since removing single tiles would break Instagram's grid layouts. |
| Stop scrolling | off | A reel opened from a message or a profile plays alone, with swiping to the next one locked. |
| Block Reels player | off | Reels don't open at all, including ones sent in messages. |

<details>
<summary>How it works</summary>

Instagram parses every home feed item, and every Explore section, through one method each; the patch returns nothing for reels there, which Instagram already skips. The Reels player's pager is found by its view id (`clips_viewer_view_pager`), and the player itself is closed from `ClipsViewerFragment.onViewCreated` when blocked.

</details>

### Hide ads

Takes ads out of Instagram. Each part has its own switch on the patch's page in the [settings menu](#settings-menu).

| Setting | Default | |
|---|---|---|
| Sponsored posts | on | Ads in the home feed, Stories, Reels and feeds opened from Explore. |
| Ad units in the feed | on | Ad carousels and "Why am I seeing ads" prompts that come with the home feed. |

Ads Instagram had already loaded may still show once after switching it on.

<details>
<summary>How it works</summary>

Feed, Stories, Reels and the other feeds share one sponsored content controller, which receives every batch of ads Instagram fetches and slots them between posts. The patch empties each batch on arrival, which Instagram handles as a delivery with no ads. Ad units that come inside the home feed response (`AD`, ad pivots, ads feedback prompts) are dropped where each feed item is parsed, the same method Disable Reels uses.

</details>

### View profile picture

A small round button sits on the bottom left of the profile picture on every profile page, however it's opened: search, DMs, notifications or your own profile, where the story "+" stays on the bottom right.

- **Full resolution.** The picture opens fullscreen in its original size, growing out of the avatar and shrinking back into it when closed. The small picture shows straight away and the full size one replaces it once it's downloaded, with the resolution shown at the bottom.
- **Zoom and close.** Pinch or double tap to zoom, swipe down or press Back to close, tap to hide the controls.
- **Save it.** The download button saves the picture to **Pictures/Instagram**, exactly as Instagram serves it, without re-compressing.

<details>
<summary>How it works</summary>

Profile pages (`UserDetailFragment`) are tracked from `onViewCreated`, and each page's own view tree is watched so the button is added whenever its header is laid out, in any activity. It floats in the parent shared by the avatar (`row_profile_header_imageview_frame_layout`) and its story ring (`reel_ring`), which is drawn on top of the avatar, and follows the ring's position. On tap, the user is read live from the page's `UserDetailTabController`, which carries the full size picture (`hd_profile_pic_url_info`) once the profile has loaded.

</details>

### Hide navigation buttons

Off by default; select it in Morphe Manager to include it. Adds a **Navigation buttons** page to the settings menu with a switch for each tab: Search, Reels, Create, Messages, Activity (the heart, also the one at the top of the home page) and the rotating tab some accounts get, all off at first. Home and Profile always stay, because the menu button lives on Profile. Changes apply after Instagram restarts.

Hidden tabs are removed from the list Instagram builds the bar from, so you can't swipe into them either. If the tab Instagram would open at launch is hidden, Home opens instead.

### Bypass signature check

Instagram checks its own signature, which a patched app no longer matches. This stops it from rejecting itself.

### Remove build expired popup

Removes the popup Instagram shows once the installed version has aged, asking you to update.

### Community

Beta. Adds **Community**, a gallery of Liquid Glass bar themes that other people made in the glass garage, and **Report a bug**, both on the settings menu's Home. It's included by default, but nothing is sent anywhere until you open one of them and agree to the [privacy policy](https://github.com/southstar21dev/southstar21-patches-community/blob/main/PRIVACY.md). Your Instagram account is never used.

- **Browse.** Theme of the month, Trending this week, Most added and Just shared, a search, and leaderboards of themes and creators, this month or all time.
- **Try on my bar.** A theme's page draws its bar live; *Try on my bar* opens it in the glass garage, where you can keep it or go back.
- **Share and rate.** Share your own build from the garage's share sheet with *Share to Community*. New themes are checked before they show in the gallery, and your Profile shows each one as *In review*, *Live* or *Not accepted*. Sharing and rating need an account (Google or GitHub); browsing and trying don't.
- **Profile.** Your handle, your avatar from a built-in set, your themes, and a *Danger zone* that deletes your account with everything you shared.

#### Report a bug

Report a bug from the app, without a GitHub account. The *Report a bug* row is on the menu's Home, and every patch page ends with *Report a bug with* that patch and its known issues.

- **The form** asks which patch it's about (or that you can't tell), what happened and the steps. Switches add the phone and app details, the patch's settings (choices and switches only, never typed text), up to 4 screenshots, and whether Piko or HushGram are installed. Before sending, it shows the issue exactly as it will read on GitHub.
- **Checked first.** Reports are read before they become issues on this repo, posted by the project's bot account. Signed in with GitHub, *Mention me* adds your GitHub name so you're notified.
- **Your reports** shows each one's state (being checked, open, fixed, closed) and the replies on GitHub, and *Open issues* lists the bugs already reported, so you can look there first. Deleting a report removes it from the server and blanks its issue's text.

<details>
<summary>How it works</summary>

Community talks to the southstar21 Patches server ([southstar21-patches-community](https://github.com/southstar21dev/southstar21-patches-community), PocketBase), never to Instagram. Themes are glass bar build codes, so no pictures are stored: every preview is drawn from the code. Bug reports wait on the server until they're approved, then become GitHub issues, and GitHub's webhook brings replies and closes back to them.

</details>

### Mascot

Beta. It's included by default, and stays out of sight until you switch it on in the settings menu. A little drawn friend that lives on the tab bar.

- **Five characters** (Mochi, Bitsy, Bean, Boo and Loaf) in seven colors, with a few things to wear. The first time it's switched on, a hello sheet lets you pick one and name it.
- **Three homes:** on the tab bar (it hops to the tab you open and rides the bar as it shrinks), a floating bubble tucked into the screen edge, or along the edges.
- **Alive.** Its eyes follow your finger, it drifts towards taps, runs while you scroll, naps when you stop and catches the hearts of your likes. Pet it, throw it, tuck it into the bar, or long-press it for a menu (nap, hide for an hour, change mascot, settings). In Reels it dims and sits down into the bar, and after a long Reels run it yawns.
- **Never in the way.** A tap meant for one of Instagram's buttons under it goes to the button.
- **Mascot studio.** Its page has a live preview and a full-screen studio (Look, Home, Moves, Quiet) with Apply and Undo.

<details>
<summary>How it works</summary>

The mascot is drawn with paths in an overlay only as big as itself, started from the same main activity hook as the other patches. It draws nothing while it sleeps or is hidden, and checks what's under it only on a touch, when scrolling stops and when the page settles, never on every frame.

</details>

## Settings menu

Patched together with [Piko](https://github.com/crimera/piko), Instagram gets a **southstar21 Patches** entry on the first page of Piko's settings. There is no icon of its own: without Piko's settings in the app, the menu has no entry, and Piko has to be patched in first. It opens a menu listing every patch you included, each with its own page where it can be switched on and off and configured.

Patches you didn't select in Morphe Manager aren't listed. With the Community patch included, the menu also has **Community** and **Report a bug**. **Compatibility** lists settings of other patches you have, like HushGram's, that break these ones and turns them off for you, **Changelog** shows what's new in each release, **Restart Instagram** applies settings that only take effect at launch, and **Reset all settings** puts everything back to its defaults.

## Contributing

Bug reports, ideas and code are welcome. On Instagram, the quickest way to report a bug is **Report a bug** in the settings menu. See [CONTRIBUTING.md](CONTRIBUTING.md) for the other ways to report a bug, request a feature, build the patches and add your own.

## Star history

<p align="center">
  <a href="https://star-history.com/#southstar21dev/southstar21-patches&Date"><picture><source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=southstar21dev/southstar21-patches&type=Date&theme=dark"><img alt="Star history" src="https://api.star-history.com/svg?repos=southstar21dev/southstar21-patches&type=Date" width="600"></picture></a>
</p>

## Support

The patches are free. If they make your apps nicer to use and you'd like to say thanks, you can [buy me a coffee on Ko-fi](https://ko-fi.com/southstar21dev).

## Credits

The southstar21 style glass drop is adapted from [AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) by Kyant, under the Apache License 2.0: its lens shader, the drop's movement and the pressed highlight. See [NOTICE](NOTICE).

## License

Free software under the [GNU General Public License v3.0](LICENSE), based on the [Morphe patches template](https://github.com/MorpheApp/morphe-patches-template). See [NOTICE](NOTICE) for the Morphe name restriction.
