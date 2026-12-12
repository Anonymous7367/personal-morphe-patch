package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Snapchat target is experimental: the supplied location fingerprint was observed
     * on Snapchat 14.29.0.50, not verified against the latest release.
     */
    val COMPATIBILITY_SNAPCHAT = Compatibility(
        name = "Snapchat",
        packageName = "com.snapchat.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFFFFC00.toInt(),
        targets = listOf(
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}
