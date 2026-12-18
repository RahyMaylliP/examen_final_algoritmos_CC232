#!/bin/bash

SRC="src"
LOG_DIR="results/logs"
SHA=$(git rev-parse --short HEAD 2>/dev/null || echo "unknown")
TIMESTAMP=$(date +%H-%M)

mkdir -p "$LOG_DIR"

CASE=""

while [[ $# -gt 0 ]]; do
  case $1 in
    --case) CASE="$2"; shift 2 ;;
    *) echo "Opción desconocida: $1"; exit 1 ;;
  esac
done

declare -A CASE_FILES
declare -A CASE_CLASS

CASE_FILES[S01]="TaxonLedger.java";        CASE_CLASS[S01]="TaxonLedger"
CASE_FILES[S02]="MergeJournal.java";       CASE_CLASS[S02]="MergeJournal"
CASE_FILES[S03]="CladeQueue.java";         CASE_CLASS[S03]="CladeQueue"
CASE_FILES[S04]="TaxonOrder.java";         CASE_CLASS[S04]="TaxonOrder"
CASE_FILES[S05]="TaxonOrder.java";         CASE_CLASS[S05]="TaxonOrder"
CASE_FILES[S06]="BalancedTaxa.java";       CASE_CLASS[S06]="BalancedTaxa"
CASE_FILES[S07]="ParAgenda.java";          CASE_CLASS[S07]="ParAgenda"
CASE_FILES[S08]="CladeKeys.java";          CASE_CLASS[S08]="CladeKeys"
CASE_FILES[S09]="CladeKeys.java";          CASE_CLASS[S09]="CladeKeys"
CASE_FILES[S10]="CladeStats.java";         CASE_CLASS[S10]="CladeStats"
CASE_FILES[S11]="PhyloGraph.java";         CASE_CLASS[S11]="PhyloGraph"
CASE_FILES[S12]="PhyloGraph.java";         CASE_CLASS[S12]="PhyloGraph"
CASE_FILES[S13]="freezeTree.java";         CASE_CLASS[S13]="freezeTree"

OVERALL=0

run_case() {
  local c="$1"
  local files="${CASE_FILES[$c]}"
  local cls="${CASE_CLASS[$c]}"
  local log="$LOG_DIR/${c}_${SHA}_${TIMESTAMP}.log"

  echo "--- Caso $c ---"

  local src_files=""
  for f in $files; do
    src_files="$src_files $SRC/$f"
  done

  javac --release 17 -d "$SRC" $src_files > "$log" 2>&1
  local comp_rc=$?

  if [[ $comp_rc -ne 0 ]]; then
    echo "FAIL: $c (error de compilación, ver $log)"
    cat "$log"
    OVERALL=1
    return
  fi

  java -cp "$SRC" "$cls" "$c" >> "$log" 2>&1
  local run_rc=$?

  if [[ $run_rc -ne 0 ]]; then
    echo "FAIL: $c (error en ejecución, ver $log)"
    cat "$log"
    OVERALL=1
    return
  fi

  echo "PASS: $c"
}

run_e2e() {
  echo "--- Caso E2E ---"
  local tmp
  tmp=$(mktemp -d)
  local ok=1
  bash run.sh --input data/demo --output "$tmp/escaneo" > /dev/null 2>&1 || ok=0
  java -cp "$SRC" PhyloRun --input data/demo --output "$tmp/heap" --variant min_heap > /dev/null 2>&1 || ok=0
  if [[ $ok -eq 1 ]]; then
    [[ -s "$tmp/escaneo/tree.nwk" && -s "$tmp/escaneo/counts.csv" && -s "$tmp/escaneo/lca.csv" ]] || ok=0
    [[ "$(head -n 1 "$tmp/escaneo/merges.csv")" == "paso,hijo1,hijo2,padre,distancia,cardinalidad" ]] || ok=0
    [[ "$(wc -l < "$tmp/escaneo/merges.csv")" -eq 4 ]] || ok=0
    cmp -s "$tmp/escaneo/tree.nwk" "$tmp/heap/tree.nwk" || ok=0
  fi
  rm -rf "$tmp"
  if [[ $ok -eq 1 ]]; then
    echo "PASS: E2E"
  else
    echo "FAIL: E2E"
    OVERALL=1
  fi
}

if [[ -z "$CASE" ]]; then
  for c in S01 S02 S03 S04 S05 S06 S07 S08 S09 S10 S11 S12 S13; do
    run_case "$c"
  done
  run_e2e
elif [[ "$CASE" == "E2E" ]]; then
  run_e2e
else
  run_case "$CASE"
fi

echo ""
if [[ $OVERALL -eq 0 ]]; then
  echo "Resultado: TODOS LOS CASOS PASS"
else
  echo "Resultado: ALGUNOS CASOS FALLARON"
fi

exit $OVERALL
