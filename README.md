# TechToolsTV

An extremely minimal home for Android TV. Turn the TV on and you get five things: **Streamer, YouTube, Netflix, Oneplay and a web browser**. No ads, no recommendations, no clutter.

![Home screen with a clock and five tiles: Streamer, YouTube, Netflix, Oneplay and the browser](docs/home.jpg)

> **Status, 16 December 2026:** running on our first TV, a TCL G10. All five tiles open, and Streamer plays films and series. Still to be tried there: a restart of the TV and the undo script.

| Part | What it is |
|---|---|
| Home screen | The [CleanYourTV](https://github.com/Gathin23/cleanyourtv) launcher with our five-tile theme. All other apps are behind the grid button at the top right. |
| Streamer | [A small TV app](streamer/README.md) for your own streaming server, driven by the remote. You set the server address. |
| YouTube, Netflix and Oneplay | The official TV apps. Oneplay is a Czech streaming service, its tile shows only when the app is installed. |
| Browser | [TV Bro](https://github.com/truefedex/tv-bro): open source, Chromium engine, works with a remote. Chrome is not offered for TVs in Google Play. |

On our TV, 6 to 7 % of frames came late while moving around the old home screen. With this one it was 0 %. [All measurements](docs/tcl-g10.md)

## Install

You need a Linux computer on the same network as the TV, with `git`, `curl`, Python 3, JDK 17 and the Android SDK (platform 34 and platform-tools).

1. On the TV, turn on **USB debugging** in Developer options. YouTube and Netflix must be installed.
2. On the computer:

   ```
   git clone --recurse-submodules https://github.com/TechTools-sro/TechToolsTV.git
   cd TechToolsTV
   echo 'STREAMER_URL=https://your-server.example' > config.env
   ./install.sh <tv-ip>
   ```

3. When the TV asks about this computer, allow it and run the script again.

⚠️ The list of apps to switch off is made for the TCL G10. For another TV, write your own first and add it to the command: `./install.sh <tv-ip> packages/my-tv.txt`

## What it changes on the TV

- Switches off the original home screen and 17 preinstalled packages, mostly TCL content and ads. [The list](packages/tcl-g10.txt)
- Makes animations twice as fast and sets a plain clock as the screensaver.
- Uninstalls nothing that came with the TV.

On the G10, the Netflix, YouTube and Settings buttons on the remote stop working, because the original home screen handled them. The tiles and the gear on the home screen replace them. [Details](docs/tcl-g10.md#remote-control)

## Undo

```
./restore.sh <tv-ip>
```

It uses the original state that `install.sh` saved in the `backup` folder, so keep that folder. We have not tried the undo on a real TV yet.

## Is it a custom ROM?

No. It runs on top of the stock Android TV system, without root and without flashing.

Our first TV ships with a locked bootloader, and there is no ROM for its chip that we know of. Netflix also expects a certified system: on a custom ROM it may refuse to run or drop to low quality.

## Credits

[CleanYourTV](https://github.com/Gathin23/cleanyourtv) (MIT) and [TV Bro](https://github.com/truefedex/tv-bro) (BSD-3-Clause). YouTube, Netflix and Oneplay are trademarks of their owners. This project is not affiliated with them.

© 2026 TechTools s.r.o.
