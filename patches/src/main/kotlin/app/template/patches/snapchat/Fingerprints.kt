package app.template.patches.snapchat

import app.morphe.patcher.Fingerprint

/** Fingerprints confirmed in Snapchat 14.37.0.41 Beta (335122). */
object TypingPresenceFingerprint : Fingerprint(
    definingClass = "Lcph0;",
    name = "r",
    returnType = "V",
    parameters = listOf("Lns51;", "I"),
)
