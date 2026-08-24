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

    // TODO: union() two sets, connected() returns true afterward
     @Test
    void unionTwoSetsConnectedReturnsTrue() {
        UnionFind uf = new UnionFind();
        uf.makeSet("L001");
        uf.makeSet("L002");
        boolean result = uf.union("L001", "L002");
        assertTrue(result);
        assertTrue(uf.connected("L001", "L002"));
    }
    // TODO: union() on an already-connected pair returns false (cycle detected)
     @Test
    void unionOnAlreadyConnectedPairReturnsFalse() {
        UnionFind uf = new UnionFind();
        uf.makeSet("L001");
        uf.makeSet("L002");
        uf.union("L001", "L002");
        boolean result = uf.union("L001", "L002");
        assertFalse(result);
    } 
    // TODO: find() with path compression still returns the correct root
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
