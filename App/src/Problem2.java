import java.util.*;
import java.util.concurrent.*;

public class Problem2 {
    private Map<String, Integer> stock = new ConcurrentHashMap<>();
    private Map<String, Queue<Integer>> waitingList = new ConcurrentHashMap<>();

    // Add stock for a product
    public void addStock(String productId, int count) {
        stock.put(productId, count);
    }

    // Check stock availability
    public String checkStock(String productId) {
        int count = stock.getOrDefault(productId, 0);
        return productId + " → " + count + " units available";
    }

    // Purchase item with concurrency safety
    public synchronized String purchaseItem(String productId, int userId) {
        int count = stock.getOrDefault(productId, 0);
        if (count > 0) {
            stock.put(productId, count - 1);
            return "purchaseItem(" + productId + ", userId=" + userId + ") → Success, "
                    + (count - 1) + " units remaining";
        } else {
            waitingList.computeIfAbsent(productId, k -> new LinkedList<>()).add(userId);
            return "purchaseItem(" + productId + ", userId=" + userId + ") → Added to waiting list, position #"
                    + waitingList.get(productId).size();
        }
    }

    // Demo main method
    public static void main(String[] args) {
        Problem2 manager = new Problem2();

        // Add stock: 100 units
        manager.addStock("IPHONE15_256GB", 100);

        // Check stock
        System.out.println(manager.checkStock("IPHONE15_256GB"));

        // Simulate purchases
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345)); // Success, 99 left
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890)); // Success, 98 left

        // Simulate 98 more purchases
        for (int i = 3; i <= 100; i++) {
            manager.purchaseItem("IPHONE15_256GB", 10000 + i);
        }

        // Now stock is 0, next user goes to waiting list
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 99999)); // Waiting list
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 11111)); // Waiting list
    }
}
