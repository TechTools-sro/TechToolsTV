package cz.techtools.tv.streamer;

import android.graphics.Bitmap;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Keeps the WebView on the server's origin and reports page events to the activity. */
final class StreamerClient extends WebViewClient {
    interface Listener {
        void onPageStarting();

        /** The page is on screen or finished loading; may come more than once per page. */
        void onPageShown();

        void onLoadFailed(String url);

        void onRendererGone(WebView view);
    }

    private final OriginPolicy origin;
    private final Listener listener;

    StreamerClient(OriginPolicy origin, Listener listener) {
        this.origin = origin;
        this.listener = listener;
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        return !origin.allows(request.getUrl().toString());
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        listener.onPageStarting();
    }

    @Override
    public void onPageCommitVisible(WebView view, String url) {
        listener.onPageShown();
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        listener.onPageShown();
    }

    @Override
    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
        if (request.isForMainFrame()) listener.onLoadFailed(request.getUrl().toString());
    }

    @Override
    public void onReceivedHttpError(WebView view, WebResourceRequest request, WebResourceResponse response) {
        if (request.isForMainFrame() && response.getStatusCode() >= 400) {
            listener.onLoadFailed(request.getUrl().toString());
        }
    }

    /** On a 2 GB TV the system may kill the renderer; without this the app would crash. */
    @Override
    public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
        listener.onRendererGone(view);
        return true;
    }
}
