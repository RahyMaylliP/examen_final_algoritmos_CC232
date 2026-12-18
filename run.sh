#!/bin/bash
set -e

INPUT=""
OUTPUT=""

while [[ $# -gt 0 ]]; do
  case $1 in
    --input)  INPUT="$2";  shift 2 ;;
    --output) OUTPUT="$2"; shift 2 ;;
    *) echo "Opción desconocida: $1"; exit 1 ;;
  esac
done

if [[ -z "$INPUT" || -z "$OUTPUT" ]]; then
  echo "Uso: bash run.sh --input <dir> --output <dir>"
  exit 1
fi

SRC="src"

echo "[run.sh] Compilando fuentes Java en $SRC..."
javac --release 17 -d "$SRC" $(find "$SRC" -name "*.java")

echo "[run.sh] Ejecutando PhyloRun (--input $INPUT --output $OUTPUT)..."
mkdir -p "$OUTPUT"
java -cp "$SRC" PhyloRun --input "$INPUT" --output "$OUTPUT"

echo "[run.sh] Listo. Salidas en $OUTPUT"
