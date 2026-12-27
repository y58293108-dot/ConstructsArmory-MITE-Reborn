#!/usr/bin/env bash
# GNU LGPL v3 Section 4 Relinking Script:
# Recompiles modified ConArm-MITE and replaces ConArm-MITE-*.jar in the target .minecraft/mods directory
# to dynamically relink with TConstruct-MITE.
set -euo pipefail
cd "$(dirname "$0")"

bash "$(dirname "$0")/build_jar.sh"

if [ "${1:-}" != "" ]; then
  MODS_DIR="$1"
  mkdir -p "$MODS_DIR"
  rm -f "$MODS_DIR"/ConArm-MITE-*.jar
  cp -f build/libs/ConArm-MITE-1.7.0.jar "$MODS_DIR/ConArm-MITE-1.7.0.jar"
  echo "[LGPLv3 Relink] Installed modified ConArm-MITE-1.7.0.jar into: $MODS_DIR"
else
  echo "[LGPLv3 Relink] Built build/libs/ConArm-MITE-1.7.0.jar — copy it to .minecraft/mods/ alongside TConstruct-MITE-1.7.0.jar."
fi
