package app.southstar21.patches.instagram.layout.profilepicture

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.misc.extension.callThrough
import app.southstar21.patches.instagram.misc.extension.extensionStub
import app.southstar21.patches.instagram.misc.extension.markPatchIncluded
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Overwrites an extension stub `(Object)Object` to read a field of the User's data model, for
 * builds where the User no longer has a getter for it. A User without a model gives null.
 */
private fun MutableMethod.readFromModel(model: FieldReference, value: FieldReference) {
    addInstructions(
        0,
        """
            check-cast p0, ${model.definingClass}
            iget-object v0, p0, ${model.definingClass}->${model.name}:${model.type}
            if-eqz v0, :missing
            iget-object v0, v0, ${value.definingClass}->${value.name}:${value.type}
            :missing
            return-object v0
        """
    )
}

@Suppress("unused")
val viewProfilePicturePatch = bytecodePatch(
    name = "View profile picture",
    description = "Adds a button on the profile picture of profile pages that shows the profile picture in full resolution " +
            "and saves it to the gallery.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    dependsOn(sharedExtensionPatch)

    execute {
        // The User's real name, which Instagram obfuscates from 458 on.
        userClassName = OnUserUpdatedFromNetworkFingerprint.originalMethod.parameterTypes.first().toString()

        // Let the extension read the profile's user and its picture urls.
        val hdGetter = runCatching { UserHdProfilePicFingerprint.originalMethod }.getOrNull()
        val smallGetter = runCatching { UserProfilePicFingerprint.originalMethod }.getOrNull()
        if (hdGetter != null && smallGetter != null) {
            extensionStub(EXTENSION_CLASS, "hdProfilePicInfo").method.callThrough(hdGetter)
            extensionStub(EXTENSION_CLASS, "profilePicUrl").method.callThrough(smallGetter)
        } else {
            val reads = UserHdPicSetterFingerprint.originalMethod.objectFieldReads()
            val model = reads[0]
            modelClassName = model.type
            val smallField = ModelProfilePicUrlFingerprint.originalMethod.profilePicUrlRead()
                ?: throw IllegalStateException("The model's profile_pic_url field wasn't found")
            extensionStub(EXTENSION_CLASS, "hdProfilePicInfo").method.readFromModel(model, reads[1])
            extensionStub(EXTENSION_CLASS, "profilePicUrl").method.readFromModel(model, smallField)
        }
        extensionStub(EXTENSION_CLASS, "tabControllerUser").method
            .callThrough(TabControllerUserFingerprint.originalMethod)

        UserDetailFragmentOnViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                    "$EXTENSION_CLASS->onProfileCreated(Ljava/lang/Object;Landroid/view/View;)V"
        )
        OnUserUpdatedFromNetworkFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                    "$EXTENSION_CLASS->onProfileUserLoaded(Ljava/lang/Object;Ljava/lang/Object;)V"
        )

        markPatchIncluded(EXTENSION_CLASS)
    }
}
