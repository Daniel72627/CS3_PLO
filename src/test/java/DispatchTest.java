import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

class DispatchTest {
    private record Output(String text, String errors) { }

    private Output run(String... args) {
        PrintStream oldOut = System.out;
        PrintStream oldErr = System.err;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        try (PrintStream captureOut = new PrintStream(out, true, StandardCharsets.UTF_8);
             PrintStream captureErr = new PrintStream(err, true, StandardCharsets.UTF_8)) {
            System.setOut(captureOut);
            System.setErr(captureErr);
            Dispatch.main(args);
        } finally {
            System.setOut(oldOut);
            System.setErr(oldErr);
        }
        return new Output(out.toString(StandardCharsets.UTF_8), err.toString(StandardCharsets.UTF_8));
    }

    @Test void knownDispatchOutput() throws Exception {
        Output result = run("data/local_check/calls.csv", "data/local_check/units.csv", "data/local_check/roads.csv", "4");
        assertEquals(Files.readString(Path.of("data/local_check/expected.txt")).replace("\r\n", "\n"), result.text().replace("\r\n", "\n"));
        assertEquals("", result.errors());
    }

    @Test void missingFileHasReadableError() throws Exception {
        Path dir = Files.createTempDirectory("dispatch-test");
        try {
            Output result = run("data/calls.csv", "data/units.csv", dir.resolve("missing.csv").toString(), "500");
            assertTrue(result.errors().contains("Dispatch error:"));
            assertFalse(result.errors().contains("Exception in thread"));
        } finally { Files.delete(dir); }
    }

    @Test void invalidArguments() {
        assertTrue(run("one").errors().contains("Usage:"));
        assertTrue(run("a", "b", "c", "0").errors().contains("positive"));
        assertTrue(run("a", "b", "c", "invalid").errors().contains("Dispatch error:"));
    }

    @Test void badRowsAreSkipped() throws Exception {
        Path dir = Files.createTempDirectory("dispatch-test");
        try {
            Path roads = dir.resolve("roads.csv");
            Path units = dir.resolve("units.csv");
            Path calls = dir.resolve("calls.csv");
            Files.writeString(roads, "from_node,to_node,minutes,one_way\n0,1,2,Y\n0,1,2,X\n0,3,1,Y\n0,1,NaN,Y\n");
            Files.writeString(units, "unit_id,type,status,station_node\nA,ambulance,available,0\nA,ambulance,available,0\nB,ambulance,bad,0\nC,ambulance,available,\n");
            Files.writeString(calls, "call_id,arrival_time,severity,location_node\nC1,2026-01-01 08:00:00,5,1\nC2,2026-01-01 08:00:01,1,1\nC3,2026-01-01 08:00:02,9,1\nC4,bad,1,1\nbad,row\n");
            Output result = run(calls.toString(), units.toString(), roads.toString(), "2");
            assertTrue(result.text().contains("C1 | A | [0, 1] | 2.00 minutes"));
            assertTrue(result.text().contains("C2 | No reachable available unit"));
            assertEquals(9L, result.errors().lines().filter(line -> line.contains("skipped:")).count());
        } finally {
            try (var paths = Files.list(dir)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
            Files.delete(dir);
        }
    }

    @Test void invalidHeader() throws Exception {
        Path file = Files.createTempFile("dispatch-header", ".csv");
        try {
            Files.writeString(file, "wrong,header\n");
            assertTrue(run("data/calls.csv", "data/units.csv", file.toString(), "500").errors().contains("invalid header"));
        } finally { Files.delete(file); }
    }
}
