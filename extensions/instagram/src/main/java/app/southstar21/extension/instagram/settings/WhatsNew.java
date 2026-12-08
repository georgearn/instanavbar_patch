package app.southstar21.extension.instagram.settings;

import android.app.Activity;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.List;

/**
 * Once, on the first launch after the patches are installed: thanks, and where the settings
 * are, over a blurred Instagram. After every update of the patches: a banner at the top with
 * what changed since the version before, unless that's switched off in the menu.
 */
public final class WhatsNew {
    private static final String TAG = "southstar21";
    private static final String KEY_SEEN = "whats_new_seen_version";
    private static final int ACCENT = 0xFF4F5BD5;
    private static final PathInterpolator EASE = new PathInterpolator(0.2f, 0.9f, 0.3f, 1f);
    /** Fast at first, a soft landing, and never past where it ends. */
    private static final PathInterpolator LAND = new PathInterpolator(0.25f, 1f, 0.35f, 1f);

    public static final BooleanSetting SHOW = new BooleanSetting("show_whats_new",
            "Show what's new after updates", "A banner with the changes, once per update", false, true);

    private static boolean checked;

    private WhatsNew() {
    }

    /** From the main activity's first focus: the welcome, the banner or nothing. */
    public static void onLaunch(Activity activity) {
        if (checked) return;
        checked = true;
        try {
            SharedPreferences prefs = Settings.preferencesOrNull();
            if (prefs == null) return;
            String now = Changelog.installed();
            String seen = prefs.getString(KEY_SEEN, null);
            if (seen != null && Changelog.compare(seen, now) >= 0) return;
            prefs.edit().putString(KEY_SEEN, now).apply();
            View decor = activity.getWindow().getDecorView();
            if (seen == null && freshInstall(activity)) {
                decor.postDelayed(() -> {
                    if (!activity.isFinishing()) showWelcome(activity);
                }, 1200);
                return;
            }
            if (!SHOW.get()) return;
            List<Changelog.Section> changes = Changelog.since(seen);
            if (changes.isEmpty()) return;
            decor.postDelayed(() -> {
                if (!activity.isFinishing()) showBanner(activity, changes);
            }, 1400);
        } catch (Throwable t) {
            Log.e(TAG, "What's new failed", t);
        }
    }

    /** Installed, never updated: Instagram (patched) was put on the phone with these patches. */
    private static boolean freshInstall(Activity activity) {
        try {
            PackageInfo info = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0);
            return info.lastUpdateTime - info.firstInstallTime < 60_000;
        } catch (Exception e) {
            return false;
        }
    }

    // region Welcome

    private static boolean dark(Activity activity) {
        int mode = activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Activity activity, float v) {
        return Math.round(v * activity.getResources().getDisplayMetrics().density);
    }

    private static TextView text(Activity activity, String value, float sp, int color, boolean bold) {
        TextView t = new TextView(activity);
        t.setText(value);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    /** Dips a little while held and eases back, never past its size. */
    private static void pressable(View view) {
        Fluid.press(view, 0.96f, 0.96f);
    }

    private static GradientDrawable round(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    /** Thanks, and where the settings are, on a card over a blurred Instagram. */
    public static void showWelcome(Activity activity) {
        showWelcome(activity, activity.getWindow());
    }

    /**
     * Like {@link #showWelcome(Activity)}, over {@code behind} (the settings menu, when it's
     * replayed from there). The blur is drawn from a picture of that window rather than asked of
     * the system, which many phones (Samsung's among them) have switched off for apps.
     */
    public static void showWelcome(Activity activity, Window behind) {
        showWelcome(activity, behind, null);
    }

    /**
     * Like {@link #showWelcome(Activity, Window)}; {@code closeBehind} closes what it's over (the
     * menu) and runs what it's given once that's gone, so "Open it" opens the menu on its own.
     */
    public static void showWelcome(Activity activity, Window behind, java.util.function.Consumer<Runnable> closeBehind) {
        View decor = behind != null ? behind.getDecorView() : null;
        if (Build.VERSION.SDK_INT < 31 || decor == null || decor.getWidth() == 0 || decor.getHeight() == 0) {
            buildWelcome(activity, null, null, closeBehind);
            return;
        }
        Bitmap shot = Bitmap.createBitmap(decor.getWidth(), decor.getHeight(), Bitmap.Config.ARGB_8888);
        try {
            PixelCopy.request(behind, shot, result -> {
                if (activity.isFinishing()) return;
                buildWelcome(activity, result == PixelCopy.SUCCESS ? shot : null, decor, closeBehind);
            }, new Handler(Looper.getMainLooper()));
        } catch (Throwable t) {
            buildWelcome(activity, null, null, closeBehind);
        }
    }

    private static void buildWelcome(Activity activity, Bitmap shot, View shotOf,
                                     java.util.function.Consumer<Runnable> closeBehind) {
        Fluid.Palette p = Fluid.Palette.of(activity);
        boolean dark = p.dark;
        int textPrimary = p.text;
        int textSecondary = p.sub;
        int inset = dark ? 0xFF26262C : p.bg;

        Dialog dialog = new Dialog(activity, dark
                ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        FrameLayout root = new FrameLayout(activity);
        root.setOnClickListener(v -> dialog.dismiss());
        // The screen behind, blurred and dimmed, under the card.
        View backdrop = null;
        if (shot != null) {
            FrameLayout behind = new FrameLayout(activity);
            ImageView blurred = new ImageView(activity);
            blurred.setImageBitmap(shot);
            blurred.setScaleType(ImageView.ScaleType.MATRIX);
            float r = dp(activity, 24);
            blurred.setRenderEffect(android.graphics.RenderEffect.createBlurEffect(r, r,
                    android.graphics.Shader.TileMode.CLAMP));
            behind.addView(blurred, new FrameLayout.LayoutParams(shot.getWidth(), shot.getHeight()));
            View dim = new View(activity);
            dim.setBackgroundColor(dark ? 0x73000000 : 0x47000000);
            behind.addView(dim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(behind, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            backdrop = behind;
            behind.setAlpha(0f);
            // Lines the picture up with the screen, wherever this window starts on it.
            root.post(() -> {
                int[] rootAt = new int[2], shotAt = new int[2];
                root.getLocationOnScreen(rootAt);
                shotOf.getLocationOnScreen(shotAt);
                blurred.setTranslationX(shotAt[0] - rootAt[0]);
                blurred.setTranslationY(shotAt[1] - rootAt[1]);
                behind.animate().alpha(1f).setDuration(260).setInterpolator(EASE).start();
            });
        }

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(Fluid.card(activity, p, 32));
        card.setElevation(dp(activity, 18));
        card.setPadding(dp(activity, 20), dp(activity, 24), dp(activity, 20), dp(activity, 16));

        ImageView logo = new ImageView(activity);
        logo.setImageDrawable(new Logo(dark));
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setContentDescription("southstar21.dev");
        float unit = dp(activity, 28) / Logo.HEIGHT;
        card.addView(logo, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.round((Logo.HEIGHT + Logo.PAD_TOP + Logo.PAD_BOTTOM) * unit)));

        TextView title = text(activity, "Thanks for installing my patches!", 24, textPrimary, true);
        title.setTypeface(Fluid.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(activity, 10), 0, 0);
        card.addView(title);
        TextView body = text(activity, "Here's where the settings are:", 15, textSecondary, false);
        body.setGravity(Gravity.CENTER);
        body.setPadding(0, dp(activity, 8), 0, 0);
        card.addView(body);

        // The two steps to the menu.
        LinearLayout guide = new LinearLayout(activity);
        guide.setOrientation(LinearLayout.VERTICAL);
        guide.setBackground(round(inset, dp(activity, 22)));
        guide.setPadding(dp(activity, 10), dp(activity, 12), dp(activity, 10), dp(activity, 14));
        guide.addView(step(activity, "1", "Open Piko's settings", textSecondary, 0));
        guide.addView(step(activity, "2", "Tap southstar21 Patches", textSecondary, 8));
        LinearLayout.LayoutParams guideLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        guideLp.topMargin = dp(activity, 18);
        card.addView(guide, guideLp);

        LinearLayout buttons = new LinearLayout(activity);
        TextView later = BottomSheet.plain(activity, p, "Later", dialog::dismiss);
        buttons.addView(later, new LinearLayout.LayoutParams(0, dp(activity, 52), 1f));
        TextView show = Fluid.button(activity, p, "Open it", true, () -> {
            dialog.dismiss();
            if (closeBehind != null) closeBehind.accept(() -> showMe(activity));
            else showMe(activity);
        });
        LinearLayout.LayoutParams showLp = new LinearLayout.LayoutParams(0, dp(activity, 52), 1.4f);
        showLp.leftMargin = dp(activity, 10);
        buttons.addView(show, showLp);
        LinearLayout.LayoutParams buttonsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonsLp.topMargin = dp(activity, 18);
        card.addView(buttons, buttonsLp);

        int width = Math.min(activity.getResources().getDisplayMetrics().widthPixels - dp(activity, 36), dp(activity, 380));
        root.addView(card, new FrameLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            window.setWindowAnimations(0);
            if (backdrop == null) {
                // No picture to blur: a plain dim.
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                window.setDimAmount(dark ? 0.45f : 0.28f);
            }
        }
        // Rises a little into place as it fades in; it never grows past its size.
        card.setAlpha(0f);
        card.setTranslationY(dp(activity, 28));
        card.setScaleX(0.97f);
        card.setScaleY(0.97f);
        dialog.show();
        card.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f).setDuration(460).setInterpolator(LAND).start();
    }

    /** "1  Open Piko's settings": a numbered step. */
    private static View step(Activity activity, String number, String label, int color, int top) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 6), dp(activity, top), dp(activity, 6), 0);
        TextView n = text(activity, number, 12, Color.WHITE, true);
        n.setTypeface(Fluid.BOLD);
        n.setGravity(Gravity.CENTER);
        n.setBackground(round(ACCENT, dp(activity, 11)));
        row.addView(n, new LinearLayout.LayoutParams(dp(activity, 22), dp(activity, 22)));
        TextView a = text(activity, label, 14, color, false);
        a.setPadding(dp(activity, 8), 0, 0, 0);
        row.addView(a);
        return row;
    }


    // endregion

    // region Show me

    /** Opens the menu, from the welcome card. */
    private static void showMe(Activity activity) {
        SettingsMenu.show(activity);
    }

    // endregion

    // region Banner

    /** Slides down from the top with what changed; swipe it up or tap the X to close it. */
    static void showBanner(Activity activity, List<Changelog.Section> changes) {
        if (!(activity.getWindow().getDecorView() instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        Fluid.Palette p = Fluid.Palette.of(activity);
        int count = 0;
        for (Changelog.Section s : changes) count += s.items.size();

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setBackground(Fluid.card(activity, p, 28));
        card.setElevation(dp(activity, 14));
        card.setPadding(dp(activity, 16), dp(activity, 14), dp(activity, 14), dp(activity, 8));

        LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView tile = Fluid.text(activity, "21", 15, Color.WHITE, Fluid.BOLD);
        tile.setGravity(Gravity.CENTER);
        tile.setBackground(round(p.accent, dp(activity, 12)));
        head.addView(tile, new LinearLayout.LayoutParams(dp(activity, 40), dp(activity, 40)));
        LinearLayout names = new LinearLayout(activity);
        names.setOrientation(LinearLayout.VERTICAL);
        names.setPadding(dp(activity, 12), 0, dp(activity, 8), 0);
        TextView updated = Fluid.text(activity, "Updated to " + Changelog.installed(), 16, p.text, Fluid.BOLD);
        updated.setSingleLine(true);
        updated.setEllipsize(TextUtils.TruncateAt.END);
        names.addView(updated);
        TextView sub = Fluid.text(activity, "southstar21 Patches, " + count + (count == 1 ? " change" : " changes"), 13,
                p.sub, Typeface.DEFAULT);
        sub.setPadding(0, dp(activity, 3), 0, 0);
        names.addView(sub);
        head.addView(names, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        // The kit's line X, not a font's character.
        FrameLayout close = new FrameLayout(activity);
        ImageView closeX = new ImageView(activity);
        closeX.setImageDrawable(PatchIcons.line("close", p.sub, activity.getResources().getDisplayMetrics().density, 16));
        close.addView(closeX, new FrameLayout.LayoutParams(dp(activity, 16), dp(activity, 16), Gravity.CENTER));
        close.setBackground(Fluid.pill(p.idle));
        close.setContentDescription("Close");
        close.setClickable(true);
        head.addView(close, new LinearLayout.LayoutParams(dp(activity, 32), dp(activity, 32)));
        card.addView(head);

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, dp(activity, 4), dp(activity, 2), 0);
        for (Changelog.Section s : changes) {
            list.addView(kindLabel(activity, p, s.kind));
            for (String item : s.items) list.addView(item(activity, p, item));
        }
        TextView all = Fluid.text(activity, "Full changelog", 15, p.accentInk, Fluid.BOLD);
        all.setGravity(Gravity.CENTER);
        all.setBackground(Fluid.pill(p.dark ? 0xFF2A2A31 : 0xFFEBECF0));
        all.setClickable(true);
        Fluid.press(all, 0.97f, 0.94f);
        LinearLayout.LayoutParams allLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 44));
        allLp.topMargin = dp(activity, 14);
        allLp.bottomMargin = dp(activity, 4);
        list.addView(all, allLp);
        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        // Lines scrolling under the header fade out rather than being cut.
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(dp(activity, 18));
        scroll.addView(list);
        int maxList = Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.42f);
        card.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.post(() -> {
            if (scroll.getHeight() > maxList) {
                scroll.getLayoutParams().height = maxList;
                scroll.requestLayout();
            }
        });
        View handle = new View(activity);
        handle.setBackground(Fluid.pill(p.off));
        LinearLayout.LayoutParams handleLp = new LinearLayout.LayoutParams(dp(activity, 36), dp(activity, 5));
        handleLp.gravity = Gravity.CENTER_HORIZONTAL;
        handleLp.topMargin = dp(activity, 8);
        card.addView(handle, handleLp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP);
        lp.leftMargin = lp.rightMargin = dp(activity, 8);
        int top = 0;
        if (Build.VERSION.SDK_INT >= 23 && decor.getRootWindowInsets() != null) {
            top = decor.getRootWindowInsets().getSystemWindowInsetTop();
        }
        lp.topMargin = top + dp(activity, 6);
        decor.addView(card, lp);

        Handler handler = new Handler(Looper.getMainLooper());
        boolean[] gone = {false};
        // Up and out of sight, its shadow too.
        float away = dp(activity, 24);
        Runnable dismiss = () -> {
            if (gone[0]) return;
            gone[0] = true;
            handler.removeCallbacksAndMessages(null);
            card.animate().translationY(-card.getHeight() - lp.topMargin - away).setDuration(280)
                    .setInterpolator(EASE).withEndAction(() -> decor.removeView(card)).start();
        };
        close.setOnClickListener(v -> dismiss.run());
        all.setOnClickListener(v -> {
            dismiss.run();
            SettingsMenu.showChangelog(activity);
        });
        // Closes by itself after a while, unless it's being read (touched or scrolled).
        handler.postDelayed(dismiss, 15_000);
        scroll.setOnScrollChangeListener((v, x, y, oldX, oldY) -> handler.removeCallbacksAndMessages(null));

        // Swipe up to close: the card follows the finger up, and eases back if let go early.
        float[] downY = {0};
        boolean[] dragging = {false};
        View.OnTouchListener swipe = (v, e) -> {
            handler.removeCallbacksAndMessages(null);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downY[0] = e.getRawY();
                    dragging[0] = false;
                    if (v == close) close.animate().scaleX(0.92f).scaleY(0.92f).setDuration(120).start();
                    return v == card;
                case MotionEvent.ACTION_MOVE: {
                    float dy = e.getRawY() - downY[0];
                    if (!dragging[0] && dy < -dp(activity, 8)) dragging[0] = true;
                    if (dragging[0]) {
                        card.setTranslationY(Math.min(0, dy));
                        return true;
                    }
                    return v == card;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (v == close) close.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(EASE).start();
                    if (dragging[0]) {
                        if (card.getTranslationY() < -dp(activity, 40)) dismiss.run();
                        else card.animate().translationY(0).setDuration(260).setInterpolator(LAND).start();
                        dragging[0] = false;
                        return true;
                    }
                    return v == card;
                default:
                    return false;
            }
        };
        card.setOnTouchListener(swipe);
        head.setOnTouchListener(swipe);
        close.setOnTouchListener(swipe);

        card.setTranslationY(-dp(activity, 200));
        card.setAlpha(0f);
        card.post(() -> {
            card.setTranslationY(-card.getHeight() - lp.topMargin - away);
            card.setAlpha(1f);
            card.animate().translationY(0).setDuration(520).setInterpolator(LAND).start();
        });
    }

    /** "New", "Improved" or "Fixed", small and in its color, over a kind's changes. */
    static TextView kindLabel(Activity activity, Fluid.Palette p, String kind) {
        TextView label = Fluid.text(activity, Changelog.label(kind), 13, kindColor(kind, p.dark), Fluid.BOLD);
        label.setPadding(0, dp(activity, 14), 0, dp(activity, 3));
        return label;
    }

    /** One change: a small grey dot, then what changed. */
    static View item(Activity activity, Fluid.Palette p, String text) {
        LinearLayout row = new LinearLayout(activity);
        row.setPadding(0, dp(activity, 4), 0, dp(activity, 4));
        View dot = new View(activity);
        dot.setBackground(Fluid.pill(p.dark ? 0xFF5A5A64 : p.off));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(activity, 6), dp(activity, 6));
        dotLp.topMargin = dp(activity, 7);
        dotLp.rightMargin = dp(activity, 10);
        row.addView(dot, dotLp);
        TextView words = Fluid.text(activity, text, 14, p.text, Typeface.DEFAULT);
        words.setLineSpacing(0f, 1.25f);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }

    /**
     * A version's card for the changelog page: its name, an Installed badge on the one that's
     * installed, its date, then its changes by kind. The card's margins are left to the page.
     */
    public static LinearLayout releaseCard(Activity activity, Fluid.Palette p, Changelog.Version version) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(activity, p, 24));
        card.setPadding(dp(activity, 20), dp(activity, 16), dp(activity, 20), dp(activity, 12));
        LinearLayout head = new LinearLayout(activity);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(Fluid.text(activity, "v" + version.name, 18, p.text, Fluid.BOLD),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (version.name.equals(Changelog.installed())) {
            TextView badge = Fluid.text(activity, "Installed", 11, p.accentInk, Fluid.BOLD);
            badge.setBackground(Fluid.pill((p.accent & 0x00FFFFFF) | (p.dark ? 0x38000000 : 0x1F000000)));
            badge.setPadding(dp(activity, 10), dp(activity, 4), dp(activity, 10), dp(activity, 4));
            head.addView(badge);
        }
        card.addView(head);
        TextView date = Fluid.text(activity, longDate(version.date), 12, p.sub, Typeface.DEFAULT);
        date.setPadding(0, dp(activity, 4), 0, 0);
        card.addView(date);
        for (Changelog.Section section : version.sections) {
            card.addView(kindLabel(activity, p, section.kind));
            for (String item : section.items) card.addView(item(activity, p, item));
        }
        return card;
    }

    private static int kindColor(String kind, boolean dark) {
        if (Changelog.NEW.equals(kind)) return dark ? 0xFF30D158 : 0xFF248A3D;
        if (Changelog.FIX.equals(kind)) return dark ? 0xFFFF6961 : 0xFFD92D20;
        return dark ? 0xFF9BA3F5 : ACCENT;
    }

    // endregion

    /** For the changelog page: a version's date as "Dec 3", or as written if it won't parse. */
    static String shortDate(String date) {
        if (TextUtils.isEmpty(date)) return "";
        try {
            java.text.SimpleDateFormat in = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            return new java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault()).format(in.parse(date));
        } catch (Exception e) {
            return date;
        }
    }

    /** A version's date as "December 4", or as written if it won't parse. */
    static String longDate(String date) {
        if (TextUtils.isEmpty(date)) return "";
        try {
            java.text.SimpleDateFormat in = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
            return new java.text.SimpleDateFormat("MMMM d", java.util.Locale.getDefault()).format(in.parse(date));
        } catch (Exception e) {
            return date;
        }
    }

    static int kindColorFor(String kind, boolean dark) {
        return kindColor(kind, dark);
    }
}
