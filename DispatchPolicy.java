public class DispatchPolicy {
    private double lowFuelThreshold;
    private double lowFuelPenalty;
    private double lowBatteryThreshold;
    private double lowBatteryPenalty;
    private double lowWaterThreshold;
    private double lowWaterPenalty;
    private double lowSupplyThreshold;
    private double lowSupplyPenalty;

    public DispatchPolicy() {
        this(0.25, 12, 0.30, 15, 0.40, 20, 0.25, 10);
    }

    public DispatchPolicy(double lowFuelThreshold, double lowFuelPenalty,
                           double lowBatteryThreshold, double lowBatteryPenalty,
                           double lowWaterThreshold, double lowWaterPenalty,
                           double lowSupplyThreshold, double lowSupplyPenalty) {
        validateFraction(lowFuelThreshold, "lowFuelThreshold");
        validateFraction(lowBatteryThreshold, "lowBatteryThreshold");
        validateFraction(lowWaterThreshold, "lowWaterThreshold");
        validateFraction(lowSupplyThreshold, "lowSupplyThreshold");
        if (lowFuelPenalty < 0 || lowBatteryPenalty < 0 || lowWaterPenalty < 0 || lowSupplyPenalty < 0) {
            throw new InvalidOperationException("Policy penalties cannot be negative.");
        }
        this.lowFuelThreshold = lowFuelThreshold;
        this.lowFuelPenalty = lowFuelPenalty;
        this.lowBatteryThreshold = lowBatteryThreshold;
        this.lowBatteryPenalty = lowBatteryPenalty;
        this.lowWaterThreshold = lowWaterThreshold;
        this.lowWaterPenalty = lowWaterPenalty;
        this.lowSupplyThreshold = lowSupplyThreshold;
        this.lowSupplyPenalty = lowSupplyPenalty;
    }

    private void validateFraction(double value, String name) {
        if (value < 0 || value > 1) {
            throw new InvalidOperationException(name + " must be between 0 and 1.");
        }
    }

    public double getLowFuelThreshold() { return lowFuelThreshold; }
    public double getLowFuelPenalty() { return lowFuelPenalty; }
    public double getLowBatteryThreshold() { return lowBatteryThreshold; }
    public double getLowBatteryPenalty() { return lowBatteryPenalty; }
    public double getLowWaterThreshold() { return lowWaterThreshold; }
    public double getLowWaterPenalty() { return lowWaterPenalty; }
    public double getLowSupplyThreshold() { return lowSupplyThreshold; }
    public double getLowSupplyPenalty() { return lowSupplyPenalty; }

    public boolean isLowFuel(FuelPowered unit) {
        return unit.getFuelLevel() < lowFuelThreshold * unit.getFuelCapacity();
    }
    public boolean isLowBattery(BatteryPowered unit) {
        return unit.getBatteryLevel() < lowBatteryThreshold * unit.getBatteryCapacity();
    }
    public boolean isLowWater(WaterCarrier unit) {
        return unit.getWaterLevel() < lowWaterThreshold * unit.getWaterCapacity();
    }
    public boolean isLowSupply(SupplyCarrier unit) {
        return unit.getSupplyLevel() < lowSupplyThreshold * unit.getSupplyCapacity();
    }

    public void setLowFuelThreshold(double value) { validateFraction(value, "lowFuelThreshold"); lowFuelThreshold = value; }
    public void setLowFuelPenalty(double value) { if (value < 0) throw new InvalidOperationException("Penalty cannot be negative."); lowFuelPenalty = value; }
    public void setLowBatteryThreshold(double value) { validateFraction(value, "lowBatteryThreshold"); lowBatteryThreshold = value; }
    public void setLowBatteryPenalty(double value) { if (value < 0) throw new InvalidOperationException("Penalty cannot be negative."); lowBatteryPenalty = value; }
    public void setLowWaterThreshold(double value) { validateFraction(value, "lowWaterThreshold"); lowWaterThreshold = value; }
    public void setLowWaterPenalty(double value) { if (value < 0) throw new InvalidOperationException("Penalty cannot be negative."); lowWaterPenalty = value; }
    public void setLowSupplyThreshold(double value) { validateFraction(value, "lowSupplyThreshold"); lowSupplyThreshold = value; }
    public void setLowSupplyPenalty(double value) { if (value < 0) throw new InvalidOperationException("Penalty cannot be negative."); lowSupplyPenalty = value; }
}
