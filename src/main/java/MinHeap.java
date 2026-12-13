import java.util.ArrayList;
import java.util.Comparator;

class MinHeap<T> {
    private final ArrayList<T> items = new ArrayList<>();
    private final Comparator<T> order;
    MinHeap(Comparator<T> order) { this.order = order; }
    int size() { return items.size(); }
    boolean empty() { return items.isEmpty(); }
    T peek() { return empty() ? null : items.get(0); }
    void push(T item) {
        items.add(item);
        int i = items.size() - 1;
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (order.compare(items.get(i), items.get(parent)) >= 0) break;
            swap(i, parent);
            i = parent;
        }
    }
    T pop() {
        if (empty()) return null;
        T result = items.get(0);
        T last = items.remove(items.size() - 1);
        if (empty()) return result;
        items.set(0, last);
        int i = 0;
        while (2 * i + 1 < items.size()) {
            int child = 2 * i + 1;
            int right = child + 1;
            if (right < items.size() && order.compare(items.get(right), items.get(child)) < 0) child = right;
            if (order.compare(items.get(i), items.get(child)) <= 0) break;
            swap(i, child);
            i = child;
        }
        return result;
    }
    private void swap(int a, int b) {
        T temp = items.get(a);
        items.set(a, items.get(b));
        items.set(b, temp);
    }
}
