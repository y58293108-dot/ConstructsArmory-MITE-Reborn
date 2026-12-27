#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if ! ls libs/*.jar >/dev/null 2>&1; then
  echo "请先将 1.6.4-MITE.jar、FishModLoader-v3.4.2.jar 与 TConstruct-MITE-1.7.0.jar 放入 libs/ 目录后再运行本脚本！"
  exit 1
fi

LIB_CP="$(printf '%s:' libs/*.jar)"
LIB_CP="${LIB_CP%:}"

rm -rf build
mkdir -p build/stubs_cls build/classes build/libs

echo "[1/3] Compiling compile-only API stubs..."
find src/compileStubs/java -name "*.java" | sort > build/stubs_sources.txt
javac --release 17 -encoding UTF-8 -proc:none -cp "$LIB_CP" -d build/stubs_cls @build/stubs_sources.txt

echo "[2/3] Compiling ConArm-MITE 1.7.0 (LGPL-3.0-or-later) main Java 17 sources..."
find src/main/java -name "*.java" | sort > build/main_sources.txt
javac --release 17 -encoding UTF-8 -proc:none -cp "$LIB_CP:build/stubs_cls" -d build/classes @build/main_sources.txt

echo "[3/3] Packaging build/libs/ConArm-MITE-1.7.0.jar with verbatim LGPLv3 notices..."
cp -r src/main/resources/* build/classes/
cp LICENSE COPYING.GPL3 COPYING.LESSER COPYRIGHT_AND_MODIFICATION_NOTICE.txt build/classes/
jar --create --file build/libs/ConArm-MITE-1.7.0.jar -C build/classes .
echo "Done -> build/libs/ConArm-MITE-1.7.0.jar"
