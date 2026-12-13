import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
class RoadNetworkTest {
    @Test void oneWayNotBackward() { RoadNetwork g = new RoadNetwork(2); g.addRoad(0, 1, 3, true); assertEquals(3.0, g.shortestPath(0, 1).minutes(), 0.0001); assertFalse(g.shortestPath(1, 0).reachable()); }
    @Test void unreachableNode() { RoadNetwork g = new RoadNetwork(3); g.addRoad(0, 1, 2, false); assertFalse(g.shortestPath(0, 2).reachable()); assertTrue(g.shortestPath(0, 2).path().isEmpty()); }
    @Test void sameNode() { RoadNetwork g = new RoadNetwork(2); assertEquals(List.of(1), g.shortestPath(1, 1).path()); assertEquals(0.0, g.shortestPath(1, 1).minutes(), 0.0001); }
    @Test void sixNodeGraph() { RoadNetwork g = new RoadNetwork(6); g.addRoad(0, 1, 2, false); g.addRoad(1, 2, 2, false); g.addRoad(0, 3, 9, false); g.addRoad(2, 3, 1, true); g.addRoad(3, 4, 2, false); g.addRoad(4, 5, 1, false); g.addRoad(0, 5, 20, false); assertEquals(List.of(0, 1, 2, 3, 4, 5), g.shortestPath(0, 5).path()); assertEquals(8.0, g.shortestPath(0, 5).minutes(), 0.0001); }
    @Test void nearestUnitRespectsDirection() { RoadNetwork g = new RoadNetwork(4); g.addRoad(0, 1, 1, true); g.addRoad(2, 0, 3, true); g.addRoad(3, 0, 2, true); Unit a = new Unit("A", "ambulance", "available", 1); Unit b = new Unit("B", "ambulance", "available", 2); Unit c = new Unit("C", "ambulance", "on scene", 3); RoadNetwork.Assignment result = g.nearestAvailable(0, List.of(a, b, c)); assertEquals(b, result.unit()); assertEquals(List.of(2, 0), result.route().path()); assertEquals(3.0, result.route().minutes(), 0.0001); }
    @Test void noAvailableUnit() { RoadNetwork g = new RoadNetwork(2); assertNull(g.nearestAvailable(1, List.of())); assertNull(g.nearestAvailable(1, List.of(new Unit("A", "ambulance", "available", 0)))); }
    @Test void rejectsBadRoads() { RoadNetwork g = new RoadNetwork(2); assertThrows(IllegalArgumentException.class, () -> g.addRoad(0, 1, -1, false)); assertThrows(IllegalArgumentException.class, () -> g.shortestPath(0, 2)); }
    @Test void equalDistanceUsesUnitId() {
        RoadNetwork g = new RoadNetwork(3);
        g.addRoad(0, 2, 4, true); g.addRoad(1, 2, 4, true);
        Unit a = new Unit("A", "ambulance", "available", 0);
        Unit b = new Unit("B", "ambulance", "available", 1);
        assertEquals(a, g.nearestAvailable(2, List.of(b, a)).unit());
    }
    @Test void zeroWeightAndImprovedDistance() {
        RoadNetwork g = new RoadNetwork(3);
        g.addRoad(0, 2, 10, true); g.addRoad(0, 1, 0, true); g.addRoad(1, 2, 1, true);
        assertEquals(List.of(0, 1, 2), g.shortestPath(0, 2).path());
        assertEquals(1.0, g.shortestPath(0, 2).minutes(), 0.0001);
        assertThrows(IllegalArgumentException.class, () -> new RoadNetwork(0));
    }
    @Test void routePathCannotBeModified() {
        RoadNetwork g = new RoadNetwork(2);
        g.addRoad(0, 1, 1, true);
        RoadNetwork.Route route = g.shortestPath(0, 1);
        assertThrows(UnsupportedOperationException.class, () -> route.path().clear());
        assertEquals(List.of(0, 1), route.path());
    }
}
