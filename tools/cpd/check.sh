#!/usr/bin/env bash
# Duplicate code ratchet: fails when app/src/main has more duplicated code than tools/cpd/baseline.
#
# The measure is PMD CPD's duplicated tokens at 50+ tokens per block: for each repeated block,
# its tokens × (copies − 1). It may only go down. When a change removes duplication, the script says
# so: lower the baseline in the same commit, so the gain can't be spent again.
#
#   tools/cpd/check.sh [path/to/pmd]     (default: $PMD, then ~/.local/opt/pmd-bin-*/bin/pmd)
#
# CI runs it in the analysis job (.github/workflows/ci.yml, "Duplicate code ratchet").
set -euo pipefail
cd "$(dirname "$0")/../.."

pmd=${1:-${PMD:-$(ls -d "$HOME"/.local/opt/pmd-bin-*/bin/pmd 2>/dev/null | tail -1)}}
if [[ -z $pmd || ! -x $pmd ]]; then
    echo "cpd ratchet: PMD not found; pass its bin/pmd path or set PMD." >&2
    exit 2
fi

min_tokens=50
baseline=$(tr -dc '0-9' < tools/cpd/baseline)
csv=$(mktemp)
trap 'rm -f "$csv"' EXIT
"$pmd" cpd --language kotlin --minimum-tokens "$min_tokens" --dir app/src/main/java \
    --format csv --no-fail-on-violation > "$csv" 2>/dev/null
# csv: lines,tokens,occurrences,(line,file)…
now=$(awk -F, 'NR > 1 { s += $2 * ($3 - 1) } END { print s + 0 }' "$csv")
blocks=$(($(wc -l < "$csv") - 1))

if ((now > baseline)); then
    echo "cpd ratchet: duplicated tokens went up, $baseline → $now ($blocks blocks of $min_tokens+ tokens)." >&2
    echo "New or longer duplicate blocks (tokens, lines, where):" >&2
    tail -n +2 "$csv" | tr -d '"' | sort -t, -k2 -nr | head -20 | while IFS=, read -r lines tokens _ rest; do
        where=$(echo "$rest" | tr ',' '\n' | paste - - | sed -E 's|^([0-9]+)\t.*/koan/(.*)$|\2:\1|' | paste -sd ' ')
        echo "  $tokens  $lines  $where" >&2
    done
    echo "Reuse the existing code (ui/kit, the helpers) instead of copying it." >&2
    exit 1
fi
if ((now < baseline)); then
    echo "cpd ratchet: duplicated tokens went down, $baseline → $now. Lower the baseline in this commit:"
    echo "  echo $now > tools/cpd/baseline"
    exit 0
fi
echo "cpd ratchet: $now duplicated tokens ($blocks blocks), same as the baseline."
