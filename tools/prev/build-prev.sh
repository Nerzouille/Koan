#!/usr/bin/env bash
# Builds "Koan prev": a published release of Koan under its own id (dev.nerzouille.koan.prev) and
# name ("Koan prev"), debug-signed, with its own data, to compare side by side with a dev build
# (docs/REGRESSION_CHECKS.md). Rebuilt from the new tag at every release (CLAUDE.md, /release step 7).
#
#   tools/prev/build-prev.sh v1.0.0-beta.3            # build only
#   tools/prev/build-prev.sh v1.0.0-beta.3 <serial>   # build and install on that phone
#
# The tag is checked out in a throwaway worktree; the id suffix and the name are added there only,
# never committed. No keystore is copied: the build falls back to the debug key. Needs ~5 GB free.
set -euo pipefail

tag="${1:?usage: tools/prev/build-prev.sh <tag> [adb serial]}"
serial="${2:-}"
pkg="dev.nerzouille.koan.prev"
repo="$(git rev-parse --show-toplevel)"
work="$(mktemp -d "${TMPDIR:-/tmp}/koan-prev.XXXXXX")"
out="$repo/app/build/prev"

cleanup() { git -C "$repo" worktree remove --force "$work/src" >/dev/null 2>&1 || true; rm -rf "$work"; }
trap cleanup EXIT

git -C "$repo" rev-parse -q --verify "refs/tags/$tag" >/dev/null || { echo "no tag $tag" >&2; exit 1; }
git -C "$repo" worktree add -q --detach "$work/src" "$tag"
cd "$work/src"

# Gitignored files a fresh checkout lacks: the SDK path (only sdk.dir, nothing else from
# local.properties) and reference/ (Z-Sync's fixtures, read by the build's test setup).
if [ -f "$repo/local.properties" ]; then
    grep '^sdk.dir=' "$repo/local.properties" > local.properties || true
fi
[ -s local.properties ] || [ -n "${ANDROID_HOME:-}" ] ||
    { echo "no SDK: set ANDROID_HOME or sdk.dir in $repo/local.properties" >&2; exit 1; }
if [ -e "$repo/reference" ]; then
    ln -s "$(readlink -f "$repo/reference")" reference
fi

# Own id: added to the release build type of this checkout only.
grep -q 'applicationIdSuffix = ".prev"' app/build.gradle.kts ||
    sed -i '0,/^        release {/s//        release {\n            applicationIdSuffix = ".prev"/' app/build.gradle.kts
grep -q 'applicationIdSuffix = ".prev"' app/build.gradle.kts || { echo "could not set the id suffix" >&2; exit 1; }
# Own name: a release-only resource overrides app_name.
mkdir -p app/src/release/res/values
cat > app/src/release/res/values/prev_name.xml <<'XML'
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Koan prev</string>
</resources>
XML
./gradlew -q '-Dorg.gradle.jvmargs=-Xmx3g -XX:MaxMetaspaceSize=1g -XX:+UseParallelGC -Dfile.encoding=UTF-8' assembleRelease

apk="app/build/outputs/apk/release/app-release.apk"
aapt2="$(ls -d "${ANDROID_HOME:-$HOME/Android/Sdk}"/build-tools/* | sort -V | tail -1)/aapt2"
got="$("$aapt2" dump packagename "$apk")"
[ "$got" = "$pkg" ] || { echo "built $got, expected $pkg: not installing" >&2; exit 1; }

mkdir -p "$out"
cp "$apk" "$out/koan-prev-$tag.apk"
echo "built $out/koan-prev-$tag.apk ($pkg)"

if [ -n "$serial" ]; then
    adb -s "$serial" install -r "$out/koan-prev-$tag.apk"
fi
