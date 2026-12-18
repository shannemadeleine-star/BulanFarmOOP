package model;

public class CropPlot extends FarmUnit {
    private int moisturePercent; // invariant: 0..100

    public CropPlot(String id, String name, int moisturePercent) {
        super(id, name, 10.0);
        setMoisturePercent(moisturePercent);
    }

    public int getMoisturePercent() {
        return moisturePercent;
    }

    public void setMoisturePercent(int moisturePercent) {
        if (moisturePercent < 0 || moisturePercent > 100) {
            throw new IllegalArgumentException("Moisture must be between 0% and 100%.");
        }
        this.moisturePercent = moisturePercent;
    }

    @Override
    public void advanceDay() {
        double growth = (moisturePercent >= 40 && moisturePercent <= 80) ? 4.5 : 1.5;
        setYieldKg(getYieldKg() + growth);
        setMoisturePercent(Math.max(0, moisturePercent - 8));
    }

    @Override
    public String harvestYield() {
        return String.format("Crop [%s]: harvested %.1f kg (moisture %d%%)",
                getName(), getYieldKg(), moisturePercent);
    }
}