public class SearchDrone extends ResponseUnit implements BatteryPowered {
    private static final double BATTERY_CAPACITY = 100.0;
    private static final double TRAVEL_CONSUMPTION = 0.6;
    private double batteryLevel;

    public SearchDrone(String id, String name, double speed) {
        this(id, name, speed, 0.0);
    }

    public SearchDrone(String id, String name, double speed, double batteryLevel) {
        super(id, name, speed);
        if (batteryLevel < 0 || batteryLevel > BATTERY_CAPACITY) throw new InvalidOperationException("Invalid drone battery level.");
        this.batteryLevel = batteryLevel;
    }

    @Override public String getCapability() { return "SEARCH"; }

    @Override public double estimateArrivalTime(double distance) {
        return super.estimateArrivalTime(distance) * 0.85;
    }

    @Override public void move(double distance) {
        if (!hasBatteryFor(distance * TRAVEL_CONSUMPTION))
            throw new InsufficientResourceException("Drone " + getId() + " has insufficient battery.");
        consumeBattery(distance * TRAVEL_CONSUMPTION);
        System.out.printf("Drone %s flying %.2f km on a direct path.%n", getId(), distance);
        super.move(distance);
    }

    @Override public boolean hasResourcesFor(Incident incident) {
        return incident instanceof SearchIncident
                && hasBatteryFor(2.0 * incident.getDistanceFromBase() * TRAVEL_CONSUMPTION + incident.getWorkload());
    }

    @Override public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        if (policy.isLowBattery(this)) score += policy.getLowBatteryPenalty();
        return score;
    }

    @Override public void recharge(double amount) {
        if (amount <= 0) throw new InvalidOperationException("Recharge amount must be positive.");
        batteryLevel = Math.min(BATTERY_CAPACITY, batteryLevel + amount);
    }
    @Override public double getBatteryLevel() { return batteryLevel; }
    @Override public double getBatteryCapacity() { return BATTERY_CAPACITY; }
    @Override public double consumeBattery(double amount) {
        if (amount < 0) throw new InvalidOperationException("Battery consumption cannot be negative.");
        if (amount > batteryLevel + 1e-9) throw new InsufficientResourceException("Insufficient battery.");
        batteryLevel -= amount;
        return amount;
    }
    @Override public boolean hasBatteryFor(double amount) {
        return amount >= 0 && amount <= batteryLevel + 1e-9;
    }

    public String displayInfo() {
        return super.displayInfo() + String.format(" | battery=%.2f/%.2f",
                batteryLevel, BATTERY_CAPACITY);
    }
}
