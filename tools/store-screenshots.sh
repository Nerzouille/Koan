#!/usr/bin/env bash
# Google Play screenshots from Koan Test (the staging build) on a connected phone.
#
# Play's rule for phone screenshots: each side 320–3840 px, and the long side at most twice the
# short side (2:1). Phones are taller than that (1080 × 2460 is 2.28:1), so every capture is cut
# (or padded) to exactly 2:1: 1080 × 2460 becomes 1080 × 2160.
#
# This script never taps, swipes or types. The owner sets each screen by hand (demo pages only,
# see the /captures rules), then presses Enter here. Before every capture it checks that the app
# is the top resumed activity and stops otherwise, so another app's screen is never captured.
#
# Usage: tools/store-screenshots.sh [options]
#   -s SERIAL    adb device serial (default: the only connected device)
#   -d ID        display id for `screencap -d` (phones with several displays, e.g. the Xiaomi;
#                list them with `adb shell dumpsys SurfaceFlinger --display-id`)
#   -p PACKAGE   app id to require on screen (default: dev.nerzouille.koan.staging)
#   -m MODE      crop (default): cut the extra height; pad: widen the image with a plain colour
#   -a ANCHOR    where crop takes the extra height from: even (default, half top, half bottom),
#                top (status bar side only) or bottom (navigation bar side only)
#   -t PX        crop exactly PX from the top and the rest from the bottom (overrides -a)
#   -c COLOUR    pad colour for -m pad (default: 0x121214, Koan's dark Base)
#   -o DIR       output folder (default: reference/store-shots, gitignored)
#   -k           keep the raw captures too (in DIR/raw; they include the status bar)
#   -h           this help
#
# Output: DIR/NN-name.png, 24-bit PNG without alpha (Play refuses alpha in some assets).
# Needs: adb, ffmpeg, ffprobe.
set -euo pipefail

usage() { sed -n '2,/^set -euo/p' "$0" | sed '$d; s/^# \{0,1\}//'; }

serial=""
display=""
package="dev.nerzouille.koan.staging"
mode="crop"
anchor="even"
top_px=""
pad_colour="0x121214"
root=$(git rev-parse --show-toplevel 2>/dev/null || pwd)
out_dir="$root/reference/store-shots"
keep_raw=0

while getopts ":s:d:p:m:a:t:c:o:kh" opt; do
  case "$opt" in
    s) serial="$OPTARG" ;;
    d) display="$OPTARG" ;;
    p) package="$OPTARG" ;;
    m) mode="$OPTARG" ;;
    a) anchor="$OPTARG" ;;
    t) top_px="$OPTARG" ;;
    c) pad_colour="$OPTARG" ;;
    o) out_dir="$OPTARG" ;;
    k) keep_raw=1 ;;
    h) usage; exit 0 ;;
    :) echo "Option -$OPTARG needs a value." >&2; exit 2 ;;
    *) echo "Unknown option -$OPTARG (see -h)." >&2; exit 2 ;;
  esac
done

case "$mode" in crop|pad) ;; *) echo "-m must be crop or pad." >&2; exit 2 ;; esac
case "$anchor" in even|top|bottom) ;; *) echo "-a must be even, top or bottom." >&2; exit 2 ;; esac
if [ -n "$top_px" ] && ! [[ "$top_px" =~ ^[0-9]+$ ]]; then
  echo "-t takes a number of pixels." >&2; exit 2
fi
if [ -n "$display" ] && ! [[ "$display" =~ ^[0-9]+$ ]]; then
  echo "-d takes a numeric display id." >&2; exit 2
fi

for tool in adb ffmpeg ffprobe; do
  command -v "$tool" >/dev/null || { echo "$tool is not installed." >&2; exit 1; }
done

adb_cmd=(adb)
[ -n "$serial" ] && adb_cmd+=(-s "$serial")

# Exactly one device when no serial is given, so the capture never comes from the wrong phone.
if [ -z "$serial" ]; then
  count=$(adb devices | awk 'NR > 1 && $2 == "device"' | wc -l)
  if [ "$count" -ne 1 ]; then
    echo "$count devices connected: pick one with -s (adb devices -l)." >&2; exit 1
  fi
fi

"${adb_cmd[@]}" shell pm path "$package" >/dev/null 2>&1 \
  || { echo "$package is not installed on the phone." >&2; exit 1; }

mkdir -p "$out_dir"
[ "$keep_raw" -eq 1 ] && mkdir -p "$out_dir/raw"
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT

# True when the package is the top resumed activity. Matches "<package>/" so that
# dev.nerzouille.koan never passes for dev.nerzouille.koan.staging or the other way round.
app_on_top() {
  local line
  line=$("${adb_cmd[@]}" shell dumpsys activity activities | grep topResumedActivity || true)
  [ -n "$line" ] && grep -qF " $package/" <<<"$line"
}

# Prints "width height" of an image.
image_size() {
  ffprobe -v error -select_streams v:0 -show_entries stream=width,height -of csv=p=0:s=x "$1" | tr x ' '
}

# Writes the 2:1 (or narrower) version of $1 to $2.
fit_to_play() {
  local in="$1" out="$2" w h long short filter
  read -r w h < <(image_size "$in")
  if [ "$w" -le "$h" ]; then long=$h; short=$w; else long=$w; short=$h; fi

  if [ "$long" -le $((short * 2)) ]; then
    filter="null"                                  # already within 2:1
  elif [ "$mode" = "pad" ]; then
    # Grow the short side to half the long side, the image centred on the pad colour.
    local need=$(((long + 1) / 2))
    if [ "$w" -le "$h" ]; then
      filter="pad=${need}:${h}:(ow-iw)/2:0:color=${pad_colour}"
    else
      filter="pad=${w}:${need}:0:(oh-ih)/2:color=${pad_colour}"
    fi
  else
    # Cut the long side down to twice the short side.
    local keep=$((short * 2)) extra cut_start
    extra=$((long - keep))
    if [ -n "$top_px" ]; then
      [ "$top_px" -le "$extra" ] || { echo "-t $top_px is more than the $extra px to cut." >&2; return 1; }
      cut_start=$top_px
    else
      case "$anchor" in
        even) cut_start=$((extra / 2)) ;;
        top) cut_start=$extra ;;
        bottom) cut_start=0 ;;
      esac
    fi
    if [ "$w" -le "$h" ]; then
      filter="crop=${w}:${keep}:0:${cut_start}"
    else
      filter="crop=${keep}:${h}:${cut_start}:0"    # landscape: -t / -a apply to the left edge
    fi
  fi

  ffmpeg -v error -y -i "$in" -vf "$filter" -pix_fmt rgb24 "$out"

  read -r w h < <(image_size "$out")
  if [ "$w" -lt 320 ] || [ "$h" -lt 320 ] || [ "$w" -gt 3840 ] || [ "$h" -gt 3840 ]; then
    echo "  warning: ${w}x${h} is outside Play's 320–3840 px per side." >&2
  fi
  echo "  ${w}x${h} -> $out"
}

screencap_args=(-p)
[ -n "$display" ] && screencap_args=(-d "$display" -p)

echo "Capturing $package into $out_dir (mode $mode)."
echo "Set the screen on the phone, then type a short name (letters, digits, -) and press Enter."
echo "Empty name = numbered only, q = quit."

n=$(find "$out_dir" -maxdepth 1 -name '[0-9][0-9]-*.png' | wc -l)
while true; do
  read -r -p "shot $((n + 1)) name: " name || break
  [ "$name" = "q" ] && break
  name=$(tr -cd 'A-Za-z0-9-' <<<"$name")

  if ! app_on_top; then
    echo "Stopped: $package is not the top resumed activity. Nothing captured." >&2
    exit 1
  fi

  n=$((n + 1))
  file=$(printf '%02d-%s.png' "$n" "${name:-shot}")
  raw="$tmp/raw.png"
  "${adb_cmd[@]}" exec-out screencap "${screencap_args[@]}" > "$raw"
  [ -s "$raw" ] || { echo "screencap returned nothing (wrong -d?)." >&2; exit 1; }

  # Check again after the capture: if the app left the screen meanwhile, drop the shot.
  if ! app_on_top; then
    echo "Stopped: $package left the screen during the capture. Shot discarded." >&2
    exit 1
  fi

  [ "$keep_raw" -eq 1 ] && cp "$raw" "$out_dir/raw/$file"
  fit_to_play "$raw" "$out_dir/$file"
done

echo "Done. Check every frame before using it (no email, no personal tabs, no notifications)."
