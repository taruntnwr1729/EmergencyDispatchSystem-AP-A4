public class EmergencyPowerUnit extends GroundResponseUnit implements FuelPowered, SupplyCarrier {
    private static final double FUEL_CAPACITY = 120.0;
    private static final double FUEL_EFFICIENCY = 8.0;
    private static final int SUPPLY_CAPACITY = 40;
    private double fuelLevel;
    private int supplyLevel;

    public EmergencyPowerUnit(String id, String name, double speed, double trafficFactor) {
        this(id, name, speed, trafficFactor, 0.0, 0);
    }

    public EmergencyPowerUnit(String id, String name, double speed, double trafficFactor,
                              double fuelLevel, int supplyLevel) {
        super(id, name, speed, trafficFactor);
        if (fuelLevel < 0 || fuelLevel > FUEL_CAPACITY || supplyLevel < 0 || supplyLevel > SUPPLY_CAPACITY)
            throw new InvalidOperationException("Invalid power-unit resource state.");
        this.fuelLevel = fuelLevel;
        this.supplyLevel = supplyLevel;
    }

    @Override 
    public String getCapability() { 
        return "EMERGENCY_POWER"; 
    }

    @Override
    public boolean canHandle(Incident incident) {
        if (incident == null) return false;
        return incident instanceof PowerFailureIncident 
            || getCapability().equalsIgnoreCase(incident.getRequiredCapability());
    }

    @Override 
    public void move(double distance) {
        if (!hasFuelFor(distance)) throw new InsufficientResourceException("Insufficient power-unit fuel.");
        consumeFuel(distance);
        super.move(distance);
    }

    @Override 
    public boolean hasResourcesFor(Incident incident) {
        return incident instanceof PowerFailureIncident
                && hasFuelFor(2 * incident.getDistanceFromBase())
                && supplyLevel > 0;
    }

    @Override 
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        if (policy.isLowFuel(this)) score += policy.getLowFuelPenalty();
        if (policy.isLowSupply(this)) score += policy.getLowSupplyPenalty();
        return score;
    }

    @Override 
    public void refuel(double amount) {
        if (amount <= 0) throw new InvalidOperationException("Refuelling amount must be positive.");
        fuelLevel = Math.min(FUEL_CAPACITY, fuelLevel + amount);
    }

    @Override public double getFuelLevel() { return fuelLevel; }
    @Override public double getFuelCapacity() { return FUEL_CAPACITY; }

    @Override 
    public double consumeFuel(double distance) {
        double required = distance / FUEL_EFFICIENCY;
        if (distance < 0 || required > fuelLevel + 1e-9) throw new InsufficientResourceException("Insufficient fuel.");
        fuelLevel -= required;
        return required;
    }

    @Override 
    public boolean hasFuelFor(double distance) { 
        return distance >= 0 && distance / FUEL_EFFICIENCY <= fuelLevel + 1e-9; 
    }

    @Override 
    public void loadSupplies(int number) {
        if (number <= 0) throw new InvalidOperationException("Supply load amount must be positive.");
        supplyLevel = Math.min(SUPPLY_CAPACITY, supplyLevel + number);
    }

    @Override 
    public void useSupplies(int number) {
        if (number < 0 || number > supplyLevel) throw new InsufficientResourceException("Insufficient supplies.");
        supplyLevel -= number;
    }

    @Override public int getSupplyLevel() { return supplyLevel; }
    @Override public int getSupplyCapacity() { return SUPPLY_CAPACITY; }

    @Override
    public String displayInfo() { 
        return super.displayInfo() + String.format(" | fuel=%.2f/%.2f L | supplies=%d/%d", fuelLevel, FUEL_CAPACITY, supplyLevel, SUPPLY_CAPACITY); 
    }
}