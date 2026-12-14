package app.southstar21.patches.instagram.layout.profilepicture

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val EXTENSION_CLASS =
    "Lapp/southstar21/extension/instagram/profilepicture/ViewProfilePicturePatch;"

private const val USER_CLASS = "Lcom/instagram/user/model/User;"
private const val PROFILE_PIC_INFO = "Lcom/instagram/api/schemas/ProfilePicUrlInfo;"
private const val IMAGE_URL = "Lcom/instagram/common/typedurl/ImageUrl;"

/**
 * Instagram's User class. Up to 457 it keeps its readable name; from 458 on it's obfuscated, so
 * the patch reads the real name off the first parameter of [OnUserUpdatedFromNetworkFingerprint]
 * before any fingerprint below that depends on it is used.
 */
internal var userClassName = USER_CLASS

/** The class holding the user's profile data, set from [UserHdPicSetterFingerprint] (458 and up). */
internal var modelClassName = ""

/**
 * The profile page gets the user's full profile from the network here. Unlike the copies
 * shown in feeds and lists, this one includes the full size profile picture.
 */
internal object OnUserUpdatedFromNetworkFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/profile/fragment/UserDetailFragment;",
    returnType = "V",
    // The first parameter is the User, whose name is obfuscated from 458 on.
    parameters = listOf("L", "J", "Z", "Z", "Z"),
    strings = listOf("UserDetailFragment.onUserUpdatedFromNetworkCallback"),
)

/** User's full size profile picture (url, width, height), from "hd_profile_pic_url_info". */
internal object UserHdProfilePicFingerprint : Fingerprint(
    definingClass = USER_CLASS,
    returnType = "Lcom/instagram/api/schemas/ProfilePicUrlInfo;",
    parameters = listOf(),
    filters = listOf(
        string("hd_profile_pic_url_info", StringComparisonType.EQUALS),
    ),
)

/** User's regular profile picture (150px), from "profile_pic_url". */
internal object UserProfilePicFingerprint : Fingerprint(
    definingClass = USER_CLASS,
    returnType = "Lcom/instagram/common/typedurl/ImageUrl;",
    parameters = listOf(),
    filters = listOf(
        string("profile_pic_url", StringComparisonType.EQUALS),
    ),
)

/** The profile page's user, read live from Instagram's user store. */
internal object TabControllerUserFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/profile/fragment/UserDetailTabController;",
    parameters = listOf(),
    custom = { method, _ -> method.returnType == userClassName },
)

/** The object fields a method reads, in order. */
internal fun Method.objectFieldReads(): List<FieldReference> {
    val code = implementation ?: return emptyList()
    return code.instructions.mapNotNull { instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
        (instruction as? ReferenceInstruction)?.reference as? FieldReference
    }
}

/**
 * From 458 on, the User no longer has getters for its pictures. Its setter for the full size
 * picture info reads the User's data model and then that model's picture field, which names both
 * fields: the first object read is the model, the second is the picture info.
 */
internal object UserHdPicSetterFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(PROFILE_PIC_INFO),
    custom = { method, _ ->
        val reads = method.objectFieldReads()
        method.definingClass == userClassName && reads.size >= 2 &&
            reads[0].definingClass == userClassName && reads[0].type == reads[1].definingClass &&
            reads[1].type == PROFILE_PIC_INFO
    },
)

/**
 * The model's regular picture field: the model's JSON writers read it right before writing the
 * "profile_pic_url" key. Other models carry a picture of the same type, so only the one in
 * [modelClassName] counts.
 */
internal fun Method.profilePicUrlRead(): FieldReference? {
    val code = implementation ?: return null
    val instructions = code.instructions.toList()
    for ((index, instruction) in instructions.withIndex()) {
        if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) continue
        val text = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        if (text != "profile_pic_url") continue
        for (before in maxOf(0, index - 3) until index) {
            val read = instructions[before]
            val field = (read as? ReferenceInstruction)?.reference as? FieldReference ?: continue
            if (read.opcode == Opcode.IGET_OBJECT && field.type == IMAGE_URL && field.definingClass == modelClassName) {
                return field
            }
        }
    }
    return null
}

internal object ModelProfilePicUrlFingerprint : Fingerprint(
    strings = listOf("profile_pic_url"),
    custom = { method, _ -> method.profilePicUrlRead() != null },
)

/** Called once a profile page's view exists, so the patch can track the page. */
internal object UserDetailFragmentOnViewCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/instagram/profile/fragment/UserDetailFragment;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

