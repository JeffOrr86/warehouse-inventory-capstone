package com.zybooks.warehouseinventoryapp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Min Heap priority queue that keeps the lowest stock items at the top
public class StockPriorityQueue {

    private final List<InventoryItem> heap;
    private final Map<Integer, Integer> idToIndex;

    public StockPriorityQueue() {
        this.heap = new ArrayList<>();
        this.idToIndex = new HashMap<>();
    }

    // Load all items from SQLite into the heap
    public void buildFromList(List<InventoryItem> items) {
        heap.clear();
        idToIndex.clear();
        for (InventoryItem item : items) {
            insert(item);
        }
    }

    // Add a new item to the end of the heap and move it up where it belongs
    public void insert(InventoryItem item) {
        heap.add(item);
        int index = heap.size() - 1;
        idToIndex.put(item.getId(), index);
        bubbleUp(index);
    }

    // Update an item count and rebalance the heap in O(log n) time
    public void updateStock(int itemId, int newQuantity) {
        Integer index = idToIndex.get(itemId);
        if (index == null) {
            return;
        }
        InventoryItem item = heap.get(index);
        int oldQuantity = item.getQuantity();
        item.setQuantity(newQuantity);

        if (newQuantity < oldQuantity) {
            bubbleUp(index);
        } else if (newQuantity > oldQuantity) {
            bubbleDown(index);
        }
    }

    // Remove an item from the heap and fix the tree order
    public void remove(int itemId) {
        Integer index = idToIndex.get(itemId);
        if (index == null) {
            return;
        }
        int lastIndex = heap.size() - 1;
        if (index != lastIndex) {
            swap(index, lastIndex);
        }
        InventoryItem removed = heap.remove(lastIndex);
        idToIndex.remove(removed.getId());

        if (index < heap.size()) {
            bubbleUp(index);
            bubbleDown(index);
        }
    }

    // Grab the lowest stock item without removing it
    public InventoryItem peekLowestStock() {
        return heap.isEmpty() ? null : heap.get(0);
    }

    // Return a sorted list from lowest stock to highest without messing up our live heap
    public List<InventoryItem> getOrderedByPriority() {
        StockPriorityQueue copy = new StockPriorityQueue();
        for (InventoryItem item : heap) {
            copy.insert(item);
        }
        List<InventoryItem> ordered = new ArrayList<>(copy.heap.size());
        while (!copy.heap.isEmpty()) {
            ordered.add(copy.extractMin());
        }
        return ordered;
    }

    private InventoryItem extractMin() {
        if (heap.isEmpty()) {
            return null;
        }
        InventoryItem min = heap.get(0);
        remove(min.getId());
        return min;
    }

    // Push a lower quantity item up toward the root
    private void bubbleUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (heap.get(index).getQuantity() < heap.get(parentIndex).getQuantity()) {
                swap(index, parentIndex);
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    // Push a higher quantity item down the tree
    private void bubbleDown(int index) {
        int size = heap.size();
        while (true) {
            int smallest = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < size && heap.get(left).getQuantity() < heap.get(smallest).getQuantity()) {
                smallest = left;
            }
            if (right < size && heap.get(right).getQuantity() < heap.get(smallest).getQuantity()) {
                smallest = right;
            }
            if (smallest != index) {
                swap(index, smallest);
                index = smallest;
            } else {
                break;
            }
        }
    }

    // Swap two items in the list and keep our lookup map in sync
    private void swap(int i, int j) {
        InventoryItem itemI = heap.get(i);
        InventoryItem itemJ = heap.get(j);
        heap.set(i, itemJ);
        heap.set(j, itemI);
        idToIndex.put(itemJ.getId(), i);
        idToIndex.put(itemI.getId(), j);
    }
}
