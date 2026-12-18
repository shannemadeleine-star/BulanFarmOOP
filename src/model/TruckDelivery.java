package model;

public class TruckDelivery implements Dispatchable {
    private final String plateNumber;

    public TruckDelivery(String plateNumber) {
        if (plateNumber == null || plateNumber.isBlank()) {
            throw new IllegalArgumentException("Plate number is required.");
        }
        this.plateNumber = plateNumber.trim();
    }

    @Override
    public String getModeName() {
        return "Land Truck (" + plateNumber + ")";
    }

    @Override
    public double getSpeedKmh() {
        return 40.0;
    }

    @Override
    public double estimateHours(double distanceKm) {
        validateDistance(distanceKm);
        return distanceKm / getSpeedKmh();
    }

    @Override
    public double estimateCost(double distanceKm, double weightKg) {
        validateDistance(distanceKm);
        validateWeight(weightKg);
        return 250.0 + (distanceKm * 12.0) + (weightKg * 3.0);
    }

    @Override
    public String dispatch(String destination, double distanceKm, double weightKg) {
        double hours = estimateHours(distanceKm);
        double cost = estimateCost(distanceKm, weightKg);
        return String.format("%s -> %s: %.1f kg, ETA %.1f hrs, PHP %.2f",
                getModeName(), destination, weightKg, hours, cost);
    }

    private void validateDistance(double distanceKm) {
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("Distance must be greater than 0 km.");
        }
    }

    private void validateWeight(double weightKg) {
        if (weightKg <= 0) {
            throw new IllegalArgumentException("Weight must be greater than 0 kg.");
        }
    }
}