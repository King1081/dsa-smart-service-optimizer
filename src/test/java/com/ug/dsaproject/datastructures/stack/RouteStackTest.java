package com.ug.dsaproject.datastructures.stack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.ug.dsaproject.model.Location;

/**
 * OWNER: Marie-Anne Dzifa Hayibor
 * Aim for 3-4 tests here toward the group's 40+ total.
 */
class RouteStackTest {

    @Test
    void newStackIsEmpty() {
        RouteStack stack = new RouteStack(10);
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushThenPeekReturnsSameWithoutRemoving() {
        RouteStack stack = new RouteStack(5);
        Location loc = new Location("L1", "Name1", "Area", "Type", 0, 0);
        stack.push(loc);
        assertFalse(stack.isEmpty());
        Location p = stack.peek();
        assertEquals(loc.getLocationId(), p.getLocationId());
        // still present
        assertFalse(stack.isEmpty());
        assertEquals(1, stack.size());
        
    }

    @Test
    void pushThenPopReturnsSameAndRemoves() {
        RouteStack stack = new RouteStack(5);
        Location loc = new Location("L2", "Name2", "Area", "Type", 0, 0);
        stack.push(loc);
        assertEquals(1, stack.size());
        Location popped = stack.pop();
        assertEquals(loc.getLocationId(), popped.getLocationId());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushBeyondInitialCapacityResizesCorrectly() {
        RouteStack stack = new RouteStack(1);
        Location a = new Location("A", "A", "", "", 0, 0);
        Location b = new Location("B", "B", "", "", 0, 0);
        stack.push(a);
        stack.push(b); // should resize without error
        assertEquals("B", stack.pop().getLocationId());
        assertEquals("A", stack.pop().getLocationId());
        assertTrue(stack.isEmpty());
    }
}
