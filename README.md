# Reconstrucción Filogenética de Secuencias Alineadas

Reconstruye un árbol enraizado por UPGMA a partir de secuencias públicas ya alineadas y controles sintéticos, con distancias de Hamming. Se compara la selección del siguiente par y se estudian consultas de parent común en el árbol congelado. El árbol es un resultado del modelo y se discute el supuesto de ultrametricidad.

## Requisitos y presupuesto declarado:
- SO: Windows y  Sistemas basados en Unix (MacOs, distribuciones GNU/Linux, etc)
- Shell: bash
- Versión Java: 17+

## Contrato y políticas deterministas:

### Entradas y salidas
- **Secuencias alineadas**: Conjunto de $n$ secuencias públicas o sintéticas de igual longitud para calcular la matriz inicial mediante distancia de Hamming y reconstruir el árbol enraizado por UPGMA ($N = 2n - 1$ nodos en total).
- **Consultas de parent común (`queries.csv`)**: Archivo CSV con encabezado `nodo1, nodo2` que contiene pares de identificadores enteros de nodos pertenecientes a la revisión vigente del árbol ($0 \le u$, $v < N$).
- **Salidas generadas**:
  - Árbol enraizado congelado tras completar las fusiones de UPGMA, etiquetado como un snapshot inmutable con revisión `tree_rev`.
  - **`lca.csv`**: Archivo CSV con encabezado `nodo1, nodo2, lca` que reporta el identificador del parent común más bajo para cada consulta en el mismo orden estricto de `queries.csv`.

### Políticas deterministas y de invariante
- **Regla de fusión y desempate**: Tanto el escaneo exhaustivo como la agenda de pares aplican exactamente la misma regla de fusión UPGMA y desempate determinista por cada par de identificadores menores $(i, j)$ para asegurar topologías idénticas.
- **Inmutabilidad y control de revisión**: El árbol es un snapshot estático. El índice de *binary lifting* (`up`, `depth`) referencia única y exclusivamente a la revisión vigente (`index.tree_rev == tree.current_rev`) y solo se reconstruye desde cero ( $\Theta(N \log N)$ ) si el árbol cambia a una nueva revisión; ante consultas sucesivas sobre la misma revisión, el índice se reutiliza sin recomputación.
- **Política de errores**: Si un identificador está fuera del rango válido ($0 \le u, v < N$) o se intenta consultar usando un índice asociado a una revisión obsoleta o distinta, la operación aborta inmediatamente sin ejecutar saltos y lanza un error explícito (`InvalidRevisionError` / `NodeOutOfBoundsError`), evitando devolver resultados corruptos.
<!--- **Exclusiones**: Quedan fuera de alcance el ensamblaje de lecturas, alineamiento múltiple de secuencias, datos clínicos y afirmaciones biológicas.-->

## Comandos de compilación, ejecución y pruebas:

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
data/manifest.csv
SOURCES.md
data/SHA256SUMS.txt
experiments/
-- protocol.md
-- configuration.json
docs/
-- evidencia/
    -- A.md
-- research/
    -- A.md
-- Informe_Tecnico.md
-- Matriz_CC232.md
CONTRIBUTIONS.md
DECLARACIONES.md
```
