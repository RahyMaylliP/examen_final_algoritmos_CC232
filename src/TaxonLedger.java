import java.util.Arrays;
import java.util.Objects;

public class TaxonLedger {
    public record TaxonEntry(int id, String label, String sequence) {
        public TaxonEntry {
            if (id < 0) {
                throw new IllegalArgumentException(
                    "El id no puede ser negativo: " + id
                );
            }
            if (label == null || label.isBlank()) {
                throw new IllegalArgumentException(
                    "la etiqueta no puede ser null o estar vacía"
                );
            }
        }

        public boolean isLeaf() {
            return sequence != null;
        }
    }

    private TaxonEntry[] A;
    private int n;

    public TaxonLedger() {
        this.A = new TaxonEntry[1];
        this.n = 0;
    }

    public TaxonLedger(int initialCapacity) {
        if (initialCapacity < 1) {
            throw new IllegalArgumentException(
                "Capacidad inicial inválida: " + initialCapacity
            );
        }
        this.A = new TaxonEntry[initialCapacity];
        this.n = 0;
    }

    public int size() {
        return n;
    }

    public int length() {
        return A.length;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    private void checkElementIndex(int i) {
        if (i < 0 || i >= n) {
            throw new IndexOutOfBoundsException(
                "índice=" + i + ", tamaño=" + n
            );
        }
    }

    private void checkPositionIndex(int i) {
        if (i < 0 || i > n) {
            throw new IndexOutOfBoundsException(
                "posición=" + i + ", tamaño=" + n
            );
        }
    }

    private void checkInvariant() {
        assert n >= 0 && n <= A.length : "Invariante violado: n=" + n + ", cap= " + A.length;
    }

    public TaxonEntry get(int i) {
        checkElementIndex(i);
        return A[i];
    }

    public TaxonEntry set(int i, TaxonEntry x) {
        Objects.requireNonNull(x, "El registro no puede ser nulo");
        checkElementIndex(i);
        TaxonEntry old = A[i];
        A[i] = x;
        return old;
    }

    private void resize() {
        TaxonEntry[] b = new TaxonEntry[Math.max(1, 2 * n)];
        for (int i = 0; i < n; i++) {
            b[i] = A[i];
        }
        A = b;
        checkInvariant();
    }

    public void add(int i, TaxonEntry x) {
        Objects.requireNonNull(x, "El registro no puede ser nulo");
        checkPositionIndex(i);
        if (n + 1 > A.length) {
            resize();
        }
        for (int j = n; j > i; j--) {
            A[j] = A[j - 1];
        }
        A[i] = x;
        n++;
    }

    public boolean add(TaxonEntry x) {
        add(n, x);
        return true;
    }

    public TaxonEntry appendTaxon(String label, String sequence) {
        if (sequence == null || sequence.isEmpty()) {
            throw new IllegalArgumentException(
                "La secuencia no puede ser null o estar vacia"
            );
        }
        if (
            n > 0 &&
            A[0].isLeaf() &&
            A[0].sequence().length() != sequence.length()
        ) {
            throw new IllegalArgumentException("Longitud de la secuencia no coincide:" +
                                             "\nesperada = " + A[0] +
                                             "\nrecibida = " +sequence.length());
        }
        TaxonEntry entry = new TaxonEntry(n, label, sequence);
        add(entry);
        return entry;
    }

    public TaxonEntry registerMerge(String label) {
        TaxonEntry merged = new TaxonEntry(n, label, null);
        add(merged);
        return merged;
    }

    public TaxonEntry remove(int i) {
        checkElementIndex(i);

        TaxonEntry old = A[i];
        for (int j = i; j < n - i; j++) {
            A[j] = A[j + 1];
        }
        n--;
        if (A.length >= 3 * n) {
            resize();
        }
        checkInvariant();
        return old;
    }

    public int indexOfByLabel(String label) {
        for (int i = 0; i < n; i++) {
            if (Objects.equals(A[i].label(), label)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public String toString() {
        return Arrays.toString(Arrays.copyOf(A, n));
    }
}
