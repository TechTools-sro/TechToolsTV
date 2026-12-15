# TCL 55" G10: facts and baseline

Measured over ADB on 15 December 2026, before anything on the TV was changed.

| | |
|---|---|
| Model | TCL Smart TV Pro, 55", model year 2024, device `G10`, product `G10_4K_GB` |
| Chip | Realtek RTD2875P (`rtd6748`), 4 cores at 1.1 to 1.2 GHz, 32-bit apps only (`armeabi-v7a`) |
| Memory | 1.9 GB RAM, of which video can take up to 780 MB. Storage 22 GB, 18 GB free |
| System | Android TV 14 (SDK 34), `UTT2.250416.001`, build AU02, security patch 2026-06-05 |
| WebView | 159.0.8154.59 |

## Bootloader

Locked: `ro.boot.flash.locked=1`, `ro.boot.vbmeta.device_state=locked`, `ro.boot.verifiedbootstate=green`.

Developer options do show an **OEM unlocking** switch ("Allow the bootloader to be unlocked"). Turning it on only allows unlocking: afterwards `sys.oem_unlock_allowed` reads 1, but the bootloader stays locked. Whether fastboot then really unlocks it is not known, we did not try. Unlocking erases the TV, and we found no ROM for this chip as of 15 December 2026.

## Baseline performance

| Measurement | Value |
|---|---|
| Moved out to swap | 580 MB |
| Opening YouTube after a long pause | 2,953 major page faults |
| Opening YouTube again | 63 |
| Scrolling the stock launcher | 6 to 7 % janky frames, median 16 to 23 ms per frame |
| Idle CPU | 91 to 94 % |
| Temperature | 60 to 63 °C, no throttling |

After the new home screen was installed the same evening, before any restart:

| Measurement | Before | After |
|---|---|---|
| Janky frames while moving around Home | 6 to 7 % | 0 % |
| Median time per frame | 16 to 23 ms | 8 ms |
| Slowest tenth of frames | 31 ms | 10 ms |

The most likely cause of the lag is memory pressure. A really bad stutter did not show up while measuring.

⚠️ A load average around 20 means nothing here: 19 Realtek driver threads wait permanently.

## Memory that can be freed

| Package | Memory |
|---|---|
| `com.google.android.apps.tv.launcherx` (Google home screen) | 194 MB |
| `com.google.android.apps.tv.dreamx` (screensaver) | 63 MB |

## Must stay enabled

`com.tcl.ttvs` (delivers the system updates, despite its Alexa and statistics services), `com.tcl.suspension` (HDMI input menu), `com.tcl.tv`, `com.tcl.tvinput`, `com.tcl.systemserver`, `com.tcl.dashboard`, `com.tcl.autopair`, `com.google.android.gms`.

## Taking over Home

Google's setup wizard, `com.google.android.tungsten.setupwraith`, also claims Home and wins over a new launcher. It has to be off first, which is why `install.sh` applies the package list before it installs the home screen. No saved Wi-Fi network belonged to the wizard on our TV.

## Remote control

With the stock launcher off, the remote's Netflix, YouTube and Settings buttons stop working on this platform. The CleanYourTV key helper (`HOME_KEY_SERVICE=1`) brings them back, but then a held volume button moves only one step. We leave the helper off. Source: [CleanYourTV notes for the G10](https://github.com/Gathin23/cleanyourtv/blob/main/docs/devices/tcl-g10-app-keys.md).

Checked on our TV with `input keyevent` and the codes from those notes: Netflix (4062), YouTube (4065) and Settings (83) do nothing, Home works.

## Films in Streamer

- Films play through the TV's hardware decoder on a video layer of their own, under the app window. A 720×320 film at 25 frames per second showed 500 frames in 20 seconds with none dropped. Larger films were not measured yet.
- ⚠️ Screenshots taken over ADB show the film as black, because they miss that layer. It does not mean that the picture is missing.
