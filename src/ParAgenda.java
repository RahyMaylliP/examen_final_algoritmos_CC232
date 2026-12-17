/**
 * ParAgenda (S07 — Cola de prioridad min-heap)
 *
 * Origen: clase base del repositorio kapumota/CC-232-Java (semana 7:
 * montículo binario mínimo con operaciones de inserción, extracción
 * y heapify).
 * Modificaciones: se adaptó al dominio UPGMA para gestionar pares
 * candidatos de fusión con invalidación perezosa (takeMinimum descarta
 * pares obsoletos). Se añadieron getters de métricas: getCompar(),
 * getDiscartObsolete(), getMaxHeapSize().
 */
import java.util.NoSuchElementException;
import java.util.Objects;

public class ParAgenda {
    public record ParCandidato(int leftId, int rightId, double distance)
        implements Comparable<ParCandidato>{

        public ParCandidato{
            if (leftId<0 || rightId<0 || leftId==rightId) {
                throw new IllegalArgumentException("Par inválido: ("+leftId+", "+rightId+")");
            }
            if (Double.isNaN(distance) || distance<0.0) {
                throw new IllegalArgumentException("Distancia invalida: "+distance);
            }
            if (leftId>rightId) {
                int tmp=leftId;
                leftId=rightId;
                rightId=tmp;
            }
        }

        @Override
        public int compareTo(ParCandidato other){
            int distComp=Double.compare(this.distance, other.distance);
            if (distComp!=0) return distComp;

            int leftComp=Integer.compare(this.leftId, other.leftId);
            if (leftComp!=0) return leftComp;

            return Integer.compare(this.rightId, other.rightId);
        }
    }

    private ParCandidato[] heap;
    private int size;

    private long compar;
    private long discartObsolete;
    private int maxHeapSize;

    public int size(){ return size;}
    public boolean isEmpty(){ return size==0;}

    public long getCompar() { return compar; }
    public long getDiscartObsolete() { return discartObsolete; }
    public int getMaxHeapSize() { return maxHeapSize; }

    public void checkHeapInvariant(){
        for (int i = 1; i < size; i++) {
            int parent=(i-1)>>>1;
            assert heap[parent].compareTo(heap[i])<=0:"invariante de min-heap violado (i = "+i+")";
        }
    }

    public ParCandidato extractMin() {
        if (size == 0) {
            throw new NoSuchElementException("La agenda de pares está vacía");
        }
        ParCandidato min = heap[0];
        size--;
        if (size > 0) {
            heap[0] = heap[size];
            heap[size] = null;
            trickleDown(0);
        } else {
            heap[0] = null;
        }
        if (heap.length >= 4 * Math.max(1, size) && heap.length > 16) {
            resize();
        }
        return min;
    }

    public ParCandidato takeMinimum(boolean[] active) {
        Objects.requireNonNull(active, "El arreglo de estado activo no puede ser nulo");
        while (size > 0) {
            ParCandidato top = extractMin();
            if (isValid(top, active)) {
                return top;
            }
            discartObsolete++;
        }
        throw new NoSuchElementException("No quedan pares activos válidos en la agenda");
    }

    public ParAgenda(int n){
        if (n<1) {
            throw new IllegalArgumentException("Capacidad inicial invalida: "+n);
        }
        this.heap=new ParCandidato[n];
        this.size=0;
    }

    public static ParAgenda heapify(ParCandidato[] initialPar) {
        Objects.requireNonNull(initialPar,"El arreglo no puede ser null");
        int m=initialPar.length;
        ParAgenda agenda=new ParAgenda(Math.max(1, m));

        for (int i = 0; i < m; i++) {
            agenda.heap[i]=Objects.requireNonNull(initialPar[i],"Candidato nulo i = "+i);
        }
        agenda.size=m;
        agenda.maxHeapSize=m;

        for (int i = (m/2)-1; i >= 0; i--) agenda.trickleDown(i);

        agenda.checkHeapInvariant();
        return agenda;
    }

    public void trickleDown(int i) {
        int current=i;
        ParCandidato item=heap[current];
        int mid=size>>>1;

        while (current<mid) {
            int left=(current<<1)+1;
            int right=left+1;
            int small=left;

            if (right<size && compare(heap[right], heap[left])<0) {
                small=right;
            }
            if (compare(heap[small], item)<0) {
                heap[current]=heap[small];
                current=small;
            }
            else break;
        }
        heap[current]=item;
    }

    private void resize(){
        ParCandidato[] b=new ParCandidato[Math.max(1, size*2)];
        for (int i = 0; i < size; i++) b[i]=heap[i];

        heap=b;
    }

    private int compare(ParCandidato a, ParCandidato b){
        compar++;
        return a.compareTo(b);
    }

    private boolean isValid(ParCandidato par, boolean[] active){
        boolean leftComp=par.leftId()<active.length;
        boolean rightComp=par.rightId()<active.length;
        boolean leftActive=active[par.leftId()];
        boolean rightActive=active[par.rightId()];

        return leftComp && rightComp && leftActive && rightActive;
    }

    private void bubbleUp(int i) {
        int current=i;
        ParCandidato item=heap[current];
        while (current>0) {
            int parent=(current-1)>>>1;
            if (compare(item, heap[parent])<0) {
                heap[current]=heap[parent];
                current=parent;
            }
            else break;
        }
        heap[current]=item;
    }

    public void insert(ParCandidato x) {
        if (size==heap.length) resize();
        heap[size]=x;
        size++;

        if (size>maxHeapSize) maxHeapSize=size;
        bubbleUp(size-1);
    }

    public ParCandidato peek(){
        if (size==0) {
            throw new NoSuchElementException("La agenda esta vacia");
        }
        return heap[0];
    }

    public static void main(String[] args) {
        System.out.println("=== Prueba: ParAgenda ===");

        ParCandidato[] inicial = {
            new ParCandidato(0, 1, 0.5),
            new ParCandidato(2, 3, 0.2),
            new ParCandidato(0, 2, 0.8),
            new ParCandidato(1, 3, 0.2)
        };

        ParAgenda agendaHeapify = ParAgenda.heapify(inicial.clone());
        System.out.println("heapify: size=" + agendaHeapify.size()
                + " compar=" + agendaHeapify.getCompar()
                + " maxHeap=" + agendaHeapify.getMaxHeapSize());
        agendaHeapify.checkHeapInvariant();
        System.out.println("heapify invariante: OK");

        ParAgenda agendaInsert = new ParAgenda(inicial.length);
        for (ParCandidato c : inicial) {
            agendaInsert.insert(c);
        }
        System.out.println("inserciones: size=" + agendaInsert.size()
                + " compar=" + agendaInsert.getCompar()
                + " maxHeap=" + agendaInsert.getMaxHeapSize());
        agendaInsert.checkHeapInvariant();
        System.out.println("inserciones invariante: OK");

        System.out.println("compar heapify vs insert: "
                + agendaHeapify.getCompar() + " vs " + agendaInsert.getCompar());
        System.out.println("maxHeap heapify vs insert: "
                + agendaHeapify.getMaxHeapSize() + " vs " + agendaInsert.getMaxHeapSize());

        boolean[] active = {true, true, true, true};
        ParCandidato min = agendaHeapify.takeMinimum(active);
        System.out.println("minimo extraido: (" + min.leftId() + "," + min.rightId()
            + ") dist=" + min.distance() + " (esperado: (2,3) dist=0.2)");
        System.out.println("obsoletos descartados: " + agendaHeapify.getDiscartObsolete());

        agendaHeapify.insert(new ParCandidato(4, 5, 0.1));
        System.out.println("tras insert size: " + agendaHeapify.size() + " (esperado: 4)");
        System.out.println("isEmpty: " + agendaHeapify.isEmpty() + " (esperado: false)");
    }
}
