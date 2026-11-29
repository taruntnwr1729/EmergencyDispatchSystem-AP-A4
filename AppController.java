import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * CONTROLLER: connects the Swing view to the Assignment 2/3/4 model.
 */
public class AppController {

    private static final Comparator<ResponseUnit> UNIT_BY_ID = (a, b) -> a.getId().compareTo(b.getId());
    private static final Comparator<Incident> INCIDENT_BY_ID = (a, b) -> a.getId().compareTo(b.getId());

    /** The Ambulance constructor still has a (documented as ignored) fuel-capacity parameter, as in DispatchManager.createUnit. */
    private static final double AMBULANCE_IGNORED_CAPACITY = 80.0;

    private final DispatchManager model;
    private final MainFrame view;
    private final OutputPanel out;
    private String lastPrefix = "saved_state";

    public AppController(DispatchManager model, MainFrame view) {
        this.model = model;
        this.view = view;
        this.out = view.getOutputPanel();
        attachListeners();

        out.appendLine("Emergency Response Control Centre ready.");
        out.appendLine("Add units and incidents with the forms on the left, or use File > Load");
        out.appendLine("(for example the prefix \"demo_state\" or \"sample_state\") to open a saved state.");
        refreshVisualStatus();
    }

    // =====================================================================
    // Listener registration
    // =====================================================================

    private void attachListeners() {
        UnitFormPanel unitForm = view.getUnitForm();
        IncidentFormPanel incidentForm = view.getIncidentForm();
        OperationsPanel ops = view.getOperationsPanel();

        unitForm.getAddButton().addActionListener(e -> run(this::addUnit));
        incidentForm.getReportButton().addActionListener(e -> run(this::reportIncident));

        ops.getAllUnitsButton().addActionListener(e -> run(this::showAllUnits));
        ops.getAllIncidentsButton().addActionListener(e -> run(this::showAllIncidents));
        ops.getAvailableUnitsButton().addActionListener(e -> run(this::showAvailableUnits));
        ops.getShowByStatusButton().addActionListener(e -> run(this::showIncidentsByStatus));
        ops.getReportButton().addActionListener(e -> run(this::showReport));

        ops.getPreviewButton().addActionListener(e -> run(this::previewDispatch));
        ops.getDispatchButton().addActionListener(e -> run(this::dispatchIncident));
        ops.getStartResponseButton().addActionListener(e -> run(this::startResponseSimulation));
        ops.getResolveButton().addActionListener(e -> run(this::resolveIncident));
        view.getResupplyPanel().getResupplyButton().addActionListener(e -> run(this::resupplyUnits));

        view.getSaveItem().addActionListener(e -> run(this::saveFromMenu));
        view.getLoadItem().addActionListener(e -> run(this::loadFromMenu));
        view.getExitItem().addActionListener(e -> System.exit(0));
    }

    private void run(Runnable handler) {
        try {
            handler.run();
        } catch (IllegalArgumentException | InvalidOperationException | DuplicateIdException
                 | NoSuitableUnitException | InsufficientResourceException e) {
            failure(messageOf(e));
        } catch (RuntimeException e) {
            e.printStackTrace();
            failure("Unexpected " + e.getClass().getSimpleName() + ": " + messageOf(e));
        } finally {
            refreshVisualStatus();
        }
    }

    /** Refreshes the AWT status bars and active-simulations label (must run on the Swing EDT). */
    private void refreshVisualStatus() {
        view.getStatusPanel().refresh();
        ArrayList<String> active = model.getActiveSimulationIds();
        if (active.isEmpty()) {
            view.setActiveSimulationsText("Active simulations: none", false);
        } else {
            view.setActiveSimulationsText("Active simulations: " + String.join(", ", active), true);
        }
    }

    private static String messageOf(RuntimeException e) {
        String message = e.getMessage();
        return (message == null || message.isEmpty()) ? e.getClass().getSimpleName() : message;
    }

    private void success(String message) {
        out.appendInfo(message);
        view.setMessage(message, false);
    }

    private void failure(String message) {
        out.appendError(message);
        view.setMessage(message, true);
    }

    // =====================================================================
    // Forms: create objects and hand them to the model
    // =====================================================================

    private void addUnit() {
        UnitFormPanel form = view.getUnitForm();
        UnitFormPanel.UnitType type = form.getSelectedType();

        String id = requireText(form.getUnitId(), "Unit ID");
        String name = requireText(form.getUnitName(), "Unit name");
        double speed = parseDouble(form.getSpeedText(), "Maximum speed");

        ResponseUnit unit = buildUnit(type, id, name, speed, form);
        model.addUnit(unit);
        form.clearForm();
        success("Added " + type + " " + unit.getId() + ".");
    }

    private ResponseUnit buildUnit(UnitFormPanel.UnitType type, String id, String name,
                                   double speed, UnitFormPanel form) {
        switch (type) {
            case AMBULANCE:
                return new Ambulance(id, name, speed,
                        parseDouble(form.getTrafficText(), "Traffic factor"),
                        AMBULANCE_IGNORED_CAPACITY,
                        parseDouble(form.getFuelText(), "Initial fuel"),
                        parseInt(form.getPatientsText(), "Patients on board"));
            case FIRE_ENGINE:
                return new FireEngine(id, name, speed,
                        parseDouble(form.getTrafficText(), "Traffic factor"),
                        parseDouble(form.getFuelText(), "Initial fuel"),
                        parseDouble(form.getWaterText(), "Initial water"));
            case REPAIR_VAN:
                return new RepairVan(id, name, speed,
                        parseDouble(form.getTrafficText(), "Traffic factor"),
                        parseDouble(form.getFuelText(), "Initial fuel"),
                        parseInt(form.getSuppliesText(), "Initial supplies"));
            case SEARCH_DRONE:
                return new SearchDrone(id, name, speed,
                        parseDouble(form.getBatteryText(), "Initial battery"));
            case POWER_UNIT:
                return new EmergencyPowerUnit(id, name, speed,
                        parseDouble(form.getTrafficText(), "Traffic factor"),
                        parseDouble(form.getFuelText(), "Initial fuel"),
                        parseInt(form.getSuppliesText(), "Initial supplies"));
            case GENERIC:
                return new ResponseUnit(id, name, speed);
            default:
                throw new IllegalArgumentException("Unsupported unit type: " + type);
        }
    }

    private void reportIncident() {
        IncidentFormPanel form = view.getIncidentForm();
        IncidentFormPanel.IncidentType type = form.getSelectedType();

        String id = requireText(form.getIncidentId(), "Incident ID");
        String description = requireText(form.getDescription(), "Description");
        double distance = parseDouble(form.getDistanceText(), "Distance from base");
        int severity = form.getSeverity();

        Incident incident = buildIncident(type, id, description, distance, severity, form);
        model.addIncident(incident);
        form.clearForm();
        success("Reported " + type + " incident " + incident.getId() + " (severity " + severity + ").");
    }

    private Incident buildIncident(IncidentFormPanel.IncidentType type, String id, String description,
                                   double distance, int severity, IncidentFormPanel form) {
        switch (type) {
            case MEDICAL:
                return new MedicalIncident(id, description, distance, severity,
                        parseInt(form.getFirstText(), "Patient count"),
                        parseInt(form.getSecondText(), "Critical patients"));
            case FIRE:
                return new FireIncident(id, description, distance, severity,
                        parseDouble(form.getFirstText(), "Affected area"),
                        form.isFlagSelected());
            case INFRASTRUCTURE:
                return new InfrastructureIncident(id, description, distance, severity,
                        parseInt(form.getFirstText(), "Affected users"),
                        form.isFlagSelected());
            case SEARCH:
                return new SearchIncident(id, description, distance, severity,
                        parseInt(form.getFirstText(), "Missing persons"),
                        parseDouble(form.getSecondText(), "Search area"));
            case POWER_FAILURE:
                return new PowerFailureIncident(id, description, distance, severity,
                        parseInt(form.getFirstText(), "Households affected"),
                        form.isFlagSelected());
            case GENERAL:
                return new Incident(id, description, distance, severity);
            default:
                throw new IllegalArgumentException("Unsupported incident type: " + type);
        }
    }

    // =====================================================================
    // Viewing the current state
    // =====================================================================

    private void showAllUnits() {
        ArrayList<ResponseUnit> list = model.getAllUnitsSnapshot();
        Collections.sort(list, UNIT_BY_ID);
        printUnits("All response units", list);
    }

    private void showAllIncidents() {
        ArrayList<Incident> list = model.getAllIncidentsSnapshot();
        Collections.sort(list, INCIDENT_BY_ID);
        printIncidents("All incidents", list);
    }

    private void showAvailableUnits() {
        ArrayList<ResponseUnit> list = model.getAvailableUnits();
        Collections.sort(list, UNIT_BY_ID);
        printUnits("Available response units", list);
    }

    private void showIncidentsByStatus() {
        String status = view.getOperationsPanel().getSelectedStatus();
        ArrayList<Incident> list = model.getIncidentsByStatus(status);
        Collections.sort(list, INCIDENT_BY_ID);
        printIncidents(status + " incidents", list);
    }

    private void showReport() {
        String report = model.generateReport();
        out.startSection();
        out.appendBlock(report);
    }

    private void showCurrentState() {
        showAllUnits();
        showAllIncidents();
    }

    private void printUnits(String title, ArrayList<ResponseUnit> units) {
        out.appendHeading(title + " (" + units.size() + ")");
        if (units.isEmpty()) out.appendLine("  (none)");
        for (ResponseUnit unit : units) out.appendLine("  " + unit.displayInfo());
    }

    private void printIncidents(String title, ArrayList<Incident> incidents) {
        out.appendHeading(title + " (" + incidents.size() + ")");
        if (incidents.isEmpty()) out.appendLine("  (none)");
        for (Incident incident : incidents) out.appendLine("  " + incident.displayInfo());
    }

    // =====================================================================
    // Dispatch, background response simulation, and manual resolution
    // =====================================================================

    private void previewDispatch() {
        String id = requireText(view.getOperationsPanel().getIncidentIdText(), "Incident ID");
        String preview = model.describeDispatchCandidates(id);
        out.appendHeading("Dispatch preview for " + id);
        out.appendBlock(preview);
    }

    private void dispatchIncident() {
        String id = requireText(view.getOperationsPanel().getIncidentIdText(), "Incident ID");
        ResponseUnit unit = model.dispatchBestUnit(id);
        success("Dispatched " + unit.getId() + " (" + unit.getName() + ") to incident " + id + ".");
        showCurrentState();
    }

    private void startResponseSimulation() {
        String id = requireText(view.getOperationsPanel().getIncidentIdText(), "Incident ID");
        long delayMillis = model.beginResponseSimulation(id);

        IncidentResponseTask task = new IncidentResponseTask(
                model,
                id,
                delayMillis,
                startedId -> success("Response simulation for " + startedId + " started ("
                        + String.format(java.util.Locale.US, "%.1f", delayMillis / 1000.0)
                        + " s). Incident " + startedId + " is being handled..."),
                completedId -> {
                    success("Incident " + completedId + " resolved.");
                    showCurrentState();
                },
                interruptedId -> failure("Response simulation for " + interruptedId
                        + " was interrupted; incident remains ASSIGNED."),
                (failedId, err) -> failure("Response simulation for " + failedId + " failed: " + err),
                this::refreshVisualStatus
        );

        Thread worker = new Thread(task, "IncidentResponse-" + id);
        worker.start();
    }

    private void resolveIncident() {
        String id = requireText(view.getOperationsPanel().getIncidentIdText(), "Incident ID");
        if (model.isSimulationActive(id)) {
            throw new InvalidOperationException("Incident " + id + " already has an active response simulation running.");
        }
        model.resolveIncident(id);
        success("Incident " + id + " resolved.");
        showCurrentState();
    }

    private void resupplyUnits() {
        ResupplyPanel panel = view.getResupplyPanel();
        String type = panel.getResupplyType();
        String amountText = panel.getAmountText();

        switch (type) {
            case "Fuel":
                model.refuelAll(parseDouble(amountText, "Amount"));
                break;
            case "Battery":
                model.rechargeAll(parseDouble(amountText, "Amount"));
                break;
            case "Water":
                model.refillAllWater(parseDouble(amountText, "Amount"));
                break;
            case "Supplies":
                model.restockAllSupplies(parseInt(amountText, "Amount"));
                break;
            default:
                throw new IllegalArgumentException("Unknown resupply type: " + type);
        }
        success("Resupplied: " + type.toLowerCase() + " +" + amountText + " for every unit that uses it.");
        showAllUnits();
    }

    // =====================================================================
    // File menu (Save / Load guarded while background simulations are active)
    // =====================================================================

    private void saveFromMenu() {
        if (model.hasActiveSimulations()) {
            throw new InvalidOperationException(
                    "Cannot save state while response simulations are active: " + model.getActiveSimulationIds());
        }
        String prefix = view.askForFilePrefix("Save state", DispatchManager.findSavedStates("."), lastPrefix);
        if (prefix != null) saveState(prefix);
    }

    private void loadFromMenu() {
        if (model.hasActiveSimulations()) {
            throw new InvalidOperationException(
                    "Cannot load state while response simulations are active: " + model.getActiveSimulationIds());
        }
        ArrayList<String> saved = DispatchManager.findSavedStates(".");
        String initial = (saved.isEmpty() || saved.contains(lastPrefix)) ? lastPrefix : saved.get(0);
        String prefix = view.askForFilePrefix("Load state", saved, initial);
        if (prefix != null) loadState(prefix);
    }

    void saveState(String prefix) {
        model.saveState(prefix);
        lastPrefix = prefix;
        success("State saved: " + prefix + "_units.csv and " + prefix + "_incidents.csv.");
    }

    void loadState(String prefix) {
        model.loadState(prefix);
        lastPrefix = prefix;
        success("State loaded from prefix \"" + prefix + "\": "
                + model.getUnitCount() + " units, " + model.getIncidentCount() + " incidents.");
        showCurrentState();
    }

    // =====================================================================
    // Input checking helpers
    // =====================================================================

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(fieldName + " is required.");
        return value.trim();
    }

    private static double parseDouble(String text, String fieldName) {
        requireText(text, fieldName);
        double value;
        try {
            value = Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number (you entered \"" + text + "\").");
        }
        if (Double.isNaN(value) || Double.isInfinite(value))
            throw new IllegalArgumentException(fieldName + " must be a finite number.");
        return value;
    }

    private static int parseInt(String text, String fieldName) {
        requireText(text, fieldName);
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a whole number (you entered \"" + text + "\").");
        }
    }
}
