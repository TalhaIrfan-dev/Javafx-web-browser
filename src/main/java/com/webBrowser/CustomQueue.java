package com.webBrowser;

import java.util.LinkedList;
import java.util.List;

public class CustomQueue<T> {
    private LinkedList<T> elements;
    private int capacity;
    private int size;

    public CustomQueue(int capacity) {
        this.capacity = capacity;
        this.elements = new LinkedList<>();
        this.size = 0;
    }

    public void enqueue(T element) {
        if (element == null) {
            return; // Prevent null elements
        }

        if (isFull()) {
            // Remove oldest element - O(1) operation
            dequeue();
        }

        elements.addLast(element); // O(1) operation
        size++;
    }

    public T dequeue() {
        if (isEmpty()) {
            return null;
        }

        T element = elements.removeFirst(); // O(1) operation
        size--;
        return element;
    }

    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return elements.getFirst(); // O(1) operation
    }

    public T peekLast() {
        if (isEmpty()) {
            return null;
        }
        return elements.getLast();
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

    // New utility methods for better queue management
    public boolean contains(T element) {
        return elements.contains(element);
    }

    public void remove(T element) {
        if (elements.remove(element)) {
            size--;
        }
    }

    // Get the element at specific position (for debugging)
    public T get(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        return elements.get(index);
    }
}