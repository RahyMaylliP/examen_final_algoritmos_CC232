/**
 * PhyloGraph (S11–S12 — Grafos, BFS/DFS, componentes y bosque)
 *
 * Origen: clases base del repositorio kapumota/CC-232-Java (semanas 11-12:
 * grafo por lista de adyacencia y matriz de adyacencia, recorrido BFS/DFS,
 * detección de ciclos, conteo de componentes conectados y auditoría de bosque).
 * Modificaciones: se adaptó al dominio filogenético para validar la topología
 * del árbol congelado (árbol enraizado, sin ciclos, cada nodo con un solo padre).
 * Se añadió equivalencia lista vs matriz de adyacencia e inclusión de árbol
 * singleton (N=1).
 */
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

public class PhyloGraph {

    public interface Graph {
        int nVertices();
        void addEdge(int source, int destination);
        void removeEdge(int source, int destination);
        boolean hasEdge(int source, int destination);
        List<Integer> outEdge(int vertice);
        int outDegree(int vertice);
    }

    public static class AdjacencyListGraph implements Graph {

        private final List<List<Integer>> adjacency;

        public AdjacencyListGraph(int vertices) {
            if (vertices < 0) {
                throw new IllegalArgumentException(
                    "El numero de vertices no debe de ser negativo"
                );
            }

            adjacency = new ArrayList<>(vertices);
            for (int i = 0; i < vertices; i++) {
                adjacency.add(new ArrayList<>());
            }
        }

        @Override
        public int nVertices() {
            return adjacency.size();
        }

        private void checkVertice(int vertice) {
            if (vertice < 0 || vertice >= nVertices()) {
                throw new IndexOutOfBoundsException(
                    "vertice fuera de rango: " + vertice
                );
            }
        }

        @Override
        public void addEdge(int source, int destination) {
            checkVertice(source);
            checkVertice(destination);

            if (!adjacency.get(source).contains(destination)) {
                adjacency.get(source).add(destination);
            }
        }

        public void addUnidirectEdge(int a, int b) {
            addEdge(a, b);
            addEdge(b, a);
        }

        @Override
        public void removeEdge(int source, int destination) {
            checkVertice(source);
            checkVertice(destination);

            adjacency.get(source).remove(Integer.valueOf(destination));
        }

        public void removeUndirectEdge(int a, int b) {
            removeEdge(a, b);
            removeEdge(b, a);
        }

        @Override
        public boolean hasEdge(int source, int destination) {
            checkVertice(source);
            checkVertice(destination);
            return adjacency.get(source).contains(destination);
        }

        @Override
        public List<Integer> outEdge(int vertice) {
            checkVertice(vertice);
            return Collections.unmodifiableList(adjacency.get(vertice));
        }

        @Override
        public int outDegree(int vertice) {
            return outEdge(vertice).size();
        }
    }

    public static class AdjacencyMatrixGraph implements Graph {

        private final boolean[][] matrix;

        public AdjacencyMatrixGraph(int vertices) {
            if (vertices < 0) {
                throw new IllegalArgumentException(
                    "El numero de vertices no puede ser negativo"
                );
            }
            matrix = new boolean[vertices][vertices];
        }

        @Override
        public int nVertices() {
            return matrix.length;
        }

        private void checkVertice(int vertice) {
            if (vertice < 0 || vertice >= nVertices()) {
                throw new IndexOutOfBoundsException(
                    "vertice fuera de rango: " + vertice
                );
            }
        }

        @Override
        public void addEdge(int source, int destination) {
            checkVertice(source);
            checkVertice(destination);
            matrix[source][destination] = true;
        }

        public void addUnidirectEdge(int a, int b) {
            addEdge(a, b);
            addEdge(b, a);
        }

        @Override
        public void removeEdge(int source, int destination) {
            checkVertice(source);
            checkVertice(destination);
            matrix[source][destination] = false;
        }

        public void removeUndirectEdge(int a, int b) {
            removeEdge(a, b);
            removeEdge(b, a);
        }

        @Override
        public boolean hasEdge(int source, int destination) {
            checkVertice(source);
            checkVertice(destination);
            return matrix[source][destination];
        }

        @Override
        public List<Integer> outEdge(int vertice) {
            checkVertice(vertice);
            List<Integer> results = new ArrayList<>();

            for (int i = 0; i < nVertices(); i++) {
                if (matrix[vertice][i]) results.add(i);
            }

            return results;
        }

        @Override
        public int outDegree(int vertice) {
            checkVertice(vertice);
            int degree = 0;

            for (boolean edge : matrix[vertice]) {
                if (edge) degree++;
            }
            return degree;
        }
    }

    private static void checkGraph(Graph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("El grafo no puede ser null ");
        }
    }

    private static void checkGraphAndVertex(Graph graph, int vertice) {
        checkGraph(graph);
        if (vertice < 0 || vertice >= graph.nVertices()) {
            throw new IndexOutOfBoundsException(
                "vertice fuera de rango: " + vertice
            );
        }
    }

    public static int[] bfsDistances(Graph graph, int source) {
        checkGraphAndVertex(graph, source);

        int[] distance = new int[graph.nVertices()];
        for (int i = 0; i < distance.length; i++) {
            distance[i] = -1;
        }

        Queue<Integer> queue = new ArrayDeque<>();
        distance[source] = 0;
        queue.add(source);

        while (!queue.isEmpty()) {
            int vertice = queue.remove();

            for (int vecino : graph.outEdge(vertice)) {
                if (distance[vecino] == -1) {
                    distance[vecino] = distance[vertice] + 1;
                    queue.add(vecino);
                }
            }
        }

        return distance;
    }

    public static List<Integer> bfsOrder(Graph graph, int source) {
        checkGraphAndVertex(graph, source);

        boolean[] seen = new boolean[graph.nVertices()];
        Queue<Integer> queue = new ArrayDeque<>();
        List<Integer> order = new ArrayList<>();

        seen[source] = true;
        queue.add(source);

        while (!queue.isEmpty()) {
            int vertice = queue.remove();
            order.add(vertice);

            for (int vecino : graph.outEdge(vertice)) {
                if (!seen[vecino]) {
                    seen[vecino] = true;
                    queue.add(vecino);
                }
            }
        }

        return order;
    }

    static final byte WHITE = 0;
    static final byte GRAY = 1;
    static final byte BLACK = 2;

    public static void dfsVisit(
        Graph graph,
        int vertice,
        byte[] color,
        List<Integer> orden
    ) {
        color[vertice] = GRAY;
        orden.add(vertice);

        for (int vecino : graph.outEdge(vertice)) {
            if (color[vecino] == WHITE) {
                dfsVisit(graph, vecino, color, orden);
            }
        }

        color[vertice] = BLACK;
    }

    public static List<Integer> dfsOrder(Graph graph, int source) {
        checkGraphAndVertex(graph, source);

        byte[] color = new byte[graph.nVertices()];
        List<Integer> orden = new ArrayList<>();
        dfsVisit(graph, source, color, orden);
        return orden;
    }

    public static boolean hasCycleVisit(
        Graph graph,
        byte[] color,
        int vertice
    ) {
        color[vertice] = GRAY;

        for (int vecino : graph.outEdge(vertice)) {
            if (color[vecino] == GRAY) {
                return true;
            }

            if (color[vecino] == WHITE && hasCycleVisit(graph, color, vecino)) {
                return true;
            }
        }

        color[vertice] = BLACK;
        return false;
    }

    public static boolean hasCycle(Graph graph) {
        checkGraph(graph);

        byte[] color = new byte[graph.nVertices()];

        for (int i = 0; i < graph.nVertices(); i++) {
            if (color[i] == WHITE && hasCycleVisit(graph, color, i)) {
                return true;
            }
        }
        return false;
    }

    public record ForestAudit(
        boolean hasCycle,
        boolean hasMultiParents,
        int components
    ) {
        public boolean isValidForest() {
            return !hasCycle && !hasMultiParents;
        }
    }

    private static List<List<Integer>> buildView(Graph graph) {
        int n = graph.nVertices();
        List<List<Integer>> build = new ArrayList<>(n);

        for (int i = 0; i < n; i++) {
            build.add(new ArrayList<>());
        }

        for (int i = 0; i < n; i++) {
            for (int j : graph.outEdge(i)) {
                if (!build.get(i).contains(j)) {
                    build.get(i).add(j);
                }
                if (!build.get(j).contains(i)) {
                    build.get(j).add(i);
                }
            }
        }

        return build;
    }

    private static void markComponent(
        int source,
        List<List<Integer>> adjacency,
        boolean[] visitado
    ) {
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(source);

        while (!stack.isEmpty()) {
            int vertice = stack.pop();

            if (visitado[vertice]) continue;
            visitado[vertice] = true;

            for (int vecino : adjacency.get(vertice)) {
                if (!visitado[vecino]) {
                    stack.push(vecino);
                }
            }
        }
    }

    public static int countComponentsConnected(Graph graph) {
        checkGraph(graph);

        int n = graph.nVertices();
        boolean[] visitado = new boolean[n];
        List<List<Integer>> build = buildView(graph);
        int components = 0;

        for (int i = 0; i < n; i++) {
            if (!visitado[i]) {
                components++;
                markComponent(i, build, visitado);
            }
        }

        return components;
    }

    public static ForestAudit auditForest(Graph graph) {
        checkGraph(graph);

        int n = graph.nVertices();
        int[] parentCount = new int[n];

        for (int i = 0; i < n; i++) {
            for (int j : graph.outEdge(i)) {
                parentCount[j]++;
            }
        }

        boolean multiParents = false;
        for (int i : parentCount) {
            if (i > 1) {
                multiParents = true;
                break;
            }
        }

        return new ForestAudit(
            hasCycle(graph),
            multiParents,
            countComponentsConnected(graph)
        );
    }

    public static void main(String[] args) {
        String caso = (args.length > 0) ? args[0] : null;

        if (caso == null || caso.equals("S11")) {
            System.out.println("=== Prueba S11: Lista vs Matriz de Adyacencia (BFS) ===");

            Graph gList = new AdjacencyListGraph(6);
            gList.addEdge(0, 1);
            gList.addEdge(0, 2);
            gList.addEdge(1, 3);
            gList.addEdge(2, 4);
            gList.addEdge(3, 4);

            Graph gMat = new AdjacencyMatrixGraph(6);
            gMat.addEdge(0, 1);
            gMat.addEdge(0, 2);
            gMat.addEdge(1, 3);
            gMat.addEdge(2, 4);
            gMat.addEdge(3, 4);

            System.out.println("Grafo con ciclo:");
            System.out.println("  Lista  BFS:  " + bfsOrder(gList, 0));
            System.out.println("  Matriz BFS:  " + bfsOrder(gMat, 0));
            System.out.println("  Equivalencia BFS: " + bfsOrder(gList, 0).equals(bfsOrder(gMat, 0)) + " (esperado: true)");
            System.out.println("  Lista  distancias: " + java.util.Arrays.toString(bfsDistances(gList, 0)));
            System.out.println("  Matriz distancias: " + java.util.Arrays.toString(bfsDistances(gMat, 0)));
            System.out.println("  Equivalencia distancias: "
                    + java.util.Arrays.equals(bfsDistances(gList, 0), bfsDistances(gMat, 0)) + " (esperado: true)");

            Graph tList = new AdjacencyListGraph(5);
            tList.addEdge(0, 1);
            tList.addEdge(0, 2);
            tList.addEdge(1, 3);
            tList.addEdge(1, 4);

            Graph tMat = new AdjacencyMatrixGraph(5);
            tMat.addEdge(0, 1);
            tMat.addEdge(0, 2);
            tMat.addEdge(1, 3);
            tMat.addEdge(1, 4);

            System.out.println("\nÁrbol (sin ciclo):");
            System.out.println("  Lista  BFS:  " + bfsOrder(tList, 0));
            System.out.println("  Matriz BFS:  " + bfsOrder(tMat, 0));
            System.out.println("  Equivalencia BFS: " + bfsOrder(tList, 0).equals(bfsOrder(tMat, 0)) + " (esperado: true)");

            Graph sList = new AdjacencyListGraph(1);
            Graph sMat = new AdjacencyMatrixGraph(1);
            System.out.println("\nSingleton (N=1):");
            System.out.println("  Lista  BFS desde 0: " + bfsOrder(sList, 0) + " (esperado: [0])");
            System.out.println("  Matriz BFS desde 0: " + bfsOrder(sMat, 0) + " (esperado: [0])");
        }

        if (caso == null || caso.equals("S12")) {
            System.out.println("\n=== Prueba S12: DFS, Ciclos, Componentes y Bosque ===");

            Graph gList = new AdjacencyListGraph(6);
            gList.addEdge(0, 1);
            gList.addEdge(0, 2);
            gList.addEdge(1, 3);
            gList.addEdge(2, 4);
            gList.addEdge(3, 4);

            Graph gMat = new AdjacencyMatrixGraph(6);
            gMat.addEdge(0, 1);
            gMat.addEdge(0, 2);
            gMat.addEdge(1, 3);
            gMat.addEdge(2, 4);
            gMat.addEdge(3, 4);

            System.out.println("Grafo con ciclo:");
            System.out.println("  Lista  DFS:  " + dfsOrder(gList, 0));
            System.out.println("  Matriz DFS:  " + dfsOrder(gMat, 0));
            System.out.println("  Equivalencia DFS: " + dfsOrder(gList, 0).equals(dfsOrder(gMat, 0)) + " (esperado: true)");
            System.out.println("  Lista  ciclo: " + hasCycle(gList) + " (esperado: true)");
            System.out.println("  Matriz ciclo: " + hasCycle(gMat) + " (esperado: true)");
            ForestAudit aList = auditForest(gList);
            ForestAudit aMat = auditForest(gMat);
            System.out.println("  Lista  componentes: " + aList.components());
            System.out.println("  Matriz componentes: " + aMat.components());
            System.out.println("  Es bosque valido (lista): " + aList.isValidForest() + " (esperado: false)");
            System.out.println("  Es bosque valido (matriz): " + aMat.isValidForest() + " (esperado: false)");

            Graph tList = new AdjacencyListGraph(5);
            tList.addEdge(0, 1);
            tList.addEdge(0, 2);
            tList.addEdge(1, 3);
            tList.addEdge(1, 4);

            Graph tMat = new AdjacencyMatrixGraph(5);
            tMat.addEdge(0, 1);
            tMat.addEdge(0, 2);
            tMat.addEdge(1, 3);
            tMat.addEdge(1, 4);

            System.out.println("\nÁrbol (sin ciclo):");
            System.out.println("  Lista  DFS:  " + dfsOrder(tList, 0));
            System.out.println("  Matriz DFS:  " + dfsOrder(tMat, 0));
            System.out.println("  Lista  ciclo: " + hasCycle(tList) + " (esperado: false)");
            System.out.println("  Matriz ciclo: " + hasCycle(tMat) + " (esperado: false)");
            System.out.println("  Lista  componentes: " + countComponentsConnected(tList) + " (esperado: 1)");
            System.out.println("  Matriz componentes: " + countComponentsConnected(tMat) + " (esperado: 1)");
            ForestAudit atList = auditForest(tList);
            ForestAudit atMat = auditForest(tMat);
            System.out.println("  Es bosque valido (lista): " + atList.isValidForest() + " (esperado: true)");
            System.out.println("  Es bosque valido (matriz): " + atMat.isValidForest() + " (esperado: true)");

            Graph sList = new AdjacencyListGraph(1);
            Graph sMat = new AdjacencyMatrixGraph(1);
            System.out.println("\nSingleton (N=1):");
            System.out.println("  Lista  componentes: " + countComponentsConnected(sList) + " (esperado: 1)");
            System.out.println("  Matriz componentes: " + countComponentsConnected(sMat) + " (esperado: 1)");
            System.out.println("  Lista  ciclo: " + hasCycle(sList) + " (esperado: false)");
            System.out.println("  Matriz ciclo: " + hasCycle(sMat) + " (esperado: false)");
            System.out.println("  Lista  DFS desde 0: " + dfsOrder(sList, 0) + " (esperado: [0])");
            System.out.println("  Matriz DFS desde 0: " + dfsOrder(sMat, 0) + " (esperado: [0])");
        }

        if (caso != null && !caso.equals("S11") && !caso.equals("S12")) {
            System.err.println("Caso desconocido para PhyloGraph: " + caso);
            System.exit(1);
        }
    }
}
