#!/usr/bin/env bash
# Turn an Android TV into TechToolsTV. ./restore.sh undoes it.
# Usage: ./install.sh <tv-ip> [package list]
set -euo pipefail
cd "$(dirname "$0")"
. ./common.sh

BROWSER_URL=https://github.com/truefedex/tv-bro/releases/download/v3.2.0/tvbro-3.2.0-generic-geckoExcluded.apk
BROWSER_SHA256=4e610697825f57b468c5da13a66b9473411d0a39282d2cf4759ca475613de510

install_apk() {
  "$ADB" -s "$TV_IP:5555" push "$1" /data/local/tmp/techtoolstv.apk >/dev/null
  tv 'pm install -r /data/local/tmp/techtoolstv.apk; rm -f /data/local/tmp/techtoolstv.apk' |
    grep Success >/dev/null || die "the TV refused to install $1"
}

say "1/6 Checking the TV"
for app in com.google.android.youtube.tv com.netflix.ninja; do
  has "$app" || die "$app is not on the TV. Install it from Google Play first."
done

say "2/6 Saving the original state"
if [ ! -f "$SAVE/home.txt" ]; then
  mkdir -p "$SAVE"
  tv pm list packages >"$SAVE/packages.txt"
  tv pm list packages -d >"$SAVE/disabled.txt"
  tv getprop >"$SAVE/getprop.txt"
  for group in global secure system; do tv settings list "$group" >"$SAVE/settings-$group.txt"; done
  home_app >"$SAVE/home.txt"   # last: its presence means the backup is complete
fi
echo "Saved in $SAVE"

say "3/6 Streamer and browser"
(cd streamer && ./gradlew --no-daemon -q --console=plain assembleRelease)
install_apk streamer/app/build/outputs/apk/release/app-release.apk
if ! has "$BROWSER"; then
  mkdir -p work
  curl -fsSL -o work/browser.apk "$BROWSER_URL"
  echo "$BROWSER_SHA256  work/browser.apk" | sha256sum -c --quiet || die "the browser download is damaged"
  install_apk work/browser.apk
fi

say "4/6 Switching off what is not needed"
# Before the home screen: while Google's setup wizard is on, it takes Home from any new launcher.
"$BASE/tools/disable.sh" "$LIST"
for scale in window_animation_scale transition_animation_scale animator_duration_scale; do
  tv settings put global "$scale" 0.5
done

say "5/6 Home screen"
"$BASE/launcher/build-and-install.sh"
# Only the tiles from our theme: every other TV app goes to the app library.
mkdir -p work/theme
tv cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER |
  python3 -I -c '
import json, sys
theme = json.load(open(sys.argv[1]))
apps = {line.split("/")[0].strip() for line in sys.stdin if "/" in line}
theme["hidden_apps"] = sorted(apps - set(theme["dock_apps"]))
json.dump(theme, open(sys.argv[2], "w"), indent=2)
' theme/config.json work/theme/config.json
"$BASE/tools/theme.sh" work/theme
tv settings put secure screensaver_components "$LAUNCHER/.ClockDream"

say "6/6 Checking the result"
[[ "$(home_app)" == "$LAUNCHER"/* ]] || die "Home is $(home_app), not TechToolsTV. Run ./restore.sh $TV_IP"
for app in "$STREAMER" com.google.android.youtube.tv com.netflix.ninja "$BROWSER"; do
  has "$app" || die "$app is missing"
done
echo "Done. Press Home on the remote."
