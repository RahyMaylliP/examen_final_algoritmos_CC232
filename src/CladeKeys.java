import java.util.ArrayList;
import java.util.List;

public class CladeKeys {

    public static class ChainedHashTable {
        private Node[] buckets;
        private int n;
        private int d;
        private int m;

        private static class Node {
            final int key;
            int value;
            Node next;
            Node(int key, int value) {
                this.key = key;
                this.value = value;
            }
        }

        public ChainedHashTable(int initialD) {
            if (initialD < 0) initialD = 0;
            this.d = initialD;
            this.m = 1 << d;
            this.buckets = new Node[m];
            this.n = 0;
        }

        private int hash(int key) {
            return Integer.hashCode(key) & (m - 1);
        }

        public boolean put(int key, int value) {
            int h = hash(key);
            Node curr = buckets[h];
            while (curr != null) {
                if (curr.key == key) {
                    curr.value = value;
                    return false;
                }
                curr = curr.next;
            }
            Node nuevo = new Node(key, value);
            nuevo.next = buckets[h];
            buckets[h] = nuevo;
            n++;

            if (n > m) rehash();
            return true;
        }

        public Integer get(int key) {
            int h = hash(key);
            Node curr = buckets[h];
            while (curr != null) {
                if (curr.key == key) return curr.value;
                curr = curr.next;
            }
            return null;
        }

        public boolean remove(int key) {
            int h = hash(key);
            Node curr = buckets[h];
            Node prev = null;
            while (curr != null) {
                if (curr.key == key) {
                    if (prev == null) buckets[h] = curr.next;
                    else prev.next = curr.next;
                    n--;
                    return true;
                }
                prev = curr;
                curr = curr.next;
            }
            return false;
        }

        public double loadFactor() { return (double) n / m; }
        public int size() { return n; }
        public int capacity() { return m; }
        public int getD() { return d; }

        private void rehash() {
            int newD = d + 1;
            int newM = 1 << newD;
            Node[] newBuckets = new Node[newM];
            for (int i = 0; i < m; i++) {
                Node curr = buckets[i];
                while (curr != null) {
                    Node next = curr.next;
                    int h = Integer.hashCode(curr.key) & (newM - 1);
                    curr.next = newBuckets[h];
                    newBuckets[h] = curr;
                    curr = next;
                }
            }
            buckets = newBuckets;
            d = newD;
            m = newM;
        }

        public boolean checkAllAccessible(List<Integer> keys) {
            for (int k : keys) {
                if (get(k) == null) return false;
            }
            return true;
        }
    }

    public static void keepActive(ChainedHashTable table, int clusterId, int nodeId, boolean active) {
        if (active) {
            table.put(clusterId, nodeId);
        } else {
            table.remove(clusterId);
        }
    }

    public static void growTreeIndex(ChainedHashTable table, int clusterId, int newNodeId) {
        table.put(clusterId, newNodeId);
    }

    public static void main(String[] args) {
        System.out.println("=== Prueba S08: CladeKeys (keepActive) ===");

        ChainedHashTable t8 = new ChainedHashTable(2);

        t8.put(1, 100);
        t8.put(5, 200);
        t8.put(9, 300);
        System.out.println("get(1): " + t8.get(1) + " (esperado: 100)");
        System.out.println("get(5): " + t8.get(5) + " (esperado: 200)");
        System.out.println("get(9): " + t8.get(9) + " (esperado: 300)");

        keepActive(t8, 50, 500, true);
        System.out.println("keepActive(50,500,true): get(50)=" + t8.get(50));

        t8.remove(5);
        System.out.println("Tras remove(5): get(5)=" + t8.get(5) + " (esperado: null)");
        System.out.println("get(1) tras remove(5): " + t8.get(1) + " (esperado: 100)");
        System.out.println("get(999): " + t8.get(999) + " (esperado: null)");

        System.out.println("\n=== Prueba S09: CladeKeys (growTreeIndex) ===");

        ChainedHashTable t9 = new ChainedHashTable(1); // capacidad 2
        System.out.println("Capacidad inicial: " + t9.capacity() + ", n=" + t9.size());

        t9.put(10, 100);
        t9.put(20, 200);
        System.out.println("Tras insertar 2 claves (n=m): cap=" + t9.capacity()
                + ", n=" + t9.size() + ", alpha=" + t9.loadFactor());

        t9.put(10, 999);
        System.out.println("Tras duplicado 10: cap=" + t9.capacity() + ", n=" + t9.size()
                + " (esperado: cap=2, n=2)");

        int capAntes = t9.capacity();
        t9.put(30, 300);
        System.out.println("Tras insertar 30 (n+1>m): cap=" + t9.capacity()
                + ", n=" + t9.size() + ", alpha=" + t9.loadFactor());
        System.out.println("Capacidad creció: " + (t9.capacity() > capAntes ? "PASS" : "FAIL"));

        List<Integer> keys = new ArrayList<>();
        keys.add(10); keys.add(20); keys.add(30);
        System.out.println("Todas accesibles tras rehash: "
                + (t9.checkAllAccessible(keys) ? "PASS" : "FAIL"));

        growTreeIndex(t9, 10, 1000);
        System.out.println("growTreeIndex(10,1000): get(10)=" + t9.get(10) + " (esperado: 1000)");

        ChainedHashTable vacia = new ChainedHashTable(0);
        System.out.println("Tabla vacía: cap=" + vacia.capacity() + ", n=" + vacia.size()
                + " -> " + (vacia.capacity() == 1 && vacia.size() == 0 ? "PASS" : "FAIL"));
    }
}
