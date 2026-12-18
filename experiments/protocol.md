* **Pregunta Principal**: ¿La agenda de pares reduce las comparaciones de selección frente al escaneo exhaustivo bajo la misma regla de fusión?
* **Subpreguntas**:
  1. ¿Cuándo se vuelve costosa en memoria y operaciones auxiliares la acumulación de pares obsoletos en la cola de prioridad?
  2. ¿A qué volumen de consultas $Q$ y altura $h$ se amortiza un índice LCA por *binary lifting* frente al ascenso directo por `parent`?
* **Hipótesis principal**: A medida que crece el número de taxones $n$, la agenda de pares (*Min-Heap*) reducirá drásticamente el número de comparaciones para seleccionar el par mínimo frente al escaneo exhaustivo ($O(\log n)$ por extracción frente a $\Theta(n^2)$ por iteración); sin embargo, esta ganancia en comparaciones puede verse limitada en tiempo total y consumo de memoria si se acumulan demasiados pares obsoletos en el *heap* (como ocurre en regímenes con alta tasa de empates o distancias repetidas). Complementariamente, en la fase de consultas sobre el árbol congelado, *binary lifting* solo amortizará su preprocesamiento $\Theta(N \log N)$ frente al ascenso directo cuando $Q$ sea elevado y el árbol presente alta profundidad ($h \gg \log_2 N$).


## Decisiones comparadas y baseline

1. **Selección de par en reconstrucción UPGMA**:
   - **Baseline (Escaneo exhaustivo)**: Recorre los pares activos en cada iteración para elegir el mínimo bajo la regla determinista de fusión.
   - **Variante (Agenda de pares)**: Cola de prioridad que mantiene pares candidatos con invalidación perezosa de pares obsoletos bajo la misma regla de fusión.

2. **Consultas $\text{LCA}(u, v)$ sobre el árbol (Extensión CS166 — Opción 1)**:
   - **Baseline**: Sube nivel por nivel usando el puntero `parent` tras igualar profundidades. Costo de construcción $O(1)$, memoria auxiliar $O(1)$ y costo por consulta $O(h)$, donde $h$ es la altura del árbol ($O(N)$ en el peor caso desbalanceado).
   - **Extensión**: Preprocesa una tabla de saltos `up[u][j]` de potencias de dos ($2^j$). Costo de construcción $\Theta(N \log N)$, memoria auxiliar $\Theta(N \log N)$ y costo por consulta $O(\log N)$ saltos. *(Nota: Se descartaron Suffix Automata y BWT de CS166 porque operan sobre cadenas lineales y confunden coincidencia textual con jerarquía evolutiva).*

## Variables independientes y dependientes
- **Independientes**: tamaño y régimen; $n \in \{12, 24, 48\}$, $L = 1024$, regímenes normal, estructurado, adversarial, variantes escaneo/min_heap y lcaBaseline/lca.
- **dependientes**: Fusiones válidas, pares inspeccionados, tamaño de cola, similitud de clados sobre casos de referencia y tiempo; separar árboles con empates y ausencia de señal.

## Entradas y semillas

### Alineamiento público
- **Archivo crudo**: `CP_83genes_nucleotide.nex` (de Sousa et al., 2020; DOI `10.5281/zenodo.3886964`; CC-BY 4.0), registrado en `data/manifest.csv` y verificado con `sha256sum -c data/SHA256SUMS.txt`.
- **Subconjunto transformado**: `data/external/alignment.csv`, generado por `scripts/extraer_nexus_csv.sh` con **30 taxones × 1024 columnas** A/C/G/T. Se toman las primeras 1024 columnas sin gaps (`-`), bases ambiguas ni `?`, en el orden de aparición del NEXUS.
- **Formato**: CSV con encabezado `taxon,secuencia`; todas las secuencias deben tener la misma longitud (el programa aborta si no están alineadas).

### Controles sintéticos
Generados de forma determinista por `benchmark.sh` (`gen_alignment`) con un LCG sembrado; longitud fija de **1024** columnas y tamaños **n = 12, 24, 48**:

| Semilla ID | Valor | Uso | Régimen |
|---|---:|---|---|
| `s1` | 42 | `sintetico_normal` | Secuencia base con tasa de mutación creciente por taxón |
| `s2` | 123 | `sintetico_estructurado` | 4 consensos cercanos con mutaciones pequeñas (distancias repetidas) |
| `s3` | 777 | `sintetico_adversarial` | 6 consensos idénticos entre sí (empates masivos y pares obsoletos) |
| `s4` | 999 | `consultas_lca` | Semilla reservada para el lote de consultas LCA de la extensión CS166 |

Los valores se leen desde `data/seeds.csv`; cada corrida es reproducible con la misma semilla, tamaño y régimen.

### Consultas LCA (`nodo1,nodo2`)
- **Demo**: `data/demo/queries.csv`, 2 consultas (`0,1` y `2,3`) sobre el árbol de 4 taxones ($N = 7$).
- **Carga externa**: `data/external/queries.csv`, 10 consultas sobre el árbol de 30 taxones ($N = 59$), incluyendo hojas (`0,1`), nodos internos (`30,58`), raíz (`0,57`), un nodo consigo mismo (`15,15`) y pares en ambos órdenes.
- Los identificadores deben cumplir $0 \le u, v < N$; fuera de rango se lanza `NodeOutOfBoundsError`.

### Repeticiones
- `experiments/configuration.json` declara `repeticiones_tiempo = 5`. Las métricas reportadas en `results/bench_principal.csv` y `results/bench_CS166.csv` son **comparaciones, saltos y tamaño de cola**, no tiempos de reloj; por eso la campaña ejecuta una corrida determinista por configuración. La medición de latencia promediada queda como trabajo pendiente (ver limitaciones del informe).

## Validacion y oraculo
- **Oráculo de topología**: Ambas variantes de UPGMA deben generar exactamente la misma secuencia de fusiones y el mismo árbol congelado para idéntica entrada.
- **Oráculo de LCA**: El ascenso directo por `parent` actúa como oráculo exacto; el archivo `lca.csv` generado por *binary lifting* debe coincidir en el $100\%$ de las consultas con el *baseline*.
- **Validación del invariante de revisión**: Las pruebas automatizadas (`test.sh`) verifican que consultar el índice de `rev = 1` tras una nueva fusión que produce `rev = 2` ( ej. $\text{LCA}(6@\text{rev}1, 5@\text{rev}2)$ ) aborte en $0$ saltos lanzando `InvalidRevisionError`, y que un nodo fuera de $[0, N-1]$ lance `NodeOutOfBoundsError`.

## Criterios de exclusion y manejo de fallos
- **Criterios de exclusión**: Se excluyen afirmaciones de inferencia biológica, datos clínicos, procesos de ensamblaje o alineamiento, y corridas donde ocurran mutaciones dinámicas frecuentes sin suficiente volumen de consultas $Q$ entre revisiones (limitación estructural documentada en `A.md`).
- **Manejo de fallos**: Ante entradas fuera de contrato (secuencias no alineadas de distinta longitud, nodos fuera de rango $[0, N-1]$ o consultas con índice de otra revisión `index.tree_rev != tree.current_rev`), el sistema aborta inmediatamente con excepción controlada sin emitir salidas corruptas.

## Registro de cambios al protocolo

|Fecha|Versión|Cambio|Motivo|
|---|---|---|---|
| 05/12/2026 | 1.0 | creación del protocolo experimental| |
| 17/12/2026 | 1.1 | completadas entradas, semillas, consultas y repeticiones | dejar explícito el origen y la reproducibilidad de los datos |
