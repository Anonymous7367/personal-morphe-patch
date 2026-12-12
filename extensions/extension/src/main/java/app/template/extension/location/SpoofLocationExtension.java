package app.template.extension.location;

import android.location.Location;

/**
 * Coordinate override extension adapted from the user-provided SnapClean source.
 *
 * Defaults are disabled. Set ENABLED and coordinates before rebuilding, or call
 * configure(...) from a future settings integration.
 */
public final class SpoofLocationExtension {
    private SpoofLocationExtension() {}

    private static volatile boolean ENABLED = false;
    private static volatile double LATITUDE = 40.7580;
    private static volatile double LONGITUDE = -73.9855;

    public static void configure(boolean enabled, double latitude, double longitude) {
        ENABLED = enabled;
        LATITUDE = latitude;
        LONGITUDE = longitude;
    }

    public static void overrideLocation(Location location) {
        if (!ENABLED || location == null) {
            return;
        }

        location.setLatitude(LATITUDE);
        location.setLongitude(LONGITUDE);
        location.removeAccuracy();
        location.removeBearing();
        location.removeSpeed();
    }
}
