package com.ug.dsaproject.datastructures.linkedlist;

import com.ug.dsaproject.model.ServiceRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * OWNER: Josephine Tetteh
 * ROLE: Linked List — request queue backbone / undo history
 *
 * Build this as a custom singly or doubly linked list (do NOT use
 * java.util.LinkedList for the core logic — implement your own Node class).
 *
 * Suggested use in this project: maintain the running history of processed
 * requests so a request can be "undone" (e.g. reverted from IN_PROGRESS
 * back to NEW) by walking back through the list.
 *
 * Minimum operations to implement:
 *  - addLast(ServiceRequest)  — append a request
 *  - removeFirst()            — pop from the front
 *  - undo()                   — revert the most recent operation
 *  - size(), isEmpty()
 *  - a way to iterate for printing / trace tables
 */
public class RequestLinkedList {

    private static class Node {
        ServiceRequest data;
        Node next;

        Node(ServiceRequest data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public void addLast(ServiceRequest request) {
        Node newNode = new Node(request);
        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    public ServiceRequest removeFirst() {
        if (isEmpty()) {
            return null;
        }

        ServiceRequest removed = head.data;
        head = head.next;
        if (head == null) {
            tail = null;
        }
        size--;
        return removed;
    }

    public void undo() {
        if (isEmpty()) {
            return;
        }

        if (head == tail) {
            head.data.setStatus("NEW");
            head = null;
            tail = null;
            size = 0;
            return;
        }

        Node current = head;
        while (current.next != tail) {
            current = current.next;
        }
        current.next.data.setStatus("NEW");
        current.next = null;
        tail = current;
        size--;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public List<ServiceRequest> toList() {
        List<ServiceRequest> result = new ArrayList<>();
        for (Node current = head; current != null; current = current.next) {
            result.add(current.data);
        }
        return result;
    }
}
