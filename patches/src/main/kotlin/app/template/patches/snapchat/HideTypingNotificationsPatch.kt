package app.template.patches.snapchat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SNAPCHAT

@Suppress("unused")
val hideTypingNotificationsPatch = bytecodePatch(
    name = "Hide typing notifications",
    description = "Stops Snapchat's typing-notification bridge from sending typing activity.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)

    execute {
        // This is the concrete Java proxy method found in classes2.dex.
        // Returning before its native bridge call prevents the typing event from being sent.
        TypingNotificationFingerprint.method.addInstructions(0, "return-void")
    }
}
