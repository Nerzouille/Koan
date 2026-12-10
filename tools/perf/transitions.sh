#!/bin/bash
# Frame timing per transition (gfxinfo), one dump per transition and round. Read with compare.py.
# Usage: transitions.sh <label> [rounds=5]. Start in the page view of a static page (one that
# animates keeps Gecko drawing under the menu), in a normal space, dock shown; it ends there.
# Measure the staging copy (KOAN_PKG=dev.nerzouille.koan.staging). Private is not measured: with
# private tabs open its lock asks for the fingerprint. No scenario presses Back twice: on a tab
# opened from another app, Back can leave Koan (the guard then stops the run).
# Coordinates: env.sh (POCO: CX=540 DOCK_Y=2306 DOCK_DOWN_Y=2455 STACK_TOP=850 STACK_BOTTOM=1780).
source "$(dirname "$0")/env.sh"
L=$1; N=${2:-5}; D=$OUT/$L; mkdir -p "$D"
[ -n "$L" ] || { echo "usage: transitions.sh <label> [rounds]"; exit 1; }
MENU_X=${MENU_X:-995}        # ⋯ on the dock
COUNT_X=${COUNT_X:-858}      # tab count on the dock
CARD_Y=${CARD_Y:-1300}       # the front card in the overview
reset() { adb shell dumpsys gfxinfo $P reset >/dev/null; }
grab() { adb shell dumpsys gfxinfo $P > "$D/$1.txt"; }
tap() { guard; adb shell input tap "$@"; }
key() { guard; adb shell input keyevent "$@"; }

adb shell dumpsys package $P | grep -m1 versionName | tee -a "$D/log"
echo "$L start $(therm)" | tee -a "$D/log"
for r in $(seq 1 "$N"); do
  # overview: page -> overview (swipe up on the dock) -> page (swipe down)
  reset
  for i in 1 2 3; do sw $CX $DOCK_Y $CX 1300 250; sleep 1.2; sw $CX 2300 $CX $DOCK_DOWN_Y 150; sleep 1.2; done
  grab "overview-$r"

  # overview by the tab count, then back to the page by tapping the front card (the card hero)
  reset
  for i in 1 2 3; do tap $COUNT_X $DOCK_Y; sleep 1.2; tap $CX $CARD_Y; sleep 1.5; done
  grab "card-$r"

  # menu sheet: ⋯ opens it, Back closes it
  reset
  for i in 1 2 3; do tap $MENU_X $DOCK_Y; sleep 1.2; key BACK; sleep 1.0; done
  grab "menu-$r"

  # drawer: swipe up on the dock (compact), down to close
  sw $CX $DOCK_Y $CX 1300 250; sleep 1.5
  reset
  for i in 1 2 3; do sw $CX $DOCK_Y $CX 1700 250; sleep 1.2; sw $CX 1700 $CX $DOCK_DOWN_Y 250; sleep 1.2; done
  grab "drawer-$r"

  # back to the page
  sw $CX 2300 $CX $DOCK_DOWN_Y 150; sleep 1.5

  # stack: slow drags and two flings in the overview
  sw $CX $DOCK_Y $CX 1300 250; sleep 1.5
  reset
  for i in 1 2; do sw $CX $STACK_TOP $CX $STACK_BOTTOM 400; sleep 0.8; sw $CX $STACK_BOTTOM $CX $STACK_TOP 400; sleep 0.8; done
  sw $CX $STACK_TOP $CX 2000 120; sleep 2.5; sw $CX 2000 $CX $STACK_TOP 120; sleep 2.5
  grab "stack-$r"
  sw $CX 2300 $CX $DOCK_DOWN_Y 150; sleep 1.5
  echo "round $r $(therm)" | tee -a "$D/log"
done
