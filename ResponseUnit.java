public class ResponseUnit {
    private String id;
    private String name;
    private double maxSpeed;
    private double totalDistanceTravelled;
    private boolean available;
    private String assignedIncidentId;
    private int completedIncidents;

    public ResponseUnit(String id, String name, double maxSpeed) {
        if (id == null || id.trim().isEmpty()) throw new InvalidOperationException("Unit ID cannot be null or empty.");
        if (name == null || name.trim().isEmpty()) throw new InvalidOperationException("Unit name cannot be null or empty.");
        if (maxSpeed <= 0) throw new InvalidOperationException("Maximum speed must be greater than zero.");
        this.id = id.trim();
        this.name = name.trim();
        this.maxSpeed = maxSpeed;
        this.totalDistanceTravelled = 0.0;
        this.available = true;
        this.assignedIncidentId = null;
        this.completedIncidents = 0;
    }

    public void move(double distance) {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        totalDistanceTravelled += distance;
        System.out.printf("Unit %s travelling %.2f km.%n", id, distance);
    }

    public double estimateArrivalTime(double distance) {
        if (distance < 0) throw new InvalidOperationException("Distance cannot be negative.");
        return distance / maxSpeed;
    }

    public String getCapability() { return "GENERAL"; }

    public boolean canHandle(Incident incident) {
        if (incident == null) return false;
        return "GENERAL".equals(getCapability()) || getCapability().equals(incident.getRequiredCapability());
    }

    public boolean hasResourcesFor(Incident incident) {
        return true;
    }

    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        if (incident == null || policy == null) throw new InvalidOperationException("Incident and policy are required.");
        return estimateArrivalTime(incident.getDistanceFromBase()) * 60.0 - incident.getPriorityWeight();
    }

    public void assignIncident(String incidentId) {
        if (!available) throw new InvalidOperationException("Unit " + id + " is already assigned.");
        if (incidentId == null || incidentId.trim().isEmpty()) throw new InvalidOperationException("Incident ID is required.");
        available = false;
        assignedIncidentId = incidentId;
    }

    public void releaseCurrentIncident() {
        available = true;
        assignedIncidentId = null;
    }

    public void incrementCompletedIncidents() {
        completedIncidents++;
    }

    public boolean isAvailable() { return available; }
    public String getAssignedIncidentId() { return assignedIncidentId; }
    public String getId() { return id; }
    public String getName() { return name; }
    public double getMaxSpeed() { return maxSpeed; }
    public double getTotalDistanceTravelled() { return totalDistanceTravelled; }
    public int getCompletedIncidents() { return completedIncidents; }

    public void setTotalDistanceTravelled(double value) {
        if (value < 0) throw new InvalidOperationException("Distance cannot be negative.");
        totalDistanceTravelled = value;
    }
    public void setOperationalState(boolean available, String assignedIncidentId, int completedIncidents) {
        if (completedIncidents < 0) throw new InvalidOperationException("Completed incidents cannot be negative.");
        this.available = available;
        this.assignedIncidentId = assignedIncidentId;
        this.completedIncidents = completedIncidents;
    }

    public String displayInfo() {
        return String.format("%s | %s | capability=%s | speed=%.2f km/h | available=%s | assigned=%s | distance=%.2f km | completed=%d",
                id, name, getCapability(), maxSpeed, available, assignedIncidentId, totalDistanceTravelled, completedIncidents);
    }
}
