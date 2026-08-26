package com.ug.dsaproject;

import java.sql.Connection;
import java.util.List;
import java.util.Scanner;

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
import com.ug.dsaproject.benchmark.PerformanceBenchmark;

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
            graph.addVertex(loc);
        }
        for (Road road : roads) {
            graph.addRoad(road);
        }
        System.out.println("Graph built: " + graph.vertexCount() + " vertices");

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

        runMenu(requests, roads, graph, bst, resTable, heap, history, routePenalty);
    }

    private static void runMenu(List<ServiceRequest> requests, List<Road> roads,
            CampusGraph graph, LocationBST bst, ResourceHashTable resTable,
            UrgentRequestHeap heap, RequestLinkedList history, double routePenalty) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== Ghana Smart Service Operations Optimizer ===");
            System.out.println("1. View all service requests");
            System.out.println("2. Dispatch most urgent request (Priority Queue)");
            System.out.println("3. Find shortest route between two locations (Dijkstra)");
            System.out.println("4. View minimum-cost campus network (MST)");
            System.out.println("5. Look up a location (BST)");
            System.out.println("6. Look up a resource (Hash Table)");
            System.out.println("7. Run performance benchmark");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            if (!scanner.hasNextLine()) {
                System.out.println("\nNo interactive input detected. Exiting.");
                return;
            }

            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> requests.forEach(System.out::println);
                    case "2" -> dispatch(heap, history);
                    case "3" -> findRoute(scanner, graph, routePenalty);
                    case "4" -> showMst(graph, roads);
                    case "5" -> lookupLocation(scanner, bst);
                    case "6" -> lookupResource(scanner, resTable);
                    case "7" -> PerformanceBenchmark.main(new String[0]);
                    case "0" -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> System.out.println("Please choose a number from 0 to 7.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Unable to complete that action: " + ex.getMessage());
            }
        }
    }

    private static void dispatch(UrgentRequestHeap heap, RequestLinkedList history) {
        ServiceRequest request = heap.extractMax();
        if (request == null) {
            System.out.println("No pending requests.");
            return;
        }
        request.setStatus("IN_PROGRESS");
        history.addLast(request);
        System.out.println("Dispatched: " + request);
    }

    private static void findRoute(Scanner scanner, CampusGraph graph, double routePenalty) {
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("No input available for route lookup.");
        }
        System.out.print("Source location ID: ");
        String source = scanner.nextLine().trim();
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("No input available for destination route lookup.");
        }
        System.out.print("Destination location ID: ");
        String destination = scanner.nextLine().trim();
        DijkstraShortestPath dijkstra = new DijkstraShortestPath();
        DijkstraShortestPath.Result result = dijkstra.run(graph, source, routePenalty);
        List<Location> path = dijkstra.reconstructPath(graph, result, destination);
        System.out.println("Distance: " + result.distances.getOrDefault(destination, Double.POSITIVE_INFINITY));
        System.out.println("Path: " + path.stream().map(Location::getLocationId).toList());
    }

    private static void showMst(CampusGraph graph, List<Road> roads) {
        CampusMST mst = new CampusMST();
        List<Road> edges = mst.runKruskal(graph, roads);
        System.out.println("Edges: " + edges.size());
        System.out.println("Total effective cost: " + mst.totalWeight(edges));
        edges.forEach(System.out::println);
    }

    private static void lookupLocation(Scanner scanner, LocationBST bst) {
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("No input available for location lookup.");
        }
        System.out.print("Location ID: ");
        Location location = bst.find(scanner.nextLine().trim());
        System.out.println(location == null ? "Location not found." : location);
    }

    private static void lookupResource(Scanner scanner, ResourceHashTable resTable) {
        if (!scanner.hasNextLine()) {
            throw new IllegalStateException("No input available for resource lookup.");
        }
        System.out.print("Resource ID: ");
        Resource resource = resTable.get(scanner.nextLine().trim());
        System.out.println(resource == null ? "Resource not found." : resource);
    }
}