package com.ug.dsaproject.algorithms.mst;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.ug.dsaproject.datastructures.graph.CampusGraph;
import com.ug.dsaproject.model.Road;
import java.util.List;

/**
 * OWNERS: Papah Kweku Okae Quansah (you) & Abel Asare Boateng
 * Aim for 3-4 tests each toward the group's 40+ total (6-8 combined).
 */
class CampusMSTTest {

    @Test
    void bothAlgorithmsProduceTheSameKnownMinimumTree() {
        CampusGraph graph = new CampusGraph();
        List<Road> roads = List.of(
                new Road("R1", "A", "B", 4, 1, 1),
                new Road("R2", "A", "C", 1, 1, 1),
                new Road("R3", "B", "C", 2, 1, 1),
                new Road("R4", "B", "D", 1, 1, 1),
                new Road("R5", "C", "D", 5, 1, 1));
        roads.forEach(graph::addRoad);

        CampusMST mst = new CampusMST();
        List<Road> kruskal = mst.runKruskal(graph, roads);
        List<Road> prim = mst.runPrim(graph, "A");

        assertEquals(3, kruskal.size());
        assertEquals(3, prim.size());
        assertEquals(4.0, mst.totalWeight(kruskal));
        assertEquals(mst.totalWeight(kruskal), mst.totalWeight(prim));
    }

}
