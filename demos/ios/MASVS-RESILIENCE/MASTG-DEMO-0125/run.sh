#!/bin/sh

APP="${APP:-MASTestApp}"

trap 'trap - INT TERM EXIT; kill 0 2>/dev/null' INT TERM EXIT

idevicesyslog -p "$APP" \
  | awk -v app="$APP" '$0 !~ app "\\((UIKitCore|CoreFoundation|IOKit|FrontBoardServices)\\)" { print; fflush() }' \
  > unified.log 2>&1 &

frooky -U -n "$APP" --minimal --format json hooks.yaml &

wait
