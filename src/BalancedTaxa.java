import java.util.ArrayList;
import java.util.List;

public class BalancedTaxa {

    public static class AVL {

        private Node root;
        private int n;

        private static class Node {

            String label;
            int taxonId;
            int height;
            Node left;
            Node right;

            Node(String label, int taxonId) {
                this.label = label;
                this.taxonId = taxonId;
                this.height = 1;
            }
        }

        public void insert(String label, int taxonId) {
            root = insert(root, label, taxonId);
            n++;
        }

        private Node insert(Node node, String label, int taxonId) {
            if (node == null) return new Node(label, taxonId);
            int cmp = label.compareTo(node.label);
            if (cmp < 0) node.left = insert(node.left, label, taxonId);
            else if (cmp > 0) node.right = insert(node.right, label, taxonId);
            else return node;

            node.height = 1 + Math.max(h(node.left), h(node.right));
            return balance(node);
        }

        public Integer indexAlignment(String label) {
            Node curr = root;
            while (curr != null) {
                int cmp = label.compareTo(curr.label);
                if (cmp == 0) return curr.taxonId;
                if (cmp < 0) curr = curr.left;
                else curr = curr.right;
            }
            return null;
        }

        private int h(Node n) {
            return n == null ? 0 : n.height;
        }

        private int bal(Node n) {
            return n == null ? 0 : h(n.left) - h(n.right);
        }

        private Node rotRight(Node y) {
            Node x = y.left;
            Node T2 = x.right;
            x.right = y;
            y.left = T2;
            y.height = 1 + Math.max(h(y.left), h(y.right));
            x.height = 1 + Math.max(h(x.left), h(x.right));
            return x;
        }

        private Node rotLeft(Node x) {
            Node y = x.right;
            Node T2 = y.left;
            y.left = x;
            x.right = T2;
            x.height = 1 + Math.max(h(x.left), h(x.right));
            y.height = 1 + Math.max(h(y.left), h(y.right));
            return y;
        }

        private Node balance(Node node) {
            int bf = bal(node);

            if (bf > 1 && bal(node.left) >= 0) return rotRight(node);

            if (bf < -1 && bal(node.right) <= 0) return rotLeft(node);

            if (bf > 1 && bal(node.left) < 0) {
                node.left = rotLeft(node.left);
                return rotRight(node);
            }

            if (bf < -1 && bal(node.right) > 0) {
                node.right = rotRight(node.right);
                return rotLeft(node);
            }
            return node;
        }

        public boolean isBalanced() {
            return isBalanced(root);
        }

        private boolean isBalanced(Node node) {
            if (node == null) return true;
            int bf = bal(node);
            if (Math.abs(bf) > 1) return false;
            return isBalanced(node.left) && isBalanced(node.right);
        }

        public int size() {
            return n;
        }

        public int height() {
            return root == null ? 0 : root.height - 1;
        }

        public List<String> inorder() {
            List<String> res = new ArrayList<>();
            inorder(root, res);
            return res;
        }

        private void inorder(Node node, List<String> res) {
            if (node == null) return;
            inorder(node.left, res);
            res.add(node.label);
            inorder(node.right, res);
        }
    }

    public static void main(String[] args) {
        System.out.println("Prueba S06: BalancedTaxa");

        AVL tLL = new AVL();
        tLL.insert("c", 3);
        tLL.insert("b", 2);
        tLL.insert("a", 1);
        System.out.println(
            "Orden LL (c,b,a): balanced=" +
                tLL.isBalanced() +
                " (esperado: true)"
        );

        AVL tRR = new AVL();
        tRR.insert("a", 1);
        tRR.insert("b", 2);
        tRR.insert("c", 3);
        System.out.println(
            "Orden RR (a,b,c): balanced=" +
                tRR.isBalanced() +
                " (esperado: true)"
        );

        AVL tLR = new AVL();
        tLR.insert("c", 3);
        tLR.insert("a", 1);
        tLR.insert("b", 2);
        System.out.println(
            "Orden LR (c,a,b): balanced=" +
                tLR.isBalanced() +
                " (esperado: true)"
        );

        AVL tRL = new AVL();
        tRL.insert("a", 1);
        tRL.insert("c", 3);
        tRL.insert("b", 2);
        System.out.println(
            "Orden RL (a,c,b): balanced=" +
                tRL.isBalanced() +
                " (esperado: true)"
        );

        System.out.println(
            "indexAlignment(b) en RL: " +
                tRL.indexAlignment("b") +
                " (esperado: 2)"
        );
        System.out.println(
            "indexAlignment(zzz): " +
                tRL.indexAlignment("zzz") +
                " (esperado: null)"
        );

        AVL big = new AVL();
        String[] labels = {
            "m",
            "f",
            "p",
            "k",
            "a",
            "z",
            "j",
            "q",
            "v",
            "x",
            "d",
            "r",
            "l",
            "h",
            "n",
            "t",
            "b",
            "g",
            "o",
            "w",
        };
        for (int i = 0; i < labels.length; i++) big.insert(labels[i], i);

        List<String> inorder = big.inorder();
        boolean noPierde = inorder.size() == labels.length;
        for (String l : labels) if (!inorder.contains(l)) noPierde = false;

        System.out.println(
            "Árbol grande: balanced=" + big.isBalanced() +
            ", size=" + big.size() +
            ", altura=" + big.height() +
            ", noPierdeEtiquetas=" + (noPierde ? "PASS" : "FAIL"));
    }
}
