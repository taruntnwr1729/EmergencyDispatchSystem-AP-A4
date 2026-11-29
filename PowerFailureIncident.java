public class PowerFailureIncident extends Incident {
    private int households;
    private boolean hospitalAffected;

    public PowerFailureIncident(String id, String description, double distance, int severity,
                                int households, boolean hospitalAffected) {
        super(id, description, distance, severity);
        if (households < 0) throw new InvalidOperationException("Households cannot be negative.");
        this.households = households;
        this.hospitalAffected = hospitalAffected;
    }
    @Override public String getRequiredCapability() { return "EMERGENCY_POWER"; }
    @Override public double getPriorityWeight() { return 9.0 * getSeverity() + (hospitalAffected ? 25 : 0) + households / 100.0; }
    @Override public double getWorkload() { return Math.ceil(getSeverity() * 2.0 + households / 250.0); }
    public int getHouseholds() { return households; }
    public boolean isHospitalAffected() { return hospitalAffected; }
}
