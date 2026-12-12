package app.template.patches.snapchat

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SNAPCHAT

private const val EXTENSION_CLASS =
    "Lapp/template/extension/location/SpoofLocationExtension;"

@Suppress("unused")
val locationCoordinateOverridePatch = bytecodePatch(
    name = "Location coordinate override",
    description = "Uses the configured coordinates for Snapchat location callbacks.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SNAPCHAT)
    extendWith("extensions/extension.mpe")

    execute {
        // Confirmed in this APK: instance method with one Location argument; p1 is Location.
        LocationDeliveryFingerprint.method.addInstructions(
            0,
            "invoke-static {p1}, $EXTENSION_CLASS->overrideLocation(Landroid/location/Location;)V",
        )
    }
}
