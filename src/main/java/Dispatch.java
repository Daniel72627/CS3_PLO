import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
public class Dispatch {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss")
        .withResolverStyle(java.time.format.ResolverStyle.STRICT);
    private static final List<String> STATUSES = List.of("available", "en route", "on scene", "out of service");
    @FunctionalInterface
    private interface RowReader { void read(String[] row); }
    private static void load(Path file, String header, RowReader action) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            if (!header.equals(reader.readLine())) throw new IOException(file + ": invalid header");
            String line;
            int number = 1;
            while ((line = reader.readLine()) != null) {
                number++;
                try {
                    String[] row = line.split(",", -1);
                    if (row.length != 4) throw new IllegalArgumentException("expected four fields");
                    for (int i = 0; i < row.length; i++) {
                        row[i] = row[i].trim();
                        if (row[i].isEmpty()) throw new IllegalArgumentException("empty field");
                    }
                    action.read(row);
                } catch (RuntimeException e) {
                    System.err.println(file + ": row " + number + " skipped: " + e.getMessage());
                }
            }
        }
    }
    private static int node(String value, int nodes) {
        int n = Integer.parseInt(value);
        if (n < 0 || n >= nodes) throw new IllegalArgumentException("unknown node: " + n);
        return n;
    }
    public static void run(Path callFile, Path unitFile, Path roadFile, int nodes) throws IOException {
        CallQueue calls = new CallQueue();
        UnitTable table = new UnitTable();
        ArrayList<Unit> available = new ArrayList<>();
        RoadNetwork roads = new RoadNetwork(nodes);
        load(roadFile, "from_node,to_node,minutes,one_way", r -> {
            if (!r[3].equals("Y") && !r[3].equals("N")) throw new IllegalArgumentException("one_way must be Y or N");
            roads.addRoad(node(r[0], nodes), node(r[1], nodes), Double.parseDouble(r[2]), r[3].equals("Y"));
        });
        load(unitFile, "unit_id,type,status,station_node", r -> {
            if (!STATUSES.contains(r[2])) throw new IllegalArgumentException("invalid status");
            if (table.find(r[0]) != null) throw new IllegalArgumentException("duplicate unit ID");
            Unit u = new Unit(r[0], r[1], r[2], node(r[3], nodes));
            table.insert(u.id(), u);
            if (u.status().equals("available")) available.add(u);
        });
        load(callFile, "call_id,arrival_time,severity,location_node", r -> {
            int severity = Integer.parseInt(r[2]);
            if (severity < 1 || severity > 5) throw new IllegalArgumentException("severity must be 1-5");
            calls.push(new Call(r[0], LocalDateTime.parse(r[1], TIME), severity, node(r[3], nodes)));
        });
        while (!calls.empty()) {
            Call call = calls.pop();
            RoadNetwork.Assignment assignment = roads.nearestAvailable(call.location(), available);
            if (assignment == null) { System.out.println(call.id() + " | No reachable available unit"); continue; }
            Unit unit = assignment.unit();
            if (!table.updateStatus(unit.id(), "en route")) { System.err.println("Unknown unit ID: " + unit.id()); continue; }
            available.remove(unit);
            System.out.printf(Locale.US, "%s | %s | %s | %.2f minutes%n", call.id(), unit.id(), assignment.route().path(), assignment.route().minutes());
        }
    }
    public static void main(String[] args) {
        if (args.length != 0 && args.length != 3 && args.length != 4) {
            System.err.println("Usage: java Dispatch [calls.csv units.csv roads.csv [nodeCount]]"); return;
        }
        try {
            int nodes = args.length == 4 ? Integer.parseInt(args[3]) : 500;
            if (nodes <= 0) throw new IllegalArgumentException("nodeCount must be positive");
            run(Path.of(args.length == 0 ? "data/calls.csv" : args[0]), Path.of(args.length == 0 ? "data/units.csv" : args[1]), Path.of(args.length == 0 ? "data/roads.csv" : args[2]), nodes);
        } catch (IOException | IllegalArgumentException e) { System.err.println("Dispatch error: " + e.getMessage()); }
    }
}
