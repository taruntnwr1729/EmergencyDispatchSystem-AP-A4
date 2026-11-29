import java.util.ArrayList;
import java.util.HashSet;

/**
 * TestSuite covering Assignment 2 collection scenarios and Assignment 4 multithreading behaviour.
 */
public class TestSuite {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Running Assignment 2 & Assignment 4 test scenarios...\n");

        DispatchManager m = new DispatchManager(new DispatchPolicy());

        // ==================== TEST 1: HashMap Storage & Lookup ====================
        Ambulance a = new Ambulance("U01", "Ambulance", 100, 1.0);
        FireEngine f = new FireEngine("U02", "Fire Engine", 80, 1.1);
        RepairVan r = new RepairVan("U03", "Repair Van", 90, 1.0);
        SearchDrone d = new SearchDrone("U04", "Search Drone", 120);

        a.refuel(80); f.refuel(150); f.refillWater(3000); r.refuel(100); r.loadSupplies(30); d.recharge(100);
        m.addUnit(a); m.addUnit(f); m.addUnit(r); m.addUnit(d);

        assertTrue(m.getUnits().get("U01") instanceof ResponseUnit && m.getUnits().get("U04") instanceof ResponseUnit,
                "Test 1: HashMap Lookup & Heterogeneous Storage");

        // ==================== TEST 2: Duplicate ID Handling ====================
        try {
            m.addUnit(new ResponseUnit("U01", "Duplicate Unit", 50));
            fail("Test 2: Duplicate Unit ID should fail");
        } catch (DuplicateIdException expected) {}

        MedicalIncident mi = new MedicalIncident("I01", "Road accident", 20, 4, 2, 1);
        m.addIncident(mi);
        try {
            m.addIncident(new Incident("I01", "Duplicate Incident", 1, 1));
            fail("Test 2: Duplicate Incident ID should fail");
        } catch (DuplicateIdException expected) {}
        System.out.println("PASS: Test 2: Duplicate ID Rejection");

        // ==================== TEST 3: Dynamic Storage Growth ====================
        for (int i = 100; i < 200; i++) {
            m.addUnit(new ResponseUnit("U" + i, "Extra Unit " + i, 60.0));
            m.addIncident(new Incident("I" + i, "Extra Incident " + i, 15.0, 2));
        }
        assertTrue(m.getUnitCount() >= 104 && m.getIncidentCount() >= 101,
                "Test 3: Dynamic Growth beyond fixed array limits");

        for (int i = 100; i < 200; i++) {
            m.removeUnit("U" + i);
            m.removeIncident("I" + i);
        }

        // ==================== TEST 4: ArrayList Dynamic Query ====================
        ArrayList<ResponseUnit> availableUnits = m.getAvailableUnits();
        assertTrue(availableUnits.size() == 4, "Test 4: ArrayList getAvailableUnits query");

        // ==================== TEST 5: HashSet Capability Deduplication ====================
        Ambulance a2 = new Ambulance("U05", "Second Ambulance", 95, 1.0);
        m.addUnit(a2);
        HashSet<String> capabilities = m.getDistinctCapabilities();
        assertTrue(capabilities.contains("MEDICAL") && capabilities.contains("FIRE"),
                "Test 5: HashSet Distinct Capabilities");

        // ==================== TEST 6: Response Unit Sorting (Distance & Tie-Breaker) ====================
        a.move(50.0);
        f.move(100.0);
        r.move(100.0);
        ArrayList<ResponseUnit> sortedUnits = m.getUnitsSortedByDistance();
        assertTrue(sortedUnits.get(0).getId().equals("U02") && sortedUnits.get(1).getId().equals("U03"),
                "Test 6: Distance Sorting with Lexicographical Tie-Break");

        // ==================== TEST 7: Incident Sorting (Priority, Distance, ID Tie-Breakers) ====================
        FireIncident fi1 = new FireIncident("I02", "Fire 1", 10.0, 5, 100, false);
        FireIncident fi2 = new FireIncident("I03", "Fire 2", 5.0, 5, 100, false);
        m.addIncident(fi1);
        m.addIncident(fi2);
        ArrayList<Incident> sortedIncidents = m.getIncidentsSortedByPriority();
        assertTrue(sortedIncidents.get(0).getId().equals("I03"),
                "Test 7: Priority Sorting with Distance Tie-Break");

        // ==================== TEST 8: Polymorphic Dispatch over Collections ====================
        ResponseUnit selected = m.dispatchBestUnit("I01");
        assertTrue(selected == a, "Test 8: Polymorphic Dispatch Selection");
        m.resolveIncident("I01");

        // ==================== TEST 9: Persistence (Save and Load Collections) ====================
        m.saveState("sample_state");
        DispatchManager loaded = new DispatchManager(new DispatchPolicy());
        loaded.loadState("sample_state");
        assertTrue(loaded.findUnit("U01") != null && loaded.findIncident("I03") != null,
                "Test 9: Persistence Reconstruction");

        // ==================== TEST 10: Assignment 1 Custom Extension ====================
        EmergencyPowerUnit powerUnit = new EmergencyPowerUnit("U06", "Power Unit", 75, 1.0);
        powerUnit.refuel(100); powerUnit.loadSupplies(40);
        m.addUnit(powerUnit);
        PowerFailureIncident pfi = new PowerFailureIncident("I04", "Grid Outage", 12.0, 4, 20, true);
        m.addIncident(pfi);

        String expectedCap = powerUnit.getCapability().toUpperCase();
        assertTrue(m.getDistinctCapabilities().contains(expectedCap), "Test 10: Extension Capability Integration");

        ResponseUnit dispatchedPower = m.dispatchBestUnit("I04");
        assertTrue(dispatchedPower == powerUnit, "Test 10: Extension Polymorphic Dispatch");
        m.resolveIncident("I04");

        // ==================== TEST 11: Assignment 4 Concurrent Response Simulation ====================
        try {
            m.beginResponseSimulation("I02");
            fail("Test 11a: OPEN incident should not start response simulation");
        } catch (InvalidOperationException expected) {}

        MedicalIncident mi2 = new MedicalIncident("I05", "Clinic emergency", 6.0, 3, 1, 0);
        m.addIncident(mi2);
        ResponseUnit uFire = m.dispatchBestUnit("I02");
        ResponseUnit uMed = m.dispatchBestUnit("I05");
        assertTrue(!uFire.isAvailable() && !uMed.isAvailable(), "Test 11b: Both units marked busy after dispatch");

        long delay1 = m.beginResponseSimulation("I02");
        long delay2 = m.beginResponseSimulation("I05");
        assertTrue(delay1 > 0 && delay2 > 0 && m.hasActiveSimulations(),
                "Test 11c: Active simulations registered");

        try {
            m.beginResponseSimulation("I02");
            fail("Test 11d: Duplicate simulation for active incident should fail");
        } catch (InvalidOperationException expected) {}

        try {
            m.saveState("blocked_state");
            fail("Test 11e: Save while simulations active should fail");
        } catch (InvalidOperationException expected) {}

        Thread t1 = new Thread(new IncidentResponseTask(m, "I02", 400L, null, null, null, null, null));
        Thread t2 = new Thread(new IncidentResponseTask(m, "I05", 500L, null, null, null, null, null));
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        assertTrue(Incident.RESOLVED.equals(m.findIncident("I02").getStatus())
                && Incident.RESOLVED.equals(m.findIncident("I05").getStatus())
                && uFire.isAvailable() && uMed.isAvailable()
                && !m.hasActiveSimulations(),
                "Test 11f: Concurrent tasks resolved incidents and released units cleanly");

        m.dispatchBestUnit("I03");
        m.beginResponseSimulation("I03");
        Thread tInterrupted = new Thread(new IncidentResponseTask(m, "I03", 5000L, null, null, null, null, null));
        tInterrupted.start();
        Thread.sleep(100L);
        tInterrupted.interrupt();
        tInterrupted.join();
        assertTrue(Incident.ASSIGNED.equals(m.findIncident("I03").getStatus()) && !m.hasActiveSimulations(),
                "Test 11g: Interrupted simulation leaves incident ASSIGNED and cleans up active tracking");

        System.out.println("\nALL ASSIGNMENT 2 & ASSIGNMENT 4 TEST SCENARIOS PASSED SUCCESSFULLY!");
    }

    private static void assertTrue(boolean condition, String name) {
        if (!condition) throw new AssertionError("FAILED: " + name);
        System.out.println("PASS: " + name);
    }

    private static void fail(String name) {
        throw new AssertionError("FAILED: " + name);
    }
}
