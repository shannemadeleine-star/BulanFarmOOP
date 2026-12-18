package model;

public abstract class FarmUnit {
    private final String id;
    private String name;
    private double yieldKg;

    protected FarmUnit(String id, String name) {
        this(id, name, 0.0); // constructor chaining
    }

    protected FarmUnit(String id, String name, double yieldKg) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID is required.");
        }
        this.id = id.trim();
        setName(name);
        setYieldKg(yieldKg);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    public double getYieldKg() {
        return yieldKg;
    }

    public void setYieldKg(double yieldKg) {
        if (yieldKg < 0) {
            throw new IllegalArgumentException("Yield cannot be negative.");
        }
        this.yieldKg = yieldKg;
    }

    // Method overloading (NOT runtime polymorphism)
    public double calculateRevenue(double pricePerKg) {
        return calculateRevenue(pricePerKg, 0.0);
    }

    public double calculateRevenue(double pricePerKg, double discountRate) {
        if (pricePerKg < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        if (discountRate < 0 || discountRate > 1) {
            throw new IllegalArgumentException("Discount must be between 0.0 and 1.0.");
        }
        return yieldKg * pricePerKg * (1.0 - discountRate);
    }

    public abstract void advanceDay();
    public abstract String harvestYield();
}