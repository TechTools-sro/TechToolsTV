#!/usr/bin/env bash
# Put the TV back to how it was before ./install.sh.
# Usage: ./restore.sh <tv-ip> [the package list used with install.sh]
set -euo pipefail
cd "$(dirname "$0")"
. ./common.sh

[ -f "$SAVE/home.txt" ] || die "no backup for $TV_IP in backup/, nothing was changed"
STOCK_HOME=$(cut -d/ -f1 "$SAVE/home.txt")

say "1/2 Original home screen and apps"
"$BASE/tools/restore.sh" "$LIST" "$STOCK_HOME"
[[ "$(home_app)" == "$STOCK_HOME"/* ]] || die "Home is $(home_app), not $STOCK_HOME. Nothing was uninstalled."

say "2/2 Removing what TechToolsTV added"
screensaver=$(sed -n 's/^screensaver_components=//p' "$SAVE/settings-secure.txt")
if [ -n "$screensaver" ] && [ "$screensaver" != null ]; then
  tv settings put secure screensaver_components "$screensaver"
else
  tv settings delete secure screensaver_components >/dev/null
fi
for app in "$LAUNCHER" "$STREAMER" "$BROWSER"; do
  grep -qx "package:$app" "$SAVE/packages.txt" || ! has "$app" || tv pm uninstall "$app"
done
echo "Done. The TV is back to its original state."
