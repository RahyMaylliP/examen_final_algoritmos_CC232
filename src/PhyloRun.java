/**
 * PhyloRun (S13 — Coordinación CLI, UPGMA y exportación de resultados)
 *
 * Origen: clase integradora del repositorio kapumota/CC-232-Java (semana 13:
 * sistema integrador que combina cola de prioridad, hashing y consultas).
 * Modificaciones: punto de entrada del proyecto de reconstrucción filogenética.
 * Lee secuencias alineadas, calcula matriz de distancias de Hamming, ejecuta
 * UPGMA (escaneo o min_heap con ParAgenda) ponderada por cardinalidades de
 * hoja, congela el árbol con freezeTree y exporta merges.csv, tree.nwk,
 * counts.csv y lca.csv (ejecutando lca y lcaBaseline para comparar saltos).
 */
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class PhyloRun {

    public static final class MergeStep {

        public final int paso;
        public final int hijo1;
        public final int hijo2;
        public final int padre;
        public final double distancia;
        public final int cardinalidad;

        public MergeStep(
            int paso,
            int hijo1,
            int hijo2,
            int padre,
            double distancia,
            int cardinalidad
        ) {
            this.paso = paso;
            this.hijo1 = hijo1;
            this.hijo2 = hijo2;
            this.padre = padre;
            this.distancia = distancia;
            this.cardinalidad = cardinalidad;
        }
    }

    public static final class UpgmaResult {

        public final int[] parent;
        public final String[] labels;
        public final boolean[] isLeaf;
        public final int[] leafCount;
        public final int currentRev;
        public final List<MergeStep> mergeHistory;
        public final long comparisons;
        public final long obsoleteDiscarded;
        public final int maxHeapSize;

        public UpgmaResult(
            int[] parent,
            String[] labels,
            boolean[] isLeaf,
            int[] leafCount,
            int currentRev,
            List<MergeStep> mergeHistory,
            long comparisons,
            long obsoleteDiscarded,
            int maxHeapSize
        ) {
            this.parent = parent;
            this.labels = labels;
            this.isLeaf = isLeaf;
            this.leafCount = leafCount;
            this.currentRev = currentRev;
            this.mergeHistory = mergeHistory;
            this.comparisons = comparisons;
            this.obsoleteDiscarded = obsoleteDiscarded;
            this.maxHeapSize = maxHeapSize;
        }
    }

    public static void main(String[] args) {
        String inputDir = null;
        String outputDir = null;
        String variant = "escaneo";

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--input" -> inputDir = args[++i];
                case "--output" -> outputDir = args[++i];
                case "--variant" -> variant = args[++i];
            }
        }

        if (inputDir == null || outputDir == null) {
            System.err.println(
                "Usar: java PhyloRun --input <dir> --output <dir> [--variant escaneo|min_heap]"
            );
            System.exit(1);
        }

        try {
            List<String> labels = new ArrayList<>();
            List<String> sequences = new ArrayList<>();
            readSequences(Paths.get(inputDir), labels, sequences);

            int n = labels.size();
            if (n < 1) {
                throw new IllegalArgumentException(
                    "No se encontraron secuencias en " + inputDir
                );
            }
            int len = sequences.get(0).length();
            for (String s : sequences) {
                if (s.length() != len) {
                    throw new IllegalArgumentException(
                        "Secuencias no alineadas: longitudes distintas"
                    );
                }
            }

            double[][] dist = hammingMatrix(sequences);

            UpgmaResult result;
            if ("min_heap".equalsIgnoreCase(variant)) {
                result = upgmaMinHeap(dist, labels);
            } else {
                result = upgmaEscaneo(dist, labels);
            }

            Path outputDirPath = Paths.get(outputDir);
            if (!Files.exists(outputDirPath)) {
                Files.createDirectories(outputDirPath);
            }

            freezeTree tree = new freezeTree(
                result.currentRev,
                result.parent,
                result.labels,
                result.isLeaf
            );

            Path mergesPath = outputDirPath.resolve("merges.csv");
            exportMerges(mergesPath, result);

            Path newickPath = outputDirPath.resolve("tree.nwk");
            exportNewick(newickPath, tree, result);

            Path countsPath = outputDirPath.resolve("counts.csv");
            exportCounts(countsPath, result, variant);

            Path queriesPath = Paths.get(inputDir, "queries.csv");
            if (Files.exists(queriesPath)) {
                Path lcaPath = outputDirPath.resolve("lca.csv");
                Path jumpsPath = outputDirPath.resolve("lca_jumps.csv");
                processQueries(tree, queriesPath, lcaPath, jumpsPath);
                System.out.println("Consultas procesadas -> " + lcaPath);
            } else {
                System.out.println("No se encontró queries.csv en " + inputDir);
            }

            System.out.println(
                "UPGMA completado. Variante=" +
                    variant +
                    ", taxones=" +
                    n +
                    ", nodos totales=" +
                    tree.getN() +
                    ", revisión=" +
                    tree.getCurrentRev() +
                    ", comparaciones=" +
                    result.comparisons +
                    ", obsoletos=" +
                    result.obsoleteDiscarded +
                    ", maxHeap=" +
                    result.maxHeapSize
            );
        } catch (IOException e) {
            System.err.println("Error de E/S: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void readSequences(
        Path dir,
        List<String> labels,
        List<String> sequences
    ) throws IOException {
        List<Path> seqFiles = new ArrayList<>();
        try (var entries = Files.list(dir)) {
            entries
                .filter(p -> {
                    String name = p.getFileName().toString().toLowerCase();
                    return (
                        !name.equals("queries.csv") &&
                        (name.endsWith(".txt") ||
                            name.endsWith(".seq") ||
                            name.endsWith(".csv"))
                    );
                })
                .forEach(seqFiles::add);
        }
        seqFiles.sort(
            java.util.Comparator.comparing(p -> p.getFileName().toString())
        );

        if (seqFiles.isEmpty()) {
            throw new IOException(
                "No se encontraron archivos de secuencias en " + dir
            );
        }

        for (Path file : seqFiles) {
            String name = file.getFileName().toString().toLowerCase();
            boolean isCsv = name.endsWith(".csv");
            try (BufferedReader br = Files.newBufferedReader(file)) {
                String line;
                boolean headerSkipped = false;
                String currentLabel = null;
                StringBuilder currentSeq = null;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty()) continue;
                    if (isCsv && !headerSkipped) {
                        headerSkipped = true;
                        continue;
                    }
                    if (line.startsWith(">")) {
                        if (currentLabel != null) {
                            labels.add(currentLabel);
                            sequences.add(currentSeq.toString());
                        }
                        currentLabel = line.substring(1).trim();
                        currentSeq = new StringBuilder();
                    } else if (currentLabel != null) {
                        currentSeq.append(line);
                    } else if (isCsv) {
                        String[] parts = line.split(",", 2);
                        if (parts.length >= 2) {
                            labels.add(parts[0].trim());
                            sequences.add(parts[1].trim());
                        } else {
                            labels.add("t" + labels.size());
                            sequences.add(line);
                        }
                    } else {
                        labels.add("t" + labels.size());
                        sequences.add(line);
                    }
                }
                if (currentLabel != null) {
                    labels.add(currentLabel);
                    sequences.add(currentSeq.toString());
                }
            }
        }
    }

    private static double[][] hammingMatrix(List<String> sequences) {
        int n = sequences.size();
        double[][] d = new double[n][n];
        for (int i = 0; i < n; i++) {
            String si = sequences.get(i);
            for (int j = i + 1; j < n; j++) {
                String sj = sequences.get(j);
                double dist = hamming(si, sj);
                d[i][j] = dist;
                d[j][i] = dist;
            }
        }
        return d;
    }

    private static double hamming(String a, String b) {
        int mismatches = 0;
        for (int i = 0; i < a.length(); i++) {
            if (a.charAt(i) != b.charAt(i)) mismatches++;
        }
        return (double) mismatches / a.length();
    }

    private static UpgmaResult upgmaEscaneo(
        double[][] dist,
        List<String> labels
    ) {
        int n = labels.size();
        int N = 2 * n - 1;

        int[] parent = new int[N];
        java.util.Arrays.fill(parent, -1);
        String[] nodeLabels = new String[N];
        boolean[] isLeaf = new boolean[N];
        int[] leafCount = new int[N];

        for (int i = 0; i < n; i++) {
            parent[i] = -1;
            nodeLabels[i] = labels.get(i);
            isLeaf[i] = true;
            leafCount[i] = 1;
        }

        boolean[] active = new boolean[N];
        for (int i = 0; i < n; i++) active[i] = true;

        double[][] d = new double[N][N];
        for (int i = 0; i < n; i++) {
            System.arraycopy(dist[i], 0, d[i], 0, n);
        }

        int nextId = n;
        int rev = 1;
        long comparisons = 0;
        List<MergeStep> history = new ArrayList<>();

        while (countActive(active, nextId) > 1) {
            int bestI = -1,
                bestJ = -1;
            double bestDist = Double.POSITIVE_INFINITY;

            for (int i = 0; i < nextId; i++) {
                if (!active[i]) continue;
                for (int j = i + 1; j < nextId; j++) {
                    if (!active[j]) continue;
                    comparisons++;
                    double dij = d[i][j];
                    if (
                        dij < bestDist ||
                        (dij == bestDist &&
                            (i < bestI || (i == bestI && j < bestJ)))
                    ) {
                        bestDist = dij;
                        bestI = i;
                        bestJ = j;
                    }
                }
            }

            if (bestI == -1 || bestJ == -1) break;

            int u = nextId++;
            parent[bestI] = u;
            parent[bestJ] = u;
            nodeLabels[u] =
                "(" + nodeLabels[bestI] + "," + nodeLabels[bestJ] + ")";
            isLeaf[u] = false;
            leafCount[u] = leafCount[bestI] + leafCount[bestJ];
            active[u] = true;
            active[bestI] = false;
            active[bestJ] = false;

            history.add(
                new MergeStep(rev, bestI, bestJ, u, bestDist, leafCount[u])
            );

            for (int k = 0; k < nextId; k++) {
                if (!active[k] || k == u) continue;
                double wi = leafCount[bestI];
                double wj = leafCount[bestJ];
                d[u][k] = (wi * d[bestI][k] + wj * d[bestJ][k]) / (wi + wj);
                d[k][u] = d[u][k];
            }

            rev++;
        }

        return new UpgmaResult(
            parent,
            nodeLabels,
            isLeaf,
            leafCount,
            rev,
            history,
            comparisons,
            0,
            0
        );
    }

    private static UpgmaResult upgmaMinHeap(
        double[][] dist,
        List<String> labels
    ) {
        int n = labels.size();
        int N = 2 * n - 1;

        int[] parent = new int[N];
        java.util.Arrays.fill(parent, -1);
        String[] nodeLabels = new String[N];
        boolean[] isLeaf = new boolean[N];
        int[] leafCount = new int[N];

        for (int i = 0; i < n; i++) {
            nodeLabels[i] = labels.get(i);
            isLeaf[i] = true;
            leafCount[i] = 1;
        }

        boolean[] active = new boolean[N];
        for (int i = 0; i < n; i++) active[i] = true;

        double[][] d = new double[N][N];
        for (int i = 0; i < n; i++) {
            System.arraycopy(dist[i], 0, d[i], 0, n);
        }

        ParAgenda.ParCandidato[] initial = new ParAgenda.ParCandidato[(n *
            (n - 1)) /
            2];
        int idx = 0;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                initial[idx++] = new ParAgenda.ParCandidato(i, j, d[i][j]);
            }
        }
        ParAgenda agenda = ParAgenda.heapify(initial);

        int nextId = n;
        int rev = 1;
        List<MergeStep> history = new ArrayList<>();

        while (agenda.size() > 0) {
            ParAgenda.ParCandidato cand;
            try {
                cand = agenda.takeMinimum(active);
            } catch (java.util.NoSuchElementException e) {
                break;
            }

            int i = cand.leftId();
            int j = cand.rightId();

            int u = nextId++;
            parent[i] = u;
            parent[j] = u;
            nodeLabels[u] = "(" + nodeLabels[i] + "," + nodeLabels[j] + ")";
            isLeaf[u] = false;
            leafCount[u] = leafCount[i] + leafCount[j];
            active[u] = true;
            active[i] = false;
            active[j] = false;

            history.add(
                new MergeStep(rev, i, j, u, cand.distance(), leafCount[u])
            );

            for (int k = 0; k < nextId; k++) {
                if (!active[k] || k == u) continue;
                double wi = leafCount[i];
                double wj = leafCount[j];
                d[u][k] = (wi * d[i][k] + wj * d[j][k]) / (wi + wj);
                d[k][u] = d[u][k];
                agenda.insert(
                    new ParAgenda.ParCandidato(
                        Math.min(u, k),
                        Math.max(u, k),
                        d[u][k]
                    )
                );
            }

            rev++;
        }

        return new UpgmaResult(
            parent,
            nodeLabels,
            isLeaf,
            leafCount,
            rev,
            history,
            agenda.getCompar(),
            agenda.getDiscartObsolete(),
            agenda.getMaxHeapSize()
        );
    }

    private static int countActive(boolean[] active, int limit) {
        int c = 0;
        for (int i = 0; i < limit; i++) if (active[i]) c++;
        return c;
    }

    private static void exportMerges(
        Path path,
        UpgmaResult r
    ) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            bw.write("paso,hijo1,hijo2,padre,distancia,cardinalidad");
            bw.newLine();
            for (MergeStep m : r.mergeHistory) {
                bw.write(
                    m.paso +
                        "," +
                        m.hijo1 +
                        "," +
                        m.hijo2 +
                        "," +
                        m.padre +
                        "," +
                        m.distancia +
                        "," +
                        m.cardinalidad
                );
                bw.newLine();
            }
        }
    }

    private static void exportNewick(
        Path path,
        freezeTree tree,
        UpgmaResult r
    ) throws IOException {
        int root = -1;
        for (int i = 0; i < r.parent.length; i++) {
            if (r.parent[i] == -1) {
                root = i;
                break;
            }
        }
        if (root == -1) root = r.parent.length - 1;
        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            bw.write(newickSubtree(root, r) + ";");
            bw.newLine();
        }
    }

    private static String newickSubtree(int u, UpgmaResult r) {
        if (r.isLeaf[u]) return r.labels[u];
        StringBuilder sb = new StringBuilder("(");
        boolean first = true;
        for (int i = 0; i < r.parent.length; i++) {
            if (r.parent[i] == u) {
                if (!first) sb.append(",");
                sb.append(newickSubtree(i, r));
                first = false;
            }
        }
        sb.append(")");
        return sb.toString();
    }

    private static void exportCounts(
        Path path,
        UpgmaResult r,
        String variant
    ) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            bw.write("metrica,valor");
            bw.newLine();
            bw.write("variante," + variant);
            bw.newLine();
            bw.write("comparaciones," + r.comparisons);
            bw.newLine();
            bw.write("pares_obsoletos_descartados," + r.obsoleteDiscarded);
            bw.newLine();
            bw.write("tamano_maximo_cola," + r.maxHeapSize);
            bw.newLine();
            bw.write("semilla,N/A");
            bw.newLine();
            bw.write("entorno,Java 17");
            bw.newLine();
        }
    }

    private static void processQueries(
        freezeTree tree,
        Path queriesPath,
        Path lcaPath,
        Path jumpsPath
    ) throws IOException {
        List<String[]> queries = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(queriesPath)) {
            br.readLine(); // saltar cabecera
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                queries.add(new String[] { parts[0].trim(), parts[1].trim() });
            }
        }

        long totalLiftJumps = 0;
        long totalBaselineJumps = 0;
        boolean allEqual = true;

        try (BufferedWriter bw = Files.newBufferedWriter(lcaPath)) {
            bw.write("nodo1,nodo2,lca");
            bw.newLine();
            for (String[] q : queries) {
                int u = Integer.parseInt(q[0]);
                int v = Integer.parseInt(q[1]);

                int lcaLift = tree.lca(tree.getCurrentRev(), u, v);
                long liftJumps = tree.getLcaJumps();

                int lcaBase = tree.lcaBaseline(tree.getCurrentRev(), u, v);
                long baseJumps = tree.getLcaBaselineJumps();

                totalLiftJumps += liftJumps;
                totalBaselineJumps += baseJumps;

                if (lcaLift != lcaBase) allEqual = false;

                bw.write(u + "," + v + "," + lcaLift);
                bw.newLine();
            }
        }

        try (BufferedWriter bw = Files.newBufferedWriter(jumpsPath)) {
            bw.write("consultas,saltos_lift,saltos_baseline,equivalentes");
            bw.newLine();
            bw.write(
                queries.size() +
                    "," +
                    totalLiftJumps +
                    "," +
                    totalBaselineJumps +
                    "," +
                    allEqual
            );
            bw.newLine();
        }
    }
}
