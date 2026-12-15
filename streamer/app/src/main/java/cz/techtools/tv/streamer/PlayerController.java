package cz.techtools.tv.streamer;

import android.os.Handler;
import android.view.KeyEvent;
import android.webkit.WebView;
import org.json.JSONArray;
import org.json.JSONException;

/**
 * Player mode: once the page's {@code <video id="player">} plays, it fills the screen and the
 * remote drives it. The page starts the video itself; this only watches and steers it.
 */
final class PlayerController implements PlayerBridge.Listener {
    private static final String STYLE_ID = "streamer-player";

    /** Reports the video's state to Java. Safe to run more than once per page. */
    private static final String HOOK = "(function(){"
            + "if(window.streamerHooked)return;window.streamerHooked=true;"
            + "function report(name,v){" + PlayerBridge.NAME + ".state(name,v.currentTime,v.duration);}"
            // Media events do not bubble, but a capturing listener on the document still sees them,
            // also for a video the page adds later.
            + "['playing','pause','ended'].forEach(function(name){"
            + "document.addEventListener(name,function(e){if(e.target.id==='player')report(name,e.target);},true);});"
            // The page may have started the video before this script arrived.
            + "var v=document.getElementById('player');"
            + "if(v&&!v.paused&&!v.ended&&v.readyState>2)report('playing',v);"
            + "})()";

    // A style rather than requestFullscreen(), which needs a user gesture inside the page.
    private static final String ENTER = "(function(){"
            + "if(document.getElementById('" + STYLE_ID + "'))return;"
            // The page's own controls would be drawn over the native overlay.
            + "var v=document.getElementById('player');if(v){v.streamerControls=v.controls;v.controls=false;}"
            + "var s=document.createElement('style');s.id='" + STYLE_ID + "';"
            + "s.textContent='#player{position:fixed!important;left:0!important;top:0!important;"
            + "width:100vw!important;height:100vh!important;max-width:none!important;max-height:none!important;"
            + "margin:0!important;border:0!important;transform:none!important;"
            + "z-index:2147483647!important;background:#000!important;object-fit:contain!important}';"
            + "(document.head||document.documentElement).appendChild(s);})()";

    private static final String LEAVE = "(function(){"
            + "var v=document.getElementById('player');"
            + "if(v&&'streamerControls' in v){v.controls=v.streamerControls;delete v.streamerControls;}"
            + "var s=document.getElementById('" + STYLE_ID + "');if(s)s.remove();})()";

    /** After the last frame one OK should play the next episode. */
    private static final String FOCUS_NEXT = "(function(){"
            + "var n=document.querySelector('main a.next');if(n)n.focus();})()";

    private final WebView web;
    private final PlayerOverlay overlay;
    private boolean active;
    private boolean playing;
    private boolean released;

    PlayerController(WebView web, PlayerOverlay overlay, Handler main) {
        this.web = web;
        this.overlay = overlay;
        web.addJavascriptInterface(new PlayerBridge(main, this), PlayerBridge.NAME);
    }

    boolean isActive() {
        return active;
    }

    /** Call when a page becomes visible and when it finishes loading. */
    void hookPage() {
        web.evaluateJavascript(HOOK, null);
    }

    /** A new page is loading: the old document and its style are gone already. */
    void reset() {
        active = false;
        setPlaying(false);
        overlay.hide();
    }

    void leave() {
        if (active) web.evaluateJavascript(LEAVE, null);
        reset();
    }

    /** Home was pressed: stop the sound. */
    void pause() {
        command("v.pause()", false);
    }

    /** Stops callbacks from a WebView that is being destroyed. */
    void release() {
        released = true;
        reset();
    }

    /** Handles a key press while active. Returns false for keys that are not the player's. */
    boolean onKeyDown(KeyEvent event) {
        PlayerKeys.Action action = PlayerKeys.actionFor(event.getKeyCode());
        if (action == PlayerKeys.Action.PASS) return false;
        if (event.getRepeatCount() > 0 && !action.repeats()) return true;
        switch (action) {
            case TOGGLE: command("if(v.paused)v.play();else v.pause()", false); break;
            case PLAY: command("v.play()", false); break;
            case PAUSE: command("v.pause()", false); break;
            // Rewind first, so the pause event already reports the start.
            case STOP: command("v.currentTime=0;v.pause()", true); break;
            case IGNORE: break;
            default:
                command("var t=v.currentTime+(" + action.seekSeconds + ");"
                        + "if(isFinite(v.duration))t=Math.min(t,v.duration);"
                        + "v.currentTime=Math.max(0,t)", true);
        }
        return true;
    }

    @Override
    public void onPlayerState(String state, double position, double duration) {
        if (released) return;
        switch (state) {
            case "playing":
                setPlaying(true);
                if (!active) {
                    active = true;
                    web.evaluateJavascript(ENTER, null);
                }
                overlay.playing();
                break;
            case "pause":
                setPlaying(false);
                if (active) overlay.show(position, duration, false);
                break;
            case "ended":
                // Back to the page, where its own "next episode" link is.
                leave();
                web.evaluateJavascript(FOCUS_NEXT, null);
                break;
            default:
                break;
        }
    }

    private void setPlaying(boolean playing) {
        this.playing = playing;
        web.setKeepScreenOn(playing);
    }

    /** Runs {@code body} with {@code v} bound to the video; optionally shows where it is now. */
    private void command(String body, boolean showPosition) {
        String script = "(function(){var v=document.getElementById('player');if(!v)return null;"
                + body + ";return [v.currentTime,v.duration];})()";
        web.evaluateJavascript(script, showPosition ? this::showPosition : null);
    }

    private void showPosition(String json) {
        if (released || !active || json == null || !json.startsWith("[")) return;
        try {
            JSONArray a = new JSONArray(json);
            // NaN and Infinity arrive as null.
            overlay.show(a.optDouble(0, 0), a.optDouble(1, Double.NaN), playing);
        } catch (JSONException ignored) {
            // Not a position: nothing to show.
        }
    }
}
