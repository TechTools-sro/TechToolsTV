package cz.techtools.tv.streamer;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OriginPolicyTest {
    private final OriginPolicy policy = new OriginPolicy("https://example.com/");

    @Test
    public void allowsPagesOnTheSameOrigin() {
        assertTrue(policy.allows("https://example.com/"));
        assertTrue(policy.allows("https://example.com/watch/42?t=10#top"));
        assertTrue(policy.allows("https://EXAMPLE.com/series"));
        assertTrue(policy.allows("https://example.com:443/series"));
    }

    @Test
    public void blocksLookAlikeHosts() {
        assertFalse(policy.allows("https://example.com.evil.net/"));
        assertFalse(policy.allows("https://evil.net/example.com"));
        assertFalse(policy.allows("https://www.example.com/"));
        assertFalse(policy.allows("https://notexample.com/"));
    }

    @Test
    public void blocksUserInfoTricks() {
        assertFalse(policy.allows("https://example.com@evil.net/"));
        assertFalse(policy.allows("https://example.com:443@evil.net/"));
        assertFalse(policy.allows("https://user@example.com/"));
        assertFalse(policy.allows("https://evil.net\\@example.com/"));
    }

    @Test
    public void blocksAnotherPort() {
        assertFalse(policy.allows("https://example.com:8443/"));
        assertFalse(policy.allows("https://example.com:80/"));
    }

    @Test
    public void blocksAnotherScheme() {
        assertFalse(policy.allows("http://example.com/"));
        assertFalse(policy.allows("javascript:alert(1)"));
        assertFalse(policy.allows("file:///sdcard/"));
        assertFalse(policy.allows("intent://example.com/#Intent;end"));
        assertFalse(policy.allows("data:text/html,hi"));
        assertFalse(policy.allows("about:blank"));
    }

    @Test
    public void blocksNothingAndNonsense() {
        assertFalse(policy.allows(null));
        assertFalse(policy.allows(""));
        assertFalse(policy.allows("https://exa mple.com/"));
    }

    @Test
    public void httpOriginWithExplicitPort() {
        OriginPolicy http = new OriginPolicy("http://example.com:8096");
        assertTrue(http.allows("http://example.com:8096/web/index.html"));
        assertFalse(http.allows("http://example.com/"));
        assertFalse(http.allows("https://example.com:8096/"));
    }
}
