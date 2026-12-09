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
- **Independientes**: Variante, tamaño y régimen; declarar parámetros específicos antes de medir.
- **dependientes**: Fusiones válidas, pares inspeccionados, tamaño de cola, similitud de clados sobre casos de referencia y tiempo; separar árboles con empates y ausencia de señal.

## Entradas y semillas
- **Entradas**: Alineamientos públicos verificados mediante `data/SHA256SUMS.txt` (documentados en `SOURCES.md`), controles sintéticos generados deterministamente mediante las semillas de `data/seeds.csv`, y lotes de consultas en `queries.csv` (`nodo1, nodo2`).
<!--- **Trazas de control (Sección 9 de `A.md`)**: Casos estructurados que cubren árbol de un solo nodo ($N = 1$, `(0,0)`), nodos iguales (`(4,4)`), relación parent-hijo (`(6,1)`), ramas opuestas (`(6,5)`) y mutación topológica entre revisiones (`rev = 1` $\rightarrow$ `rev = 2`).-->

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
