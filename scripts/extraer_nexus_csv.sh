#!/bin/bash
# Extrae hasta N taxones y las primeras M columnas limpias (solo A/C/G/T)
# de un alineamiento NEXUS y escribe un CSV taxon,secuencia.
# Uso: bash scripts/extraer_nexus_csv.sh <entrada.nex> <salida.csv> [n_taxones] [n_columnas]
set -e

NEXUS="${1:-CP_83genes_nucleotide.nex}"
OUT="${2:-data/external/alignment.csv}"
NTAX="${3:-30}"
NCOL="${4:-1024}"

if [[ ! -f "$NEXUS" ]]; then
    echo "Error: no existe $NEXUS" >&2
    exit 1
fi

mkdir -p "$(dirname "$OUT")"

awk -v ntax="$NTAX" -v ncol="$NCOL" -v out="$OUT" '
function lcg(s) { return (s * 25173 + 13849) % 65536 }
BEGIN { inmat = 0; n = 0 }
{
    line = $0
    sub(/\r$/, "", line)
    if (!inmat) {
        if (tolower(line) ~ /^[[:space:]]*matrix[[:space:]]*$/) inmat = 1
        next
    }
    if (line ~ /^[[:space:]]*;[[:space:]]*$/) { inmat = 0; next }
    if (line ~ /^[[:space:]]*$/) next
    gsub(/^[[:space:]]+/, "", line)
    nf = split(line, a, /[[:space:]]+/)
    if (nf < 2) next
    label = a[1]
    seq = a[2]
    for (i = 3; i <= nf; i++) seq = seq a[i]
    if (n >= ntax) next
    n++
    labels[n] = label
    seqs[n] = toupper(seq)
}
END {
    if (n == 0) {
        print "Error: no se encontraron secuencias en la matriz" > "/dev/stderr"
        exit 1
    }
    m = 0
    maxLen = length(seqs[1])
    for (t = 2; t <= n; t++) if (length(seqs[t]) < maxLen) maxLen = length(seqs[t])
    for (c = 1; c <= maxLen && m < ncol; c++) {
        ok = 1
        for (t = 1; t <= n; t++) {
            ch = substr(seqs[t], c, 1)
            if (ch != "A" && ch != "C" && ch != "G" && ch != "T") { ok = 0; break }
        }
        if (ok) { m++; cols[m] = c }
    }
    if (m < ncol) {
        printf "Error: solo %d columnas limpias (se pidieron %d)\n", m, ncol > "/dev/stderr"
        exit 1
    }
    printf "taxon,secuencia\n" > out
    for (t = 1; t <= n; t++) {
        s = ""
        for (k = 1; k <= m; k++) s = s substr(seqs[t], cols[k], 1)
        printf "%s,%s\n", labels[t], s >> out
    }
    printf "OK: %d taxones x %d columnas -> %s\n", n, m, out
}
' "$NEXUS"
