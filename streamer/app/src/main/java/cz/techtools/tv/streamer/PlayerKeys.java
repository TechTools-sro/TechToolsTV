package cz.techtools.tv.streamer;

import android.view.KeyEvent;

/** What a remote key does while a video fills the screen. */
final class PlayerKeys {
    enum Action {
        TOGGLE, PLAY, PAUSE, STOP,
        SEEK_BACK(-10), SEEK_FORWARD(10), SKIP_BACK(-30), SKIP_FORWARD(30),
        /** Swallowed, so the page behind the video does not move. */
        IGNORE,
        /** Not ours: volume, Home and the like keep working. */
        PASS;

        final int seekSeconds;

        Action() {
            this(0);
        }

        Action(int seekSeconds) {
            this.seekSeconds = seekSeconds;
        }

        /** Seeks repeat while the key is held; everything else acts once per press. */
        boolean repeats() {
            return seekSeconds != 0;
        }
    }

    private PlayerKeys() {
    }

    static boolean isOk(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_DPAD_CENTER
                || keyCode == KeyEvent.KEYCODE_ENTER
                || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER;
    }

    static Action actionFor(int keyCode) {
        if (isOk(keyCode)) return Action.TOGGLE;
        switch (keyCode) {
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: return Action.TOGGLE;
            case KeyEvent.KEYCODE_MEDIA_PLAY: return Action.PLAY;
            case KeyEvent.KEYCODE_MEDIA_PAUSE: return Action.PAUSE;
            case KeyEvent.KEYCODE_MEDIA_STOP: return Action.STOP;
            case KeyEvent.KEYCODE_DPAD_LEFT: return Action.SEEK_BACK;
            case KeyEvent.KEYCODE_DPAD_RIGHT: return Action.SEEK_FORWARD;
            case KeyEvent.KEYCODE_MEDIA_REWIND: return Action.SKIP_BACK;
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD: return Action.SKIP_FORWARD;
            case KeyEvent.KEYCODE_DPAD_UP:
            case KeyEvent.KEYCODE_DPAD_DOWN: return Action.IGNORE;
            default: return Action.PASS;
        }
    }
}
