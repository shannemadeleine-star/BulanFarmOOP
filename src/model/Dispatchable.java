package model;

public interface Dispatchable {
    String getModeName();
    double getSpeedKmh();
    double estimateHours(double distanceKm);
    double estimateCost(double distanceKm, double weightKg);
    String dispatch(String destination, double distanceKm, double weightKg);
}