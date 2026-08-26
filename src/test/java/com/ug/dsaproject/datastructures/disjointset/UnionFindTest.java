package com.ug.dsaproject.datastructures.disjointset;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * OWNER: Akubia Edith Elorm
 * Aim for 3-4 tests here toward the group's 40+ total.
 */
class UnionFindTest {

    @Test
    void newSetIsSelfConnected() {
        UnionFind uf = new UnionFind();
        uf.makeSet("L001");
        assertTrue(uf.connected("L001", "L001"));
    }

    @Test
    void unionConnectsTwoSetsAndRejectsCycles() {
        UnionFind uf = new UnionFind();
        uf.makeSet("A");
        uf.makeSet("B");
        assertTrue(uf.union("A", "B"));
        assertTrue(uf.connected("A", "B"));
        assertFalse(uf.union("A", "B"));
    }

     @Test
    void unionTwoSetsConnectedReturnsTrue() {
        UnionFind uf = new UnionFind();
        uf.makeSet("L001");
        uf.makeSet("L002");
        boolean result = uf.union("L001", "L002");
        assertTrue(result);
        assertTrue(uf.connected("L001", "L002"));
    }
     @Test
    void unionOnAlreadyConnectedPairReturnsFalse() {
        UnionFind uf = new UnionFind();
        uf.makeSet("L001");
        uf.makeSet("L002");
        uf.union("L001", "L002");
        boolean result = uf.union("L001", "L002");
        assertFalse(result);
    } 
    @Test
    void findWithPathCompressionReturnsCorrectRoot() {
        UnionFind uf = new UnionFind();
        uf.makeSet("L001");
        uf.makeSet("L002");
        uf.makeSet("L003");
        uf.union("L001", "L002");
        uf.union("L002", "L003");
        String root = uf.find("L003");
        assertEquals(uf.find("L001"), root);
    }
}
