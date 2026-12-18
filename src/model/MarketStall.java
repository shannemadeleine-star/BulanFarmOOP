package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MarketStall {
    private final String stallName;
    private final List<FarmUnit> stockedUnits = new ArrayList<>();

    public MarketStall(String stallName) {
        if (stallName == null || stallName.isBlank()) {
            throw new IllegalArgumentException("Stall name is required.");
        }
        this.stallName = stallName.trim();
    }

    public void addUnit(FarmUnit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("FarmUnit cannot be null.");
        }
        stockedUnits.add(unit);
    }

    public void removeUnit(FarmUnit unit) {
        stockedUnits.remove(unit);
    }

    public void clearUnitsIfAny() {
        stockedUnits.clear();
    }

    public String getStallName() {
        return stallName;
    }

    public List<FarmUnit> getStockedUnits() {
        return Collections.unmodifiableList(stockedUnits);
    }
}