# Ficha de investigación

## 1. Las 3 opciones de CS166

### Opción 1 — LCA and Level Ancestor Queries

Con este algoritmo podemos encontrar el `parent` comun mas profundo (mas alejado de la raiz) en un arbol $\text{LCA}(u,v)$, donde ademas se tiene una conexion entre LCA y RMQ que permite alcanzar una solucion $\langle O(n), O(1) \rangle$. Ademas podemos encontrar el nodo que se encuentre `k` niveles por encima del nodo `v` en el arbol $\text{LAQ}(v,k)$, donde sorprendentemente tambien tenemos una solucion de $\langle O(n), O(1) \rangle$. (CS166 Handout 09, p.2)

### Opción 2 — Suffix Automata

Esta estructura de datos tiene muchas aplicaciones para la biologia computacional gracias a su capacidad de mantener en espacio lineal $O(n)$ un índice comprimido de todas las subcadenas de una secuencia; sin embargo en filogenia, se confundiria la coincidencia textual con la relacion evolutiva y no responde las consultas evolutivas. (CS166 Handout 09, p.20)

### Opción 3 — The Burrows-Wheeler Transform

Aunque es muy eficiente para compresión de datos y búsqueda exacta de subcadenas en genómica (como en los índices FM), se descarta porque opera exclusivamente sobre cadenas lineales secuenciales, sin modelar la topología jerárquica ni permitir consultas estructurales de ancestro común sobre un árbol filogenético enraizado. (CS166 Handout 09, p.20)

## 2. Opción elegida y por qué
Opción 1 (LCA). Justificación: El tema de `G12` requiere consultas de `parents` común sobre el árbol; el `parent` directo es baseline y binary lifting la extensión.

## 3. Referencias consultadas (mín. 3: 2 de la extensión + 1 primaria)
- Bender y Farach-Colton (2000), The LCA Problem Revisited. [sección: problema estático, relación con RMQ]
- cp-algorithms, Lowest Common Ancestor - Binary Lifting. [sección: preprocesamiento y costos]
- Morin (2013), Open Data Structures in Java, cap. de árboles/grafos. [sección elegida]

## 4. Pregunta e hipótesis

- Principal. ¿La agenda de pares reduce las comparaciones de selección frente al escaneo exhaustivo con la misma regla de fusión?
- Subpregunta 1. ¿Cuándo se vuelve costosa la acumulación de pares obsoletos?
- Subpregunta 2. ¿A qué volumen de consultas se amortiza un índice LCA?
- Hipótesis principal. En tamaños crecientes la agenda reduce comparaciones, aunque el tiempo total puede verse limitado por las actualizaciones y por la memoria adicional.

## 5. Contrato
[entradas: queries.csv (nodo1,nodo2) por ids vigentes; salida lca.csv; árbol inmutable (instantánea); reconstruir índice solo si cambia el árbol]


## 6. Invariante
[el índice referencia la revisión vigente del árbol; consultar con índice de otra revisión es error]


## 7. Complejidad

- **Costo de construir el índice:** $\Theta(N \log N)$ para binary lifting (llenar la tabla de saltos), frente a $O(1)$ en ascenso directo (no construye nada).
- **Costo por cada consulta $\text{LCA}(u,v)$:** $O(\log N)$ saltos en binary lifting, frente a $O(h)$ pasos en ascenso directo donde $h$ es la altura del árbol, que en el peor caso desbalanceado puede ser $O(N)$.
- **Memoria auxiliar:** $\Theta(N \log N)$ para guardar la tabla up en binary lifting, frente a $O(1)$ en ascenso directo.

## 8. Limitación

- Limitación de uso: En árboles muy balanceados o planos (donde la altura $h$ ya es pequeña, cercana a $\log_2 N$) o cuando se hacen muy pocas consultas $Q$, pagar $\Theta(N \log N)$ para construir la tabla termina costando más que simplemente subir de uno en uno.
- Limitación estructural: Binary lifting solo sirve para árboles estáticos; si el árbol cambia dinámicamente con nuevas fusiones, el costo de actualizarse no será de $O(1)$, sino que exigirá reconstruir toda la tabla o invalidar las consultas de la versión anterior.

## 9. Traza o contraejemplo propio

Arbol de prueba (N = 7 nodos, revision `rev = 1`)
```text
        0
      /   \
     1     2
    / \    | 
   3  4    5
   |
   6
```
Tabla de profundidades y saltos ($\text{L = \lfloor \log_2 7 \rfloor = 2\}$, potencias $2^0 = 1$, $2^1 = 2$):
| Nodo (u) | `depth[u]` | `up[u][0]` ($2^0 = 1$) | `up[u][1]` ($2^1 = 2$) |
|---|---|---|---|
|0 | 0|	0| 0|
|1 |1	|0 | 0|
|2 |1 |0 | 0|
|3 |2	|1 | 0|
|4 |2	|1 | 0|
|5 |2 |2 | 0|
|6 |3 |3 | 1|

### Caso A: Nodos iguales — LCA(4, 4)

  * Respuesta esperada: `4`
  * Pasos en Baseline (ascenso directo por `parent`):
  	1. Nivelación: `depth[4] == depth[4]` (2 = 2) $\rowrigth$ 0 saltos.
  	2. Comprueba igualdad: u = v (4 = 4) $\rowrigth$ termina inmediatamente.
  	**$\rowrigth$ Total: 0 saltos**.

  * Pasos en Binary Lifting:
  	1. Nivelación: diff = 2 - 2 = 0 $\rowrigth$ 0 saltos.
  	2. Comprueba u = v (4 = 4) $\rowrigth$ retorna 4.

  	**$\rowrigth$ Total: 0 saltos**.

### Caso B: Parent-hijo — LCA(6, 1)

  * Respuesta esperada: `1`
  * Pasos en Baseline (ascenso directo por parent):
  	1. Nivelación (`depth[6]=3`, `depth[1]=1`): sube 6 $\rowrigth$ 3 (1 salto), luego 3 $\rowrigth$ 1 (1 salto). Ambos quedan en `depth = 1`.
  	2. Comprueba u = v (1 = 1) $\rowrigth$ termina.
  	**$\rowrigth$ Total: 2 saltos**.

  * Pasos en Binary Lifting:
  	1. Nivelación: diff = 3 - 1 = 2 ($2^1$). Salta $\text{u} = \text{up}[6][1] = 1}$ (1 salto).
  	2. Comprueba u = v (1 = 1) $\rowrigth$ retorna 1.
  	**$\rowrigth$ Total: 1 salto.**

### Caso C: Ramas opuestas — LCA(6, 5)

  * Respuesta esperada: `0`
  * Pasos en Baseline (ascenso directo por `parent`):
  	1. Nivelación (`depth[6]=3`, `depth[5]=2`): sube 6 $\rowrigth$ 3 (1 salto). Quedan u = 3, v = 5 (ambos en `depth = 2`).
  	2. Ascenso simultáneo mientras u ≠ v:
  		* Iteración 1: $u = \text{parent}[3] = 1$, $v = \text{parent}[5] = 2$ (2 saltos, uno por nodo).
  		* Iteración 2: $u = \text{parent}[1] = 0$, $v = \text{parent}[2] = 0$ (2 saltos, uno por nodo).
  	3. Comprueba u = v (0 = 0) → retorna 0.
  	**$\rowrigth$ Total: 5 saltos**.

  * Pasos en Binary Lifting:
  	1. Nivelación: diff = 3 - 2 = 1 ($2^0$). Salta $u = \text{up}[6][0] = 3$ (1 salto). Quedan u = 3, v = 5.
  	2. Ascenso conjunto de j = 1 hasta 0:
  		* Para j = 1: $\text{up}[3][1] = 0$ y $\text{up}[5][1] = 0$ (iguales $\rowrigth$ no salta).
  		* Para j = 0: $\text{up}[3][0] = 1 \ne \text{up}[5][0] = 2 \to$ salta ambos: u = 1, v = 2 (2 saltos, uno por nodo).
  	3. Retorna $\text{up}[u][0] = \text{up}[1][0] = 0$ (1 lectura final).
  	**$\rowrigth$ Total: 3 saltos** (+ 1 lectura de padre final).

### Traza resumen
| Par consultado | Relacion | LCA | Pasos Baseline | Pasos Binary Lifting |
| --- |---| ---|---|---|
|`(4, 4)`| Nodos iguales| `4`| 0| 0|
|`(6, 1)`| parent-hijo|	`1`| 2| 1|
|`(6, 5)`| Ramas opuestas| `0`|	5| 3 (+1 lectura final)|

## 10. Código, prueba y resultado
[Pendiente hasta H2/H3]

## 11. Afirmación de la fuente, supuestos y caso nuevo
[Afirmación: "binary lifting responde LCA en O(log n) tras O(n log n) de prep. Supuestos: árbol estático, raíz fija, ids estables. Caso nuevo: qué pasa si el árbol cambia (nueva fusión) durante las consultas]
