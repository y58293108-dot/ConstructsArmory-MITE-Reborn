#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
bash "$(dirname "$0")/build_jar.sh"
if [ "${1:-}" != "" ]; then
  mkdir -p "$1"
  rm -f "$1"/ConArm-MITE-*.jar
  cp -f build/libs/ConArm-MITE-1.7.1.jar "$1/ConArm-MITE-1.7.1.jar"
  echo "[LGPLv3 Relink] Installed modified ConArm-MITE-1.7.1.jar into: $1"
fi
