import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Random;
class CallQueueTest {
    private Call call(int id, int severity, int seconds) {
        return new Call("C" + id, LocalDateTime.of(2026, 1, 1, 8, 0).plusSeconds(seconds), severity, 0);
    }
    @Test void emptyQueue() { CallQueue q = new CallQueue(); assertNull(q.pop()); assertNull(q.peek()); assertTrue(q.empty()); }
    @Test void severityFirst() { CallQueue q = new CallQueue(); q.push(call(1, 1, 0)); q.push(call(2, 5, 10)); assertEquals("C2", q.pop().id()); }
    @Test void earlierArrivalFirst() { CallQueue q = new CallQueue(); q.push(call(1, 3, 10)); q.push(call(2, 3, 5)); assertEquals("C2", q.pop().id()); }
    @Test void exactTieIsFifo() { CallQueue q = new CallQueue(); q.push(call(1, 3, 5)); q.push(call(2, 3, 5)); assertEquals("C1", q.pop().id()); }
    @Test void peekDoesNotRemove() { CallQueue q = new CallQueue(); Call c = call(1, 2, 0); q.push(c); assertEquals(c, q.peek()); assertEquals(1, q.size()); assertEquals(c, q.pop()); assertTrue(q.empty()); }
    @Test void tenThousandRandomCalls() {
        CallQueue q = new CallQueue(); ArrayList<Call> expected = new ArrayList<>(); Random r = new Random(42);
        for (int i = 0; i < 10000; i++) { Call c = call(i, 1 + r.nextInt(5), r.nextInt(10000)); expected.add(c); q.push(c); }
        expected.sort(Comparator.comparingInt(Call::severity).reversed().thenComparing(Call::arrival));
        for (Call c : expected) assertEquals(c, q.pop());
        assertTrue(q.empty());
    }
}
