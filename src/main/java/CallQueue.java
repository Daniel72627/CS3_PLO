import java.util.Comparator;
public class CallQueue {
    // Sequence number keeps FIFO order when timestamps are identical.
    private record Entry(Call call, long sequence) { }
    private long nextSequence = 0;
    private final MinHeap<Entry> heap = new MinHeap<>(
        Comparator.<Entry>comparingInt(e -> e.call().severity()).reversed()
            .thenComparing(e -> e.call().arrival()).thenComparingLong(Entry::sequence));
    public void push(Call call) { heap.push(new Entry(call, nextSequence++)); }
    public Call pop() { Entry e = heap.pop(); return e == null ? null : e.call(); }
    public Call peek() { Entry e = heap.peek(); return e == null ? null : e.call(); }
    public int size() { return heap.size(); }
    public boolean empty() { return heap.empty(); }
}
