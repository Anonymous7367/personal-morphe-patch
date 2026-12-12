package app.template.patches.snapchat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SNAPCHAT

@Suppress("unused")
val hideTypingPresencePatch = bytecodePatch(
    name = "Hide typing presence events (experimental)",
    description = "Blocks typing-presence events from entering Snapchat's presence stream.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)

    execute {
        TypingPresenceFingerprint.method.addInstructions(0, "return-void")
    }
}
