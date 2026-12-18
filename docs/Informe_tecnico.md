# Informe técnico — Reconstrucción filogenética por UPGMA y consultas LCA

## 1. Resumen

El proyecto implementa en Java un pipeline que lee secuencias alineadas, calcula
distancias de Hamming, reconstruye un árbol enraizado por UPGMA y responde
consultas de ancestro común más bajo (LCA) sobre el árbol congelado. Se comparan
dos variantes de selección del par a fusionar —escaneo exhaustivo y agenda de
pares (*min-heap*)— y dos métodos de LCA —ascenso directo por `parent` y
*binary lifting*—. Todas las estructuras auxiliares (listas, pila/cola, BST, AVL,
tabla hash, heap, grafo) son implementaciones propias desarrolladas durante las
semanas S01–S13.

## 2. Arquitectura y contrato

- `PhyloRun`: punto de entrada; lee `alignment.csv`/`.txt`/`.seq`, ejecuta UPGMA
  (`--variant escaneo|min_heap`), congela el árbol y exporta `merges.csv`,
  `tree.nwk`, `counts.csv`, `lca.csv` y `lca_jumps.csv`.
- `ParAgenda`: min-heap de pares candidatos con invalidación perezosa; mide
  comparaciones, pares obsoletos descartados y tamaño máximo de cola.
- `freezeTree`: snapshot inmutable con revisión `tree_rev`; `lca` (*binary
  lifting*) y `lcaBaseline` (ascenso directo). Ambas variantes de UPGMA aplican
  la misma regla de desempate por `(i, j)` y producen la misma topología.
- Errores de contrato: `NodeOutOfBoundsError` para ids fuera de `[0, N-1]` e
  `InvalidRevisionError` para índices de una revisión distinta a la vigente.

## 3. Datos

- **Fuente pública**: `CP_83genes_nucleotide.nex` (de Sousa et al., 2020; DOI
  10.5281/zenodo.3886964; CC-BY 4.0). Registrado en `data/manifest.csv` y
  `data/SHA256SUMS.txt`.
- **Subconjunto transformado**: `data/external/alignment.csv`, 30 taxones × 1024
  columnas A/C/G/T, generado por `scripts/extraer_nexus_csv.sh` (sin gaps ni
  bases ambiguas). Su hash también está registrado.
- **Control sintético**: `benchmark.sh` genera alineamientos deterministas de
  longitud 1024 según `data/seeds.csv` en tres regímenes: `normal` (mutaciones
  crecientes), `estructurado` (4 consensos cercanos) y `adversarial` (6 consensos
  idénticos, empates masivos).
- **Consultas**: `data/demo/queries.csv` y `data/external/queries.csv`
  (`nodo1,nodo2`).

## 4. Resultados

### 4.1 Ejecución del pipeline (`data/demo`)

```
UPGMA completado. Variante=escaneo, taxones=4, nodos totales=7, revisión=4,
comparaciones=10, obsoletos=0, maxHeap=0
merges.csv: 1,0,3,4,0.0,2 / 2,1,2,5,0.25,2 / 3,4,5,6,0.25,4
tree.nwk: ((sp1,sp4),(sp2,sp3));
```

La variante `min_heap` produce exactamente el mismo árbol y las mismas fusiones.

### 4.2 Carga externa (30 taxones, 1024 columnas)

```
UPGMA completado. Variante=escaneo, taxones=30, nodos totales=59, revisión=30,
comparaciones=4495, obsoletos=0, maxHeap=0
LCA (10 consultas): saltos_lift=18, saltos_baseline=47, equivalentes=true
```

### 4.3 Campaña principal (`results/bench_principal.csv`)

Reproducción exacta:

```bash
bash benchmark.sh --profile principal --seeds data/seeds.csv --output results/bench_principal.csv
```

Métricas del escaneo (pares evaluados) y de `min_heap` (comparaciones internas
del heap, obsoletos descartados y tamaño máximo de cola), con 11/23/47 fusiones
para 12/24/48 taxones:

| Variante | n | Régimen | Semilla | Fusiones | Comparaciones | Cola máx. | Obsoletos |
|---|---:|---|---:|---:|---:|---:|---:|
| escaneo | 12 | normal | 42 | 11 | 286 | 0 | 0 |
| min_heap | 12 | normal | 42 | 11 | 1259 | 86 | 110 |
| escaneo | 24 | normal | 42 | 23 | 2300 | 0 | 0 |
| min_heap | 24 | normal | 42 | 23 | 7817 | 363 | 506 |
| escaneo | 48 | normal | 42 | 47 | 18424 | 0 | 0 |
| min_heap | 48 | normal | 42 | 47 | 41633 | 1531 | 2162 |
| escaneo | 12 | estructurado | 123 | 11 | 286 | 0 | 0 |
| min_heap | 12 | estructurado | 123 | 11 | 1294 | 100 | 110 |
| escaneo | 24 | estructurado | 123 | 23 | 2300 | 0 | 0 |
| min_heap | 24 | estructurado | 123 | 23 | 7988 | 439 | 506 |
| escaneo | 48 | estructurado | 123 | 47 | 18424 | 0 | 0 |
| min_heap | 48 | estructurado | 123 | 47 | 42536 | 1846 | 2162 |
| escaneo | 12 | adversarial | 777 | 11 | 286 | 0 | 0 |
| min_heap | 12 | adversarial | 777 | 11 | 1276 | 105 | 110 |
| escaneo | 24 | adversarial | 777 | 23 | 2300 | 0 | 0 |
| min_heap | 24 | adversarial | 777 | 23 | 7956 | 465 | 506 |
| escaneo | 48 | adversarial | 777 | 47 | 18424 | 0 | 0 |
| min_heap | 48 | adversarial | 777 | 47 | 42233 | 1905 | 2162 |

### 4.4 Extensión CS166 (`results/bench_CS166.csv`)

Reproducción exacta:

```bash
bash benchmark.sh --profile cs166 --seeds data/seeds.csv --output results/bench_CS166.csv
```

```
escaneo,30,cs166,999,29,4495,0,lift=18;baseline=47;equivalentes=true,OK
```

## 5. Discusión

- **Topología**: ambas variantes de UPGMA generan la misma secuencia de fusiones
  y el mismo árbol congelado en todos los casos probados; el oráculo de LCA
  confirma equivalencia del 100 % entre *binary lifting* y ascenso directo.
- **Costo del heap e hipótesis**: los datos de `pares_inspeccionados` **no
  respaldan** la hipótesis principal en esta implementación: para n=48, el
  escaneo evalúa 18 424 pares, mientras que `min_heap` registra 41 633–42 536
  comparaciones internas del heap según el régimen. La causa es que la métrica
  del heap incluye todas las comparaciones de inserción y extracción (y la cola
  llega a ~1 846–1 905 elementos con 2 162 pares obsoletos descartados), no solo
  la selección del mínimo; el escaneo también cuenta menos operaciones porque
  cada par se evalúa una sola vez. La subpregunta sobre el costo de operaciones
  auxiliares y obsoletos sí queda evidenciada: el heap crece y arrastra pares
  obsoletos al fusionar. Se reporta el resultado contrario a la hipótesis sin
  ocultarlo, con los controles por tamaño y régimen ya listados.
- **LCA**: con 10 consultas en un árbol de 30 hojas, *binary lifting* realiza 18
  saltos frente a 47 del ascenso directo; el preprocesamiento $\Theta(N\log N)$
  se amortiza con mayor volumen de consultas.
- **Ultrametricidad**: UPGMA asume un reloj molecular; los datos reales pueden
  violarlo, por lo que el árbol es un resultado del modelo y no una inferencia
  evolutiva definitiva.

## 6. Pruebas y reproducibilidad

`bash test.sh` ejecuta S01–S13 más una verificación end-to-end (E2E) del
pipeline; todos los casos imprimen `PASS`. Los comandos de reproducción son:

```bash
bash test.sh
bash run.sh --input data/demo --output results/demo
bash benchmark.sh --profile principal --seeds data/seeds.csv --output results/bench_principal.csv
bash benchmark.sh --profile cs166 --seeds data/seeds.csv --output results/bench_CS166.csv
```

## 7. Limitaciones

- El benchmark mide comparaciones y memoria de la agenda, no tiempos de reloj
  promediados (aunque `configuration.json` declara repeticiones de tiempo).
- Los regímenes sintéticos son deterministas y acotados; no sustituyen una
  validación estadística amplia.
- No se infieren procesos biológicos ni se validan árboles contra filogenias
  externas publicadas.

## 8. Referencias

- de Sousa, F., Civáň, P., Foster, P. G., Cox, C. J. (2020). *The chloroplast land
  plant phylogeny...* DOI 10.5281/zenodo.3886964.
- Bender, M. A., Farach-Colton, M. (2000). *The LCA Problem Revisited*.
- cp-algorithms. *Lowest Common Ancestor — Binary Lifting*.
- Stanford CS166, *Handout 09: Suggested Topics*.
- Morin, P. (2013). *Open Data Structures (in Java)*.
