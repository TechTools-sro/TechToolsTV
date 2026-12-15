# Streamer

A tiny Android TV app for a family's own streaming server. It shows the server's web pages full screen and lets the TV remote do everything: move around the site, play, pause and seek. It is one part of [TechToolsTV](../README.md).

Plain Java, no libraries, about 16 KB installed.

## What it does

- Opens your server's address and nothing else. Links to any other site, port or scheme are blocked.
- Moves around the site with the D-pad, using the page's own focus style. A new page starts with the focus on its first film or button. Back from a film lands on that film again, and Back from any episode lands on the list with the episode watched last focused: going from one episode to the next does not add to the history. On a watch page nothing is focused while the film loads, so an early OK cannot open another episode.
- A search box opens the on-screen keyboard only when you press OK on it, so passing over it with the arrows never gets stuck in the keyboard.
- When the video on a watch page (`<video id="player">`) starts playing, it fills the screen and the remote controls it. When the video ends, you are back on the page with the "next episode" link focused, so one OK plays the next episode.
- Pressing Home pauses the video. The screen stays on only while a video plays.
- If the server cannot be reached, it says so and tries again when you press OK.

## Set the server address

The address is never stored in this repository. Put it in `config.env` in the TechToolsTV folder, next to this one (that file is git-ignored):

```
STREAMER_URL=https://example.com
```

You can also pass it for one build with `-PSTREAMER_URL=https://example.com` or the `STREAMER_URL` environment variable. Both win over `config.env`. The build stops with a clear message when the address is missing or does not start with `http://` or `https://`. Plain `http://` traffic is allowed only when the address itself starts with `http://`.

## Build

You need JDK 17 and the Android SDK (platform 34). Point Gradle at the SDK with `ANDROID_HOME` or a `local.properties` file containing `sdk.dir=...`.

```
./gradlew --no-daemon testReleaseUnitTest lintRelease assembleRelease
```

The APK is `app/build/outputs/apk/release/app-release.apk`, signed with the debug key so it installs over ADB:

```
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Remote keys

On the site:

| Key | Does |
|---|---|
| D-pad | Moves between links and buttons |
| OK | Opens the focused link or presses the button; on a search box it opens the keyboard |
| Back | Previous page (from an episode: the list); on the first page it closes the app |

While a video fills the screen:

| Key | Does |
|---|---|
| OK, Play/Pause | Play or pause |
| Play, Pause | Play, pause |
| Stop | Pause and go back to the start |
| Left, Right | 10 seconds back or forward (hold to keep going) |
| Rewind, Fast forward | 30 seconds back or forward (hold to keep going) |
| Up, Down | Nothing |
| Back | Leaves the video and returns to the previous page |

After a seek or a pause a small bar shows the position and the length. It hides after 2 seconds while the video plays and stays while it is paused.
