# Keep names: readable stack traces matter more than a few bytes in a sideloaded app.
-dontobfuscate
# Called from page script by name.
-keepclassmembers class cz.techtools.tv.streamer.PlayerBridge {
    @android.webkit.JavascriptInterface <methods>;
}
