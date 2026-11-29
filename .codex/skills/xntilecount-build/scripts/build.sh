#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../../../.." && pwd)"
JAVA_HOME_LOCAL="/opt/minecraft-tools/jdk8"
JAVAC_BIN="$JAVA_HOME_LOCAL/bin/javac"
JAR_BIN="$JAVA_HOME_LOCAL/bin/jar"
JAVAP_BIN="$JAVA_HOME_LOCAL/bin/javap"
UNZIP_BIN="$(command -v unzip)"
PLUGIN_API="/opt/minecraft-tools/plugin_use/CatServer-9327a3a-universal.jar"
BUILD_ROOT="$PROJECT_ROOT/build"
CLASS_DIR="$BUILD_ROOT/classes"
SOURCE_LIST="$BUILD_ROOT/sources.list"
OUTPUT_JAR="$BUILD_ROOT/XNTileCount.jar"

for required_file in "$JAVAC_BIN" "$JAR_BIN" "$JAVAP_BIN" "$PLUGIN_API" "$UNZIP_BIN"; do
    if [[ ! -e "$required_file" && ! -x "$required_file" ]]; then
        echo "缺少构建依赖：$required_file" >&2
        exit 1
    fi
done

mkdir -p "$CLASS_DIR"
find "$CLASS_DIR" -type f -delete
rm -f "$SOURCE_LIST" "$OUTPUT_JAR"

find "$PROJECT_ROOT/src/main/java" -type f -name '*.java' -print > "$SOURCE_LIST"
if [[ ! -s "$SOURCE_LIST" ]]; then
    echo '未找到 Java 源文件' >&2
    exit 1
fi

"$JAVAC_BIN" -source 8 -target 8 -encoding UTF-8 \
    -cp "$PLUGIN_API" \
    -d "$CLASS_DIR" \
    @$SOURCE_LIST

cp -R "$PROJECT_ROOT/src/main/resources/." "$CLASS_DIR/"
"$JAR_BIN" cf "$OUTPUT_JAR" -C "$CLASS_DIR" .

"$UNZIP_BIN" -t "$OUTPUT_JAR" >/dev/null
grep -q '^name: XNTileCount$' <("$UNZIP_BIN" -p "$OUTPUT_JAR" plugin.yml)
grep -q '^author: X_ni_dada$' <("$UNZIP_BIN" -p "$OUTPUT_JAR" plugin.yml)
"$JAVAP_BIN" -verbose -classpath "$OUTPUT_JAR" xiani.XNTileCount.Main | grep -q 'major version: 52'
"$JAVAP_BIN" -classpath "$OUTPUT_JAR" xiani.XNTileCount.Main >/dev/null
"$JAVAP_BIN" -classpath "$OUTPUT_JAR" -c xiani.XNTileCount.Main | grep -q '35740'

echo "构建完成：$OUTPUT_JAR"
