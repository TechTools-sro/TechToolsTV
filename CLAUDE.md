# TechToolsTV: notes for coding agents

What it is and where it stands: [README.md](README.md). History: [CHANGELOG.md](CHANGELOG.md), never here.

## Rules

- **Extremely simple and minimal.** Home shows only Streamer, YouTube, Netflix, Oneplay and the browser. Anything more needs the owner's approval.
- ⚠️ **This repository is public.** No server addresses, IP or MAC addresses, device identifiers, personal names or internal notes. The Streamer address lives in `config.env`, which is git-ignored.
- YouTube and Netflix must always work. A change that breaks them is reverted.
- Everything done to a TV must be reversible: disable packages, never uninstall the ones that shipped with it.
- ⚠️ Never disable the stock launcher before the new one is confirmed as Home. The TV would be left on a black screen.
- ⚠️ Somebody may be watching. Before sending keys, installing or restarting over ADB, check which app is in front and look for real remote presses: `logcat` lines with `handleKeyBeforeQueueing` and a `deviceId` other than -1. On the G10 that log goes back only about a minute.
- ⚠️ One TV, one computer. Our two apps are signed with the debug key of the computer that built them (`~/.android/debug.keystore`), so a TV refuses updates from another one. The undo data in `backup/` and `~/.cleanyourtv/` is only there too.
- Work goes straight to `main`.
- To look inside Streamer on a TV, install its `assembleDebug` build and open the page with `adb forward tcp:9333 localabstract:webview_devtools_remote_<pid>`. Put the release build back afterwards.
- `vendor/cleanyourtv` is a pinned submodule. Never edit it: our part is only the theme, the package list, the Streamer app and two scripts.

## Files

| File | What is in it |
|---|---|
| `install.sh`, `restore.sh`, `common.sh` | Set the TV up, and put it back |
| `theme/config.json` | The home screen. `net.cme.voyo.cz.tvapp` is Oneplay, which keeps its old Voyo package name. `install.sh` adds `hidden_apps` from the apps it finds on the TV |
| `packages/tcl-g10.txt` | What gets switched off on the TCL G10, and what is left on purpose |
| `streamer/` | The Streamer TV app. `app/src/main/res/raw/page.js` is what makes the website work with a remote |
| [docs/tcl-g10.md](docs/tcl-g10.md) | Our first TV: what it is, baseline measurements, what must stay enabled, known traps |
