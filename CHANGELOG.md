# Changelog

## 2026-12-16

- Oneplay is the fifth tile on Home.
- The Streamer app: films, series and search driven by the remote, full-screen player, one OK for the next episode, Back returns to what was watched last. Checked on the first TV with simulated remote keys, plus 17 unit tests.
- Not checked yet: a restart of the TV, `restore.sh`, and films larger than 720×320.
- README: picture, install steps, what changes on the TV and how to undo it.

## 2026-12-15

- The home screen runs on the first TV: YouTube, Netflix and the browser as tiles, the other apps in the library, 17 packages switched off. Smoothness before and after is in `docs/tcl-g10.md`.
- Install and restore scripts. The package list goes first, because Google's setup wizard otherwise takes Home from the new launcher.
- Project started: goal, approach and baseline measurements of the first TV (TCL G10).
