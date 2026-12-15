public class MergeJournal {

    public static class SLList {

        private Node head;
        private Node tail;
        private int size;

        private static class Node {

            int mergeId;
            String label;
            Node next;

            Node(int mergeId, String label) {
                this.mergeId = mergeId;
                this.label = label;
            }
        }

        public void addLast(int mergeId, String label) {
            Node n = new Node(mergeId, label);
            if (tail == null) {
                head = tail = n;
            } else {
                tail.next = n;
                tail = n;
            }
            size++;
        }

        public void dropTrialMerge(int mergeId) {
            Node curr = head;
            Node prev = null;
            while (curr != null) {
                if (curr.mergeId == mergeId) {
                    if (prev == null) {
                        head = curr.next;
                        if (head == null) tail = null;
                    } else {
                        prev.next = curr.next;
                        if (curr.next == null) tail = prev;
                    }
                    size--;
                    return;
                }
                prev = curr;
                curr = curr.next;
            }
        }

        public int size() {
            return size;
        }

        public int headId() {
            return head == null ? -1 : head.mergeId;
        }

        public int tailId() {
            return tail == null ? -1 : tail.mergeId;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            Node curr = head;
            while (curr != null) {
                sb.append(curr.mergeId).append(":").append(curr.label);
                if (curr.next != null) sb.append(" -> ");
                curr = curr.next;
            }
            sb.append("]");
            return sb.toString();
        }
    }

    public static class DLList {

        private final Node sentinel;
        private int size;

        private static class Node {

            int mergeId;
            String label;
            Node prev, next;

            Node(int mergeId, String label) {
                this.mergeId = mergeId;
                this.label = label;
            }
        }

        public DLList() {
            sentinel = new Node(-1, "sentinel");
            sentinel.prev = sentinel;
            sentinel.next = sentinel;
        }

        public void addLast(int mergeId, String label) {
            Node n = new Node(mergeId, label);
            Node last = sentinel.prev;
            last.next = n;
            n.prev = last;
            n.next = sentinel;
            sentinel.prev = n;
            size++;
        }

        public void dropTrialMerge(int mergeId) {
            Node curr = sentinel.next;
            while (curr != sentinel) {
                if (curr.mergeId == mergeId) {
                    curr.prev.next = curr.next;
                    curr.next.prev = curr.prev;
                    size--;
                    return;
                }
                curr = curr.next;
            }
        }

        public int size() {
            return size;
        }

        public int headId() {
            return sentinel.next == sentinel ? -1 : sentinel.next.mergeId;
        }

        public int tailId() {
            return sentinel.prev == sentinel ? -1 : sentinel.prev.mergeId;
        }

        public boolean checkInvariant() {
            if (sentinel.next == null || sentinel.prev == null) return false;
            if (sentinel.next.prev != sentinel) return false;
            if (sentinel.prev.next != sentinel) return false;

            Node curr = sentinel.next;
            while (curr != sentinel) {
                if (curr.prev == null || curr.next == null) return false;
                if (curr.prev.next != curr) return false;
                if (curr.next.prev != curr) return false;
                curr = curr.next;
            }
            return true;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            Node curr = sentinel.next;
            while (curr != sentinel) {
                sb.append(curr.mergeId).append(":").append(curr.label);
                if (curr.next != sentinel) sb.append(" <-> ");
                curr = curr.next;
            }
            sb.append("]");
            return sb.toString();
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Prueba S02: MergeJournal ===");

        SLList sl = new SLList();
        sl.addLast(10, "fusion(A,B)");
        sl.addLast(20, "fusion(C,D)");
        sl.addLast(30, "fusion(E,F)");
        sl.addLast(40, "fusion(G,H)");
        System.out.println(
            "SLList antes:    " +
                sl +
                " (head=" +
                sl.headId() +
                ", tail=" +
                sl.tailId() +
                ", size=" +
                sl.size() +
                ")"
        );
        sl.dropTrialMerge(20);
        System.out.println(
            "SLList tras drop(20): " +
                sl +
                " (head=" +
                sl.headId() +
                ", tail=" +
                sl.tailId() +
                ", size=" +
                sl.size() +
                ")"
        );
        boolean slOrderOk =
            sl.headId() == 10 && sl.tailId() == 40 && sl.size() == 3;
        System.out.println(
            "SLList orden conservado: " + (slOrderOk ? "PASS" : "FAIL")
        );

        DLList dl = new DLList();
        dl.addLast(10, "fusion(A,B)");
        dl.addLast(20, "fusion(C,D)");
        dl.addLast(30, "fusion(E,F)");
        dl.addLast(40, "fusion(G,H)");
        System.out.println(
            "DLList antes:    " +
                dl +
                " (head=" +
                dl.headId() +
                ", tail=" +
                dl.tailId() +
                ", size=" +
                dl.size() +
                ", invariant=" +
                dl.checkInvariant() +
                ")"
        );
        dl.dropTrialMerge(30);
        System.out.println(
            "DLList tras drop(30): " +
                dl +
                " (head=" +
                dl.headId() +
                ", tail=" +
                dl.tailId() +
                ", size=" +
                dl.size() +
                ", invariant=" +
                dl.checkInvariant() +
                ")"
        );
        boolean dlOrderOk =
            dl.headId() == 10 &&
            dl.tailId() == 40 &&
            dl.size() == 3 &&
            dl.checkInvariant();
        System.out.println(
            "DLList orden + reciprocidad: " + (dlOrderOk ? "PASS" : "FAIL")
        );

        DLList dl2 = new DLList();
        dl2.addLast(1, "x");
        dl2.addLast(2, "y");
        dl2.dropTrialMerge(1);
        dl2.dropTrialMerge(2);
        System.out.println(
            "DLList vaciado: size=" +
                dl2.size() +
                " head=" +
                dl2.headId() +
                " tail=" +
                dl2.tailId() +
                " invariant=" +
                dl2.checkInvariant() +
                " -> " +
                (dl2.size() == 0 &&
                dl2.headId() == -1 &&
                dl2.tailId() == -1 &&
                dl2.checkInvariant()
                    ? "PASS"
                    : "FAIL")
        );
    }
}
