# Contribuciones

Autor: RahyMaylliP (`rahy.maylli.p@uni.pe`)  
Fecha de cierre: 2026-12-17  
SHA de la versión de código entregada: `66ae7b9738894e6ecc1ce9b03bdb96643fbd1082` (`66ae7b9`)

Registro de tareas: **tarea → fecha → archivo → prueba → SHA**.

| Tarea | Fecha | Archivos | Prueba / evidencia | Commit SHA |
|---|---|---|---|---|
| Inicio H1: declaraciones y estructura del repositorio | 2026-12-04 | `CONTRIBUTIONS.md` | Revisión del árbol del repositorio | `39b3614` |
| Manifest, fuentes, declaraciones y protocolo inicial | 2026-12-06 | `data/manifest.csv`, `data/SOURCES.md`, `data/SHA256SUMS.txt`, `DECLARACIONES.md`, `README.md`, `experiments/protocol.md`, `docs/evidencia/A.md`, `docs/research/A.md`, `.gitignore` | `sha256sum -c data/SHA256SUMS.txt` | `bade5e1` |
| Protocolo experimental, ficha de investigación y configuración JSON | 2026-12-07 | `README.md`, `docs/research/A.md`, `experiments/protocol.md`, `experiments/configuration.json` | Revisión de `experiments/configuration.json` | `8cae86f` |
| Implementación de teoría de clase adaptada al proyecto G12 | 2026-12-09 | `src/CladeStats.java`, `src/ParAgenda.java`, `src/PhyloGraph.java`, `src/PhyloRun.java`, `src/TaxonLedger.java`, `src/freezeTree.java`, `README.md`, `docs/research/A.md`, `experiments/protocol.md` | `bash test.sh --case S07`, `S10`, `S11`, `S12`, `S13` | `0b0ee96` |
| Completar `PhyloGraph`, `CladeStats`, corregir `ParAgenda` | 2026-12-13 | `src/PhyloGraph.java`, `src/CladeStats.java`, `src/ParAgenda.java`, `src/TaxonLedger.java`, `src/freezeTree.java` | `bash test.sh --case S07`, `S10`, `S11`, `S12` | `ffdba1e` |
| Código completo de S01–S13 y `test.sh` con logs | 2026-12-15 | `src/*.java` (11 clases), `test.sh`, `results/logs/`, `README.md`, `.gitignore` | `bash test.sh` (S01–S13) | `c540683` |
| Pruebas y modificaciones de integración | 2026-12-16 | `src/CladeStats.java`, `src/ParAgenda.java`, `src/PhyloGraph.java`, `src/PhyloRun.java`, `src/TaxonLedger.java`, `src/freezeTree.java`, `test.sh`, `experiments/configuration.json` | `bash test.sh` | `5719cf6` |
| Datos demo/external, semillas y logs de evidencia | 2026-12-16 | `data/demo/alignment.csv`, `data/demo/queries.csv`, `data/external/alignment.csv`, `data/external/queries.csv`, `data/seeds.csv`, `results/logs/` | `bash test.sh` y `bash run.sh --input data/demo --output results/demo` | `f413078` |
| Cierre: corrección de integración, benchmark real, carga externa, E2E y documentación | 2026-12-17 | `src/PhyloRun.java`, `src/ParAgenda.java`, `src/CladeStats.java`, `src/PhyloGraph.java`, `test.sh`, `run.sh`, `benchmark.sh`, `scripts/extraer_nexus_csv.sh`, `data/manifest.csv`, `data/SHA256SUMS.txt`, `data/SOURCES.md`, `docs/Informe_tecnico.md`, `docs/Matriz_CC232.md`, `README.md` | `bash test.sh` (S01–S13 + E2E), `bash benchmark.sh --profile principal ...`, `bash benchmark.sh --profile cs166 ...` | `7a5a3f4` |
| Corrección de S13: la prueba devuelve código de error si falla una aserción | 2026-12-18 | `src/freezeTree.java` | `bash test.sh --case S13` | `66ae7b9` |

## Evidencia de pruebas

- `bash test.sh` ejecuta S01–S13 y la prueba end-to-end `E2E`; la salida
  combinada queda en `results/logs/test_all_f413078.log` y la de cada caso en
  `results/logs/`.
- `bash run.sh --input data/demo --output results/demo` genera
  `merges.csv`, `tree.nwk`, `counts.csv`, `lca.csv` y `lca_jumps.csv`.
- `bash benchmark.sh --profile principal --seeds data/seeds.csv --output results/bench_principal.csv`
  produce las 18 corridas de la campaña principal.
- `bash benchmark.sh --profile cs166 --seeds data/seeds.csv --output results/bench_CS166.csv`
  produce la corrida de la extensión CS166.

Todas las tareas fueron realizadas por el autor indicado; las fuentes externas
y el uso de IA están declarados en `DECLARACIONES.md` y `data/SOURCES.md`.
