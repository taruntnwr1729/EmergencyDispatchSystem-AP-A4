import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Central operational controller maintaining the state of all response units and incidents.
 * Refactored for Assignment 2 using the Java Generic Collections Framework (HashMap, ArrayList, HashSet),
 * and extended for Assignment 4 with focused synchronization and active-simulation tracking.
 */
public class DispatchManager {
    private HashMap<String, ResponseUnit> units;
    private HashMap<String, Incident> incidents;
    private DispatchPolicy policy;
    private final HashSet<String> activeSimulations;

    public DispatchManager() {
        this(new DispatchPolicy());
    }

    public DispatchManager(DispatchPolicy policy) {
        if (policy == null) throw new InvalidOperationException("Dispatch policy cannot be null.");
        this.units = new HashMap<>();
        this.incidents = new HashMap<>();
        this.policy = policy;
        this.activeSimulations = new HashSet<>();
    }

    // Overloaded constructor for backward compatibility with Assignment 1 callers
    public DispatchManager(int unitCapacity, int incidentCapacity, DispatchPolicy policy) {
        this(policy);
    }

    // ==================== ASSIGNMENT 4: SIMULATION LIFECYCLE & SYNCHRONIZATION ====================

    /**
     * Atomically validates that an incident exists, is ASSIGNED, and does not already have
     * an active response simulation, registers it as active, and computes its simulated delay.
     *
     * Delay rule: 3000 ms base + 1000 ms * incident severity (4.0 s for severity 1 to 8.0 s for severity 5).
     */
    public synchronized long beginResponseSimulation(String incidentId) {
        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new InvalidOperationException("Incident ID is required.");
        }
        String id = incidentId.trim();
        Incident incident = findIncident(id);
        if (incident == null) {
            throw new InvalidOperationException("Incident not found: " + id);
        }
        if (!Incident.ASSIGNED.equals(incident.getStatus())) {
            throw new InvalidOperationException(
                    "Incident " + id + " must be ASSIGNED before starting response simulation (current status: "
                            + incident.getStatus() + ").");
        }
        if (activeSimulations.contains(id)) {
            throw new InvalidOperationException("Response simulation for incident " + id + " is already running.");
        }
        activeSimulations.add(id);
        return 3000L + (incident.getSeverity() * 1000L);
    }

    public synchronized void endResponseSimulation(String incidentId) {
        if (incidentId != null) {
            activeSimulations.remove(incidentId.trim());
        }
    }

    public synchronized boolean isSimulationActive(String incidentId) {
        if (incidentId == null) return false;
        return activeSimulations.contains(incidentId.trim());
    }

    public synchronized boolean hasActiveSimulations() {
        return !activeSimulations.isEmpty();
    }

    public synchronized ArrayList<String> getActiveSimulationIds() {
        ArrayList<String> ids = new ArrayList<>(activeSimulations);
        Collections.sort(ids);
        return ids;
    }

    public synchronized ArrayList<ResponseUnit> getAllUnitsSnapshot() {
        return new ArrayList<>(units.values());
    }

    public synchronized ArrayList<Incident> getAllIncidentsSnapshot() {
        return new ArrayList<>(incidents.values());
    }

    // ==================== 4.1 ADDING OBJECTS ====================
    public synchronized void addUnit(ResponseUnit unit) {
        if (unit == null) throw new InvalidOperationException("Unit cannot be null.");
        if (units.containsKey(unit.getId())) {
            throw new DuplicateIdException("Duplicate unit ID: " + unit.getId());
        }
        units.put(unit.getId(), unit);
    }

    public synchronized void addIncident(Incident incident) {
        if (incident == null) throw new InvalidOperationException("Incident cannot be null.");
        if (incidents.containsKey(incident.getId())) {
            throw new DuplicateIdException("Duplicate incident ID: " + incident.getId());
        }
        incidents.put(incident.getId(), incident);
    }

    // ==================== 4.2 SEARCHING ====================
    public synchronized ResponseUnit findUnit(String id) {
        if (id == null) return null;
        return units.get(id);
    }

    public synchronized Incident findIncident(String id) {
        if (id == null) return null;
        return incidents.get(id);
    }

    // ==================== 4.3 REMOVING OBJECTS ====================
    public synchronized void removeUnit(String id) {
        if (id == null || !units.containsKey(id)) {
            throw new InvalidOperationException("Unit not found: " + id);
        }
        ResponseUnit unit = units.get(id);
        if (!unit.isAvailable()) {
            throw new InvalidOperationException("Assigned unit cannot be removed.");
        }
        units.remove(id);
    }

    public synchronized void removeIncident(String id) {
        if (id == null || !incidents.containsKey(id)) {
            throw new InvalidOperationException("Incident not found: " + id);
        }
        Incident incident = incidents.get(id);
        if (Incident.ASSIGNED.equals(incident.getStatus())) {
            throw new InvalidOperationException("Assigned incident cannot be removed.");
        }
        incidents.remove(id);
    }

    // ==================== 5. QUERY RESULTS USING ARRAYLIST ====================
    public synchronized ArrayList<ResponseUnit> getAvailableUnits() {
        ArrayList<ResponseUnit> availableUnits = new ArrayList<>();
        for (ResponseUnit unit : units.values()) {
            if (unit.isAvailable()) {
                availableUnits.add(unit);
            }
        }
        return availableUnits;
    }

    public synchronized ArrayList<Incident> getIncidentsByStatus(String status) {
        ArrayList<Incident> matchingIncidents = new ArrayList<>();
        if (status == null) return matchingIncidents;
        for (Incident incident : incidents.values()) {
            if (status.equalsIgnoreCase(incident.getStatus())) {
                matchingIncidents.add(incident);
            }
        }
        return matchingIncidents;
    }

    // ==================== 6. DISTINCT CAPABILITIES USING HASHSET ====================
    public synchronized HashSet<String> getDistinctCapabilities() {
        HashSet<String> capabilities = new HashSet<>();
        for (ResponseUnit unit : units.values()) {
            String cap = unit.getCapability();
            if (cap != null && !cap.trim().isEmpty()) {
                capabilities.add(cap.toUpperCase());
            }
        }
        return capabilities;
    }

    // ==================== 7. SORTING VIEWS USING COMPARATOR ====================
    public synchronized ArrayList<ResponseUnit> getUnitsSortedByDistance() {
        ArrayList<ResponseUnit> sortedList = new ArrayList<>(units.values());
        Collections.sort(sortedList, new UnitDistanceComparator());
        return sortedList;
    }

    public synchronized ArrayList<Incident> getIncidentsSortedByPriority() {
        ArrayList<Incident> sortedList = new ArrayList<>(incidents.values());
        Collections.sort(sortedList, new IncidentPriorityComparator());
        return sortedList;
    }

    // ==================== 8. DISPATCH LOGIC ====================
    public synchronized ResponseUnit dispatchBestUnit(String incidentId) {
        Incident incident = findIncident(incidentId);
        if (incident == null) throw new InvalidOperationException("Incident not found: " + incidentId);
        if (!Incident.OPEN.equals(incident.getStatus())) throw new InvalidOperationException("Incident must be OPEN.");

        ResponseUnit best = null;
        double bestScore = Double.POSITIVE_INFINITY;

        for (ResponseUnit unit : units.values()) {
            if (!unit.isAvailable()) continue;
            if (!unit.canHandle(incident)) continue;
            if (!unit.hasResourcesFor(incident)) continue;
            double score = unit.calculateDispatchScore(incident, policy);
            if (best == null || score < bestScore - 1e-9
                    || (Math.abs(score - bestScore) <= 1e-9 && unit.getId().compareTo(best.getId()) < 0)) {
                best = unit;
                bestScore = score;
            }
        }

        if (best == null) throw new NoSuitableUnitException("No suitable response unit exists for incident " + incidentId);

        best.assignIncident(incident.getId());
        incident.assignUnit(best.getId());
        best.move(incident.getDistanceFromBase());
        return best;
    }

    /**
     * Builds the dispatch-preview text for an OPEN incident: every unit is listed as ELIGIBLE
     * (with its dispatch score) or REJECTED (with the reason), followed by the best candidate.
     * Returning a String lets the console and the Assignment 3 GUI show exactly the same text.
     */
    public synchronized String describeDispatchCandidates(String incidentId) {
        Incident incident = findIncident(incidentId);
        if (incident == null) throw new InvalidOperationException("Incident not found: " + incidentId);
        if (!Incident.OPEN.equals(incident.getStatus())) throw new InvalidOperationException("Incident must be OPEN.");

        StringBuilder sb = new StringBuilder();
        sb.append("Incident: ").append(incident.getId()).append('\n');
        sb.append("Description: ").append(incident.getDescription()).append('\n');
        sb.append("Severity: ").append(incident.getSeverity()).append('\n');

        ArrayList<ResponseUnit> ordered = new ArrayList<>(units.values());
        Collections.sort(ordered, (a, b) -> a.getId().compareTo(b.getId()));

        ResponseUnit best = null;
        double bestScore = Double.POSITIVE_INFINITY;

        for (ResponseUnit unit : ordered) {
            String reason = null;
            if (!unit.isAvailable()) reason = "Currently assigned";
            else if (!unit.canHandle(incident)) reason = "Capability mismatch";
            else if (!unit.hasResourcesFor(incident)) reason = resourceFailureReason(unit, incident);

            if (reason != null) {
                sb.append(unit.getId()).append(" REJECTED ").append(reason).append('\n');
            } else {
                double score = unit.calculateDispatchScore(incident, policy);
                sb.append(String.format("%s ELIGIBLE Score = %.2f\n", unit.getId(), score));
                if (best == null || score < bestScore - 1e-9
                        || (Math.abs(score - bestScore) <= 1e-9 && unit.getId().compareTo(best.getId()) < 0)) {
                    best = unit; bestScore = score;
                }
            }
        }
        if (best == null) sb.append("Best candidate: NONE\n");
        else sb.append("Best candidate: ").append(best.getId()).append('\n');
        return sb.toString();
    }

    /** Console version of the preview (unchanged behaviour for the Assignment 2 CLI). */
    public void displayDispatchCandidates(String incidentId) {
        System.out.print(describeDispatchCandidates(incidentId));
    }

    private String resourceFailureReason(ResponseUnit unit, Incident incident) {
        if (unit instanceof FuelPowered && incident.getDistanceFromBase() > 0) {
            FuelPowered f = (FuelPowered) unit;
            if (!f.hasFuelFor(2 * incident.getDistanceFromBase())) return "Insufficient fuel";
        }
        if (unit instanceof BatteryPowered) {
            BatteryPowered b = (BatteryPowered) unit;
            if (incident instanceof SearchIncident &&
                    !b.hasBatteryFor(2 * incident.getDistanceFromBase() * 0.6 + incident.getWorkload()))
                return "Insufficient battery";
        }
        if (unit instanceof WaterCarrier && incident instanceof FireIncident) {
            WaterCarrier w = (WaterCarrier) unit;
            if (w.getWaterLevel() < incident.getWorkload()) return "Insufficient water";
        }
        if (unit instanceof SupplyCarrier) {
            SupplyCarrier s = (SupplyCarrier) unit;
            if (s.getSupplyLevel() < (int)Math.ceil(incident.getWorkload())) return "Insufficient supplies";
        }
        if (unit instanceof PatientCarrier) {
            PatientCarrier p = (PatientCarrier) unit;
            if (incident instanceof MedicalIncident) {
                if (p.getPatientCapacity() - p.getCurrentPatients() < ((MedicalIncident)incident).getPatientCount())
                    return "Insufficient patient capacity";
            }
        }
        return "Insufficient resources";
    }

    public synchronized void resolveIncident(String incidentId) {
        Incident incident = findIncident(incidentId);
        if (incident == null) throw new InvalidOperationException("Incident not found: " + incidentId);
        if (!Incident.ASSIGNED.equals(incident.getStatus())) throw new InvalidOperationException("Incident must be ASSIGNED.");

        ResponseUnit unit = findUnit(incident.getAssignedUnitId());
        if (unit == null) throw new InvalidOperationException("Assigned response unit not found.");

        if (unit instanceof PatientCarrier) {
            PatientCarrier carrier = (PatientCarrier) unit;
            int patients = 0;
            if (incident instanceof MedicalIncident) patients = ((MedicalIncident)incident).getPatientCount();
            if (patients > 0) {
                carrier.boardPatients(patients);
                carrier.releasePatients(patients);
            }
        }
        if (unit instanceof WaterCarrier && incident instanceof FireIncident) {
            ((WaterCarrier) unit).useWater(incident.getWorkload());
        }
        if (unit instanceof SupplyCarrier &&
                (incident instanceof InfrastructureIncident || incident instanceof PowerFailureIncident)) {
            ((SupplyCarrier) unit).useSupplies((int)Math.ceil(incident.getWorkload()));
        }
        if (unit instanceof BatteryPowered && incident instanceof SearchIncident) {
            ((BatteryPowered) unit).consumeBattery(incident.getWorkload());
        }

        unit.move(incident.getDistanceFromBase());
        unit.releaseCurrentIncident();
        unit.incrementCompletedIncidents();
        incident.resolve();
    }

    public synchronized void refuelAll(double amount) {
        if (amount <= 0) throw new InvalidOperationException("Refuelling amount must be positive.");
        for (ResponseUnit u : units.values())
            if (u instanceof FuelPowered) ((FuelPowered)u).refuel(amount);
    }

    public synchronized void rechargeAll(double amount) {
        if (amount <= 0) throw new InvalidOperationException("Recharge amount must be positive.");
        for (ResponseUnit u : units.values())
            if (u instanceof BatteryPowered) ((BatteryPowered)u).recharge(amount);
    }

    public synchronized void refillAllWater(double amount) {
        if (amount <= 0) throw new InvalidOperationException("Water refill amount must be positive.");
        for (ResponseUnit u : units.values())
            if (u instanceof WaterCarrier) ((WaterCarrier)u).refillWater(amount);
    }

    public synchronized void restockAllSupplies(int amount) {
        if (amount <= 0) throw new InvalidOperationException("Supply restock amount must be positive.");
        for (ResponseUnit u : units.values())
            if (u instanceof SupplyCarrier) ((SupplyCarrier)u).loadSupplies(amount);
    }

    // ==================== 9. COLLECTION-BASED SUMMARY REPORT ====================
    public synchronized String generateReport() {
        int available = 0, busy = 0, open = 0, assigned = 0, resolved = 0, unserviceable = 0;
        double maxDistance = -1.0;
        ResponseUnit maxDistanceUnit = null;
        Incident topOpenPriority = null;

        for (ResponseUnit u : units.values()) {
            if (u.isAvailable()) available++; else busy++;
            if (u.getTotalDistanceTravelled() > maxDistance) {
                maxDistance = u.getTotalDistanceTravelled();
                maxDistanceUnit = u;
            }
        }

        for (Incident in : incidents.values()) {
            if (Incident.OPEN.equals(in.getStatus())) {
                open++;
                if (topOpenPriority == null || in.getPriorityWeight() > topOpenPriority.getPriorityWeight()) {
                    topOpenPriority = in;
                }
                if (!hasServiceableUnit(in)) unserviceable++;
            } else if (Incident.ASSIGNED.equals(in.getStatus())) {
                assigned++;
            } else if (Incident.RESOLVED.equals(in.getStatus())) {
                resolved++;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========== SYSTEM REPORT ==========\n");
        sb.append("Total response units: ").append(units.size()).append('\n');
        sb.append("Available response units: ").append(available).append('\n');
        sb.append("Busy response units: ").append(busy).append('\n');
        sb.append("Total incidents: ").append(incidents.size()).append('\n');
        sb.append("Open incidents: ").append(open).append('\n');
        sb.append("Assigned incidents: ").append(assigned).append('\n');
        sb.append("Resolved incidents: ").append(resolved).append('\n');
        sb.append("Active background simulations: ").append(activeSimulations.size()).append('\n');
        sb.append("Distinct response-unit capabilities: ").append(getDistinctCapabilities()).append('\n');
        sb.append("Highest-priority OPEN incident: ").append(topOpenPriority == null ? "NONE" : topOpenPriority.getId()).append('\n');
        sb.append("Response unit with greatest distance travelled: ").append(maxDistanceUnit == null ? "NONE" : maxDistanceUnit.getId()).append('\n');
        sb.append("===================================\n");
        return sb.toString();
    }

    private boolean hasServiceableUnit(Incident incident) {
        for (ResponseUnit u : units.values()) {
            if (u.isAvailable() && u.canHandle(incident) && u.hasResourcesFor(incident)) return true;
        }
        return false;
    }

    public synchronized void displayUnserviceableIncidents() {
        System.out.println("Currently Unserviceable Incidents");
        boolean found = false;
        for (Incident in : incidents.values()) {
            if (Incident.OPEN.equals(in.getStatus()) && !hasServiceableUnit(in)) {
                found = true;
                System.out.println(in.getId() + " " + in.getRequiredCapability() + " " + resourceFailureReasonForIncident(in));
            }
        }
        if (!found) System.out.println("None. Every OPEN incident is currently serviceable.");
    }

    private String resourceFailureReasonForIncident(Incident incident) {
        boolean capabilityExists = false;
        for (ResponseUnit u : units.values()) {
            if (u.isAvailable() && u.canHandle(incident)) {
                capabilityExists = true;
                break;
            }
        }
        return capabilityExists ? "Insufficient resources" : "No suitable available unit";
    }

    public synchronized void listUnits() {
        if (units.isEmpty()) { System.out.println("No response units."); return; }
        for (ResponseUnit u : units.values()) System.out.println(u.displayInfo());
    }

    public synchronized void listIncidents() {
        if (incidents.isEmpty()) { System.out.println("No incidents."); return; }
        for (Incident in : incidents.values()) System.out.println(in.displayInfo());
    }

    public synchronized int getUnitCount() { return units.size(); }
    public synchronized int getIncidentCount() { return incidents.size(); }
    public HashMap<String, ResponseUnit> getUnits() { return units; }
    public HashMap<String, Incident> getIncidents() { return incidents; }
    public DispatchPolicy getPolicy() { return policy; }

    // ==================== 10. PERSISTENCE ====================
    public static ArrayList<String> findSavedStates(String directory) {
        ArrayList<String> prefixes = new ArrayList<>();
        File folder = new File(directory);
        File[] files = folder.listFiles();
        if (files == null) return prefixes;
        for (File file : files) {
            String name = file.getName();
            if (!name.endsWith("_units.csv")) continue;
            String prefix = name.substring(0, name.length() - "_units.csv".length());
            if (!prefix.isEmpty() && new File(folder, prefix + "_incidents.csv").isFile()) prefixes.add(prefix);
        }
        Collections.sort(prefixes);
        return prefixes;
    }

    public synchronized void saveState(String prefix) {
        if (hasActiveSimulations()) {
            throw new InvalidOperationException(
                    "Cannot save state while response simulations are active: " + getActiveSimulationIds());
        }
        if (prefix == null || prefix.trim().isEmpty()) throw new InvalidOperationException("File prefix is required.");
        saveUnits(prefix + "_units.csv");
        saveIncidents(prefix + "_incidents.csv");
    }

    private void saveUnits(String fileName) {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            out.println("type|id|name|speed|distance|available|assignedIncident|completed|traffic|fuel|battery|water|supplies|patients");
            for (ResponseUnit u : units.values()) {
                out.println(serializeUnit(u));
            }
        } catch (IOException e) {
            throw new InvalidOperationException("Could not save units: " + e.getMessage());
        }
    }

    private String serializeUnit(ResponseUnit u) {
        String type = "RESPONSE";
        String traffic = "", fuel = "", battery = "", water = "", supplies = "", patients = "";
        if (u instanceof Ambulance) {
            type = "AMBULANCE"; traffic = d(((Ambulance)u).getTrafficFactor()); fuel = d(((Ambulance)u).getFuelLevel()); patients = String.valueOf(((Ambulance)u).getCurrentPatients());
        } else if (u instanceof FireEngine) {
            type = "FIRE_ENGINE"; traffic = d(((FireEngine)u).getTrafficFactor()); fuel = d(((FireEngine)u).getFuelLevel()); water = d(((FireEngine)u).getWaterLevel());
        } else if (u instanceof RepairVan) {
            type = "REPAIR_VAN"; traffic = d(((RepairVan)u).getTrafficFactor()); fuel = d(((RepairVan)u).getFuelLevel()); supplies = String.valueOf(((RepairVan)u).getSupplyLevel());
        } else if (u instanceof SearchDrone) {
            type = "SEARCH_DRONE"; battery = d(((SearchDrone)u).getBatteryLevel());
        } else if (u instanceof EmergencyPowerUnit) {
            type = "POWER_UNIT"; traffic = d(((EmergencyPowerUnit)u).getTrafficFactor()); fuel = d(((EmergencyPowerUnit)u).getFuelLevel()); supplies = String.valueOf(((EmergencyPowerUnit)u).getSupplyLevel());
        }
        return join(type, u.getId(), u.getName(), d(u.getMaxSpeed()), d(u.getTotalDistanceTravelled()),
                String.valueOf(u.isAvailable()), safe(u.getAssignedIncidentId()), String.valueOf(u.getCompletedIncidents()),
                traffic, fuel, battery, water, supplies, patients);
    }

    private void saveIncidents(String fileName) {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            out.println("type|id|description|distance|severity|status|assignedUnit|field1|field2");
            for (Incident in : incidents.values()) {
                out.println(serializeIncident(in));
            }
        } catch (IOException e) {
            throw new InvalidOperationException("Could not save incidents: " + e.getMessage());
        }
    }

    private String serializeIncident(Incident in) {
        String type = "INCIDENT", f1 = "", f2 = "";
        if (in instanceof MedicalIncident) {
            type = "MEDICAL"; f1 = String.valueOf(((MedicalIncident)in).getPatientCount()); f2 = String.valueOf(((MedicalIncident)in).getCriticalPatients());
        } else if (in instanceof FireIncident) {
            type = "FIRE"; f1 = d(((FireIncident)in).getAffectedArea()); f2 = String.valueOf(((FireIncident)in).isHazardousMaterial());
        } else if (in instanceof InfrastructureIncident) {
            type = "INFRASTRUCTURE"; f1 = String.valueOf(((InfrastructureIncident)in).getAffectedUsers()); f2 = String.valueOf(((InfrastructureIncident)in).isCriticalService());
        } else if (in instanceof SearchIncident) {
            type = "SEARCH"; f1 = String.valueOf(((SearchIncident)in).getMissingPersons()); f2 = d(((SearchIncident)in).getSearchArea());
        } else if (in instanceof PowerFailureIncident) {
            type = "POWER_FAILURE"; f1 = String.valueOf(((PowerFailureIncident)in).getHouseholds()); f2 = String.valueOf(((PowerFailureIncident)in).isHospitalAffected());
        }
        return join(type, in.getId(), in.getDescription(), d(in.getDistanceFromBase()), String.valueOf(in.getSeverity()),
                in.getStatus(), safe(in.getAssignedUnitId()), f1, f2);
    }

    public synchronized void loadState(String prefix) {
        if (hasActiveSimulations()) {
            throw new InvalidOperationException(
                    "Cannot load state while response simulations are active: " + getActiveSimulationIds());
        }
        if (prefix == null || prefix.trim().isEmpty()) throw new InvalidOperationException("File prefix is required.");
        HashMap<String, ResponseUnit> previousUnits = new HashMap<>(units);
        HashMap<String, Incident> previousIncidents = new HashMap<>(incidents);
        clearState();
        try {
            loadUnits(prefix + "_units.csv");
            loadIncidents(prefix + "_incidents.csv");
        } catch (RuntimeException e) {
            units.clear();
            units.putAll(previousUnits);
            incidents.clear();
            incidents.putAll(previousIncidents);
            throw e;
        }
    }

    private void clearState() {
        units.clear();
        incidents.clear();
    }

    private void loadUnits(String fileName) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line; int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (lineNo == 1 && line.startsWith("type|")) continue;
                if (line.trim().isEmpty()) continue;
                String[] p = split(line);
                if (p.length < 14) throw new InvalidOperationException("Malformed unit record at line " + lineNo);
                ResponseUnit u = createUnit(p);
                u.setTotalDistanceTravelled(Double.parseDouble(p[4]));
                boolean available = Boolean.parseBoolean(p[5]);
                String assigned = emptyToNull(p[6]);
                int completed = Integer.parseInt(p[7]);
                u.setOperationalState(available, assigned, completed);
                addUnit(u);
            }
        } catch (IOException | NumberFormatException e) {
            throw new InvalidOperationException("Could not load units: " + e.getMessage());
        }
    }

    private ResponseUnit createUnit(String[] p) {
        String type=p[0], id=p[1], name=p[2];
        double speed=Double.parseDouble(p[3]);
        double traffic = p[8].isEmpty() ? 1.0 : Double.parseDouble(p[8]);
        double fuel = p[9].isEmpty() ? 0 : Double.parseDouble(p[9]);
        double battery = p[10].isEmpty() ? 0 : Double.parseDouble(p[10]);
        double water = p[11].isEmpty() ? 0 : Double.parseDouble(p[11]);
        int supplies = p[12].isEmpty() ? 0 : Integer.parseInt(p[12]);
        int patients = p[13].isEmpty() ? 0 : Integer.parseInt(p[13]);

        switch (type) {
            case "RESPONSE": return new ResponseUnit(id,name,speed);
            case "AMBULANCE": return new Ambulance(id,name,speed,traffic,80,fuel,patients);
            case "FIRE_ENGINE": return new FireEngine(id,name,speed,traffic,fuel,water);
            case "REPAIR_VAN": return new RepairVan(id,name,speed,traffic,fuel,supplies);
            case "SEARCH_DRONE": return new SearchDrone(id,name,speed,battery);
            case "POWER_UNIT": return new EmergencyPowerUnit(id,name,speed,traffic,fuel,supplies);
            default: throw new InvalidOperationException("Unknown unit type: " + type);
        }
    }

    private void loadIncidents(String fileName) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line; int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (lineNo == 1 && line.startsWith("type|")) continue;
                if (line.trim().isEmpty()) continue;
                String[] p = split(line);
                if (p.length < 9) throw new InvalidOperationException("Malformed incident record at line " + lineNo);
                Incident in = createIncident(p);
                in.restoreState(p[5], emptyToNull(p[6]));
                addIncident(in);
            }
        } catch (IOException | NumberFormatException e) {
            throw new InvalidOperationException("Could not load incidents: " + e.getMessage());
        }
    }

    private Incident createIncident(String[] p) {
        String type=p[0], id=p[1], desc=p[2];
        double distance=Double.parseDouble(p[3]); int severity=Integer.parseInt(p[4]);
        switch (type) {
            case "INCIDENT": return new Incident(id,desc,distance,severity);
            case "MEDICAL": return new MedicalIncident(id,desc,distance,severity,Integer.parseInt(p[7]),Integer.parseInt(p[8]));
            case "FIRE": return new FireIncident(id,desc,distance,severity,Double.parseDouble(p[7]),Boolean.parseBoolean(p[8]));
            case "INFRASTRUCTURE": return new InfrastructureIncident(id,desc,distance,severity,Integer.parseInt(p[7]),Boolean.parseBoolean(p[8]));
            case "SEARCH": return new SearchIncident(id,desc,distance,severity,Integer.parseInt(p[7]),Double.parseDouble(p[8]));
            case "POWER_FAILURE": return new PowerFailureIncident(id,desc,distance,severity,Integer.parseInt(p[7]),Boolean.parseBoolean(p[8]));
            default: throw new InvalidOperationException("Unknown incident type: " + type);
        }
    }

    private String join(String... values) {
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<values.length;i++) {
            if (i>0) sb.append('|');
            sb.append(safe(values[i]));
        }
        return sb.toString();
    }

    private String safe(String s) {
        if (s == null) return "";
        return s.replace("|", "/").replace("\n", " ").replace("\r", " ");
    }
    private String emptyToNull(String s) { return s == null || s.isEmpty() ? null : s; }
    private String[] split(String s) { return s.split("\\|", -1); }
    private String d(double value) { return String.format(java.util.Locale.US, "%.10f", value); }
}
