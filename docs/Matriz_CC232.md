# Matriz CC232 — Estructuras y algoritmos implementados

| Semana | Estructura / algoritmo | Operación en el dominio | Archivo / métodos | Prueba |
|---|---|---|---|---|
| S01 | Lista dinámica redimensionable | Catalogar taxones y nodos antes de congelar | `TaxonLedger.java` (`appendTaxon`, `registerMerge`, `remove`) | `bash test.sh --case S01` |
| S02 | Lista enlazada simple y doble | Registrar y retirar fusiones provisionales | `MergeJournal.java` (`SLList`, `DLList`) | `bash test.sh --case S02` |
| S03 | Pila LIFO y cola FIFO circular | Recorridos del árbol (niveles y postorden) | `CladeQueue.java` (`levelOrder`, `postOrder`) | `bash test.sh --case S03` |
| S04 | BST con `root`, `parent`, `n` | Buscar etiquetas de taxones | `TaxonOrder.java` (`insert`, `findTaxon`, `height`) | `bash test.sh --case S04` |
| S05 | Eliminación BST (0, 1, 2 hijos) | Retirar taxón del índice | `TaxonOrder.java` (`rejectTaxon`, `deleteNode`, `transplant`) | `bash test.sh --case S05` |
| S06 | Árbol AVL con rotaciones | Indexar etiquetas del alineamiento | `BalancedTaxa.java` (`insert`, `indexAlignment`) | `bash test.sh --case S06` |
| S07 | Min-heap con invalidación perezosa | Seleccionar el par mínimo UPGMA | `ParAgenda.java` (`heapify`, `insert`, `takeMinimum`) | `bash test.sh --case S07` |
| S08 | Tabla hash con encadenamiento | Mantener clústeres activos | `CladeKeys.java` (`keepActive`, `put`, `remove`) | `bash test.sh --case S08` |
| S09 | Rehash por factor de carga | Reindexar nodos al crecer | `CladeKeys.java` (`growTreeIndex`, `rehash`) | `bash test.sh --case S09` |
| S10 | Map y Set propios (hash + AVL) | Cardinalidades de clados y patrones de columna | `CladeStats.java` (`countMembers`, `countColumnPatterns`, `frequencies`) | `bash test.sh --case S10` |
| S11 | Grafo: lista y matriz de adyacencia | Equivalencia BFS y distancias | `PhyloGraph.java` (`bfsOrder`, `bfsDistances`) | `bash test.sh --case S11` |
| S12 | DFS, ciclos, componentes, bosque | Auditar topología del árbol congelado | `PhyloGraph.java` (`dfsOrder`, `hasCycle`, `auditForest`) | `bash test.sh --case S12` |
| S13 | Árbol inmutable + LCA binary lifting | Congelar UPGMA y consultar LCA | `freezeTree.java` (`lca`, `lcaBaseline`, `buildIndex`) | `bash test.sh --case S13` |
| Ext. CS166 | LCA por *binary lifting* vs ascenso directo | Amortizar consultas sobre árbol congelado | `freezeTree.java`, `PhyloRun.processQueries` | `bash run.sh --input data/external --output results/external` |

Integración: `PhyloRun.java` coordina lectura de secuencias, UPGMA (escaneo o
`min_heap`), congelamiento y exportación; `bash test.sh` incluye además la
prueba end-to-end (`E2E`) del pipeline.
