package com.mntools.mqttsuite.shared.enums;

/**
 * CSV playback timing modes.
 */
public enum PlaybackMode {
    /** Respect original timestamps from the CSV; sleep to align wall time. */
    REALTIME,
    /** Override publish interval with a fixed ms value. */
    FIXED_INTERVAL,
    /** Compress timestamps by a multiplier (e.g. 10x faster). */
    FAST_FORWARD
}
