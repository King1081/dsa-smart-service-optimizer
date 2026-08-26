/**
 * OWNER: Anna Akuribire
 * ROLE: Performance Testing & Benchmarking Graphs
 *
 * This is the module that satisfies the rubric's "30 algorithm runs" and
 * "performance graphs" requirements — you time everyone else's finished
 * algorithms across increasing input sizes and produce the data other
 * people plot into graphs for the report.
 *
 * HOW TO USE THIS ONCE TEAMMATES' MODULES ARE READY:
 *   1. Wrap a call to their method in a Supplier/Runnable (see example below)
 *   2. Call time(...) or timeRuns(...) to get millisecond timings
 *   3. Vary input size (e.g. subsets of service_requests.csv of size 50,
 *      100, 150, ... 300) to show how each algorithm scales
 *   4. Export results to CSV (see exportToCsv) so they can be charted
 *
 * EXAMPLE (once Vical's heap and Darko/Anna's Dijkstra are implemented):
 *
 *   PerformanceBenchmark bench = new PerformanceBenchmark();
 *   long ms = bench.time(() -> {
 *       UrgentRequestHeap heap = new UrgentRequestHeap(300, 5);
 *       for (ServiceRequest r : requests) heap.insert(r);
 *   });
 *
 *  1. Implement timeRuns() to repeat a run N times and report min/max/avg
 *     (single runs are noisy — the rubric's "30 algorithm runs" likely
 *     means 30 timed repetitions per algorithm, confirm with your instructor)
 *  2. Implement exportToCsv() so results can be dropped into a spreadsheet
 *     or plotted (matplotlib, Excel, Google Sheets all work fine)
 *  3. Coordinate with each module owner once their code compiles — you'll
 *     need to import their classes here as they land
 */
package com.ug.dsaproject.benchmark;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ug.dsaproject.algorithms.dijkstra.DijkstraShortestPath;
import com.ug.dsaproject.algorithms.mst.CampusMST;
import com.ug.dsaproject.datastructures.bst.LocationBST;
import com.ug.dsaproject.datastructures.graph.CampusGraph;
import com.ug.dsaproject.datastructures.linkedlist.RequestLinkedList;
import com.ug.dsaproject.datastructures.priorityqueue.UrgentRequestHeap;
import com.ug.dsaproject.datastructures.queue.RequestQueue;
import com.ug.dsaproject.model.Location;
import com.ug.dsaproject.model.Road;
import com.ug.dsaproject.model.ServiceRequest;

/**
 * OWNER: Anna Akuribire
 * ROLE: Performance Testing & Benchmarking Graphs
 */
public class PerformanceBenchmark {

    public static class BenchmarkResult {
        String algorithmName;
        int inputSize;
        double minTimeMs;
        double maxTimeMs;
        double avgTimeMs;

        public BenchmarkResult(String algorithmName, int inputSize, double minTimeMs, double maxTimeMs, double avgTimeMs) {
            this.algorithmName = algorithmName;
            this.inputSize = inputSize;
            this.minTimeMs = minTimeMs;
            this.maxTimeMs = maxTimeMs;
            this.avgTimeMs = avgTimeMs;
        }
    }

    private final List<BenchmarkResult> resultsList = new ArrayList<>();

    /**
     * Times a single run of the given task in milliseconds, using floating-point
     * precision to prevent fast operations from rounding down to zero.
     */
    public double time(Runnable task) {
        long startTime = System.nanoTime();
        task.run();
        long endTime = System.nanoTime();
        return (endTime - startTime) / 1_000_000.0; // Converts ns to ms with decimal precision
    }

    /**
     * Times N repetitions of an algorithm task and records min, max, and avg time in ms.
     */
    public BenchmarkResult timeRuns(String algorithmName, int inputSize, int iterations, Runnable task) {
        if (iterations <= 0) {
            throw new IllegalArgumentException("iterations must be positive");
        }
        double minTime = Double.MAX_VALUE;
        double maxTime = 0.0;
        double totalTime = 0.0;

        // Warm-up run to bypass JIT compilation overhead
        task.run();

        for (int i = 0; i < iterations; i++) {
            double duration = time(task);
            if (duration < minTime) minTime = duration;
            if (duration > maxTime) maxTime = duration;
            totalTime += duration;
        }

        double avgTime = totalTime / iterations;
        BenchmarkResult result = new BenchmarkResult(algorithmName, inputSize, minTime, maxTime, avgTime);
        resultsList.add(result);

        System.out.printf("[%s | N=%d] Runs: %d | Min: %.4f ms | Max: %.4f ms | Avg: %.4f ms%n",
                algorithmName, inputSize, iterations, minTime, maxTime, avgTime);

        return result;
    }

    /**
     * Exports all recorded benchmark results to a CSV file.
     */
    public void exportToCsv(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("Algorithm,InputSize,MinTime_ms,MaxTime_ms,AvgTime_ms");

            for (BenchmarkResult res : resultsList) {
                writer.printf("%s,%d,%.4f,%.4f,%.4f%n",
                        res.algorithmName,
                        res.inputSize,
                        res.minTimeMs,
                        res.maxTimeMs,
                        res.avgTimeMs);
            }

            System.out.println("\nBenchmark completed! Results saved to " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing benchmark results to CSV: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        PerformanceBenchmark bench = new PerformanceBenchmark();
        int[] inputSizes = {50, 100, 150, 200, 250, 300};
        int numberOfRuns = 30; // Rubric requirement: 30 runs

        LocalDateTime now = LocalDateTime.now();

        for (int size : inputSizes) {
            final int currentSize = size;

            // 1. Priority Queue (UrgentRequestHeap)
            bench.timeRuns("UrgentRequestHeap", currentSize, numberOfRuns, () -> {
                UrgentRequestHeap heap = new UrgentRequestHeap(currentSize, 5);
                for (int i = 0; i < currentSize; i++) {
                    heap.insert(new ServiceRequest("REQ_" + i, "LOC_A", "LOC_B", "Category_1", (i % 5) + 1, now, now.plusHours(1), "PENDING"));
                }
                while (!heap.isEmpty()) {
                    heap.extractMax();
                }
            });

            // 2. Dijkstra Shortest Path
            bench.timeRuns("DijkstraShortestPath", currentSize, numberOfRuns, () -> {
                CampusGraph graph = new CampusGraph();
                for (int i = 0; i < currentSize; i++) {
                    String u = "Node_" + i;
                    String v = "Node_" + ((i + 1) % currentSize);
                    graph.addRoad(new Road("ROAD_" + i, u, v, (i % 10) + 1.0, 5, 1.0));
                }
                DijkstraShortestPath dijkstra = new DijkstraShortestPath();
                dijkstra.run(graph, "Node_0");
            });

            // 3. Binary Search Tree (LocationBST)
            bench.timeRuns("LocationBST", currentSize, numberOfRuns, () -> {
                LocationBST bst = new LocationBST();
                for (int i = 0; i < currentSize; i++) {
                    bst.insert(new Location("LOC_" + i, "Location " + i, "ZONE_A", "BUILDING", 0.0, 0.0));
                }
                for (int i = 0; i < currentSize; i++) {
                    bst.find("LOC_" + i);
                }
            });

            // 4. Request Queue
            bench.timeRuns("RequestQueue", currentSize, numberOfRuns, () -> {
                RequestQueue queue = new RequestQueue(currentSize);
                for (int i = 0; i < currentSize; i++) {
                    queue.enqueue(new ServiceRequest("REQ_" + i, "LOC_A", "LOC_B", "Category_1", 1, now, now.plusHours(1), "PENDING"));
                }
                while (!queue.isEmpty()) {
                    queue.dequeue();
                }
            });

            // 5. Request Linked List
            bench.timeRuns("RequestLinkedList", currentSize, numberOfRuns, () -> {
                RequestLinkedList list = new RequestLinkedList();
                for (int i = 0; i < currentSize; i++) {
                    list.addLast(new ServiceRequest("REQ_" + i, "LOC_A", "LOC_B", "Category_1", 1, now, now.plusHours(1), "PENDING"));
                }
                while (!list.isEmpty()) {
                    list.removeFirst();
                }
            });

            // 6. Minimum Spanning Tree (CampusMST - Kruskal)
            bench.timeRuns("CampusMST_Kruskal", currentSize, numberOfRuns, () -> {
                CampusGraph graph = new CampusGraph();
                List<Road> roads = new ArrayList<>();
                for (int i = 0; i < currentSize; i++) {
                    String u = "Node_" + i;
                    String v = "Node_" + ((i + 1) % currentSize);
                    Road road = new Road("ROAD_" + i, u, v, (i % 10) + 1.0, 5, 1.0);
                    roads.add(road);
                    graph.addRoad(road);
                }
                CampusMST mst = new CampusMST();
                mst.runKruskal(graph, roads);
            });
        }

        // Export all performance results to benchmark_results.csv
        bench.exportToCsv("benchmark_results.csv");
    }
}