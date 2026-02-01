package com.webBrowser;

import java.util.LinkedList;
import java.util.List;

public class CustomStack<T> {
    private LinkedList<T> elements;
    private int capacity;
    private int size;

    public CustomStack(int capacity) {
        this.capacity = capacity;
        this.elements = new LinkedList<>();
        this.size = 0;
    }

    public void push(T element) {
        if (element == null) {
            return; // Prevent null elements
        }

        if (isFull()) {
            // Remove oldest element (from bottom) - O(1) operation
            elements.removeFirst();
            size--;
        }

        elements.addLast(element); // O(1) operation
        size++;
    }

    public T pop() {
        if (isEmpty()) {
            return null;
        }

        T element = elements.removeLast(); // O(1) operation
        size--;
        return element;
    }

    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return elements.getLast(); // O(1) operation
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size >= capacity;
    }

    public int size() {
        return size;
    }

    public void clear() {
        elements.clear();
        size = 0;
    }

    public List<T> getElements() {
        return new LinkedList<>(elements); // Return copy to prevent modification
    }

    // New utility methods for better navigation management
    public T peekBottom() {
        if (isEmpty()) {
            return null;
        }
        return elements.getFirst();
    }

    public boolean contains(T element) {
        return elements.contains(element);
    }

    public void remove(T element) {
        if (elements.remove(element)) {
            size--;
        }
    }

    // Get elements in reverse order (for debugging)
    public List<T> getElementsReversed() {
        LinkedList<T> reversed = new LinkedList<>(elements);
        java.util.Collections.reverse(reversed);
        return reversed;
    }
}