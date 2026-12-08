package app.southstar21.patches.instagram.misc.extension

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.shared.MainActivityConstructorFingerprint
import app.southstar21.patches.instagram.shared.MainActivityWindowFocusFingerprint
import app.southstar21.patches.instagram.shared.PikoSettingsPageFingerprint
import com.android.tools.smali.dexlib2.Opcode

internal const val INSTAGRAM_HOOKS_CLASS = "Lapp/southstar21/extension/instagram/InstagramHooks;"
private const val PIKO_ENTRY_CLASS = "Lapp/southstar21/extension/instagram/settings/PikoSettingsEntry;"

/**
 * Bundles the Instagram extension (extensions/instagram) into the app and calls its shared
 * hook, which sets up settings and starts every included patch. Also adds the menu's entry to
 * Piko's settings. Every Instagram patch depends on this.
 */
val sharedExtensionPatch = bytecodePatch {
    extendWith("extensions/instagram.mpe")

    execute {
        MainActivityWindowFocusFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $INSTAGRAM_HOOKS_CLASS->onMainActivityWindowFocusChanged(Landroid/app/Activity;)V",
        )

        // An earlier hook, at the end of the constructor, so patches can change views before
        // the first frame is drawn. The focus hook above stays as the fallback.
        MainActivityConstructorFingerprint.method.apply {
            val returns = instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            check(returns.isNotEmpty()) { "InstagramMainActivity.<init> has no return-void" }
            returns.asReversed().forEach { index ->
                addInstruction(
                    index,
                    "invoke-static { p0 }, $INSTAGRAM_HOOKS_CLASS->onMainActivityConstructed(Landroid/app/Activity;)V",
                )
            }
        }

        // The menu's entry in Piko's settings: no icon of its own. Called as Piko's settings page
        // ends, with its ScreenBuilder. Piko has to be patched in first, or its page isn't found
        // and the menu has no entry.
        PikoSettingsPageFingerprint.methodOrNull?.apply {
            val returns = instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            returns.asReversed().forEach { index ->
                addInstruction(
                    index,
                    "invoke-static/range { p0 .. p0 }, $PIKO_ENTRY_CLASS->addTo(Ljava/lang/Object;)V",
                )
            }
        }
    }
}
