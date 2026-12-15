package cz.techtools.tv.streamer;

import android.os.Handler;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

/** Position, length and a thin progress bar at the bottom of the screen. */
final class PlayerOverlay {
    private static final long HIDE_AFTER_MS = 2000;

    private final View root;
    private final TextView time;
    private final ProgressBar progress;
    private final Handler main;
    private final Runnable hide;

    PlayerOverlay(View root, Handler main) {
        this.root = root;
        this.main = main;
        time = root.findViewById(R.id.time);
        progress = root.findViewById(R.id.progress);
        hide = () -> root.setVisibility(View.GONE);
    }

    /** Shows the position; while playing it hides itself again, while paused it stays. */
    void show(double position, double duration, boolean playing) {
        time.setText(root.getContext().getString(R.string.position,
                TimeFormat.format(position), TimeFormat.format(duration)));
        progress.setProgress(TimeFormat.permille(position, duration));
        root.setVisibility(View.VISIBLE);
        main.removeCallbacks(hide);
        if (playing) main.postDelayed(hide, HIDE_AFTER_MS);
    }

    /** Playback resumed: let a visible overlay go away on its own. */
    void playing() {
        main.removeCallbacks(hide);
        if (root.getVisibility() == View.VISIBLE) main.postDelayed(hide, HIDE_AFTER_MS);
    }

    void hide() {
        main.removeCallbacks(hide);
        root.setVisibility(View.GONE);
    }
}
