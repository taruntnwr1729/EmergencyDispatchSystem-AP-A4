public class Ambulance extends GroundResponseUnit implements FuelPowered, PatientCarrier {
    private static final double FUEL_CAPACITY = 80.0;
    private static final double FUEL_EFFICIENCY = 12.0;
    private static final int PATIENT_CAPACITY = 4;
    private double fuelLevel;
    private int currentPatients;

    public Ambulance(String id, String name, double speed, double trafficFactor) {
        this(id, name, speed, trafficFactor, FUEL_CAPACITY, 0.0, 0);
    }

    public Ambulance(String id, String name, double speed, double trafficFactor,
                     double fuelCapacityIgnored, double fuelLevel, int currentPatients) {
        super(id, name, speed, trafficFactor);
        if (fuelLevel < 0 || fuelLevel > FUEL_CAPACITY) throw new InvalidOperationException("Invalid ambulance fuel level.");
        if (currentPatients < 0 || currentPatients > PATIENT_CAPACITY) throw new InvalidOperationException("Invalid patient count.");
        this.fuelLevel = fuelLevel;
        this.currentPatients = currentPatients;
    }

    @Override public String getCapability() { return "MEDICAL"; }

    @Override public void move(double distance) {
        if (!hasFuelFor(distance)) throw new InsufficientResourceException("Ambulance " + getId() + " has insufficient fuel.");
        consumeFuel(distance);
        super.move(distance);
    }

    @Override public boolean hasResourcesFor(Incident incident) {
        if (!(incident instanceof MedicalIncident)) return false;
        MedicalIncident m = (MedicalIncident) incident;
        return getPatientCapacity() - currentPatients >= m.getPatientCount()
                && hasFuelFor(2.0 * incident.getDistanceFromBase());
    }

    @Override public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy) + 3.0 * currentPatients;
        if (policy.isLowFuel(this)) score += policy.getLowFuelPenalty();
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
        if (distance < 0) return false;
        return distance / FUEL_EFFICIENCY <= fuelLevel + 1e-9;
    }

    @Override public void boardPatients(int number) {
        if (number < 0 || currentPatients + number > PATIENT_CAPACITY)
            throw new InsufficientResourceException("Patient capacity exceeded.");
        currentPatients += number;
    }
    @Override public void releasePatients(int number) {
        if (number < 0 || number > currentPatients)
            throw new InvalidOperationException("Cannot release more patients than currently present.");
        currentPatients -= number;
    }
    @Override public int getPatientCapacity() { return PATIENT_CAPACITY; }
    @Override public int getCurrentPatients() { return currentPatients; }

    public String displayInfo() {
        return super.displayInfo() + String.format(" | fuel=%.2f/%.2f L | patients=%d/%d",
                fuelLevel, FUEL_CAPACITY, currentPatients, PATIENT_CAPACITY);
    }
}
