public class UnitTable {
    private static class Node {
        final String id;
        Unit unit;
        Node next;
        Node(String id, Unit unit, Node next) { this.id = id; this.unit = unit; this.next = next; }
    }
    private Node[] buckets = new Node[16];
    private int size = 0;
    private int index(String id) { return Math.floorMod(id.hashCode(), buckets.length); }
    public double loadFactor() { return (double) size / buckets.length; }
    public int size() { return size; }
    public void insert(String id, Unit unit) {
        int i = index(id);
        for (Node n = buckets[i]; n != null; n = n.next) {
            if (n.id.equals(id)) { n.unit = unit; return; }
        }
        buckets[i] = new Node(id, unit, buckets[i]);
        size++;
        if (loadFactor() > 0.75) resize();
    }
    public Unit find(String id) {
        for (Node n = buckets[index(id)]; n != null; n = n.next) {
            if (n.id.equals(id)) return n.unit;
        }
        return null;
    }
    public boolean updateStatus(String id, String status) {
        Unit unit = find(id);
        if (unit == null) return false;
        insert(id, new Unit(unit.id(), unit.type(), status, unit.station()));
        return true;
    }
    public boolean remove(String id) {
        int i = index(id);
        Node previous = null;
        for (Node n = buckets[i]; n != null; n = n.next) {
            if (n.id.equals(id)) {
                if (previous == null) buckets[i] = n.next;
                else previous.next = n.next;
                size--;
                return true;
            }
            previous = n;
        }
        return false;
    }
    private void resize() {
        Node[] old = buckets;
        buckets = new Node[old.length * 2];
        // All old keys are already unique. Move each node directly into its new bucket.
        for (Node head : old) {
            Node current = head;
            while (current != null) {
                Node next = current.next;
                int i = index(current.id);
                current.next = buckets[i];
                buckets[i] = current;
                current = next;
            }
        }
    }
}
