/**
 * freezeTree (S13 + Extensión CS166 — Árbol inmutable y LCA por binary lifting)
 *
 * Origen: clases base del repositorio kapumota/CC-232-Java (semana 13:
 * sistema integrador de cola de prioridad, hashing y consultas acumuladas;
 * árbol inmutable con control de revisión).
 * Modificaciones: árbol filogenético enraizado e inmutable (snapshot) con
 * tree_rev. Índice LCA por binary lifting (up[u][j], depth[u]) reconstruido
 * solo al cambiar revisión. Incluye InvalidRevisionError y
 * NodeOutOfBoundsError. Se añadio lcaBaseline() (ascenso directo por parent)
 * para comparación de accesos/saltos y caso borde N=1.
 */
public class freezeTree {

    public static class InvalidRevisionError extends RuntimeException {

        public InvalidRevisionError(String msg) {
            super(msg);
        }
    }

    public static class NodeOutOfBoundsError extends RuntimeException {

        public NodeOutOfBoundsError(String msg) {
            super(msg);
        }
    }

    public static final class Node {

        public final int id;
        public final String label;
        public final int parent;
        public final boolean isLeaf;

        public Node(int id, String label, int parent, boolean isLeaf) {
            this.id = id;
            this.label = label;
            this.parent = parent;
            this.isLeaf = isLeaf;
        }

        @Override
        public String toString() {
            return (
                "Node[id = " +
                id +
                ", label = '" +
                label +
                "', parent = " +
                parent +
                ", isleaf = " +
                isLeaf +
                "]"
            );
        }
    }

    private final int currentRev;
    private final int N;
    private final int[] parent;
    private final Node[] nodes;
    private final int[] depth;
    private final int[][] up;
    private final int L;

    public long lcaJumps = 0;
    public long lcaBaselineJumps = 0;

    public freezeTree(
        int currentRev,
        int[] parent,
        String[] labels,
        boolean[] isLeaf
    ) {
        if (parent == null || labels == null || isLeaf == null) {
            throw new IllegalArgumentException(
                "Los arreglos no pueden ser null"
            );
        }
        if (parent.length != labels.length || parent.length != isLeaf.length) {
            throw new IllegalArgumentException(
                "Los arreglos no pueden ser de la misma capacidad"
            );
        }

        this.currentRev = currentRev;
        this.N = parent.length;
        this.parent = parent.clone();

        this.nodes = new Node[N];
        for (int i = 0; i < N; i++) {
            nodes[i] = new Node(i, labels[i], parent[i], isLeaf[i]);
        }

        this.depth = new int[N];
        this.L = Math.max(1, (int) (Math.log(N) / Math.log(2)) + 1);
        this.up = new int[N][L];

        buildIndex();
    }

    private void buildIndex() {
        for (int u = 0; u < N; u++) {
            up[u][0] = parent[u] == -1 ? u : parent[u];
        }

        for (int u = 0; u < N; u++) {
            depth[u] = computeDepth(u);
        }

        for (int j = 1; j < L; j++) {
            for (int u = 0; u < N; u++) {
                up[u][j] = up[up[u][j - 1]][j - 1];
            }
        }
    }

    private int computeDepth(int u) {
        int d = 0;
        int curr = u;
        while (parent[curr] != -1) {
            curr = parent[curr];
            d++;
        }
        return d;
    }

    public int lca(int treeRev, int u, int v) {
        lcaJumps = 0;
        if (treeRev != currentRev) {
            throw new InvalidRevisionError(
                "Revision obsoleta o distinta: index.tree_rev=" +
                    treeRev +
                    " != tree.current_rev=" +
                    currentRev
            );
        }
        if (u < 0 || v < 0 || u >= N || v >= N) {
            throw new NodeOutOfBoundsError(
                "Nodo fuera de rango: u=" + u + ", v=" + v + ", N=" + N
            );
        }

        if (depth[u] < depth[v]) {
            int tmp = u;
            u = v;
            v = tmp;
        }
        int diff = depth[u] - depth[v];
        for (int j = 0; j < L; j++) {
            if ((diff & (1 << j)) != 0) {
                u = up[u][j];
                lcaJumps++;
            }
        }

        if (u == v) return u;

        for (int j = L - 1; j >= 0; j--) {
            if (up[u][j] != up[v][j]) {
                u = up[u][j];
                v = up[v][j];
                lcaJumps += 2;
            }
        }

        return up[u][0];
    }

    public int lca(int u, int v) {
        return lca(currentRev, u, v);
    }

    public int lcaBaseline(int treeRev, int u, int v) {
        lcaBaselineJumps = 0;
        if (treeRev != currentRev) {
            throw new InvalidRevisionError(
                "Revision obsoleta o distinta: index.tree_rev=" +
                    treeRev +
                    " != tree.current_rev=" +
                    currentRev
            );
        }
        if (u < 0 || v < 0 || u >= N || v >= N) {
            throw new NodeOutOfBoundsError(
                "Nodo fuera de rango: u=" + u + ", v=" + v + ", N=" + N
            );
        }

        int du = depth[u];
        int dv = depth[v];
        while (du > dv) {
            u = parent[u];
            du--;
            lcaBaselineJumps++;
        }
        while (dv > du) {
            v = parent[v];
            dv--;
            lcaBaselineJumps++;
        }
        while (u != v) {
            u = parent[u];
            v = parent[v];
            lcaBaselineJumps += 2;
        }

        return u;
    }

    public int lcaBaseline(int u, int v) {
        return lcaBaseline(currentRev, u, v);
    }

    public int getCurrentRev() {
        return currentRev;
    }

    public int getN() {
        return N;
    }

    public int[] getParent() {
        return parent.clone();
    }

    public Node[] getNodes() {
        return nodes.clone();
    }

    public int[] getDepth() {
        return depth.clone();
    }

    public int[][] getUp() {
        return up.clone();
    }

    public int getL() {
        return L;
    }

    public long getLcaJumps() {
        return lcaJumps;
    }

    public long getLcaBaselineJumps() {
        return lcaBaselineJumps;
    }

    public static void main(String[] args) {
        System.out.println("Prueba S13: freezeTree\n");
        boolean ok = true;

        int[] parent = { -1, 0, 0, 1, 1, 2, 3 };
        String[] labels = { "n0", "n1", "n2", "n3", "n4", "n5", "n6" };
        boolean[] isLeaf = { false, false, false, false, false, true, true };

        freezeTree tree = new freezeTree(1, parent, labels, isLeaf);
        System.out.println(
            "Arbol congelado, rev=" +
                tree.getCurrentRev() +
                ", N=" +
                tree.getN() +
                ", L=" +
                tree.getL()
        );

        int[][] queries = {
            { 0, 0 },
            { 4, 4 },
            { 6, 1 },
            { 6, 5 },
            { 3, 4 },
        };
        int[] expected = { 0, 4, 1, 0, 1 };

        for (int i = 0; i < queries.length; i++) {
            int u = queries[i][0];
            int v = queries[i][1];
            int bl = tree.lcaBaseline(1, u, v);
            int bh = tree.lca(1, u, v);
            if (bl != expected[i] || bh != expected[i]) ok = false;
            System.out.println(
                "LCA(" +
                    u +
                    "," +
                    v +
                    ") base=" +
                    bl +
                    " lift=" +
                    bh +
                    " (esp " +
                    expected[i] +
                    ") " +
                    (bl == expected[i] && bh == expected[i] ? "OK" : "FALLO") +
                    " | saltos base=" +
                    tree.getLcaBaselineJumps() +
                    " saltos lift=" +
                    tree.getLcaJumps()
            );
        }

        freezeTree single = new freezeTree(
            1,
            new int[] { -1 },
            new String[] { "r" },
            new boolean[] { true }
        );
        int singleLift = single.lca(1, 0, 0);
        if (singleLift != 0) ok = false;
        System.out.println(
            "N=1 LCA(0,0): " +
                singleLift +
                " (esperado: 0) | saltos lift=" +
                single.getLcaJumps()
        );
        int singleBase = single.lcaBaseline(1, 0, 0);
        if (singleBase != 0) ok = false;
        System.out.println(
            "N=1 baseline(0,0): " +
                singleBase +
                " (esperado: 0) | saltos base=" +
                single.getLcaBaselineJumps()
        );

        try {
            tree.lca(2, 6, 5);
            System.out.println("FALLO: no se lanzo InvalidRevisionError");
            ok = false;
        } catch (InvalidRevisionError e) {
            System.out.println("OK InvalidRevisionError");
        }

        try {
            tree.lca(1, 0, 7);
            System.out.println("FALLO: no se lanzo NodeOutOfBoundsError");
            ok = false;
        } catch (NodeOutOfBoundsError e) {
            System.out.println("OK NodeOutOfBoundsError");
        }

        if (!ok) System.exit(1);
    }
}
