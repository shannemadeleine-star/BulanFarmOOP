package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MarketOrder {
    private final String orderId;
    private final List<OrderItem> items = new ArrayList<>();

    public MarketOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID is required.");
        }
        this.orderId = orderId.trim();
    }

    // OrderItem is created inside MarketOrder (strong ownership)
    public void addItem(String itemName, double weightKg, double pricePerKg) {
        items.add(new OrderItem(itemName, weightKg, pricePerKg));
    }

    public void clearOrder() {
        items.clear();
    }

    public double getTotalWeightKg() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getWeightKg();
        }
        return total;
    }

    public double getTotalAmount() {
        double total = 0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    public String getOrderId() {
        return orderId;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}