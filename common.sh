# Shared by install.sh and restore.sh.
die() { echo "ERROR: $*" >&2; exit 1; }
say() { printf '\n== %s\n' "$*"; }

[ $# -ge 1 ] && [ $# -le 2 ] || die "usage: $0 <tv-ip> [package list]"
TV_IP=$1
LIST=${2:-packages/tcl-g10.txt}
[ -f "$LIST" ] || die "package list $LIST not found"
SAVE=backup/$TV_IP
BASE=vendor/cleanyourtv
LAUNCHER=com.gathin.tvhome
STREAMER=cz.techtools.tv.streamer
BROWSER=com.phlox.tvwebbrowser

[ -f "$BASE/tools/tv.py" ] || die "CleanYourTV is missing, run: git submodule update --init"
export ANDROID_HOME=${ANDROID_HOME:-$(ls -d ~/Android/[Ss]dk 2>/dev/null | head -n 1)}
export JAVA_HOME=${JAVA_HOME:-$(ls -d ~/.local/jdks/jdk-17* /usr/lib/jvm/*17* 2>/dev/null | head -n 1)}
ADB=$(command -v adb || echo "$ANDROID_HOME/platform-tools/adb")
[ -x "$ADB" ] || die "adb not found, install the Android platform-tools"
if [ ! -x "$BASE/tools/venv/bin/python" ]; then
  python3 -m venv "$BASE/tools/venv"
  "$BASE/tools/venv/bin/pip" install -q -r "$BASE/tools/requirements.txt"
fi

# The CleanYourTV tools reuse this adb connection, so the TV asks for approval only once.
export TV_HOST=$TV_IP TV_ADB_BINARY=$ADB
"$ADB" connect "$TV_IP:5555" >/dev/null
[ "$("$ADB" -s "$TV_IP:5555" get-state 2>/dev/null)" = device ] ||
  die "the TV does not answer. Turn on USB debugging, approve this computer on the TV and run again."

tv() { "$ADB" -s "$TV_IP:5555" shell "$@" </dev/null | tr -d '\r'; }
has() { tv pm path "$1" | grep '^package:' >/dev/null; }
home_app() {
  tv cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME | tail -n 1
}
