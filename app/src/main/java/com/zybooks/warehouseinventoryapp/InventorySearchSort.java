package com.zybooks.warehouseinventoryapp;

import java.util.ArrayList;
import java.util.List;

// Quicksort and Binary Search helpers for fast SKU and aisle filtering
public class InventorySearchSort {

    public enum SortField {
        SKU,
        LOCATION,
        NAME
    }

    // Sort a copy of the inventory list using Quicksort
    public static List<InventoryItem> quickSort(List<InventoryItem> items, SortField field) {
        List<InventoryItem> sorted = new ArrayList<>(items);
        if (sorted.size() > 1) {
            quickSortRecursive(sorted, 0, sorted.size() - 1, field);
        }
        return sorted;
    }

    private static void quickSortRecursive(List<InventoryItem> list, int low, int high, SortField field) {
        if (low < high) {
            int pivotIndex = partition(list, low, high, field);
            quickSortRecursive(list, low, pivotIndex - 1, field);
            quickSortRecursive(list, pivotIndex + 1, high, field);
        }
    }

    private static int partition(List<InventoryItem> list, int low, int high, SortField field) {
        String pivotValue = getFieldValue(list.get(high), field);
        int i = low - 1;

        for (int j = low; j < high; j++) {
            if (getFieldValue(list.get(j), field).compareToIgnoreCase(pivotValue) <= 0) {
                i++;
                swap(list, i, j);
            }
        }
        swap(list, i + 1, high);
        return i + 1;
    }

    // Find an exact SKU match using Binary Search
    public static InventoryItem binarySearchBySku(List<InventoryItem> items, String targetSku) {
        if (items == null || items.isEmpty() || targetSku == null || targetSku.trim().isEmpty()) {
            return null;
        }
        List<InventoryItem> sorted = quickSort(items, SortField.SKU);
        String key = targetSku.trim();
        int low = 0;
        int high = sorted.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            String midSku = sorted.get(mid).getSku();
            int cmp = midSku.compareToIgnoreCase(key);

            if (cmp == 0) {
                return sorted.get(mid);
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return null;
    }

    // Find all items in a specific aisle using Binary Search
    public static List<InventoryItem> binarySearchByLocation(List<InventoryItem> items, String targetLocation) {
        List<InventoryItem> results = new ArrayList<>();
        if (items == null || items.isEmpty() || targetLocation == null || targetLocation.trim().isEmpty()) {
            return results;
        }
        List<InventoryItem> sorted = quickSort(items, SortField.LOCATION);
        String key = targetLocation.trim();
        int low = 0;
        int high = sorted.size() - 1;
        int foundIndex = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = sorted.get(mid).getLocation().compareToIgnoreCase(key);
            if (cmp == 0) {
                foundIndex = mid;
                break;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        if (foundIndex == -1) {
            return results;
        }

        // Check left and right of the match to grab every item in that same aisle
        int left = foundIndex;
        while (left >= 0 && sorted.get(left).getLocation().equalsIgnoreCase(key)) {
            left--;
        }
        int right = foundIndex;
        while (right < sorted.size() && sorted.get(right).getLocation().equalsIgnoreCase(key)) {
            right++;
        }
        for (int i = left + 1; i < right; i++) {
            results.add(sorted.get(i));
        }
        return results;
    }

    private static String getFieldValue(InventoryItem item, SortField field) {
        switch (field) {
            case SKU:
                return item.getSku() != null ? item.getSku() : "";
            case LOCATION:
                return item.getLocation() != null ? item.getLocation() : "";
            case NAME:
            default:
                return item.getName() != null ? item.getName() : "";
        }
    }

    private static void swap(List<InventoryItem> list, int i, int j) {
        InventoryItem temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}
