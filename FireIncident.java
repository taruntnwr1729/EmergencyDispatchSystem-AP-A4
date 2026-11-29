public class FireIncident extends Incident {
    private double affectedArea;
    private boolean hazardousMaterial;

    public FireIncident(String id, String description, double distance, int severity,
                        double affectedArea, boolean hazardousMaterial) {
        super(id, description, distance, severity);
        if (affectedArea < 0) throw new InvalidOperationException("Affected area cannot be negative.");
        this.affectedArea = affectedArea;
        this.hazardousMaterial = hazardousMaterial;
    }

    @Override public String getRequiredCapability() { return "FIRE"; }
    @Override public double getPriorityWeight() { return 7.0 * getSeverity() + (hazardousMaterial ? 15.0 : 0.0); }
    @Override public double getWorkload() { return 300.0 * getSeverity() + 0.2 * affectedArea; }

    public double getAffectedArea() { return affectedArea; }
    public boolean isHazardousMaterial() { return hazardousMaterial; }
}
