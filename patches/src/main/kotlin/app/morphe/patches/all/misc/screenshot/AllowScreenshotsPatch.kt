package app.morphe.patches.all.misc.screenshot

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private enum class Kind {
    ADD_FLAGS,
    SET_FLAGS,
    SET_SECURE,
    CAPTURE_CALLBACK,
    RECENTS_SCREENSHOT,
    LAYOUT_PARAMS_FLAGS,
}

private data class Hit(val index: Int, val kind: Kind, val reg: Int)

// ~FLAG_SECURE (0x2000) as a 16-bit signed literal for and-int/lit16
private const val CLEAR_FLAG_SECURE = -8193

private fun Method.findHits(): List<Hit> {
    val impl = implementation ?: return emptyList()
    val hits = mutableListOf<Hit>()

    impl.instructions.forEachIndexed { index, insn ->
        when (insn.opcode) {
            Opcode.INVOKE_VIRTUAL -> {
                val ref = (insn as ReferenceInstruction).reference as? MethodReference
                    ?: return@forEachIndexed
                val five = insn as FiveRegisterInstruction

                when {
                    // Window.addFlags(int) -> {window, flags}
                    ref.definingClass == "Landroid/view/Window;" &&
                        ref.name == "addFlags" && ref.parameterTypes.size == 1 ->
                        hits += Hit(index, Kind.ADD_FLAGS, five.registerD)

                    // Window.setFlags(int flags, int mask) -> {window, flags, mask}
                    ref.definingClass == "Landroid/view/Window;" &&
                        ref.name == "setFlags" && ref.parameterTypes.size == 2 ->
                        hits += Hit(index, Kind.SET_FLAGS, five.registerD)

                    // SurfaceView.setSecure(boolean) -> {view, secure}
                    ref.definingClass == "Landroid/view/SurfaceView;" &&
                        ref.name == "setSecure" ->
                        hits += Hit(index, Kind.SET_SECURE, five.registerD)

                    // Android 14+ screenshot detection
                    ref.name == "registerScreenCaptureCallback" &&
                        ref.parameterTypes.size == 2 ->
                        hits += Hit(index, Kind.CAPTURE_CALLBACK, -1)

                    // Android 13+: Activity.setRecentsScreenshotEnabled(boolean)
                    // Apps call it with false to hide content in Recents.
                    ref.name == "setRecentsScreenshotEnabled" &&
                        ref.parameterTypes.size == 1 ->
                        hits += Hit(index, Kind.RECENTS_SCREENSHOT, five.registerD)
                }
            }

            // WindowManager.LayoutParams.flags = ... (apps that add FLAG_SECURE
            // to overlay/dialog window params directly)
            Opcode.IPUT -> {
                val ref = (insn as ReferenceInstruction).reference as? FieldReference
                    ?: return@forEachIndexed
                if (ref.definingClass == "Landroid/view/WindowManager\$LayoutParams;" &&
                    ref.name == "flags"
                ) {
                    hits += Hit(index, Kind.LAYOUT_PARAMS_FLAGS, (insn as TwoRegisterInstruction).registerA)
                }
            }

            else -> {}
        }
    }
    return hits
}

@Suppress("unused")
val allowScreenshotsPatch = bytecodePatch(
    name = "Allow screenshots",
    description = "Removes FLAG_SECURE, screenshot detection and the hidden/black preview in Recents from any app.",
    default = false,
) {
    // No compatibleWith(...) on purpose -> universal patch.

    execute {
        // Pass 1: read-only scan, so we only make classes mutable when needed.
        val targets = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.findHits().isNotEmpty() }) targets += classDef
        }

        // Pass 2: patch. Go from the last instruction backwards so indices stay valid.
        targets.forEach { classDef ->
            val mutableClass = mutableClassDefBy(classDef)
            mutableClass.methods.forEach { method ->
                method.findHits().sortedByDescending { it.index }.forEach { hit ->
                    when (hit.kind) {
                        Kind.ADD_FLAGS, Kind.SET_FLAGS, Kind.LAYOUT_PARAMS_FLAGS ->
                            method.addInstruction(
                                hit.index,
                                "and-int/lit16 v${hit.reg}, v${hit.reg}, $CLEAR_FLAG_SECURE",
                            )

                        Kind.SET_SECURE ->
                            method.addInstruction(hit.index, "const/4 v${hit.reg}, 0x0")

                        // Force "recents screenshot enabled" to true.
                        Kind.RECENTS_SCREENSHOT ->
                            method.addInstruction(hit.index, "const/4 v${hit.reg}, 0x1")

                        // Returns void, so dropping the call is safe.
                        Kind.CAPTURE_CALLBACK -> method.removeInstruction(hit.index)
                    }
                }
            }
        }
    }
}
// Also keeps Recents previews visible
