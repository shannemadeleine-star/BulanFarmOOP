package model;

public class BoatDelivery implements Dispatchable {
    private final String vesselName;

    public BoatDelivery(String vesselName) {
        if (vesselName == null || vesselName.isBlank()) {
            throw new IllegalArgumentException("Vessel name is required.");
        }
        this.vesselName = vesselName.trim();
    }

    @Override
    public String getModeName() {
        return "Coastal Boat (" + vesselName + ")";
    }

    @Override
    public double getSpeedKmh() {
        return 25.0;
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
        return 400.0 + (distanceKm * 9.5) + (weightKg * 2.0);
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