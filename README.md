# Reconstrucción Filogenética de Secuencias Alineadas

Reconstruye un árbol enraizado por UPGMA a partir de secuencias públicas ya alineadas y controles sintéticos, con distancias de Hamming. Se compara la selección del siguiente par y se estudian consultas de ancestro común en el árbol congelado. El árbol es un resultado del modelo y se discute el supuesto de ultrametricidad.

## Requisitos y presupuesto declarado:
- SO: Windows y  Sistemas basados en Unix (MacOs, distribuciones GNU/Linux, etc)
- Shell: bash
- Version Java: 17+

## Contrato y politicas deterministas:



## Comandos de compilacion, ejecucion y pruebas:

```bash
bash run.sh --input data/demo --output results/demo
bash test.sh --case S13
bash test.sh
bash benchmark.sh --profile principal --seeds data/seeds.csv --output results/principal.csv
bash benchmark.sh --profile cs166 --seeds data/seeds.csv --output results/cs166.csv
```

## Mapa de entregables:

```text
src/
tests/
data/
SOURCES.md
data/SHA256SUMS.txt
experiments/protocol.md
docs/
-- evidencia/
    -- A.md
-- research/
    -- A.md
-- Informe_tecnico.md
-- Matriz_cc232.md
CONTRIBUTIONS.md
DECLARACIONES.md
```
