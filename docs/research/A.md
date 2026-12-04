# Ficha de investigación

## 1. Las 3 opciones de CS166

### Opción 1 — LCA and Level Ancestor Queries

Con este algoritmo podemos encontrar el `parent` comun mas profundo (mas alejado de la raiz) en un arbol $\text{LCA}(u,v)$, donde ademas se tiene una conexion entre LCA y RMQ que permite alcanzar una solucion $\langle O(n), O(1) \rangle$. Ademas podemos encontrar el nodo que se encuentre `k` niveles por encima del nodo `v` en el arbol $\text{LAQ}(v,k)$, donde sorprendentemente tambien tenemos una solucion de $\langle O(n), O(1) \rangle$. (CS166 Handout 09, p.2)

### Opción 2 — Suffix Automata

Esta estructura de datos tiene muchas aplicaciones para la biologia computacional gracias a su capacidad de mantener en espacio lineal $O(n)$ un índice comprimido de todas las subcadenas de una secuencia; sin embargo en filogenia, se confundiria la conincidencia textual con la relacion evolutiva y no responde las consultas evolutivas. (CS166 Handout 09, p.20)

### Opción 3 — The Burrows-Wheeler Transform

Aunque es muy eficiente para compresión de datos y búsqueda exacta de subcadenas en genómica (como en los índices FM), se descarta porque opera exclusivamente sobre cadenas lineales secuenciales, sin modelar la topología jerárquica ni permitir consultas estructurales de ancestro común sobre un árbol filogenético enraizado. (CS166 Handout 09, p.20)

## 2. Opción elegida y por qué
Opción 1 (LCA). Justificación: El tema de `G12` requiere consultas de `parents` común sobre el árbol; el `parent` directo es baseline y binary lifting la extensión.

## 3. Referencias consultadas (mín. 3: 2 de la extensión + 1 primaria)
- Bender y Farach-Colton (2000), The LCA Problem Revisited. [sección: problema estático, relación con RMQ]
- cp-algorithms, Lowest Common Ancestor - Binary Lifting. [sección: preprocesamiento y costos]
- Morin (2013), Open Data Structures in Java, cap. de árboles/grafos. [sección elegida]

## 4. Pregunta e hipótesis
[las de G12: ¿el ascenso directo vs LCA preprocesado...? cuántos pares amortizan el preprocesamiento]

## 5. Contrato
[entradas: queries.csv (nodo1,nodo2) por ids vigentes; salida lca.csv; árbol inmutable (instantánea); reconstruir índice solo si cambia el árbol]

## 6. Invariante
[el índice referencia la revisión vigente del árbol; consultar con índice de otra revisión es error]

## 7. Complejidad
[preprocesamiento O(n log n), consulta O(log n) vs ascenso directo O(profundidad)]

## 8. Limitación
[riesgo de usar índice de otra versión; árboles planos hacen el ascenso caro]

## 9. Traza o contraejemplo propio
[un árbol pequeño (6-8 nodos): 3 pares (iguales, ancestro-descendiente, ramas opuestas) con la respuesta a mano y cuántos pasos da cada método]

## 10. Código, prueba y resultado
[Pendiente hasta H2/H3: comando `bash test.sh --case S13` + SHA + resultado]

## 11. Afirmación de la fuente, supuestos y caso nuevo (para la defensa)
[Afirmación: "binary lifting responde LCA en O(log n) tras O(n log n) de prep. Supuestos: árbol estático, raíz fija, ids estables. Caso nuevo: qué pasa si el árbol cambia (nueva fusión) durante las consultas]
