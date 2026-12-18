# Ficha de investigación

## 1. Las 3 opciones de CS166

### Opción 1 — LCA and Level Ancestor Queries

Con este algoritmo podemos encontrar el `parent` común más profundo (mas alejado de la raiz) en un árbol $\text{LCA}(u,v)$, donde además se tiene una conexion entre LCA y RMQ que permite alcanzar una solucion $\langle O(n), O(1) \rangle$. Ademas podemos encontrar el nodo que se encuentre `k` niveles por encima del nodo `v` en el arbol $\text{LAQ}(v,k)$, donde sorprendentemente también tenemos una solucion de $\langle O(n), O(1) \rangle$. (CS166 Handout 09, p.2)

### Opción 2 — Suffix Automata

Esta estructura de datos tiene muchas aplicaciones para la biologia computacional gracias a su capacidad de mantener en espacio lineal $O(n)$ un índice comprimido de todas las subcadenas de una secuencia; sin embargo en filogenia, se confundiría la coincidencia textual con la relacion evolutiva y no responde las consultas evolutivas. (CS166 Handout 09, p.20)

### Opción 3 — The Burrows-Wheeler Transform

Aunque es muy eficiente para compresión de datos y búsqueda exacta de subcadenas en genómica (como en los índices FM), se descarta porque opera exclusivamente sobre cadenas lineales secuenciales, sin modelar la topología jerárquica ni permitir consultas estructurales de ancestro común sobre un árbol filogenético enraizado. (CS166 Handout 09, p.20)

## 2. Opción elegida y por qué

Opción 1 (LCA). Justificación: El tema de `G12` requiere consultas de `parents` común sobre el árbol; el `parent` directo es baseline y binary lifting la extensión.

## 3. Referencias consultadas (mín. 3: 2 de la extensión + 1 primaria)

- Bender y Farach-Colton (2000), The LCA Problem Revisited. _Introduction / Definitions and Reduction to RMQ_
- cp-algorithms, Lowest Common Ancestor - Binary Lifting. _Introduction_ y _Algorithm_
- Morin (2013), Open Data Structures in Java. _Cap.6 Binary trees / Cap. 12 Graphs_

## 4. Pregunta e hipótesis

- **Pregunta principal (Extensión CS166):** Frente al ascenso directo por `parent`, ¿a qué volumen de consultas $Q$ y altura de árbol $h$ se amortiza el preprocesamiento $\Theta(N \log N)$ de un índice LCA por _binary lifting_?
- **Subpregunta**: ¿Cómo afecta la reconstrucción completa del índice ante mutaciones topológicas (cambios de revisión `tree_rev`) al costo total en árboles evolutivos?
- **Hipótesis**: El índice LCA por _binary lifting_ amortiza su preprocesamiento inicial $\Theta(N \log N)$ frente al ascenso directo cuando se ejecuta un volumen alto de consultas $Q$ sobre árboles profundos o desbalanceados ($h \gg \log_2 N$), al reducir cada consulta de $O(h)$ a $O(\log N)$ pasos. Por el contrario, cuando $Q$ es pequeño ($Q \le N$) o el árbol es muy plano/balanceado ($h \approx \log_2 N$), el costo de construir y almacenar la tabla de saltos supera el ahorro obtenido durante las consultas.

## 5. Contrato

### Entradas y salidas

- **Entrada**: Archivo CSV con encabezado: [`nodo1, nodo2`] que presenta pares de id's enteros de nodos que pertenecen a la revisión vigente del árbol filogenético ($0 \leq id < N$).
- **Inmutabilidad**: una snapshot estática que es identificada por un número de revisión (`tree_rev`). Si ocurre una fusión o modificación topológica, se genera una nueva instancia/revisión del árbol sin mutar las anteriores.
- **Salida**: Archivo CSV con encabezado: [`nodo1, nodo2, lca`] que reportará el id del parent común más bajo (LCA) para cada consulta en el mismo orden de entrada.

### Precondiciones, postcondiciones y Política de errores

- **Precondiciones de consulta**:
    1. tanto `nodo1` como `nodo2` deben de existir dentro del rango válido de la revisión vigente ($0 \leq u, v < N$).
    2. La revisión junto a su índice deben coincidir exactamente con la revisión vigente del árbol (`index.rev == tree.rev`).
- **Política de errores**: Si un identificador está fuera del rango válido o se intenta consultar usando un índice asociado a una revisión obsoleta o distinta, la operación aborta y lanza un error (`InvalidRevisionError`/`NodeOutOfBoundsError`), evitando devolver los resultados erróneos.

## 6. Invariante

### Invariante de vigencia de revisión

- **Correspondencia única con la snapshot vigente**: El índice $\text{LCA}$(`up`,`depth`) referenciará única y exclusivamente a la revisión vigente del árbol (`index.tree_rev == tree.current_rev`).
- **Reconstrucción**: Mientras `tree.current_rev` no cambie, su indice permanece inmutable y válido; solo cuando ocurre un cambio en la revisión se invalidará la tabla anterior y se reconstruirá el índice.

### Invariantes estructurales de _Binary Lifting_ durante consulta

- **Invariante de la tabla de saltos**: Para todo nodo `u` y potencia $j >= 1$, `up[u][j] == up[up[u][j - 1]][j - 1]`, representando el `parent` a distancia $2^j$ hacia la raíz.
- **Invariante de conservación del LCA**: Solo cuando `up[u][j] != up[v][j]`, es decir, durante el proceso de nivelación y ascenso en paralelo, ambos punteros se mantienen por debajo del parent común, lo cual garantiza $\text{LCA}(u_{\text{actual}}, v_{\text{actual}}) = \text{LCA}(u_{\text{inicial}}, v_{\text{inicia}})$ durante todos los pasos hasta llegar a los hijos directos del $\text{LCA}$.

## 7. Complejidad

- **Costo de construir el índice:** $\Theta(N \log N)$ para binary lifting (llenar la tabla de saltos), frente a $O(1)$ en ascenso directo (no construye nada).
- **Costo por cada consulta $\text{LCA}(u,v)$:** $O(\log N)$ saltos en binary lifting, frente a $O(h)$ pasos en ascenso directo donde $h$ es la altura del árbol, que en el peor caso desbalanceado puede ser $O(N)$.
- **Memoria auxiliar:** $\Theta(N \log N)$ para guardar la tabla up en binary lifting, frente a $O(1)$ en ascenso directo.

## 8. Limitación

- Limitación de uso: En árboles muy balanceados o planos (donde la altura $h$ ya es pequeña, cercana a $\log_2 N$) o cuando se hacen muy pocas consultas $Q$, pagar $\Theta(N \log N)$ para construir la tabla termina costando más que simplemente subir de uno en uno.
- Limitación estructural: Binary lifting solo sirve para árboles estáticos; si el árbol cambia dinámicamente con nuevas fusiones, el costo de actualizarse no será de $O(1)$, sino que exigirá reconstruir toda la tabla o invalidar las consultas de la versión anterior.

## 9. Traza o contraejemplo propio

Árbol de prueba (N = 7 nodos, revisión `rev = 1`)

```text
        0
      /   \
     1     2
    / \    |
   3   4   5
   |
   6
```

Tabla de profundidades y saltos ($\text{L} = \lfloor \log_2 7 \rfloor = 2$, potencias $2^0 = 1$, $2^1 = 2$):

| Nodo (u) | `depth[u]` | `up[u][0]` ($2^0 = 1$) | `up[u][1]` ($2^1 = 2$) |
| -------- | ---------- | ---------------------- | ---------------------- |
| 0        | 0          | 0                      | 0                      |
| 1        | 1          | 0                      | 0                      |
| 2        | 1          | 0                      | 0                      |
| 3        | 2          | 1                      | 0                      |
| 4        | 2          | 1                      | 0                      |
| 5        | 2          | 2                      | 0                      |
| 6        | 3          | 3                      | 1                      |

### Caso 1: Árbol de un solo nodo (N = 1, revisión `rev = 1`) — $\text{LCA}(0, 0)$

- Configuración: Solo existe la raíz `0` (`depth = 0`, `up = 0`, $\text{L} = 0$).
- Respuesta esperada: `0`
- Pasos en Baseline (ascenso directo por parent):
    1. Verifica revisión (`rev == 1`) y rango (`0 ≤ 0 < 1`).
    2. Compara profundidades (`0 == 0`) y comprueba igualdad (`0 == 0`) $\rightarrow$ retorna 0.
       **$\rightarrow$ Total: 0 saltos**.

- Pasos en Binary Lifting:
    1. Verifica revisión (rev == 1) y rango (0 ≤ 0 < 1).
    2. Nivelación (diff = 0) y comprueba igualdad (`0 == 0`) $\rightarrow$ retorna 0.
       **$\rightarrow$ Total: 0 saltos**.

### Caso 2: Nodos iguales — LCA(4, 4)

- Respuesta esperada: `4`
- Pasos en Baseline (ascenso directo por `parent`):
    1. Nivelación: `depth[4] == depth[4]` (2 = 2) $\rightarrow$ 0 saltos.
    2. Comprueba igualdad: `u = v` (4 = 4) $\rightarrow$ termina inmediatamente.
       **$\rightarrow$ Total: 0 saltos**.

- Pasos en Binary Lifting:
    1. Nivelación: `diff` = 2 - 2 = 0 $\rightarrow$ 0 saltos.
    2. Comprueba `u = v` (4 = 4) $\rightarrow$ retorna 4.
       **$\rightarrow$ Total: 0 saltos**.

### Caso 3: Parent-hijo — LCA(6, 1)

- Respuesta esperada: `1`
- Pasos en Baseline (ascenso directo por parent):
    1. Nivelación (`depth[6]=3`, `depth[1]=1`): sube 6 $\rightarrow$ 3 (1 salto), luego 3 $\rightarrow$ 1 (1 salto). Ambos quedan en `depth = 1`.
    2. Comprueba u = v (1 = 1) $\rightarrow$ termina.
       **$\rightarrow$ Total: 2 saltos**.

- Pasos en Binary Lifting:
    1. Nivelación: diff = 3 - 1 = 2 ($2^1$). Salta $\text{u} = \text{up}[6][1] = 1$ (1 salto).
    2. Comprueba u = v (1 = 1) $\rightarrow$ retorna 1.
       **$\rightarrow$ Total: 1 salto.**

### Caso 4: Ramas opuestas — LCA(6, 5)

- Respuesta esperada: `0`
- Pasos en Baseline (ascenso directo por `parent`):
    1. Nivelación (`depth[6]=3`, `depth[5]=2`): sube 6 $\rightarrow$ 3 (1 salto), Quedan u = 3, v = 5 (ambos en `depth = 2`).
    2. Ascenso simultáneo mientras $u \ne v$:
        - Iteración 1: $u = \text{parent}[3] = 1$, $v = \text{parent}[5] = 2$ (2 saltos, uno por nodo).
        - Iteración 2: $u = \text{parent}[1] = 0$, $v = \text{parent}[2] = 0$ (2 saltos, uno por nodo).
    3. Comprueba u = v (0 = 0) $\rightarrow$ retorna 0.
       **$\rightarrow$ Total: 5 saltos**.

- Pasos en Binary Lifting:
    1. Nivelación: diff = 3 - 2 = 1 ($2^0$). Salta $u = \text{up}[6][0] = 3$ (1 salto). Quedan u = 3, v = 5.
    2. Ascenso conjunto de j = 1 hasta 0:
        - Para j = 1: $\text{up}[3][1] = 0$ y $\text{up}[5][1] = 0$ (iguales $\rightarrow$ no salta).
        - Para j = 0: $\text{up}[3][0] = 1 \ne \text{up}[5][0] = 2 \to$ salta ambos: u = 1, v = 2 (2 saltos, uno por nodo).
    3. Retorna $\text{up}[u][0] = \text{up}[1][0] = 0$ (1 lectura final).
       **$\rightarrow$ Total: 3 saltos** (+ 1 lectura de padre final).

El árbol sufre una nueva fusión (rev = 2):

```text
        0
      /   \
     1     2
    / \    |
   3   4   7
   |       |
   6       5
```

### Caso 5: Consulta entre versiones distintas - $\text{LCA}(6@rev1, 5@rev2)$

- **Comportamiento esperado:**

    - Si no existiera validación de revisión, el algoritmo ejecutaría saltos usando profundidades y ancestros de topologías incompatibles, devolviendo un ancestro incorrecto o desbordando el arreglo.

    - Ejecución real: en la precondición, el sistema detecta `u.rev (1) != index.tree_rev (2)`, donde abortará en 0 pasos y lanzará `InvalidRevisionError`.

### Traza resumen

| Par consultado     | Relación                | LCA                            | Pasos Baseline | Pasos Binary Lifting |
| ------------------ | ----------------------- | ------------------------------ | -------------- | -------------------- |
| `(0, 0)`           | Árbol de un solo nodo   | `0`                            | 0              | 0                    |
| `(4, 4)`           | Nodos iguales           | `4`                            | 0              | 0                    |
| `(6, 1)`           | parent-hijo             | `1`                            | 2              | 1                    |
| `(6, 5)`           | Ramas opuestas          | `0`                            | 5              | 3 (+1 lectura final) |
| `(6@rev1, 5@rev2)` | consulta ver. distintas | `Error (InvalidRevisionError)` | 0              | 0                    |

## 10. Código, prueba y resultado

- Código: `bash test.sh --case S13`
- Prueba: `result/logs/S13_f413078_16:02.log`
- Resultado:

    ```text
    Prueba S13: freezeTree

    Arbol congelado, rev=1, N=7, L=3
    LCA(0,0) base=0 lift=0 (esp 0) OK | saltos base=0 saltos lift=0
    LCA(4,4) base=4 lift=4 (esp 4) OK | saltos base=0 saltos lift=0
    LCA(6,1) base=1 lift=1 (esp 1) OK | saltos base=2 saltos lift=1
    LCA(6,5) base=0 lift=0 (esp 0) OK | saltos base=5 saltos lift=3
    LCA(3,4) base=1 lift=1 (esp 1) OK | saltos base=2 saltos lift=0
    N=1 LCA(0,0): 0 (esperado: 0) | saltos lift=0
    N=1 baseline(0,0): 0 (esperado: 0) | saltos base=0
    OK InvalidRevisionError
    OK NodeOutOfBoundsError
    ```

## 11. Afirmación de la fuente, supuestos y caso nuevo

Según CP-Algorithms (Lowest Common Ancestor - Binary Lifting) y CS166 (Handout 09), dado un árbol de $\text{N}$ nodos, el algoritmo de binary lifting responde cualquier consulta $\text{LCA}(u, v)$ en tiempo $O(\log N)$ en el peor caso, tras una fase de preprocesamiento con complejidad $\Theta(N \log N)$ en tiempo y espacio.

Para que esta afirmación sea cierta, se deben asumir cuatro condiciones:

1. **Inmutabilidad**: El conjunto de nodos y aristas del árbol no debe de sufrir alteraciones durante la fase de consultas.
2. **Raíz fija**: La orientación `parent-hijo` y las profundidades `depth[u]` permanecen constantes respecto a una única raíz definida.
3. **Índices estables y acotados**: Todo nodo previamente consultado tendrá un índice entero válido correspondiente a $i \in [0, N-1]$ coincidiendo a su estructura.
4. **Amortización por volumen ($\text{Q}$)**: El costo de construcción de la tabla sea $\Theta(N \log N)$ será cierto únicamente cuando el número de consultas $\text{Q}$ sea suficientemente grande con relación al tamaño del árbol ($\text{Q} \gg \log N$).

### Caso nuevo:

Supongamos que durante el flujo de consultas ($\text{T}_1$ con `rev = 1`), ocurre una nueva fusión filogenética que produce una nueva instancia ($\text{T}_2$ con `rev = 2`). Llegan nuevas consultas mientras existen referencias o índices creados en $\text{T}_1$.

Se rompe el supuesto de **topología estática**. Las tablas `up[u][j]` y `depth[u]` de $\text{T}_1$ dejan de reflejar la jerarquía real de $\text{T}_2$.

### Resolución bajo contrato y variante:

1. **Detección e invalidación**: Al verificarse `index.tree_rev (1) != tree.current_rev (2)`, cualquier cosulta contra el índice antiguo será rechazado con `InvalidRevisionError` en $O(1)$ antes de ejecutar los saltos.
2. **Reconstrucción bajo demanda**: Como el árbol es inmutable, el índice de _binary lifting_ no se parcha parcialmente; se reconstruye íntegro sobre $\text{T}_2$ con un costo nuevo de $\Theta(N' \log N')$ y se etiqueta con `rev = 2`.
