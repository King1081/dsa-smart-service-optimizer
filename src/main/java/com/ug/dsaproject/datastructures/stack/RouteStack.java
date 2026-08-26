package com.ug.dsaproject.datastructures.stack;

import com.ug.dsaproject.model.Location;

/**
 * OWNER: Marie-Anne Dzifa Hayibor
 * ROLE: Stack — route backtracking / undo actions
 *
 * Build this as a custom array-backed or linked stack (do NOT use
 * java.util.Stack for the core logic).
 *
 * Suggested use in this project: track the path taken during a graph
 * traversal (e.g. for Dijkstra path reconstruction, or backtracking when
 * a route hits a dead end / blocked road).
 *
 * Minimum operations to implement:
 *  - push(Location)
 *  - pop()
 *  - peek()
 *  - isEmpty(), size()
 */
public class RouteStack {

    private Location[] elements;
    private int top;

    public RouteStack(int initialCapacity) {
        if (initialCapacity <= 0) initialCapacity = 10;
        elements = new Location[initialCapacity];
        top = -1;
    }

    public void push(Location location) {
        if (location == null) throw new IllegalArgumentException("location cannot be null");
        if (top + 1 >= elements.length) {
            int newCap = elements.length * 2;
            Location[] next = new Location[newCap];
            System.arraycopy(elements, 0, next, 0, elements.length);
            elements = next;
        }
        elements[++top] = location;
    }

    public Location pop() {
        if (isEmpty()) return null;
        Location v = elements[top];
        elements[top] = null;
        top--;
        return v;
    }

    public Location peek() {
        if (isEmpty()) return null;
        return elements[top];
    }

    public boolean isEmpty() {
        return top == -1;
    }

    public int size() {
        return top + 1;
    }
}
