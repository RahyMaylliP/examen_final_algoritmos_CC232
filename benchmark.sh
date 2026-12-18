#!/bin/bash
set -euo pipefail

PROFILE=""
SEEDS=""
OUTPUT=""

while [[ $# -gt 0 ]]; do
  case $1 in
    --profile) PROFILE="$2"; shift 2 ;;
    --seeds)   SEEDS="$2";   shift 2 ;;
    --output)  OUTPUT="$2";  shift 2 ;;
    *) echo "Opción desconocida: $1"; exit 1 ;;
  esac
done

if [[ -z "$PROFILE" || -z "$SEEDS" || -z "$OUTPUT" ]]; then
  echo "Uso: bash benchmark.sh --profile <principal|cs166> --seeds <archivo> --output <archivo.csv>"
  exit 1
fi

if [[ ! -f "$SEEDS" ]]; then
  echo "Error: no existe $SEEDS" >&2
  exit 1
fi

SRC="src"
mkdir -p "$(dirname "$OUTPUT")"

echo "[benchmark.sh] Compilando fuentes Java en $SRC..."
javac --release 17 -d "$SRC" $(find "$SRC" -name "*.java")

get_seed() {
  local uso="$1"
  local v
  v=$(awk -F, -v u="$uso" '$3 == u { print $2; exit }' "$SEEDS")
  echo "${v:-1}"
}

gen_alignment() {
  local regimen="$1" n="$2" seed="$3" outdir="$4"
  mkdir -p "$outdir"
  awk -v regimen="$regimen" -v n="$n" -v seed="$seed" -v out="$outdir/alignment.csv" '
  function rnd() { seed = (seed * 1103515245 + 12345) % 2147483648; return seed }
  function baseSeq(   s, i) {
    s = ""
    for (i = 1; i <= 1024; i++) s = s substr("ACGT", int(rnd() % 4) + 1, 1)
    return s
  }
  BEGIN {
    print "taxon,secuencia" > out
    if (regimen == "normal") {
      base = baseSeq()
      for (t = 0; t < n; t++) {
        rate = 0.02 + 0.25 * (t / (n > 1 ? n - 1 : 1))
        s = ""
        for (i = 1; i <= 1024; i++) {
          s = s ((rnd() / 2147483648) < rate ? substr("ACGT", int(rnd() % 4) + 1, 1) : substr(base, i, 1))
        }
        print "t" t "," s > out
      }
    } else if (regimen == "estructurado") {
      ncl = (n < 4) ? n : 4
      clen = int((n + ncl - 1) / ncl)
      for (c = 0; c < ncl; c++) cons[c] = baseSeq()
      for (t = 0; t < n; t++) {
        c = int(t / clen); if (c >= ncl) c = ncl - 1
        cs = cons[c]; s = ""
        for (i = 1; i <= 1024; i++) {
          s = s ((rnd() / 2147483648) < 0.03 ? substr("ACGT", int(rnd() % 4) + 1, 1) : substr(cs, i, 1))
        }
        print "t" t "," s > out
      }
    } else {
      ncl = (n < 6) ? n : 6
      clen = int((n + ncl - 1) / ncl)
      for (c = 0; c < ncl; c++) cons[c] = baseSeq()
      for (t = 0; t < n; t++) {
        c = int(t / clen); if (c >= ncl) c = ncl - 1
        print "t" t "," cons[c] > out
      }
    }
  }'
}

read_metric() {
  local file="$1" key="$2"
  awk -F, -v k="$key" '$1 == k { print $2; exit }' "$file"
}

# run_phylorun <inputdir> <outdir> <variant> -> imprime "fusiones comparaciones maxheap obsoletos"
run_phylorun() {
  local indir="$1" outdir="$2" variante="$3"
  mkdir -p "$outdir"
  java -cp "$SRC" PhyloRun --input "$indir" --output "$outdir" --variant "$variante" > "$outdir/stdout.log" 2>&1
  local fusiones comparaciones maxheap obsoletos
  fusiones=$(( $(wc -l < "$outdir/merges.csv") - 1 ))
  comparaciones=$(read_metric "$outdir/counts.csv" "comparaciones")
  maxheap=$(read_metric "$outdir/counts.csv" "tamano_maximo_cola")
  obsoletos=$(read_metric "$outdir/counts.csv" "pares_obsoletos_descartados")
  echo "$fusiones $comparaciones $maxheap $obsoletos"
}

HEADER="variante,tamaño,régimen,semilla,fusiones,pares_inspeccionados,tamaño_cola,métricas_dominio,estado"
echo "$HEADER" > "$OUTPUT"
TMP_ROOT=$(mktemp -d)
trap 'rm -rf "$TMP_ROOT"' EXIT

if [[ "$PROFILE" == "principal" ]]; then
  VARIANTES=("escaneo" "min_heap")
  TAMANOS=(12 24 48)
  REGIMENES=("normal" "estructurado" "adversarial")

  echo "[benchmark.sh] Perfil principal: 2 variantes × 3 TAMANOS × 3 REGIMENES = 18 corridas"
  for regimen in "${REGIMENES[@]}"; do
    semilla=$(get_seed "sintetico_${regimen}")
    for tamano in "${TAMANOS[@]}"; do
      in_dir="$TMP_ROOT/${regimen}_${tamano}"
      gen_alignment "$regimen" "$tamano" "$semilla" "$in_dir"
      for variante in "${VARIANTES[@]}"; do
        out_dir="$TMP_ROOT/out_${regimen}_${tamano}_${variante}"
        read -r fusiones comparaciones maxheap obsoletos < <(run_phylorun "$in_dir" "$out_dir" "$variante")
        echo "[benchmark.sh]   variante=$variante tamano=$tamano regimen=$regimen semilla=$semilla fusiones=$fusiones comparaciones=$comparaciones"
        echo "$variante,$tamano,$regimen,$semilla,$fusiones,$comparaciones,$maxheap,obsoletos=$obsoletos,OK" >> "$OUTPUT"
      done
    done
  done

elif [[ "$PROFILE" == "cs166" ]]; then
  semilla=$(get_seed "consultas_lca")
  echo "[benchmark.sh] Perfil cs166: UPGMA + LCA sobre data/external (semilla=$semilla)"
  if [[ ! -f data/external/alignment.csv ]]; then
    echo "[benchmark.sh] Generando data/external/alignment.csv con scripts/extraer_nexus_csv.sh..."
    bash scripts/extraer_nexus_csv.sh CP_83genes_nucleotide.nex data/external/alignment.csv 30 1024
  fi
  out_dir="$TMP_ROOT/out_cs166"
  read -r fusiones comparaciones maxheap obsoletos < <(run_phylorun "data/external" "$out_dir" "escaneo")
  if [[ ! -f "$out_dir/lca_jumps.csv" ]]; then
    echo "Error: no se generó lca_jumps.csv (¿falta data/external/queries.csv?)" >&2
    exit 1
  fi
  IFS=, read -r _ lift baseline equivalentes < <(tail -n 1 "$out_dir/lca_jumps.csv")
  echo "[benchmark.sh]   LCA: saltos_lift=$lift saltos_baseline=$baseline equivalentes=$equivalentes"
  echo "escaneo,30,cs166,$semilla,$fusiones,$comparaciones,$maxheap,lift=$lift;baseline=$baseline;equivalentes=$equivalentes,OK" >> "$OUTPUT"
else
  echo "Perfil desconocido: $PROFILE"
  exit 1
fi

echo "[benchmark.sh] Listo. Salida en $OUTPUT"
