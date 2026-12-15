package cz.techtools.tv.streamer;

import java.util.Locale;

/** Playback position as text ("4:05", "1:02:03") and as a progress value out of 1000. */
final class TimeFormat {
    private TimeFormat() {
    }

    static String format(double seconds) {
        if (Double.isNaN(seconds) || Double.isInfinite(seconds)) return "--:--";
        long total = (long) Math.max(0, Math.floor(seconds));
        long h = total / 3600, m = total / 60 % 60, s = total % 60;
        return h > 0
                ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
                : String.format(Locale.ROOT, "%d:%02d", m, s);
    }

    static int permille(double position, double duration) {
        if (!(duration > 0) || Double.isInfinite(duration) || Double.isNaN(position)) return 0;
        return (int) Math.round(1000 * Math.min(1, Math.max(0, position / duration)));
    }
}
