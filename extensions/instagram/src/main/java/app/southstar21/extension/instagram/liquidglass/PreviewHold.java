package app.southstar21.extension.instagram.liquidglass;

import android.view.View;
import android.view.ViewGroup;

/** Holds the live bar previews on a page still while it is dragged or slid away. */
public final class PreviewHold {
    private PreviewHold() {
    }

    public static void hold(View page, boolean hold) {
        if (page instanceof NavbarPreview) {
            if (hold) ((NavbarPreview) page).hold();
            else ((NavbarPreview) page).letGo();
        } else if (page instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) page;
            for (int i = 0; i < group.getChildCount(); i++) hold(group.getChildAt(i), hold);
        }
    }
}
