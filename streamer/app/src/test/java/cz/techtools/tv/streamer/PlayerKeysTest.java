package cz.techtools.tv.streamer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.view.KeyEvent;
import cz.techtools.tv.streamer.PlayerKeys.Action;
import org.junit.Test;

public class PlayerKeysTest {
    @Test
    public void okAndPlayPauseToggle() {
        assertEquals(Action.TOGGLE, PlayerKeys.actionFor(KeyEvent.KEYCODE_DPAD_CENTER));
        assertEquals(Action.TOGGLE, PlayerKeys.actionFor(KeyEvent.KEYCODE_ENTER));
        assertEquals(Action.TOGGLE, PlayerKeys.actionFor(KeyEvent.KEYCODE_NUMPAD_ENTER));
        assertEquals(Action.TOGGLE, PlayerKeys.actionFor(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
    }

    @Test
    public void mediaKeysDoWhatTheySay() {
        assertEquals(Action.PLAY, PlayerKeys.actionFor(KeyEvent.KEYCODE_MEDIA_PLAY));
        assertEquals(Action.PAUSE, PlayerKeys.actionFor(KeyEvent.KEYCODE_MEDIA_PAUSE));
        assertEquals(Action.STOP, PlayerKeys.actionFor(KeyEvent.KEYCODE_MEDIA_STOP));
    }

    @Test
    public void leftRightSeekTenSecondsAndRewindFastForwardThirty() {
        assertEquals(-10, PlayerKeys.actionFor(KeyEvent.KEYCODE_DPAD_LEFT).seekSeconds);
        assertEquals(10, PlayerKeys.actionFor(KeyEvent.KEYCODE_DPAD_RIGHT).seekSeconds);
        assertEquals(-30, PlayerKeys.actionFor(KeyEvent.KEYCODE_MEDIA_REWIND).seekSeconds);
        assertEquals(30, PlayerKeys.actionFor(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD).seekSeconds);
    }

    @Test
    public void onlySeeksRepeatWhileHeld() {
        assertTrue(Action.SEEK_BACK.repeats());
        assertTrue(Action.SKIP_FORWARD.repeats());
        assertFalse(Action.TOGGLE.repeats());
        assertFalse(Action.STOP.repeats());
    }

    @Test
    public void upAndDownAreSwallowed() {
        assertEquals(Action.IGNORE, PlayerKeys.actionFor(KeyEvent.KEYCODE_DPAD_UP));
        assertEquals(Action.IGNORE, PlayerKeys.actionFor(KeyEvent.KEYCODE_DPAD_DOWN));
    }

    @Test
    public void otherKeysPassThrough() {
        assertEquals(Action.PASS, PlayerKeys.actionFor(KeyEvent.KEYCODE_VOLUME_UP));
        assertEquals(Action.PASS, PlayerKeys.actionFor(KeyEvent.KEYCODE_VOLUME_MUTE));
        assertEquals(Action.PASS, PlayerKeys.actionFor(KeyEvent.KEYCODE_HOME));
    }

    @Test
    public void okKeys() {
        assertTrue(PlayerKeys.isOk(KeyEvent.KEYCODE_DPAD_CENTER));
        assertFalse(PlayerKeys.isOk(KeyEvent.KEYCODE_DPAD_LEFT));
    }
}
