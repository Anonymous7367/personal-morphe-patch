package app.template.patches.snapchat

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/** Fingerprints confirmed in Snapchat 14.37.0.41 Beta (335122). */
object LocationDeliveryFingerprint : Fingerprint(
    definingClass = "Lcom/looksery/sdk/DefaultDeviceLocationTracker;",
    name = "onLocationChanged",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/location/Location;"),
)

object TypingNotificationFingerprint : Fingerprint(
    definingClass = "Lcom/snapchat/client/messaging/ConversationManager\$CppProxy;",
    name = "sendTypingNotification",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(
        "Lcom/snapchat/client/messaging/UUID;",
        "Lcom/snapchat/client/messaging/TypingActivityType;",
        "Lcom/snapchat/client/messaging/Callback;",
    ),
)

object TypingPresenceFingerprint : Fingerprint(
    definingClass = "Lcph0;",
    name = "r",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Lns51;", "I"),
)
