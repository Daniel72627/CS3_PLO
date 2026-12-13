import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;
public class Benchmark {
    private static final int QUERIES = 1000;
    private static volatile long checksum;
    private static long hashTime(UnitTable table, String[] queries) {
        long total = 0, start = System.nanoTime();
        for (String id : queries) total += table.find(id).station();
        long end = System.nanoTime(); checksum = total; return end - start;
    }
    private static long listTime(ArrayList<Unit> units, String[] queries) {
        long total = 0, start = System.nanoTime();
        for (String id : queries) for (Unit unit : units) {
            if (unit.id().equals(id)) { total += unit.station(); break; }
        }
        long end = System.nanoTime(); checksum = total; return end - start;
    }
    public static void main(String[] args) {
        System.out.println("n,queries,hash_median_ns,list_median_ns");
        for (int n : new int[]{1000, 10000, 100000}) {
            UnitTable table = new UnitTable(); ArrayList<Unit> list = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                Unit u = new Unit("UNIT-" + i, "ambulance", "available", i);
                table.insert(u.id(), u); list.add(u);
            }
            Random random = new Random(42); String[] queries = new String[QUERIES];
            for (int i = 0; i < QUERIES; i++) queries[i] = "UNIT-" + random.nextInt(n);
            for (int i = 0; i < 3; i++) { hashTime(table, queries); listTime(list, queries); }
            long[] hash = new long[5], linear = new long[5];
            for (int i = 0; i < 5; i++) {
                if (i % 2 == 0) { hash[i] = hashTime(table, queries); linear[i] = listTime(list, queries); }
                else { linear[i] = listTime(list, queries); hash[i] = hashTime(table, queries); }
            }
            Arrays.sort(hash); Arrays.sort(linear);
            System.out.printf(Locale.US, "%d,%d,%d,%d%n", n, QUERIES, hash[2], linear[2]);
        }
        if (checksum < 0) throw new IllegalStateException("Invalid checksum");
    }
}
