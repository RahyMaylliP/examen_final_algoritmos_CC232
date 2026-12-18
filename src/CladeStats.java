/**
 * CladeStats (S10 — Map y Set propios)
 *
 * Origen: estructuras base del repositorio kapumota/CC-232-Java (semana 10:
 * tabla hash con encadenamiento, set hash y set ordenado AVL).
 * Modificaciones: implementación de SimpleHashMap (encadenamiento),
 * SimpleHashSet y SimpleSortedSet (AVL) sin usar java.util dentro de las
 * estructuras. Se adaptó al dominio para asociar cardinalidades de clados
 * y contar patrones de columnas por conjunto de hojas (countMembers,
 * countColumnPatterns). java.util solo aparece en el verificador de main().
 */
public class CladeStats {

    static class HashEntry<K, V> {

        K key;
        V value;
        HashEntry<K, V> next;

        HashEntry(K k, V v) {
            this.key = k;
            this.value = v;
        }
    }

    static class SimpleHashMap<K, V> {

        private HashEntry<K, V>[] buckets;
        private int size = 0;

        @SuppressWarnings("unchecked")
        public SimpleHashMap() {
            this.buckets = new HashEntry[16];
        }

        @SuppressWarnings("unchecked")
        public SimpleHashMap(int initialCapacity) {
            if (initialCapacity < 1) initialCapacity = 1;
            this.buckets = new HashEntry[initialCapacity];
        }

        private int idx(K key) {
            return key == null ? 0 : Math.abs(key.hashCode() % buckets.length);
        }

        public V put(K key, V value) {
            int i = idx(key);
            for (HashEntry<K, V> e = buckets[i]; e != null; e = e.next) {
                if (e.key.equals(key)) {
                    V old = e.value;
                    e.value = value;
                    return old;
                }
            }
            HashEntry<K, V> n = new HashEntry<>(key, value);
            n.next = buckets[i];
            buckets[i] = n;
            size++;
            return null;
        }

        public V get(K key) {
            int i = idx(key);
            for (HashEntry<K, V> e = buckets[i]; e != null; e = e.next) {
                if (e.key.equals(key)) return e.value;
            }
            return null;
        }

        public boolean containsKey(K key) {
            return get(key) != null;
        }

        public int size() {
            return size;
        }

        public Object[] keys() {
            int total = 0;
            for (HashEntry<K, V> b : buckets) {
                for (HashEntry<K, V> e = b; e != null; e = e.next) {
                    total++;
                }
            }
            Object[] arr = new Object[total];
            int i = 0;
            for (HashEntry<K, V> b : buckets) {
                for (HashEntry<K, V> e = b; e != null; e = e.next) {
                    arr[i++] = e.key;
                }
            }
            return arr;
        }
    }

    static class SimpleHashSet<E> {

        private SimpleHashMap<E, Boolean> map = new SimpleHashMap<>(16);

        public boolean add(E e) {
            if (map.containsKey(e)) return false;
            map.put(e, Boolean.TRUE);
            return true;
        }

        @SuppressWarnings("unchecked")
        public boolean contains(Object o) {
            E e = (E) o;
            return map.containsKey(e);
        }

        public int size() {
            return map.size();
        }
    }

    static class AvlNode<E extends Comparable<E>> {

        E value;
        AvlNode<E> left;
        AvlNode<E> right;
        int height;

        AvlNode(E v) {
            this.value = v;
            this.height = 1;
        }
    }

    static class SimpleSortedSet<E extends Comparable<E>> {

        private AvlNode<E> root = null;
        private int size = 0;

        private int h(AvlNode<E> n) {
            return n == null ? 0 : n.height;
        }

        private int bal(AvlNode<E> n) {
            return n == null ? 0 : h(n.left) - h(n.right);
        }

        private AvlNode<E> rotRight(AvlNode<E> y) {
            AvlNode<E> x = y.left;
            AvlNode<E> T2 = x.right;
            x.right = y;
            y.left = T2;
            y.height = 1 + Math.max(h(y.left), h(y.right));
            x.height = 1 + Math.max(h(x.left), h(x.right));
            return x;
        }

        private AvlNode<E> rotLeft(AvlNode<E> x) {
            AvlNode<E> y = x.right;
            AvlNode<E> T2 = y.left;
            y.left = x;
            x.right = T2;
            x.height = 1 + Math.max(h(x.left), h(x.right));
            y.height = 1 + Math.max(h(y.left), h(y.right));
            return y;
        }

        public boolean add(E e) {
            if (contains(e)) return false;
            root = insert(root, e);
            size++;
            return true;
        }

        private AvlNode<E> insert(AvlNode<E> node, E e) {
            if (node == null) return new AvlNode<>(e);
            int cmp = e.compareTo(node.value);
            if (cmp < 0) {
                node.left = insert(node.left, e);
            } else if (cmp > 0) {
                node.right = insert(node.right, e);
            } else {
                return node;
            }

            node.height = 1 + Math.max(h(node.left), h(node.right));
            int b = bal(node);

            if (b > 1 && e.compareTo(node.left.value) < 0) return rotRight(
                node
            );
            if (b < -1 && e.compareTo(node.right.value) > 0) return rotLeft(
                node
            );
            if (b > 1 && e.compareTo(node.left.value) > 0) {
                node.left = rotLeft(node.left);
                return rotRight(node);
            }
            if (b < -1 && e.compareTo(node.right.value) < 0) {
                node.right = rotRight(node.right);
                return rotLeft(node);
            }
            return node;
        }

        public boolean contains(E e) {
            AvlNode<E> c = root;
            while (c != null) {
                int cmp = e.compareTo(c.value);
                if (cmp == 0) return true;
                if (cmp < 0) c = c.left;
                else c = c.right;
            }
            return false;
        }

        @SuppressWarnings("unchecked")
        public boolean contains(Object o) {
            E e = (E) o;
            return contains(e);
        }

        public int size() {
            return size;
        }

        public Object[] toArray() {
            Object[] arr = new Object[size];
            int[] idx = { 0 };
            fill(arr, idx, root);
            return arr;
        }

        private void fill(Object[] arr, int[] idx, AvlNode<E> n) {
            if (n == null) return;
            fill(arr, idx, n.left);
            arr[idx[0]++] = n.value;
            fill(arr, idx, n.right);
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            Object[] arr = toArray();
            for (int i = 0; i < arr.length; i++) {
                sb.append(arr[i]);
                if (i < arr.length - 1) sb.append(", ");
            }
            sb.append("]");
            return sb.toString();
        }
    }

    public int countMembers(SimpleSortedSet<Integer> clade) {
        return clade == null ? 0 : clade.size();
    }

    public int countColumnPatterns(
        String[] sequences,
        SimpleSortedSet<Integer> members
    ) {
        if (sequences == null || members == null) return 0;
        Object[] arr = members.toArray();
        int[] idx = new int[arr.length];
        int k = 0;
        for (int i = 0; i < arr.length; i++) {
            int m = (Integer) arr[i];
            if (m >= 0 && m < sequences.length) idx[k++] = m;
        }
        if (k == 0) return 0;
        int len = sequences[idx[0]].length();
        for (int i = 1; i < k; i++) {
            len = Math.min(len, sequences[idx[i]].length());
        }
        SimpleHashSet<String> seen = new SimpleHashSet<>();
        int[] code = new int[k];
        for (int col = 0; col < len; col++) {
            StringBuilder sig = new StringBuilder(k);
            for (int t = 0; t < k; t++) {
                char ch = sequences[idx[t]].charAt(col);
                int c = t;
                for (int p = 0; p < t; p++) {
                    if (sequences[idx[p]].charAt(col) == ch) {
                        c = code[p];
                        break;
                    }
                }
                code[t] = c;
                sig.append((char) ('0' + c));
            }
            seen.add(sig.toString());
        }
        return seen.size();
    }

    static SimpleHashMap<String, Integer> frequencies(String[] words) {
        SimpleHashMap<String, Integer> freq = new SimpleHashMap<>(16);
        for (String w : words) {
            Integer c = freq.get(w);
            freq.put(w, c == null ? 1 : c + 1);
        }
        return freq;
    }

    static String mostFrequent(SimpleHashMap<String, Integer> frequencies) {
        String best = null;
        int bestCount = -1;
        Object[] keys = frequencies.keys();
        for (int i = 0; i < keys.length; i++) {
            String key = (String) keys[i];
            int c = frequencies.get(key);
            if (c > bestCount) {
                best = key;
                bestCount = c;
            }
        }
        return best;
    }

    static Integer firstDuplicate(int[] values) {
        SimpleHashSet<Integer> seen = new SimpleHashSet<>();
        for (int v : values) {
            if (!seen.add(v)) return v;
        }
        return null;
    }

    static SimpleSortedSet<Integer> uniqueSorted(int[] values) {
        SimpleSortedSet<Integer> result = new SimpleSortedSet<>();
        for (int v : values) result.add(v);
        return result;
    }

    static String chooseImplementation(
        boolean needsOrder,
        boolean needsMinimum
    ) {
        if (needsOrder || needsMinimum) return "SimpleSortedSet, AVL";
        return "SimpleHashSet, tabla hash";
    }

    public static void main(String[] args) {
        System.out.println("=== Prueba S10: CladeStats ===");
        CladeStats stats = new CladeStats();

        SimpleSortedSet<Integer> clade = new SimpleSortedSet<>();
        clade.add(0);
        clade.add(2);
        clade.add(5);
        System.out.println(
            "countMembers {0,2,5}: " +
                stats.countMembers(clade) +
                " (esperado: 3)"
        );

        String[] seq = { "ACGT", "ACGT", "ACGA" };
        SimpleSortedSet<Integer> members = new SimpleSortedSet<>();
        members.add(0);
        members.add(1);
        System.out.println(
            "countColumnPatterns {0,1}: " +
                stats.countColumnPatterns(seq, members) +
                " (esperado: 1)"
        );
        System.out.println(
            "size (2 taxones distintos): " + members.size() + " (esperado: 2)"
        );

        java.util.Set<Integer> javaClade = new java.util.TreeSet<>();
        javaClade.add(0);
        javaClade.add(2);
        javaClade.add(5);
        System.out.println(
            "Verificador java.util size: " + javaClade.size() + " (esperado: 3)"
        );

        String[] words = { "A", "C", "G", "A", "T", "C", "A" };
        SimpleHashMap<String, Integer> freq = frequencies(words);
        System.out.println(
            "frequencies size: " + freq.size() + " (esperado: 4)"
        );
        System.out.println(
            "mostFrequent: " + mostFrequent(freq) + " (esperado: A)"
        );

        int[] values = { 4, 1, 7, 2, 7, 4 };
        System.out.println(
            "firstDuplicate: " + firstDuplicate(values) + " (esperado: 7)"
        );
        System.out.println("uniqueSorted: " + uniqueSorted(values));
        System.out.println(
            "chooseImplementation(orden): " + chooseImplementation(true, false)
        );
        System.out.println(
            "chooseImplementation(hash): " + chooseImplementation(false, false)
        );
    }
}
