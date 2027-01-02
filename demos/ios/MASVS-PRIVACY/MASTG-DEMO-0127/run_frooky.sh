#!/bin/bash
set -euo pipefail

# Omit --minimal so hook state ("waiting") and session-end counts ("recorded": 0) are written to output.json
frooky -U -f org.owasp.mastestapp.MASTestApp-iOS --format json hooks.yaml
