import java.util.Arrays;
import java.util.NoSuchElementException;

public class PairAgenda {
    public record PairCandidate(int leftId, int rightId, double distance) {
        public PairCandidate{
            if (leftId<0 || rightId<0 || leftId==rightId) {
                throw new IllegalArgumentException("Par inválido: ("+leftId+", "+rightId+")");
            }
            if (Double.isNaN(distance)) {

            }
        }
    }

    public void extracMin(int i) {
        throw new UnsupportedOperationException("TODO: implementar el método trickleDown");
    }

    public void insert(int i) {
        while (i > 0 && a[i] < a[parent(i)]) {
            int p = parent(i);
            swap(i, p);
            i = p;
        }
    }

    boolean add(int x) {
        if (n + 1 > a.length) resize();
        a[n++] = x;
        insert(n - 1);
        return true;
    }

    private void heapify() {
        throw new UnsupportedOperationException("TODO: implementar el método heapify");
    }
}

class Semana07_Heap1 {
    static class BinaryHeap {
        private Integer[] a;
        private int n;

        BinaryHeap() {
            a = new Integer[1];
        }

        BinaryHeap(Integer[] values) {
            a = Arrays.copyOf(values, Math.max(1, values.length));
            n = values.length;
            heapify();
        }

        private int left(int i) { return 2 * i + 1; }
        private int right(int i) { return 2 * i + 2; }
        private int parent(int i) { return (i - 1) / 2; }

        private void resize() {
            a = Arrays.copyOf(a, Math.max(1, 2 * n));
        }

        private void swap(int i, int j) {
            int x = a[i];
            a[i] = a[j];
            a[j] = x;
        }


        // TODO(alumno): seleccionar el menor entre i y sus hijos válidos,
        // intercambiar y repetir hasta restaurar el invariante.

        // TODO(alumno): ejecutar trickleDown desde n/2-1 hasta 0. El costo
        // total debe ser O(n), no O(n log n).


        int remove() {
            if (n == 0) throw new NoSuchElementException("el heap está vacío");
            int min = a[0];
            a[0] = a[--n];
            a[n] = null;
            if (n > 0) trickleDown(0);
            if (a.length >= 3 * n) resize();
            return min;
        }

        @Override
        public String toString() {
            return Arrays.toString(Arrays.copyOf(a, n));
        }
    }
}
