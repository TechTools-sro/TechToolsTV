# TechToolsTV

An extremely minimal home for Android TV. Turn the TV on and you get four things: **Streamer, YouTube, Netflix and a web browser**. No ads, no recommendations, no clutter.

> **Status, 15 December 2026:** the home screen runs on our first TV. The Streamer app is still being built, so `install.sh` cannot finish yet.

Built on top of [CleanYourTV](https://github.com/Gathin23/cleanyourtv), which provides the launcher and the safe, reversible clean-up tools.

| Part | What it is |
|---|---|
| Home screen | The CleanYourTV launcher with our four-tile theme. Other installed apps stay behind one "App library" button. |
| Streamer | A small TV app for your own streaming server, driven by the remote. You set the server address. |
| YouTube and Netflix | The official TV apps that came with the TV. |
| Browser | [TV Bro](https://github.com/truefedex/tv-bro): open source, Chromium engine, works with a remote. Chrome is not offered for TVs in Google Play. |

## Is it a custom ROM?

No. It runs on top of the stock Android TV system, without root and without flashing, and it can be undone.

Our first TV, a TCL G10, ships with a locked bootloader, and there is no ROM for its chip that we know of. Netflix also expects a certified system: on a custom ROM it may refuse to run or drop to low quality.

Measured facts about that TV: [docs/tcl-g10.md](docs/tcl-g10.md)

## Credits

[CleanYourTV](https://github.com/Gathin23/cleanyourtv) (MIT) and [TV Bro](https://github.com/truefedex/tv-bro) (BSD-3-Clause). YouTube and Netflix are trademarks of their owners. This project is not affiliated with them.

© 2026 TechTools s.r.o.
