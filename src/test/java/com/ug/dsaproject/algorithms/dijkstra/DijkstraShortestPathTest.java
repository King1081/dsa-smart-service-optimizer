package com.ug.dsaproject.algorithms.dijkstra;

import org.junit.jupiter.api.Test;

import com.ug.dsaproject.datastructures.graph.CampusGraph;
import com.ug.dsaproject.model.Road;
import com.ug.dsaproject.model.Location;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * OWNERS: Darko Papa Yaw Nyantakyi & Anna Khadija Saaka
 * Aim for 3-4 tests each toward the group's 40+ total (6-8 combined).
 */
class DijkstraShortestPathTest {

    @Test
    void shortestpathtest() {
        CampusGraph graph1 =new CampusGraph();
        //creating vertices or nodes
        graph1.addVertex("JQB");
        graph1.addVertex("AFRI");
        graph1.addVertex("KAB");
        graph1.addVertex("NNB");
        graph1.addVertex("MATH");
        graph1.addVertex("STAT");

        //creating undirrectional edges between tweo nodes

        Road r1= new Road("R1","JQB","AFRI",120,0,1.0);
        Road r2= new Road("R2","JQB","KAB",250,0,1.0);
        Road r3= new Road("R3","AFRI","NNB",180,0,1.0);
        Road r4= new Road("R4","KAB","MATH",100,0,1.0);
        Road r5= new Road("R5","NNB","MATH",150,0,1.0);
        Road r6= new Road("R6","NNB","STAT",300,0,1.0);
        Road r7= new Road("R7","MATH","STAT",90,0,1.0);
    
        //building graph from roads
       graph1.addRoad(r1);
       graph1.addRoad(r2);
       graph1.addRoad(r3);
       graph1.addRoad(r4);
       graph1.addRoad(r5);
       graph1.addRoad(r6);
       graph1.addRoad(r7);
       

       //using dijkstra to find shortest path of graph 1
       DijkstraShortestPath Dijkstra =new DijkstraShortestPath();
       DijkstraShortestPath.Result result=Dijkstra.run(graph1,"JQB");

       String startnode="JQB";
       String targetnode="STAT";
       

       double totalDist=result.distances.getOrDefault(targetnode,Double.POSITIVE_INFINITY);
    assertEquals(440.0, totalDist);
       System.out.println("The shortest path from point"+" "+startnode+" to "+""+targetnode+" "+"is"+" "+totalDist+" "+"meters");
       
       // route reconstruction
       List<Location> path =Dijkstra.reconstructPath(graph1, result, targetnode);
           assertEquals(List.of("JQB", "KAB", "MATH", "STAT"),
               path.stream().map(Location::getLocationId).toList());
       
       System.out.println("the shortest path is :");
       for(int i=0;i<path.size();i++){
        System.out.println(path.get(i).getLocationId());
        if(i<path.size()-1){
        System.out.println("->");
        }
       }
       
       DijkstraShortestPath Dijkstra1 =new DijkstraShortestPath();
       DijkstraShortestPath.Result result1=Dijkstra.run(graph1,"KAB");
       String startnode1="KAB";
       String targetnode1="NNB";
       

       double totalDist1=result1.distances.getOrDefault(targetnode1,Double.POSITIVE_INFINITY);
       System.out.println("The shortest path from point"+" "+startnode1+" to "+""+targetnode1+" "+"is"+" "+totalDist1+" "+"meters");
       
       // route reconstruction
       List<Location> path1 =Dijkstra1.reconstructPath(graph1, result1, targetnode1);
           assertEquals(250.0, totalDist1);
           assertEquals(List.of("KAB", "MATH", "NNB"),
               path1.stream().map(Location::getLocationId).toList());
       
       System.out.println("the shortest path is :");
       for(int i=0;i<path1.size();i++){
        System.out.println(path1.get(i).getLocationId());
        if(i<path1.size()-1){
        System.out.println("->");
        }
       }
    }
}
