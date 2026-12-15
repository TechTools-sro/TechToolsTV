package cz.techtools.tv.streamer;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** A full-screen WebView on the family's streaming server, driven by the TV remote. */
public final class MainActivity extends Activity implements StreamerClient.Listener {
    private WebView web;
    private View error;
    private PlayerController player;
    private String failedUrl = BuildConfig.STREAMER_URL;
    /** res/raw/page.js: focus and arrow-key fixes for the server's pages. */
    private String pageScript;
    /** A key whose press was handled here; its release must not reach the page either. */
    private int swallowRelease = KeyEvent.KEYCODE_UNKNOWN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        web = findViewById(R.id.web);
        error = findViewById(R.id.error);
        pageScript = readRaw(R.raw.page);
        Handler main = new Handler(Looper.getMainLooper());
        player = new PlayerController(web, new PlayerOverlay(findViewById(R.id.overlay), main), main);
        configure(web);
        web.setWebViewClient(new StreamerClient(new OriginPolicy(BuildConfig.STREAMER_URL), this));
        web.requestFocus();
        web.loadUrl(BuildConfig.STREAMER_URL);
    }

    // The site is the family's own server, and navigation never leaves its origin.
    @SuppressLint("SetJavaScriptEnabled")
    private static void configure(WebView web) {
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setNeedInitialFocus(false);  // page.js picks the first focus; WebView would take the logo
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        CookieManager.getInstance().setAcceptCookie(true);
    }

    private String readRaw(int id) {
        try (InputStream in = getResources().openRawResource(id)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return out.toString("UTF-8");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (web != null) {
            int action = event.getAction();
            if (action == KeyEvent.ACTION_UP && event.getKeyCode() == swallowRelease) {
                swallowRelease = KeyEvent.KEYCODE_UNKNOWN;
                return true;
            }
            if (action == KeyEvent.ACTION_DOWN && onKeyPress(event)) {
                swallowRelease = event.getKeyCode();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private boolean onKeyPress(KeyEvent event) {
        int key = event.getKeyCode();
        boolean first = event.getRepeatCount() == 0;
        if (key == KeyEvent.KEYCODE_BACK) {
            if (first) back();
            return true;
        }
        if (error.getVisibility() == View.VISIBLE) {
            if (!PlayerKeys.isOk(key)) return false;
            if (first) retry();
            return true;
        }
        return player.isActive() && player.onKeyDown(event);
    }

    private void back() {
        hideError();
        player.leave();
        if (web.canGoBack()) web.goBack();
        else finish();
    }

    private void retry() {
        hideError();
        web.loadUrl(failedUrl);
    }

    /** The WebView comes back in onPageShown, so its own error page never flashes up. */
    private void hideError() {
        error.setVisibility(View.GONE);
    }

    @Override
    public void onPageStarting() {
        player.reset();
    }

    @Override
    public void onPageShown() {
        if (error.getVisibility() != View.VISIBLE && web.getVisibility() != View.VISIBLE) {
            web.setVisibility(View.VISIBLE);
            web.requestFocus();
        }
        web.evaluateJavascript(pageScript, null);
        player.hookPage();
    }

    @Override
    public void onLoadFailed(String url) {
        failedUrl = url;
        player.reset();
        // Hidden, so the remote cannot wander around the WebView's own error page.
        web.setVisibility(View.INVISIBLE);
        error.setVisibility(View.VISIBLE);
    }

    @Override
    public void onRendererGone(WebView view) {
        // The dead WebView must not be touched again: drop it and start afresh.
        player.release();
        ((ViewGroup) view.getParent()).removeView(view);
        view.destroy();
        web = null;
        recreate();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web == null) return;
        player.pause();
        web.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // The video stays paused until the remote says otherwise.
        if (web != null) web.onResume();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            player.release();
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
