#!/usr/bin/env bash
# Fails when a PNG in app/src/test/screenshots/ wasn't produced or compared by the last full unit-test
# run: an image left over from a renamed or removed golden test (docs/HANDOFF.md "Golden images").
# Run after `./gradlew testDebugUnitTest -Proborazzi.test.verify=true` (CI does, in the test job).
# Locally it also catches untracked leftovers (Gradle's build cache can restore old ones): delete
# them, never commit them.
set -euo pipefail
cd "$(dirname "$0")/../.."

summary=app/build/test-results/roborazzi/debug/results-summary.json
dir=app/src/test/screenshots
if [[ ! -f $summary ]]; then
    echo "golden check: $summary is missing; run the unit tests with -Proborazzi.test.verify=true first." >&2
    exit 2
fi

used=$(python3 -I -c '
import json, os, sys
for r in json.load(open(sys.argv[1]))["results"]:
    print(os.path.basename(r["golden_file_path"]))
' "$summary" | sort -u)

orphans=$(comm -23 <(find "$dir" -maxdepth 1 -name '*.png' -printf '%f\n' | sort -u) <(echo "$used"))
if [[ -n $orphans ]]; then
    echo "golden check: images no test compares (delete them, or restore the test that made them):" >&2
    echo "$orphans" | sed 's/^/  - /' >&2
    exit 1
fi
echo "golden check: all $(echo "$used" | wc -l) images in $dir belong to a test."
