/**
 * Root class of the incident inheritance hierarchy representing an emergency incident.
 * Encapsulates core state including incident identification, description, location,
 * severity level, status, and assigned response unit.
 *
 * Subclasses (e.g., MedicalIncident, FireIncident) override capability, priority,
 * and workload methods to implement subtype-specific calculations.
 */

public class Incident {
    public static final String OPEN = "OPEN";
    public static final String ASSIGNED = "ASSIGNED";
    public static final String RESOLVED = "RESOLVED";

    private String id;
    private String description;
    private double distanceFromBase;
    private int severity;
    private String status;
    private String assignedUnitId;

    public Incident(String id, String description, double distanceFromBase, int severity) {
        if (id == null || id.trim().isEmpty()) throw new InvalidOperationException("Incident ID cannot be null or empty.");
        if (description == null || description.trim().isEmpty()) throw new InvalidOperationException("Description cannot be null or empty.");
        if (distanceFromBase < 0) throw new InvalidOperationException("Distance cannot be negative.");
        if (severity < 1 || severity > 5) throw new InvalidOperationException("Severity must be between 1 and 5.");
        this.id = id.trim();
        this.description = description.trim();
        this.distanceFromBase = distanceFromBase;
        this.severity = severity;
        this.status = OPEN;
        this.assignedUnitId = null;
    }

    public String getRequiredCapability() { return "GENERAL"; }
    public double getPriorityWeight() { return severity * 5.0; }
    public double getWorkload() { return severity; }

    public void assignUnit(String unitId) {
        if (RESOLVED.equals(status)) throw new InvalidOperationException("A resolved incident cannot be assigned again.");
        if (!OPEN.equals(status)) throw new InvalidOperationException("Incident is not OPEN.");
        if (unitId == null || unitId.trim().isEmpty()) throw new InvalidOperationException("Unit ID is required.");
        assignedUnitId = unitId;
        status = ASSIGNED;
    }

    public void resolve() {
        if (!ASSIGNED.equals(status)) throw new InvalidOperationException("Only an ASSIGNED incident can be resolved.");
        status = RESOLVED;
    }


    //GETTERS AND UTILITY METHODS

    public String getId() { return id; }
    public String getDescription() { return description; }
    public double getDistanceFromBase() { return distanceFromBase; }
    public int getSeverity() { return severity; }
    public String getStatus() { return status; }
    public String getAssignedUnitId() { return assignedUnitId; }

    public void restoreState(String status, String assignedUnitId) {
        if (!OPEN.equals(status) && !ASSIGNED.equals(status) && !RESOLVED.equals(status))
            throw new InvalidOperationException("Invalid incident status: " + status);
        if (ASSIGNED.equals(status) && (assignedUnitId == null || assignedUnitId.isEmpty()))
            throw new InvalidOperationException("Assigned incidents must have an assigned unit.");
        this.status = status;
        this.assignedUnitId = assignedUnitId;
    }

    public String displayInfo() {
        return String.format("%s | %s | capability=%s | distance=%.2f km | severity=%d | priority=%.2f | workload=%.2f | status=%s | unit=%s",
                id, description, getRequiredCapability(), distanceFromBase, severity, getPriorityWeight(), getWorkload(), status, assignedUnitId);
    }
}
