import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Collections;
import java.util.Deque;

public class PhyloGraph {
    public interface Graph {
        int nVertices();
        void addEdge(int source, int destination);
        void removeEdge(int source, int destination);
        boolean hasEdge(int source, int destination);
        List<Integer> outEdge(int vertice);
        int outDegree(int vertice);
    }

    public static class AdjacencyListGraph implements Graph{
        private final List<List<Integer>> adjacency;

        public AdjacencyListGraph(int vertices){
            if (vertices<0) {
                throw new IllegalArgumentException("El numero de vertices no debe de ser negativo");
            }

            adjacency=new ArrayList<>(vertices);
            for (int i = 0; i < vertices; i++) {
                adjacency.add(new ArrayList<>());
            }
        }

        @Override
        public int nVertices() { return adjacency.size();}

        private void checkVertice(int vertice){
            if (vertice<0 || vertice>=nVertices()) {
                throw new IndexOutOfBoundsException("vertice fuera de rango: "+vertice);
            }
        }

        @Override
        public void addEdge(int source, int destination) {
            checkVertice(source); checkVertice(destination);

            if (!adjacency.get(source).contains(destination)) {
                adjacency.get(source).add(destination);
            }
        }

        public void addUnidirectEdge(int a, int b){
            addEdge(a, b); addEdge(b, a);
        }

        @Override
        public void removeEdge(int source, int destination) {
            checkVertice(source); checkVertice(destination);

            adjacency.get(source).remove(Integer.valueOf(destination));
        }

        public void removeUndirectEdge(int a, int b){
            removeEdge(a, b); removeEdge(b, a);
        }

        @Override
        public boolean hasEdge(int source, int destination) {
            checkVertice(source); checkVertice(destination);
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

        public AdjacencyMatrixGraph(int vertices){
            if (vertices<0) {
                throw new IllegalArgumentException("El numero de vertices no puede ser negativo");
            }
            matrix=new boolean[vertices][vertices];
        }

        @Override
        public int nVertices() { return matrix.length;}

        private void checkVertice(int vertice){
            if (vertice<0 || vertice>=nVertices()) {
                throw new IndexOutOfBoundsException("vertice fuera de rango: "+vertice);
            }
        }

        @Override
        public void addEdge(int source, int destination) {
            checkVertice(source); checkVertice(destination);
            matrix[source][destination]=true;
        }

        public void addUnidirectEdge(int a, int b){
            addEdge(a, b); addEdge(b, a);
        }

        @Override
        public void removeEdge(int source, int destination) {
            checkVertice(source); checkVertice(destination);
            matrix[source][destination]=false;
        }

        public void removeUndirectEdge(int a, int b){
            removeEdge(a, b); removeEdge(b, a);
        }

        @Override
        public boolean hasEdge(int source, int destination) {
            checkVertice(source); checkVertice(destination);
            return matrix[source][destination];
        }

        @Override
        public List<Integer> outEdge(int vertice) {
            checkVertice(vertice);
            List<Integer> results=new ArrayList<>();

            for (int i = 0; i < nVertices(); i++) {
                if (matrix[vertice][i]) results.add(i);
            }

            return results;
        }

        @Override
        public int outDegree(int vertice) {
            checkVertice(vertice);
            int degree=0;

            for (boolean edge : matrix[vertice]) {
                if (edge) degree++;
            }
            return degree;
        }
    }

    private static void checkGraph(Graph graph){
        if (graph==null) {
            throw new IllegalArgumentException("El grafo no puede ser null ");
        }
    }

    private static void checkGraphAndVertex(Graph graph, int vertice){
        checkGraph(graph);
        if (vertice<0 || vertice>=graph.nVertices()) {
            throw new IndexOutOfBoundsException("vertice fuera de rango: "+vertice);
        }
    }

    public static int[] bfsDistances(Graph graph, int source) {
        checkGraphAndVertex(graph, source);

        int[] distance=new int[graph.nVertices()];
        for (int i = 0; i < distance.length; i++) {
            distance[i] = -1;
        }

        Queue<Integer> queue=new ArrayDeque<>();
        distance[source] = 0;
        queue.add(source);

        while (!queue.isEmpty()) {
            int vertice=queue.remove();

            for (int vecino : graph.outEdge(vertice)) {
                if (distance[vecino]==-1) {
                    distance[vecino]=distance[vertice]+1;
                    queue.add(vecino);
                }
            }
        }

        return distance;
    }

    public static List<Integer> bfsOrder(Graph graph, int source) {
        checkGraphAndVertex(graph, source);

        boolean[] seen=new boolean[graph.nVertices()];
        Queue<Integer> queue=new ArrayDeque<>();
        List<Integer> order=new ArrayList<>();

        seen[source]=true;
        queue.add(source);

        while (!queue.isEmpty()) {
            int vertice=queue.remove();
            order.add(vertice);

            for (int vecino : graph.outEdge(vertice)) {
                if (!seen[vecino]) {
                    seen[vecino]=true;
                    queue.add(vecino);
                }
            }
        }

        return order;
    }

    static final byte WHITE = 0; // sin visitar
    static final byte GRAY = 1; // actual
    static final byte BLACK = 2; // visitado

    public static void dfsVisit(Graph graph, int vertice, byte[] color, List<Integer> orden){
        color[vertice]=GRAY;
        orden.add(vertice);

        for (int vecino: graph.outEdge(vertice)) {
            if (color[vecino]==WHITE) {
                dfsVisit(graph, vecino, color, orden);
            }
        }

        color[vertice]=BLACK;
    }

    public static List<Integer> dfsOrder(Graph graph, int source){
        checkGraphAndVertex(graph, source);

        byte[] color=new byte[graph.nVertices()];
        List<Integer> orden=new ArrayList<>();
        dfsVisit(graph,source,color,orden);
        return orden;
    }

    public static boolean hasCycleVisit(Graph graph, byte[] color, int vertice){
        color[vertice]=GRAY;

        for (int vecino: graph.outEdge(vertice)) {
            if (color[vecino]==GRAY) {
                return true;
            }

            if (color[vecino]==WHITE && hasCycleVisit(graph, color, vecino)) {
                return true;
            }
        }

        color[vertice]=BLACK;
        return false;
    }

    public static boolean hasCycle(Graph graph){
        checkGraph(graph);

        byte[] color=new byte[graph.nVertices()];

        for (int i = 0; i < graph.nVertices(); i++) {
            if (color[i]==WHITE && hasCycleVisit(graph,color,i)) {
                return true;
            }
        }
        return false;
    }

    public record ForestAudit(boolean hasCycle, boolean hasMultiParents, int components){
        public boolean isValidForest(){
            return !hasCycle && !hasMultiParents;
        }
    }

    private static List<List<Integer>> buildView(Graph graph){
        int n=graph.nVertices();
        List<List<Integer>> build=new ArrayList<>(n);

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

    private static void markComponent(int source, List<List<Integer>> adjacency, boolean[] visitado){
        Deque<Integer> stack=new ArrayDeque<>();
        stack.push(source);

        while (!stack.isEmpty()) {
            int vertice=stack.pop();

            if (visitado[vertice]) continue;
            visitado[vertice]=true;

            for (int vecino : adjacency.get(vertice)) {
                if (!visitado[vecino]) {
                    stack.push(vecino);
                }
            }
        }
    }

    public static int countComponentsConnected(Graph graph){
        checkGraph(graph);

        int n=graph.nVertices();
        boolean[] visitado=new boolean[n];
        List<List<Integer>> build=buildView(graph);
        int components=0;

        for (int i = 0; i < n; i++) {
            if (!visitado[i]) {
                components++;
                markComponent(i,build,visitado);
            }
        }

        return components;
    }

    public static ForestAudit auditForest(Graph graph){
        checkGraph(graph);

        int n=graph.nVertices();
        int[] parentCount=new int[n];

        for (int i = 0; i < n; i++) {
            for (int j : graph.outEdge(i)) {
                parentCount[j]++;
            }
        }

        boolean multiParents=false;
        for (int i : parentCount) {
            if (i>1) {
                multiParents=true;
                break;
            }
        }

        return new ForestAudit(hasCycle(graph), multiParents, countComponentsConnected(graph));
    }
}
