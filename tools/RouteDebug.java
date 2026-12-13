public class RouteDebug {
    public static void main(String[] args) {
        RoadNetwork network = new RoadNetwork(2);
        network.addRoad(0, 1, 1, true);
        RoadNetwork.Route route = network.shortestPath(0, 1);
        System.out.println("Before: " + route.path());
        try { route.path().clear(); }
        catch (UnsupportedOperationException e) { System.out.println("Mutation rejected"); }
        System.out.println("After: " + route.path() + " / " + route.minutes());
    }
}
