public class FireEngine extends GroundResponseUnit implements FuelPowered, WaterCarrier {
    private static final double FUEL_CAPACITY = 150.0;
    private static final double FUEL_EFFICIENCY = 5.0;
    private static final double WATER_CAPACITY = 3000.0;
    private double fuelLevel;
    private double waterLevel;

    public FireEngine(String id, String name, double speed, double trafficFactor) {
        this(id, name, speed, trafficFactor, 0.0, 0.0);
    }

    public FireEngine(String id, String name, double speed, double trafficFactor,
                      double fuelLevel, double waterLevel) {
        super(id, name, speed, trafficFactor);
        if (fuelLevel < 0 || fuelLevel > FUEL_CAPACITY) throw new InvalidOperationException("Invalid fire-engine fuel level.");
        if (waterLevel < 0 || waterLevel > WATER_CAPACITY) throw new InvalidOperationException("Invalid water level.");
        this.fuelLevel = fuelLevel;
        this.waterLevel = waterLevel;
    }

    @Override public String getCapability() { return "FIRE"; }

    @Override public void move(double distance) {
        if (!hasFuelFor(distance)) throw new InsufficientResourceException("Fire engine " + getId() + " has insufficient fuel.");
        consumeFuel(distance);
        super.move(distance);
    }

    @Override public boolean hasResourcesFor(Incident incident) {
        return incident instanceof FireIncident
                && hasFuelFor(2.0 * incident.getDistanceFromBase())
                && waterLevel + 1e-9 >= incident.getWorkload();
    }

    @Override public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        if (policy.isLowFuel(this)) score += policy.getLowFuelPenalty();
        if (policy.isLowWater(this)) score += policy.getLowWaterPenalty();
        return score;
    }

    @Override public void refuel(double amount) {
        if (amount <= 0) throw new InvalidOperationException("Refuelling amount must be positive.");
        fuelLevel = Math.min(FUEL_CAPACITY, fuelLevel + amount);
    }
    @Override public double getFuelLevel() { return fuelLevel; }
    @Override public double getFuelCapacity() { return FUEL_CAPACITY; }
    @Override public double consumeFuel(double distance) {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        double required = distance / FUEL_EFFICIENCY;
        if (required > fuelLevel + 1e-9) throw new InsufficientResourceException("Insufficient fuel.");
        fuelLevel -= required;
        return required;
    }
    @Override public boolean hasFuelFor(double distance) {
        return distance >= 0 && distance / FUEL_EFFICIENCY <= fuelLevel + 1e-9;
    }

    @Override public void refillWater(double amount) {
        if (amount <= 0) throw new InvalidOperationException("Water refill amount must be positive.");
        waterLevel = Math.min(WATER_CAPACITY, waterLevel + amount);
    }
    @Override public void useWater(double amount) {
        if (amount < 0 || amount > waterLevel + 1e-9) throw new InsufficientResourceException("Insufficient water.");
        waterLevel -= amount;
    }

    @Override public double getWaterLevel() { return waterLevel; }
    @Override public double getWaterCapacity() { return WATER_CAPACITY; }

    public String displayInfo() {
        return super.displayInfo() + String.format(" | fuel=%.2f/%.2f L | water=%.2f/%.2f L",
                fuelLevel, FUEL_CAPACITY, waterLevel, WATER_CAPACITY);
    }
}
