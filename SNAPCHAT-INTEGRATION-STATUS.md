# Snapchat patch integration status

Target APK analyzed: Snapchat 14.37.0.41 Beta, versionCode 335122.

## Included source patches
- Location coordinate override: targets `DefaultDeviceLocationTracker.onLocationChanged(Location)` in `classes3.dex`; the instance parameter is `p1`. The extension remains disabled by default and uses editable latitude/longitude constants.
- Hide typing notifications: targets `ConversationManager$CppProxy.sendTypingNotification(UUID, TypingActivityType, Callback)` in `classes2.dex`; inserts an early `return-void` before the native bridge call.

## Not included yet
- Hide Bitmoji Presence: SnapEnhance's reference implementation hooks `com.snapchat.talkcorev3.PresenceSession$CppProxy` methods `activate`, `deactivate`, and `processTypingActivity`. That class descriptor/method set was not present in this APK's DEX files, so a reliable Morphe fingerprint cannot yet be authored for this build. The UI class `PurePresenceBar` is present, but hiding that entire view would also hide other presence UI and is not an equivalent implementation.

## Compatibility and testing
The fingerprints above are confirmed in 14.37.0.41 Beta (335122). They use stable named classes/methods where possible, but future Snapchat releases may change them. The target is marked experimental and version-agnostic in the project compatibility metadata. This is source integration only: no Gradle build or patched APK install/test was performed.

The typing patch bypasses the callback as well as the native send. Verify chat behavior after building; if Snapchat expects a completion callback, the patch will need a callback-safe implementation.
