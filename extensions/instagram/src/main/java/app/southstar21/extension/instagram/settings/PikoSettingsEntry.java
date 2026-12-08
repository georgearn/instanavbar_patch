package app.southstar21.extension.instagram.settings;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.preference.Preference;
import android.preference.PreferenceScreen;
import android.util.Log;

import java.lang.reflect.Field;

import app.southstar21.extension.instagram.InstagramHooks;

/**
 * The menu's entry in Piko's settings. Piko draws its settings as a preference screen, built by
 * its ScreenBuilder, which has no way for other patches to add to it. The shared extension patch
 * calls {@link #addTo} as ScreenBuilder.buildSettingsPage ends, and the entry joins the page
 * that was just built. The screen is found by its type, not a field name, as Piko's names can change.
 */
@SuppressWarnings({"unused", "deprecation"}) // android.preference is deprecated, and what Piko uses.
public final class PikoSettingsEntry {
    private static final String KEY = "southstar21_patches";

    private PikoSettingsEntry() {
    }

    /** Adds the entry to the page {@code builder} (Piko's ScreenBuilder) built. */
    public static void addTo(Object builder) {
        try {
            PreferenceScreen screen = screenOf(builder);
            if (screen == null) {
                Log.w(InstagramHooks.TAG, "Piko settings screen not found");
                return;
            }
            if (screen.findPreference(KEY) != null) return;
            Context context = screen.getContext();
            Preference entry = new Preference(context);
            entry.setKey(KEY);
            entry.setTitle("southstar21 Patches");
            entry.setSummary("Liquid Glass, Community and the other patches by southstar21");
            entry.setPersistent(false);
            entry.setOnPreferenceClickListener(tapped -> {
                Activity activity = activityOf(tapped.getContext());
                if (activity != null) SettingsMenu.show(activity, null, "Piko");
                return true;
            });
            screen.addPreference(entry);
        } catch (Throwable t) {
            Log.e(InstagramHooks.TAG, "Piko settings entry failed", t);
        }
    }

    private static PreferenceScreen screenOf(Object builder) throws IllegalAccessException {
        for (Class<?> type = builder.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!PreferenceScreen.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                Object value = field.get(builder);
                if (value instanceof PreferenceScreen) return (PreferenceScreen) value;
            }
        }
        return null;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
