package model;

public class Farmer {
    private final String name;

    public Farmer(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Farmer name is required.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    // Association: uses a Dispatchable route passed in at call time
    public String dispatchOrder(MarketOrder order, Dispatchable route, String destination, double distanceKm) {
        if (order == null || route == null) {
            throw new IllegalArgumentException("Order and delivery route are required.");
        }
        if (order.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot dispatch an empty order.");
        }
        return name + " dispatched " + order.getOrderId() + " -> "
                + route.dispatch(destination, distanceKm, order.getTotalWeightKg());
    }
}