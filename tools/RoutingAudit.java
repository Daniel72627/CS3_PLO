import java.nio.file.*;
import java.util.*;
public class RoutingAudit {
  public static void main(String[] args) throws Exception {
    RoadNetwork g = new RoadNetwork(500);
    for (String row : Files.readAllLines(Path.of("data/roads.csv")).subList(1,1401)) {
      String[] a=row.split(","); g.addRoad(Integer.parseInt(a[0]),Integer.parseInt(a[1]),Double.parseDouble(a[2]),a[3].equals("Y"));
    }
    Random r=new Random(42); int[] s=new int[1000], t=new int[1000]; for(int i=0;i<s.length;i++){s[i]=r.nextInt(500);t[i]=r.nextInt(500);}
    for(int i=0;i<200;i++)g.shortestPath(s[i],t[i]);
    long[] ns=new long[1000]; for(int i=0;i<ns.length;i++){long start=System.nanoTime();g.shortestPath(s[i],t[i]);ns[i]=System.nanoTime()-start;}
    Arrays.sort(ns); System.out.printf("Routing 1000 samples: median %.3f ms, p95 %.3f ms, max %.3f ms%n",ns[500]/1e6,ns[950]/1e6,ns[999]/1e6);
  }
}
