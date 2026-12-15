import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class TaxonOrder {

    public static class TaxonEntry {

        public final int id;
        public final String label;
        public final String sequence;
        public final String key;

        public TaxonEntry(int id, String label, String sequence) {
            this.id = id;
            this.label = label;
            this.sequence = sequence;
            this.key = label + "#" + id;
        }
    }

    public static class BST {

        private Node root;
        private int n;

        private static class Node {

            TaxonEntry entry;
            Node left;
            Node right;
            Node parent;

            Node(TaxonEntry entry) {
                this.entry = entry;
            }
        }

        public void insert(TaxonEntry entry) {
            Node nuevo = new Node(entry);
            if (root == null) {
                root = nuevo;
                n++;
                return;
            }
            Node curr = root;
            Node parent = null;
            while (curr != null) {
                parent = curr;
                int cmp = entry.key.compareTo(curr.entry.key);
                if (cmp < 0) curr = curr.left;
                else if (cmp > 0) curr = curr.right;
                else return;
            }
            nuevo.parent = parent;
            int cmp = entry.key.compareTo(parent.entry.key);
            if (cmp < 0) parent.left = nuevo;
            else parent.right = nuevo;
            n++;
        }

        public TaxonEntry findTaxon(String key) {
            Node curr = root;
            while (curr != null) {
                int cmp = key.compareTo(curr.entry.key);
                if (cmp == 0) return curr.entry;
                if (cmp < 0) curr = curr.left;
                else curr = curr.right;
            }
            return null;
        }

        public int size() {
            return n;
        }

        public int height() {
            return height(root);
        }

        private int height(Node node) {
            if (node == null) return -1;
            return 1 + Math.max(height(node.left), height(node.right));
        }

        public boolean rejectTaxon(String key) {
            Node z = findNode(key);
            if (z == null) return false;
            deleteNode(z);
            n--;
            return true;
        }

        private Node findNode(String key) {
            Node curr = root;
            while (curr != null) {
                int cmp = key.compareTo(curr.entry.key);
                if (cmp == 0) return curr;
                if (cmp < 0) curr = curr.left;
                else curr = curr.right;
            }
            return null;
        }

        private void deleteNode(Node z) {
            if (z.left == null) {
                transplant(z, z.right);
            } else if (z.right == null) {
                transplant(z, z.left);
            } else {
                Node y = minimum(z.right);
                if (y.parent != z) {
                    transplant(y, y.right);
                    y.right = z.right;
                    y.right.parent = y;
                }
                transplant(z, y);
                y.left = z.left;
                y.left.parent = y;
            }
        }

        private void transplant(Node u, Node v) {
            if (u.parent == null) {
                root = v;
            } else if (u == u.parent.left) {
                u.parent.left = v;
            } else {
                u.parent.right = v;
            }
            if (v != null) {
                v.parent = u.parent;
            }
        }

        private Node minimum(Node node) {
            while (node.left != null) node = node.left;
            return node;
        }

        public boolean checkParentLinks() {
            return checkParentLinks(root, null);
        }

        private boolean checkParentLinks(Node node, Node parent) {
            if (node == null) return true;
            if (node.parent != parent) return false;
            return (
                checkParentLinks(node.left, node) &&
                checkParentLinks(node.right, node)
            );
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Prueba S04: TaxonOrder (findTaxon) ===");

        BST bst = new BST();

        bst.insert(new TaxonEntry(1, "taxonA", "ACGT"));
        bst.insert(new TaxonEntry(2, "taxonA", "ACGT"));
        bst.insert(new TaxonEntry(3, "taxonB", "ACGT"));

        System.out.println(
            "findTaxon(taxonA#1): " +
                (bst.findTaxon("taxonA#1") != null ? "PASS" : "FAIL")
        );
        System.out.println(
            "findTaxon(taxonA#2): " +
                (bst.findTaxon("taxonA#2") != null ? "PASS" : "FAIL")
        );
        System.out.println(
            "findTaxon(taxonA#3): " +
                (bst.findTaxon("taxonA#3") == null ? "PASS (ausente)" : "FAIL")
        );

        BST ordered = new BST();
        for (int i = 0; i < 15; i++) ordered.insert(
            new TaxonEntry(i, "t" + i, "ACGT")
        );
        System.out.println("Altura inserción ordenada: " + ordered.height());

        BST shuffled = new BST();
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < 15; i++) idx.add(i);
        Collections.shuffle(idx, new Random(42));
        for (int i : idx) shuffled.insert(new TaxonEntry(i, "t" + i, "ACGT"));
        System.out.println("Altura inserción barajada: " + shuffled.height());

        System.out.println("\n=== Prueba S05: TaxonOrder (rejectTaxon) ===");

        BST bst5 = new BST();
        bst5.insert(new TaxonEntry(3, "root2", "GGGG"));
        bst5.insert(new TaxonEntry(1, "leaf", "AAAA"));
        bst5.insert(new TaxonEntry(2, "unary", "CCCC"));
        bst5.insert(new TaxonEntry(4, "right", "TTTT"));

        int nBefore = bst5.size();
        System.out.println("n antes: " + nBefore);

        boolean r1 = bst5.rejectTaxon("leaf#1");
        System.out.println(
            "Eliminar hoja leaf#1: " +
                r1 +
                ", n=" +
                bst5.size() +
                ", parentLinks=" +
                bst5.checkParentLinks()
        );

        boolean r2 = bst5.rejectTaxon("unary#2");
        System.out.println(
            "Eliminar unario unary#2: " +
                r2 +
                ", n=" +
                bst5.size() +
                ", parentLinks=" +
                bst5.checkParentLinks()
        );

        boolean r3 = bst5.rejectTaxon("root2#3");
        System.out.println(
            "Eliminar raíz root2#3: " +
                r3 +
                ", n=" +
                bst5.size() +
                ", parentLinks=" +
                bst5.checkParentLinks()
        );

        TaxonEntry absent = bst5.findTaxon("inexistente#99");
        System.out.println(
            "Buscar ausente: " + (absent == null ? "PASS (null)" : "FAIL")
        );

        System.out.println(
            "n final: " +
                bst5.size() +
                " (esperado: " +
                (nBefore - 3) +
                ") -> " +
                (bst5.size() == nBefore - 3 ? "PASS" : "FAIL")
        );
    }
}
