package model;

public class OrderItem {
    private final String itemName;
    private final double weightKg;
    private final double pricePerKg;

    public OrderItem(String itemName, double weightKg, double pricePerKg) {
        if (itemName == null || itemName.isBlank()) {
            throw new IllegalArgumentException("Item name is required.");
        }
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Order weight must be greater than 0 kg.");
        }
        if (pricePerKg < 0) {
            throw new IllegalArgumentException("Price per kg cannot be negative.");
        }
        this.itemName = itemName.trim();
        this.weightKg = weightKg;
        this.pricePerKg = pricePerKg;
    }

    public String getItemName() {
        return itemName;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getSubtotal() {
        return weightKg * pricePerKg;
    }
}