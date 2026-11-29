#!/usr/bin/env bash
# refresh_android_reversed.sh — Rebuild Android demos and refresh their reversed files
# (MastgTest_reversed.java, AndroidManifest_reversed.xml, ...) with apk-build and apk-extract.

set -euo pipefail

usage() {
  cat >&2 <<EOF
Usage:
  $0 [options] [<demo-folder>...]

For each Android demo, builds the APK with apk-build and rewrites the reversed
files the demo already has with 'apk-extract --refresh'. No device is needed.

With no demo folders, every demo under demos/android/ that has a
*_reversed.java or *_reversed.xml file (classes, the manifest, or res/xml
resources such as filepaths_reversed.xml) or a native library (lib*.so) is
refreshed.

Examples:
  $0                                              # all demos with reversed files
  $0 demos/android/MASVS-PLATFORM/MASTG-DEMO-0122 # one demo
  $0 --dry-run                                    # list the demos

Options:
  --apk-dir <dir>  Keep the built APKs and build logs in <dir> (default: a
                   temporary folder that is removed at the end).
  -n, --dry-run    List the demos that would be refreshed; build nothing.
  -h, --help       Show this help message.

Requirements:
  - The apk-build and apk-extract commands from mas-app-android
    (https://github.com/cpholguera/mas-app-android, installed with its
    tools/install-cli.sh), or MASTESTAPP_DIR pointing to a mas-app-android clone.
  - What apk-build needs (JDK, Android SDK) and jadx for apk-extract.
EOF
}
die()  { echo "ERROR: $*" >&2; exit 1; }
info() { echo "• $*"; }

APK_DIR="" DRY_RUN=0
ARGS=()
while [[ $# -gt 0 ]]; do
  case "$1" in
    -h|--help)    usage; exit 0 ;;
    --apk-dir)    [[ $# -ge 2 && -n "$2" ]] || { usage; die "Missing value for --apk-dir"; }; APK_DIR="$2"; shift 2 ;;
    -n|--dry-run) DRY_RUN=1; shift ;;
    --)           shift; ARGS+=("$@"); break ;;
    -*)           usage; die "Unknown option: $1" ;;
    *)            ARGS+=("$1"); shift ;;
  esac
done

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

# ── tools ───────────────────────────────────────────────────────────────────
if [[ -n "${MASTESTAPP_DIR:-}" ]]; then
  APK_BUILD=(bash "$MASTESTAPP_DIR/tools/apk-build.sh")
  APK_EXTRACT=(bash "$MASTESTAPP_DIR/tools/apk-extract.sh")
  [[ -f "$MASTESTAPP_DIR/tools/apk-build.sh" && -f "$MASTESTAPP_DIR/tools/apk-extract.sh" ]] \
    || die "MASTESTAPP_DIR=$MASTESTAPP_DIR doesn't contain tools/apk-build.sh and tools/apk-extract.sh"
else
  command -v apk-build >/dev/null 2>&1 && command -v apk-extract >/dev/null 2>&1 \
    || die "apk-build and apk-extract not found. Install them with mas-app-android's tools/install-cli.sh, or set MASTESTAPP_DIR to a mas-app-android clone."
  APK_BUILD=(apk-build)
  APK_EXTRACT=(apk-extract)
fi

# ── select demos ────────────────────────────────────────────────────────────
has_reversed() {
  [[ -n "$(find "$1" -maxdepth 1 \( -name '*_reversed.java' -o -name '*_reversed.xml' -o -name 'lib*.so' \) -print -quit)" ]]
}

DEMOS=()
if [[ ${#ARGS[@]} -eq 0 ]]; then
  while IFS= read -r d; do
    has_reversed "$d" && DEMOS+=("$d")
  done < <(find "$REPO_ROOT/demos/android" -mindepth 2 -maxdepth 2 -type d -name 'MASTG-DEMO-*' | sort)
else
  for a in "${ARGS[@]}"; do
    [[ -d "$a" ]] || die "Demo folder not found: $a"
    DEMOS+=("$(cd "$a" && pwd)")
  done
fi
[[ ${#DEMOS[@]} -gt 0 ]] || die "No demos to refresh"

if [[ "$DRY_RUN" -eq 1 ]]; then
  info "Would refresh ${#DEMOS[@]} demo(s):"
  for d in "${DEMOS[@]}"; do
    files="$(cd "$d" && ls -1 -- *_reversed.java *_reversed.xml lib*.so 2>/dev/null | paste -s -d' ' - || true)"
    echo "  ${d#"$REPO_ROOT"/}: ${files:-(no reversed files: apk-extract will skip it)}"
  done
  exit 0
fi

if [[ -n "$APK_DIR" ]]; then
  mkdir -p "$APK_DIR"; APK_DIR="$(cd "$APK_DIR" && pwd)"
else
  APK_DIR="$(mktemp -d)"
  trap 'rm -rf "$APK_DIR"' EXIT
fi

# ── build and extract ───────────────────────────────────────────────────────
OK=0
FAILED=()
i=0
for d in "${DEMOS[@]}"; do
  i=$((i + 1))
  id="$(basename "$d")"
  rel="${d#"$REPO_ROOT"/}"
  info "[$i/${#DEMOS[@]}] $rel"
  mkdir -p "$APK_DIR/$id"
  log="$APK_DIR/$id/build.log"

  if ! "${APK_BUILD[@]}" "$d" --output "$APK_DIR" >"$log" 2>&1; then
    echo "  build FAILED; last lines of $log:" >&2
    tail -15 "$log" | sed 's/^/    /' >&2
    FAILED+=("$rel (build)")
    continue
  fi

  apk="$(find "$APK_DIR/$id" -maxdepth 1 -name '*.apk' -print -quit)"
  if [[ -z "$apk" ]]; then
    FAILED+=("$rel (no APK)")
    continue
  fi

  if "${APK_EXTRACT[@]}" --refresh --apk "$apk" "$d" 2>&1 | sed 's/^/  /'; then
    OK=$((OK + 1))
  else
    FAILED+=("$rel (extract)")
  fi
done

echo
info "Refreshed $OK of ${#DEMOS[@]} demo(s)"
if [[ ${#FAILED[@]} -gt 0 ]]; then
  echo "Failed:" >&2
  printf '  %s\n' "${FAILED[@]}" >&2
  [[ "$APK_DIR" == /tmp/* || "$APK_DIR" == "${TMPDIR:-/tmp}"* ]] || echo "Build logs: $APK_DIR/<demo>/build.log" >&2
  exit 1
fi
