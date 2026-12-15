package cz.techtools.tv.streamer;

import android.os.Handler;
import android.webkit.JavascriptInterface;

/**
 * The only object page script can reach. Every frame can call it, so it carries player state and
 * nothing else.
 */
final class PlayerBridge {
    static final String NAME = "StreamerPlayer";

    interface Listener {
        /** On the main thread. {@code state} is "playing", "pause" or "ended". */
        void onPlayerState(String state, double position, double duration);
    }

    private final Handler main;
    private final Listener listener;

    PlayerBridge(Handler main, Listener listener) {
        this.main = main;
        this.listener = listener;
    }

    @JavascriptInterface
    public void state(String state, double position, double duration) {
        main.post(() -> listener.onPlayerState(state, position, duration));
    }
}
