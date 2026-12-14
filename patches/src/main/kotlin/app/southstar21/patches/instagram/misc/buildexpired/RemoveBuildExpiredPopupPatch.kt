package app.southstar21.patches.instagram.misc.buildexpired

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM

/**
 * The lockout manager is handed the build's age in days as its int parameter, and shows the
 * popup once that reaches 7 or 14 depending on its flags.
 */
internal object SnoozeExpirationManagerInitFingerprint : Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf("snooze_expiration_lockout_manager"),
        returnType = "Z",
    ),
    name = "<init>",
    // The count of leading object parameters changes between builds (9 in 456/457, 8 in 458),
    // so only the shape is matched: objects, then the age int, then two booleans.
    custom = { method, _ ->
        val types = method.parameterTypes.map { it.toString() }
        types.size >= 4 &&
            types.takeLast(3) == listOf("I", "Z", "Z") &&
            types.dropLast(3).all { it.startsWith("L") }
    },
)

// Ported from https://github.com/brosssh/instagram-morphe-patches-library (GPLv3).
@Suppress("unused")
val removeBuildExpiredPopupPatch = bytecodePatch(
    name = "Remove build expired popup",
    description = "Removes the popup that appears after a while, when the app version ages.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        val method = SnoozeExpirationManagerInitFingerprint.method
        // The age in days is the "I" parameter; p0 is `this`, so it sits at p<index + 1>.
        // Always report a build that is 1 day old.
        val ageRegister = method.parameterTypes.indexOfFirst { it.toString() == "I" } + 1
        method.addInstruction(0, "const/4 p$ageRegister, 0x1")
    }
}
