# Fuentes de datos

## Fuente externa
- Archivo: CP_83genes_nucleotide.nex
- DOI: 10.5281/zenodo.3886964
- Estudio: "The chloroplast land plant phylogeny: analyses employing better-fitting tree- and site-heterogeneous composition models"
- Autores: de Sousa, F.; Civáň, P.; Foster, P. G.; Cox, C. J. (2020)
- Licencia: CC-BY 4.0
- Fecha de descarga: 2026-12-04
- URL: [https://zenodo.org/records/3886964/files/CP_83genes_nucleotide.nex?download=1](https://zenodo.org/records/3886964/files/CP_83genes_nucleotide.nex?download=1)
- Formato: Nexus, alineamiento de 83 genes de cloroplasto de plantas terrestres
- Subconjunto usado: 12–30 taxones, hasta 1024 columnas completas A/C/G/T
- Regla de selección de columnas: los 30 taxones y las primeras 1024 columnas en orden de aparición que no contengan -, ? ni bases ambiguas

## Control sintético
- Generador determinista interno en `benchmark.sh` (`gen_alignment`), con semillas de `data/seeds.csv`:
  - `normal`: secuencia base con tasa de mutación creciente por taxón.
  - `estructurado`: 4 consensos con mutaciones pequeñas (distancias repetidas).
  - `adversarial`: 6 consensos idénticos entre sí (empates masivos y pares obsoletos).
- Salida: CSV `taxon,secuencia` de longitud 1024, generado en un directorio temporal por corrida.
