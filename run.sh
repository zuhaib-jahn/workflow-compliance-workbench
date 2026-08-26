#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
JAR="$ROOT_DIR/target/workflow-compliance-workbench-jar-with-dependencies.jar"

require_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Required command '$1' was not found in PATH." >&2
    exit 1
  fi
}

build() {
  require_command mvn
  (cd "$ROOT_DIR" && mvn --no-transfer-progress clean verify)
}

ensure_jar() {
  if [ ! -f "$JAR" ]; then
    echo "Runnable jar not found; building it first."
    build
  fi
}

usage() {
  printf '%s\n' \
    "Usage:" \
    "  ./run.sh build" \
    "  ./run.sh gui" \
    "  ./run.sh cli [workflow-file]" \
    "  ./run.sh experiments [preset] [output.csv]"
}

COMMAND="${1:-help}"
case "$COMMAND" in
  build)
    build
    ;;
  gui)
    require_command java
    ensure_jar
    cd "$ROOT_DIR"
    exec java -jar "$JAR" --gui
    ;;
  cli)
    shift
    require_command java
    ensure_jar
    cd "$ROOT_DIR"
    exec java -jar "$JAR" "$@"
    ;;
  experiments|experiment)
    shift
    require_command java
    ensure_jar
    PRESET="${1:-small}"
    OUTPUT="${2:-results/${PRESET}.csv}"
    case "$OUTPUT" in
      /*) ;;
      *) OUTPUT="$ROOT_DIR/$OUTPUT" ;;
    esac
    mkdir -p "$(dirname -- "$OUTPUT")"
    cd "$ROOT_DIR"
    exec java -cp "$JAR" com.zuhaibjahn.workflow.experiments.ExperimentHarnessMain "$PRESET" "$OUTPUT"
    ;;
  help|-h|--help)
    usage
    ;;
  *)
    echo "Unknown command: $COMMAND" >&2
    usage >&2
    exit 1
    ;;
esac
