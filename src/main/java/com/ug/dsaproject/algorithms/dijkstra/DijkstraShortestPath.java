package com.ug.dsaproject.algorithms.dijkstra;

import com.ug.dsaproject.datastructures.graph.CampusGraph;
import com.ug.dsaproject.datastructures.stack.RouteStack;
import com.ug.dsaproject.model.Location;

import java.util.*;

/**
 * OWNERS: Darko Papa Yaw Nyantakyi & Anna Khadija Saaka
 * ROLE: Graph + Dijkstra — shortest route between locations
 *
 * Split suggestion: one of you implements the core algorithm below, the
 * other builds path reconstruction (using Marie-Anne's RouteStack to
 * backtrack from destination to source) and the trace table output. Swap
 * roles on a second scenario run so you both can defend the algorithm.
 *
 * Your derived parameters (route_penalty_factor from team_parameters.csv)
 * can be applied as an extra multiplier on top of Road.getEffectiveWeight()
 * if you want each of your runs to be distinguishable in the trace table.
 *
 * Do NOT use a library priority queue if your rubric requires a custom one —
 * check with Vical, since her UrgentRequestHeap could potentially be reused
 * here (confirm with your instructor whether that's allowed or whether this
 * needs an independent implementation).
 */
public class DijkstraShortestPath {

    public class Custminheap{
        public static class DijikstraNode{
        private final String locationId;
        private final double distance;


        public DijikstraNode(String locationId,double distance){
            this.locationId=locationId;
            this.distance=distance;
    }
        
        public String getlocationId(){
            return locationId;
        }
        public double getdistance(){
            return distance;
        }
    }
    
    private DijikstraNode[] heap;
    private int size;
    public Custminheap(int capacity){
       heap =new DijikstraNode[capacity];
       size=0;
    }
    public void insert(DijikstraNode node){
        if(size>=heap.length){
            int newCapacity=(heap.length==0)? 10:heap.length*2;
            DijikstraNode[] newheap = new DijikstraNode[newCapacity];
            heap=newheap;
        }
        heap[size]=node;
        int current=size;
        size++;

        while (current>0){
          int parent=(current-1)/2;
          if(heap[current].getdistance()<heap[parent].getdistance()){
            swap(current,parent);
            current=parent;
          }
          else{
            break;
          }
        }
    }
    public DijikstraNode extracrMin(){
        if(isEmpty()){
            return null;
        }
        DijikstraNode minNode=heap[0];
        heap[0]=heap[size-1];
        heap[size-1]=null;
        size--;
        
        if(size>0){
            bubbleDown(0);
        }
        return minNode;
    }
    private void bubbleDown(int index){
        int current=index;
        while(true){
        int left=2*current+1;
        int right=2*current+2;
        int smallest=current;

        if(left<size &&heap[left].getdistance()<heap[smallest].getdistance()){
            smallest=left;
        }
        if(right<size &&heap[right].getdistance()<heap[smallest].getdistance()){
            smallest=right;
        }
        if(smallest!=current){
            swap(current,smallest);
        }
        else{
            break;
        }
        }
    }

    public void swap(int i,int j){
    DijikstraNode temp=heap[i];
    heap[i]=heap[j];
    heap[j]=temp;
    }

    public boolean isEmpty(){
        return size==0;
    }
        
     
}
    

    public static class Result {
        public final Map<String, Double> distances;
        public final Map<String, String> previous;

        public Result(Map<String, Double> distances, Map<String, String> previous) {
            this.distances = distances;
            this.previous = previous;
        }
    }

    public Result run(CampusGraph graph, String sourceId) {
        return run(graph, sourceId, 1.0);
    }

    public Result run(CampusGraph graph, String sourceId, double routePenalty) {
        if (!graph.getVertices().contains(sourceId)) {
            throw new IllegalArgumentException("source location is not in the graph: " + sourceId);
        }
        if (!Double.isFinite(routePenalty) || routePenalty <= 0) {
            throw new IllegalArgumentException("routePenalty must be finite and positive");
        }
        // 1. Initialize distances map with Double.POSITIVE_INFINITY, source = 0
        // 2. Use a min-priority structure (custom, see note above) keyed on distance
        // 3. Relax edges via graph.getNeighbors(current)
        // 4. Track `previous` map for path reconstruction
        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previous = new HashMap<>();
        
        for (String node: graph.getVertices()){
            distances.put(node, Double.POSITIVE_INFINITY);
        }
       
        
        distances.put(sourceId,0.0);

        Custminheap minheap= new Custminheap(graph.vertexCount());
        minheap.insert(new Custminheap.DijikstraNode(sourceId, 0.0));
       
        while(!minheap.isEmpty()){
            Custminheap.DijikstraNode current=minheap.extracrMin();
            String u=current.getlocationId();
            double currentDistance=current.getdistance();

            if(currentDistance>distances.get(u)){
                continue;
            }
        

        //Relaxing edges
        for(CampusGraph.Edge edge:graph.getNeighbors(u)){
            String ver= edge.to;
            double weight=edge.weight;
            if (weight < 0) {
                throw new IllegalArgumentException("Dijkstra requires nonnegative edge weights");
            }
            double newDist=distances.get(u)+(weight * routePenalty);

            if(newDist<distances.get(ver)){
                distances.put(ver,newDist);
                previous.put(ver,u);
                minheap.insert(new Custminheap.DijikstraNode(ver, newDist));

            }
        }
    }
    
        
        return new Result(distances, previous);
    }

    /** Reconstruct the path from source to target using the `previous` map from run(). */
    public List<Location> reconstructPath(CampusGraph graph, Result result, String targetId) {
        List<Location> path = new ArrayList<>();
        if (result == null || !result.distances.containsKey(targetId) || result.distances.get(targetId) == Double.POSITIVE_INFINITY) {
            return path;
        }

        RouteStack stack = new RouteStack(10);
        String current = targetId;

        while (current != null) {
                Location location = graph.getLocation(current);
                stack.push(location != null
                    ? location
                    : new Location(current, current, "", "", 0, 0));
            current = result.previous.get(current);
        }

        while (!stack.isEmpty()) {
            path.add(stack.pop());
        }

        return path;
    }
}
