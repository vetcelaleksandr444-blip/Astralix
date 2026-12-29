#!/usr/bin/env sh
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"
JAR="$DIR/gradle/wrapper/gradle-wrapper.jar"
if [ -f "$JAR" ] && command -v java >/dev/null 2>&1; then
  exec java -jar "$JAR" "$@"
fi
if command -v gradle >/dev/null 2>&1; then
  exec gradle "$@"
fi
echo "ERROR: Neither gradle-wrapper.jar nor system gradle found." >&2
exit 1
