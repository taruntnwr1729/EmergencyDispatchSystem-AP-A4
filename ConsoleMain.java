import java.util.ArrayList;
import java.util.HashSet;
import java.util.Scanner;

/**
 * Assignment 2 command-line interface, kept for development and debugging.
 * (In Assignment 3 the class "Main" starts the Swing GUI instead; run this one with "java ConsoleMain".)
 *
 * Main application class providing a Command-Line Interface (CLI) menu system.
 * Updated for Assignment 2 to display all required collection operations (1-20)
 * along with all additional Assignment 1 resource maintenance operations (21-25).
 */
public class ConsoleMain {
    /** Global Scanner instance for reading input from the console. */
    private static final Scanner SC = new Scanner(System.in);

    /** Central management controller holding active system state. */
    private static final DispatchManager MANAGER = new DispatchManager();

    public static void main(String[] args) {
        System.out.println("Emergency Response Dispatch and Incident Management System");
        boolean running = true;

        // Interactive menu loop matching the exact CLI menu specification (1-25)
        while (running) {
            printMenu();
            try {
                int choice = readInt("Select an option: ");
                switch (choice) {
                    case 1: addUnit(); break;
                    case 2: removeUnit(); break;
                    case 3: findUnit(); break;
                    case 4: addIncident(); break;
                    case 5: removeIncident(); break;
                    case 6: findIncident(); break;
                    case 7: MANAGER.listUnits(); break;
                    case 8: listAvailableUnits(); break;
                    case 9: MANAGER.listIncidents(); break;
                    case 10: listIncidentsByStatus(); break;
                    case 11: MANAGER.displayDispatchCandidates(readLine("Incident ID: ")); break;
                    case 12: {
                        ResponseUnit u = MANAGER.dispatchBestUnit(readLine("Incident ID: "));
                        System.out.println("Dispatched: " + u.getId());
                        break;
                    }
                    case 13: MANAGER.resolveIncident(readLine("Incident ID: ")); System.out.println("Incident resolved."); break;
                    case 14: displayUnitsSortedByDistance(); break;
                    case 15: displayIncidentsSortedByPriority(); break;
                    case 16: displayDistinctCapabilities(); break;
                    case 17: System.out.print(MANAGER.generateReport()); break;
                    case 18: MANAGER.saveState(readLine("File prefix: ")); System.out.println("State saved."); break;
                    case 19: MANAGER.loadState(readLine("File prefix: ")); System.out.println("State loaded."); break;
                    case 20: running = false; break;
                    case 21: MANAGER.refuelAll(readDouble("Fuel amount (L): ")); break;
                    case 22: MANAGER.rechargeAll(readDouble("Battery amount: ")); break;
                    case 23: MANAGER.refillAllWater(readDouble("Water amount (L): ")); break;
                    case 24: MANAGER.restockAllSupplies(readInt("Supply units: ")); break;
                    case 25: MANAGER.displayUnserviceableIncidents(); break;
                    default: System.out.println("Please select 1-25.");
                }
            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("================ EMERGENCY DISPATCH SYSTEM ================");
        System.out.println("1.  Add Response Unit");
        System.out.println("2.  Remove Response Unit");
        System.out.println("3.  Find Response Unit");
        System.out.println("4.  Report New Incident");
        System.out.println("5.  Remove Incident");
        System.out.println("6.  Find Incident");
        System.out.println("7.  List All Response Units (Array List Query)");
        System.out.println("8.  List Available Response Units");
        System.out.println("9.  List All Incidents");
        System.out.println("10. List Incidents by Status (Array List Query)");
        System.out.println("11. Preview Dispatch Candidates");
        System.out.println("12. Dispatch Incident");
        System.out.println("13. Resolve Incident");
        System.out.println("14. Display Units Sorted by Distance (Comparator)");
        System.out.println("15. Display Incidents Sorted by Priority (Comparator))");
        System.out.println("16. Display Distinct Capabilities (HashSet)");
        System.out.println("17. Generate System Report");
        System.out.println("18. Save State");
        System.out.println("19. Load State");
        System.out.println("20. Exit");
        System.out.println();
        System.out.println("Additional Assignment 1 operations:");
        System.out.println("21. Refuel Fuel-Powered Units");
        System.out.println("22. Recharge Battery-Powered Units");
        System.out.println("23. Refill Water Carriers");
        System.out.println("24. Restock Supply Carriers");
        System.out.println("25. Display Unserviceable Incidents");
        System.out.println("===========================================================");
    }

    // ==================== ASSIGNMENT 2 COLLECTION HANDLERS ====================

    private static void listAvailableUnits() {
        ArrayList<ResponseUnit> available = MANAGER.getAvailableUnits();
        if (available.isEmpty()) {
            System.out.println("No available response units.");
        } else {
            System.out.println("--- Available Response Units (" + available.size() + ") ---");
            for (ResponseUnit u : available) {
                System.out.println(u.displayInfo());
            }
        }
    }

    private static void listIncidentsByStatus() {
        String status = readLine("Enter status (OPEN/ASSIGNED/RESOLVED): ").toUpperCase();
        ArrayList<Incident> filtered = MANAGER.getIncidentsByStatus(status);
        if (filtered.isEmpty()) {
            System.out.println("No incidents found with status: " + status);
        } else {
            System.out.println("--- Incidents with Status: " + status + " (" + filtered.size() + ") ---");
            for (Incident in : filtered) {
                System.out.println(in.displayInfo());
            }
        }
    }

    private static void displayUnitsSortedByDistance() {
        ArrayList<ResponseUnit> sortedUnits = MANAGER.getUnitsSortedByDistance();
        if (sortedUnits.isEmpty()) {
            System.out.println("No response units.");
        } else {
            System.out.println("--- Response Units Sorted by Distance Travelled (Descending) ---");
            for (ResponseUnit u : sortedUnits) {
                System.out.printf("%s - Distance: %.2f km | Status: %s%n",
                        u.getId(), u.getTotalDistanceTravelled(), u.isAvailable() ? "AVAILABLE" : "BUSY");
            }
        }
    }

    private static void displayIncidentsSortedByPriority() {
        ArrayList<Incident> sortedIncidents = MANAGER.getIncidentsSortedByPriority();
        if (sortedIncidents.isEmpty()) {
            System.out.println("No incidents.");
        } else {
            System.out.println("--- Incidents Sorted by Priority Weight (Descending) ---");
            for (Incident in : sortedIncidents) {
                System.out.printf("%s - Priority: %.2f | Distance: %.2f km | Status: %s%n",
                        in.getId(), in.getPriorityWeight(), in.getDistanceFromBase(), in.getStatus());
            }
        }
    }

    private static void displayDistinctCapabilities() {
        HashSet<String> capabilities = MANAGER.getDistinctCapabilities();
        if (capabilities.isEmpty()) {
            System.out.println("No distinct capabilities found.");
        } else {
            System.out.println("--- Distinct Registered Capabilities (" + capabilities.size() + ") ---");
            for (String cap : capabilities) {
                System.out.println(" - " + cap);
            }
        }
    }

    // ==================== CORE CLI HANDLERS ====================

    private static void addUnit() {
        String type = readLine("Unit type (AMBULANCE/FIRE_ENGINE/REPAIR_VAN/SEARCH_DRONE/POWER_UNIT/RESPONSE): ").toUpperCase();
        String id = readLine("ID: ");
        String name = readLine("Name: ");
        double speed = readPositiveDouble("Maximum speed: ");
        ResponseUnit unit;
        switch (type) {
            case "AMBULANCE": unit = new Ambulance(id, name, speed, readTraffic()); break;
            case "FIRE_ENGINE": unit = new FireEngine(id, name, speed, readTraffic()); break;
            case "REPAIR_VAN": unit = new RepairVan(id, name, speed, readTraffic()); break;
            case "SEARCH_DRONE": unit = new SearchDrone(id, name, speed); break;
            case "POWER_UNIT": unit = new EmergencyPowerUnit(id, name, speed, readTraffic()); break;
            case "RESPONSE": unit = new ResponseUnit(id, name, speed); break;
            default: throw new InvalidOperationException("Unsupported unit type.");
        }
        MANAGER.addUnit(unit);
        System.out.println("Unit added.");
    }

    private static void addIncident() {
        String type = readLine("Incident type (MEDICAL/FIRE/INFRASTRUCTURE/SEARCH/POWER_FAILURE/GENERAL): ").toUpperCase();
        String id = readLine("ID: ");
        String desc = readLine("Description: ");
        double distance = readNonNegativeDouble("Distance from base (km): ");
        int severity = readIntRange("Severity (1-5): ", 1, 5);
        Incident incident;
        switch (type) {
            case "MEDICAL":
                int patients = readNonNegativeInt("Patient count: ");
                int critical = readNonNegativeInt("Critical patients: ");
                incident = new MedicalIncident(id, desc, distance, severity, patients, critical);
                break;
            case "FIRE":
                incident = new FireIncident(id, desc, distance, severity, readNonNegativeDouble("Affected area: "), readYesNo("Hazardous material?"));
                break;
            case "INFRASTRUCTURE":
                incident = new InfrastructureIncident(id, desc, distance, severity, readNonNegativeInt("Affected users: "), readYesNo("Critical service?"));
                break;
            case "SEARCH":
                incident = new SearchIncident(id, desc, distance, severity, readNonNegativeInt("Missing persons: "), readNonNegativeDouble("Search area: "));
                break;
            case "POWER_FAILURE":
                incident = new PowerFailureIncident(id, desc, distance, severity, readNonNegativeInt("Households: "), readYesNo("Hospital affected?"));
                break;
            case "GENERAL":
                incident = new Incident(id, desc, distance, severity);
                break;
            default: throw new InvalidOperationException("Unsupported incident type.");
        }
        MANAGER.addIncident(incident);
        System.out.println("Incident added.");
    }

    private static void removeUnit() { MANAGER.removeUnit(readLine("Unit ID: ")); System.out.println("Unit removed."); }
    private static void removeIncident() { MANAGER.removeIncident(readLine("Incident ID: ")); System.out.println("Incident removed."); }
    private static void findUnit() {
        ResponseUnit u = MANAGER.findUnit(readLine("Unit ID: "));
        System.out.println(u == null ? "Unit not found." : u.displayInfo());
    }
    private static void findIncident() {
        Incident i = MANAGER.findIncident(readLine("Incident ID: "));
        System.out.println(i == null ? "Incident not found." : i.displayInfo());
    }

    // ==================== INPUT PARSING HELPERS ====================

    private static double readTraffic() {
        return readAtLeastDouble("Traffic factor (>=1.0): ", 1.0);
    }
    private static String readLine(String prompt) { System.out.print(prompt); return SC.nextLine().trim(); }
    private static int readInt(String prompt) {
        while (true) try { return Integer.parseInt(readLine(prompt)); } catch (NumberFormatException e) { System.out.println("Enter a valid integer."); }
    }
    private static double readDouble(String prompt) {
        while (true) try { return Double.parseDouble(readLine(prompt)); } catch (NumberFormatException e) { System.out.println("Enter a valid number."); }
    }
    private static double readPositiveDouble(String prompt) { return readAtLeastDouble(prompt, Double.MIN_VALUE); }
    private static double readAtLeastDouble(String prompt, double min) {
        while (true) {
            double v = readDouble(prompt);
            if (v >= min) return v;
            System.out.println("Value must be at least " + min + ".");
        }
    }
    private static double readNonNegativeDouble(String prompt) { return readAtLeastDouble(prompt, 0); }
    private static int readNonNegativeInt(String prompt) { return readIntRange(prompt, 0, Integer.MAX_VALUE); }
    private static int readIntRange(String prompt, int min, int max) {
        while (true) {
            int v = readInt(prompt);
            if (v >= min && v <= max) return v;
            System.out.println("Value must be between " + min + " and " + max + ".");
        }
    }
    private static boolean readYesNo(String prompt) {
        while (true) {
            String s = readLine(prompt + " (y/n): ").toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.println("Enter y or n.");
        }
    }
}