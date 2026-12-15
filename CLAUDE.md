# TechToolsTV: notes for coding agents

What it is and where it stands: [README.md](README.md). History: [CHANGELOG.md](CHANGELOG.md), never here.

## Rules

- **Extremely simple and minimal.** Home shows only Streamer, YouTube, Netflix and the browser. Anything more needs the owner's approval.
- ⚠️ **This repository is public.** No server addresses, IP or MAC addresses, device identifiers, personal names or internal notes. The Streamer address lives in `config.env`, which is git-ignored.
- YouTube and Netflix must always work. A change that breaks them is reverted.
- Everything done to a TV must be reversible: disable packages, never uninstall the ones that shipped with it.
- ⚠️ Never disable the stock launcher before the new one is confirmed as Home. The TV would be left on a black screen.
- Work goes straight to `main`.

## Files

| File | What is in it |
|---|---|
| [docs/tcl-g10.md](docs/tcl-g10.md) | Our first TV: what it is, baseline measurements, what must stay enabled, known traps |
