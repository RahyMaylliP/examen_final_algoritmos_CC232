import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class CladeQueue {

    public static class TreeNode {

        public final int id;
        public final String label;
        public TreeNode left;
        public TreeNode right;

        public TreeNode(int id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    public static class LIFOStack {

        private Node top;
        private int size;

        private static class Node {

            TreeNode value;
            Node next;

            Node(TreeNode v) {
                this.value = v;
            }
        }

        public void push(TreeNode v) {
            Node n = new Node(v);
            n.next = top;
            top = n;
            size++;
        }

        public TreeNode pop() {
            if (top == null) throw new NoSuchElementException("Pila vacía");
            TreeNode v = top.value;
            top = top.next;
            size--;
            return v;
        }

        public boolean isEmpty() {
            return top == null;
        }

        public int size() {
            return size;
        }
    }

    public static class ArrayQueue {

        private Object[] data;
        private int head;
        private int tail;
        private int size;
        private int capacity;

        public ArrayQueue(int initialCapacity) {
            if (initialCapacity < 1) initialCapacity = 1;
            this.capacity = initialCapacity;
            this.data = new Object[capacity];
            this.head = 0;
            this.tail = 0;
            this.size = 0;
        }

        private void ensureCapacity() {
            if (size < capacity) return;
            int newCap = capacity * 2;
            Object[] newData = new Object[newCap];
            for (int i = 0; i < size; i++) {
                newData[i] = data[(head + i) % capacity];
            }
            data = newData;
            head = 0;
            tail = size;
            capacity = newCap;
        }

        public void enqueue(TreeNode v) {
            ensureCapacity();
            data[tail] = v;
            tail = (tail + 1) % capacity;
            size++;
        }

        @SuppressWarnings("inchequeable")
        public TreeNode dequeue() {
            if (size == 0) throw new NoSuchElementException("Cola vacía");
            TreeNode v = (TreeNode) data[head];
            data[head] = null;
            head = (head + 1) % capacity;
            size--;
            return v;
        }

        public boolean isEmpty() {
            return size == 0;
        }

        public int size() {
            return size;
        }

        public int capacity() {
            return capacity;
        }
    }

    public static List<Integer> levelOrder(TreeNode root) {
        List<Integer> orden = new ArrayList<>();
        if (root == null) return orden;
        ArrayQueue queue = new ArrayQueue(4);
        queue.enqueue(root);
        while (!queue.isEmpty()) {
            TreeNode node = queue.dequeue();
            orden.add(node.id);
            if (node.left != null) queue.enqueue(node.left);
            if (node.right != null) queue.enqueue(node.right);
        }
        return orden;
    }

    public static List<Integer> postOrder(TreeNode root) {
        List<Integer> orden = new ArrayList<>();
        if (root == null) return orden;
        LIFOStack pila = new LIFOStack();
        LIFOStack salida = new LIFOStack();
        pila.push(root);
        while (!pila.isEmpty()) {
            TreeNode nodo = pila.pop();
            salida.push(nodo);
            if (nodo.left != null) pila.push(nodo.left);
            if (nodo.right != null) pila.push(nodo.right);
        }
        while (!salida.isEmpty()) {
            orden.add(salida.pop().id);
        }
        return orden;
    }

    public static List<Integer> traverseLevels(TreeNode root) {
        List<Integer> niveles = levelOrder(root);
        System.out.println("Niveles (BFS): " + niveles);
        return postOrder(root);
    }

    public static void main(String[] args) {
        System.out.println("=== Prueba S03: CladeQueue ===");

        TreeNode n0 = new TreeNode(0, "n0");
        TreeNode n1 = new TreeNode(1, "n1");
        TreeNode n2 = new TreeNode(2, "n2");
        TreeNode n3 = new TreeNode(3, "n3");
        TreeNode n4 = new TreeNode(4, "n4");
        TreeNode n5 = new TreeNode(5, "n5");
        TreeNode n6 = new TreeNode(6, "n6");
        TreeNode n7 = new TreeNode(7, "n7");
        TreeNode n8 = new TreeNode(8, "n8");

        n0.left = n1;
        n0.right = n2;
        n1.left = n3;
        n1.right = n4;
        n2.left = n5;
        n2.right = n6;
        n3.left = n7;
        n3.right = n8;

        List<Integer> post = traverseLevels(n0);
        System.out.println("Postorden: " + post);

        boolean todos = post.size() == 9;
        for (int i = 0; i < 9 && todos; i++) {
            if (!post.contains(i)) todos = false;
        }
        System.out.println(
            "Postorden contiene todos los ids 0-8: " + (todos ? "PASS" : "FAIL")
        );

        List<Integer> vacio = traverseLevels(null);
        System.out.println(
            "Árbol vacío postorden: " +
                vacio +
                " -> " +
                (vacio.isEmpty() ? "PASS" : "FAIL")
        );

        TreeNode solo = new TreeNode(42, "solo");
        List<Integer> uno = traverseLevels(solo);
        System.out.println(
            "Singleton postorden: " +
                uno +
                " -> " +
                (uno.size() == 1 && uno.get(0) == 42 ? "PASS" : "FAIL")
        );
    }
}
