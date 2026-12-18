package model;

public class FishPond extends FarmUnit {
    private double oxygenMgL; // invariant: >= 0

    public FishPond(String id, String name, double oxygenMgL) {
        super(id, name, 15.0);
        setOxygenMgL(oxygenMgL);
    }

    public double getOxygenMgL() {
        return oxygenMgL;
    }

    public void setOxygenMgL(double oxygenMgL) {
        if (oxygenMgL < 0 || oxygenMgL > 20) {
            throw new IllegalArgumentException("Oxygen must be between 0.0 and 20.0 mg/L.");
        }
        this.oxygenMgL = oxygenMgL;
    }

    @Override
    public void advanceDay() {
        double growth = (oxygenMgL >= 5.0) ? 6.0 : 2.0;
        setYieldKg(getYieldKg() + growth);
    }

    @Override
    public String harvestYield() {
        return String.format("Pond [%s]: harvested %.1f kg bangus/tilapia (O2: %.1f mg/L)",
                getName(), getYieldKg(), oxygenMgL);
    }
}