package cz.techtools.tv.streamer;

import java.net.URI;
import java.util.Locale;

/** Allows only URLs on the configured origin: the same scheme, host and port. */
final class OriginPolicy {
    private final String scheme;
    private final String host;
    private final int port;

    OriginPolicy(String homeUrl) {
        URI home = URI.create(homeUrl);
        scheme = lower(home.getScheme());
        host = lower(home.getHost());
        port = effectivePort(home);
    }

    boolean allows(String url) {
        if (url == null) return false;
        URI uri;
        try {
            uri = new URI(url);
        } catch (Exception e) {
            return false;
        }
        // A user-info part only ever appears in links made to look like another site.
        return uri.getRawUserInfo() == null
                && scheme.equals(lower(uri.getScheme()))
                && host.equals(lower(uri.getHost()))
                && port == effectivePort(uri);
    }

    private static int effectivePort(URI uri) {
        if (uri.getPort() != -1) return uri.getPort();
        return "http".equals(lower(uri.getScheme())) ? 80 : 443;
    }

    private static String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }
}
