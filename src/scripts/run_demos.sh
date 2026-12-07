#!/usr/bin/env bash
# run_demos.sh — Run the run.sh of MASTG demos to regenerate their outputs.

set -euo pipefail

usage() {
  cat >&2 <<EOF
Usage:
  $0 [-p|--platform android|ios] [-t|--tool <command>] [-n|--dry-run] [<demo-folder>...]

Runs ./run.sh in each selected demo. Without demo folders, all demos with a
run.sh are selected; --platform and --tool narrow the selection.

Options:
  -p, --platform <android|ios>  Only demos under demos/<platform>/.
  -t, --tool <command>          Only demos whose run.sh calls <command>
                                (for example opengrep, r2, frida, frooky).
                                Use radare2 for demos that run a Python
                                script with utils/radare2 (r2pipe).
  -n, --dry-run                 List the selected demos; run nothing.
  -h, --help                    Show this help message.

Examples:
  $0 --tool opengrep
  $0 --platform ios --tool r2
  $0 demos/android/MASVS-PLATFORM/MASTG-DEMO-0122

Demos that use frida, frooky, or adb need a connected device with the app
running, and some wait for you to tap Start in the app.
EOF
}
die() { echo "ERROR: $*" >&2; exit 1; }

PLATFORM="" TOOL="" DRY_RUN=0
ARGS=()
while [[ $# -gt 0 ]]; do
  case "$1" in
    -h|--help)     usage; exit 0 ;;
    -p|--platform) [[ "${2:-}" == android || "${2:-}" == ios ]] || { usage; die "Use --platform android or --platform ios"; }
                   PLATFORM="$2"; shift 2 ;;
    -t|--tool)     [[ -n "${2:-}" ]] || { usage; die "Missing value for $1"; }; TOOL="$2"; shift 2 ;;
    -n|--dry-run)  DRY_RUN=1; shift ;;
    -*)            usage; die "Unknown option: $1" ;;
    *)             ARGS+=("$1"); shift ;;
  esac
done

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

# ── select demos ────────────────────────────────────────────────────────────
if [[ ${#ARGS[@]} -gt 0 ]]; then
  RUN_SH=(); for d in "${ARGS[@]}"; do RUN_SH+=("$(cd "$d" && pwd)/run.sh"); done
else
  RUN_SH=("$REPO_ROOT"/demos/${PLATFORM:-*}/*/MASTG-DEMO-*/run.sh)
fi

DEMOS=()
for f in "${RUN_SH[@]}"; do
  [[ -f "$f" ]] || { [[ ${#ARGS[@]} -gt 0 ]] && echo "SKIP $(dirname "${f#"$REPO_ROOT"/}") (no run.sh)"; continue; }
  # --tool: the command itself (or the utils/<tool> folder), not part of a file name such as script.py
  if [[ -n "$TOOL" ]] && ! grep -qE "(^|[;&|(/]|\\\$\\(|[[:space:]])$TOOL([[:space:]]|$)" "$f"; then continue; fi
  DEMOS+=("$(dirname "$f")")
done
[[ ${#DEMOS[@]} -gt 0 ]] || die "No demos selected"

if [[ "$DRY_RUN" -eq 1 ]]; then
  printf '%s\n' "${DEMOS[@]#"$REPO_ROOT"/}"
  echo "${#DEMOS[@]} demo(s) selected."
  exit 0
fi
[[ -z "$TOOL" ]] || command -v "$TOOL" >/dev/null 2>&1 || die "$TOOL not found in PATH"

# ── run ─────────────────────────────────────────────────────────────────────
FAILED=()
for d in "${DEMOS[@]}"; do
  rel="${d#"$REPO_ROOT"/}"
  if out="$(cd "$d" && bash ./run.sh 2>&1)"; then
    echo "ok   $rel"
  else
    echo "FAIL $rel"; printf '%s\n' "$out" | tail -5 | sed 's/^/     /'
    FAILED+=("$rel")
  fi
done

echo
echo "Ran ${#DEMOS[@]} demo(s), ${#FAILED[@]} failed. Review the changes with: git diff -- demos"
[[ ${#FAILED[@]} -eq 0 ]]
