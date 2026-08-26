package com.ug.dsaproject.datastructures.graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.ug.dsaproject.model.Road;

/**
 * Shared graph infra — whoever touches CampusGraph should keep these passing.
 */
class CampusGraphTest {

    @Test
    void newGraphHasNoVertices() {
        CampusGraph graph = new CampusGraph();
        assertEquals(0, graph.vertexCount());
    }

    @Test
    void addVertexIncreasesCount() {
        CampusGraph graph = new CampusGraph();
        graph.addVertex("L001");
        assertEquals(1, graph.vertexCount());
    }

    @Test
    void roadCreatesUndirectedWeightedNeighbors() {
        CampusGraph graph = new CampusGraph();
        Road road = new Road("R1", "A", "B", 2.0, 1, 1.5);
        graph.addRoad(road);
        assertEquals(3.0, graph.getNeighbors("A").get(0).weight);
        assertEquals("A", graph.getNeighbors("B").get(0).to);
    }
}
