package com.ug.dsaproject;

import java.sql.Connection;
import java.util.List;

import com.ug.dsaproject.db.DatasetLoader;
import com.ug.dsaproject.db.SchemaSetup;
import com.ug.dsaproject.datastructures.bst.LocationBST;
import com.ug.dsaproject.datastructures.graph.CampusGraph;
import com.ug.dsaproject.datastructures.hashtable.ResourceHashTable;
import com.ug.dsaproject.datastructures.priorityqueue.UrgentRequestHeap;
import com.ug.dsaproject.datastructures.queue.RequestQueue;
import com.ug.dsaproject.datastructures.linkedlist.RequestLinkedList;
import com.ug.dsaproject.model.Location;
import com.ug.dsaproject.model.Resource;
import com.ug.dsaproject.model.Road;
import com.ug.dsaproject.model.ServiceRequest;
import com.ug.dsaproject.model.TeamParameter;
import com.ug.dsaproject.util.CsvLoader;
import com.ug.dsaproject.algorithms.dijkstra.DijkstraShortestPath;
import com.ug.dsaproject.algorithms.mst.CampusMST;

/**
 * Entry point — demonstrates that the shared dataset loads correctly.
 * Everyone can run this to sanity-check their environment before building
 * their own module. Extend the main() method to wire in your structure
 * once it's ready; don't commit changes here without telling the group
 * since everyone touches this file eventually.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        List<Location> locations = CsvLoader.loadLocations("data/locations.csv");
        List<Road> roads = CsvLoader.loadRoads("data/roads.csv");
        List<Resource> resources = CsvLoader.loadResources("data/resources.csv");
        List<ServiceRequest> requests = CsvLoader.loadServiceRequests("data/service_requests.csv");
        List<TeamParameter> params = CsvLoader.loadTeamParameters("data/team_parameters.csv");

        System.out.println("Locations loaded: " + locations.size());
        System.out.println("Roads loaded: " + roads.size());
        System.out.println("Resources loaded: " + resources.size());
        System.out.println("Service requests loaded: " + requests.size());
        System.out.println("Team parameters loaded: " + params.size());

        try (Connection conn = SchemaSetup.connect()) {
            SchemaSetup.createTables(conn);
            DatasetLoader.insertLocations(conn, locations);
            DatasetLoader.insertRoads(conn, roads);
            DatasetLoader.insertResources(conn, resources);
            DatasetLoader.insertServiceRequests(conn, requests);
            DatasetLoader.insertTeamParameters(conn, params);

            locations = DatasetLoader.loadLocationsFromDb(conn);
            roads = DatasetLoader.loadRoadsFromDb(conn);
            resources = DatasetLoader.loadResourcesFromDb(conn);
            requests = DatasetLoader.loadServiceRequestsFromDb(conn);
            params = DatasetLoader.loadTeamParametersFromDb(conn);

            System.out.println("Database initialized: " + SchemaSetup.DEFAULT_DB_PATH);
            System.out.println("Database rows loaded: locations=" + locations.size()
                    + ", roads=" + roads.size()
                    + ", resources=" + resources.size()
                    + ", service_requests=" + requests.size()
                    + ", team_parameters=" + params.size());
        }

        CampusGraph graph = new CampusGraph();
        for (Location loc : locations) {
            graph.addVertex(loc.getLocationId());
        }
        for (Road road : roads) {
            graph.addRoad(road);
        }
        System.out.println("Graph built: " + graph.vertexCount() + " vertices");

        // TODO: each owner wires in their module below as it's ready, e.g.
        //   UrgentRequestHeap heap = new UrgentRequestHeap(requests.size(), myPriorityWeight);
        //   for (ServiceRequest r : requests) heap.insert(r);

        // WIRING: LocationBST 
        LocationBST bst = new LocationBST();
        for (Location loc : locations) {
            bst.insert(loc);
        }

        // Pick first team parameter row as demo settings (example)
        TeamParameter mine = params.isEmpty() ? null : params.get(0);
        int priorityWeight = mine == null ? 5 : mine.getPriorityWeight();
        int hashSize = mine == null ? 101 : mine.getHashTableSize();
        double routePenalty = mine == null ? 1.0 : mine.getRoutePenaltyFactor();
        System.out.println("Demo settings: priorityWeight=" + priorityWeight + ", hashSize=" + hashSize + ", routePenalty=" + routePenalty);

        // Build ResourceHashTable and load resources
        ResourceHashTable resTable = new ResourceHashTable(hashSize);
        for (Resource r : resources) resTable.put(r.getResourceId(), r);

        // Build a heap of requests
        UrgentRequestHeap heap = new UrgentRequestHeap(requests.size() + 5, priorityWeight);
        for (ServiceRequest req : requests) heap.insert(req);

        // Simple FIFO queue and history list
        RequestQueue queue = new RequestQueue(Math.max(10, requests.size()));
        RequestLinkedList history = new RequestLinkedList();

        // Demo: enqueue first 3 requests
        for (int i = 0; i < Math.min(3, requests.size()); i++) {
            ServiceRequest r = requests.get(i);
            queue.enqueue(r);
            history.addLast(r);
        }

        // Demo: Dijkstra shortest path from first location to last (if available)
        if (!locations.isEmpty()) {
            String src = locations.get(0).getLocationId();
            String dst = locations.get(locations.size() - 1).getLocationId();
            DijkstraShortestPath d = new DijkstraShortestPath();
            DijkstraShortestPath.Result res = d.run(graph, src);
            System.out.println("Distance " + src + "->" + dst + " = " + res.distances.getOrDefault(dst, Double.POSITIVE_INFINITY));
            System.out.println("Path:");
            for (Location step : d.reconstructPath(graph, res, dst)) {
                System.out.print(step.getLocationId() + " ");
            }
            System.out.println();
        }
        
       
       // Demo: MST via CampusMST
        System.out.println("\n--- DISJOINT SET INTEGRATION ---");
        // 1. Initialize Edith's custom UnionFind instance
        com.ug.dsaproject.datastructures.disjointset.UnionFind edithUf = new com.ug.dsaproject.datastructures.disjointset.UnionFind();
        
        // 2. Load campus locations into your custom tracker
        for (Location loc : locations) {
            edithUf.makeSet(loc.getLocationId());
        }
        System.out.println("Disjoint Sets registered for " + locations.size() + " locations.");
        
        // 3. Independent validation check
        if (!locations.isEmpty()) {
            String initialLoc = locations.get(0).getLocationId();
            System.out.println("Self-connectivity isolation status: " + edithUf.connected(initialLoc, initialLoc));
        }

        // Demo: MST via CampusMST
        CampusMST mst = new CampusMST();
        System.out.println("MST edges: " + mst.runKruskal(graph, roads).size());
    }
}