import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
public class RoadNetwork {
    private record Edge(int to, double minutes) { }
    private record State(int node, double distance) { }
    private record Search(double[] distance, int[] previous) { }
    public record Route(List<Integer> path, double minutes) {
        public Route { path = List.copyOf(path); }
        public boolean reachable() { return Double.isFinite(minutes); }
    }
    public record Assignment(Unit unit, Route route) { }
    private final ArrayList<ArrayList<Edge>> roads = new ArrayList<>();
    private final ArrayList<ArrayList<Edge>> reverse = new ArrayList<>();
    public RoadNetwork(int nodes) {
        if (nodes <= 0) throw new IllegalArgumentException("Node count must be positive");
        for (int i = 0; i < nodes; i++) { roads.add(new ArrayList<>()); reverse.add(new ArrayList<>()); }
    }
    private void checkNode(int node) {
        if (node < 0 || node >= roads.size()) throw new IllegalArgumentException("Unknown node: " + node);
    }
    public void addRoad(int from, int to, double minutes, boolean oneWay) {
        checkNode(from); checkNode(to);
        if (!Double.isFinite(minutes) || minutes < 0) throw new IllegalArgumentException("Invalid travel time");
        addEdge(from, to, minutes);
        if (!oneWay) addEdge(to, from, minutes);
    }
    private void addEdge(int from, int to, double minutes) {
        roads.get(from).add(new Edge(to, minutes));
        reverse.get(to).add(new Edge(from, minutes));
    }
    private Search dijkstra(int source, ArrayList<ArrayList<Edge>> graph) {
        double[] distance = new double[graph.size()];
        int[] previous = new int[graph.size()];
        Arrays.fill(distance, Double.POSITIVE_INFINITY);
        Arrays.fill(previous, -1);
        distance[source] = 0;
        MinHeap<State> queue = new MinHeap<>(Comparator.comparingDouble(State::distance));
        queue.push(new State(source, 0));
        while (!queue.empty()) {
            State current = queue.pop();
            if (current.distance() > distance[current.node()]) continue;
            for (Edge edge : graph.get(current.node())) {
                double candidate = current.distance() + edge.minutes();
                if (candidate < distance[edge.to()]) {
                    distance[edge.to()] = candidate;
                    previous[edge.to()] = current.node();
                    queue.push(new State(edge.to(), candidate));
                }
            }
        }
        return new Search(distance, previous);
    }
    public Route shortestPath(int source, int destination) {
        checkNode(source); checkNode(destination);
        Search result = dijkstra(source, roads);
        if (!Double.isFinite(result.distance()[destination])) return new Route(List.of(), Double.POSITIVE_INFINITY);
        ArrayList<Integer> path = new ArrayList<>();
        for (int at = destination; at != -1; at = result.previous()[at]) path.add(at);
        Collections.reverse(path);
        return new Route(path, result.distance()[destination]);
    }
    // Search the reversed graph once to get every unit's distance to the incident.
    public Assignment nearestAvailable(int destination, List<Unit> units) {
        checkNode(destination);
        if (units.isEmpty()) return null;
        Search result = dijkstra(destination, reverse);
        Unit best = null;
        double bestTime = Double.POSITIVE_INFINITY;
        for (Unit unit : units) {
            if (!unit.status().equals("available")) continue;
            checkNode(unit.station());
            double time = result.distance()[unit.station()];
            if (!Double.isFinite(time)) continue;
            if (best == null || time < bestTime || (time == bestTime && unit.id().compareTo(best.id()) < 0)) {
                best = unit; bestTime = time;
            }
        }
        if (best == null) return null;
        ArrayList<Integer> path = new ArrayList<>();
        for (int at = best.station(); at != -1; at = result.previous()[at]) path.add(at);
        return new Assignment(best, new Route(path, bestTime));
    }
}
