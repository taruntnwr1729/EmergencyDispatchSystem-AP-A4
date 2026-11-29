public class FileManager {
    private final DispatchManager manager;

    public FileManager(DispatchManager manager) {
        if (manager == null) {
            throw new IllegalArgumentException("DispatchManager cannot be null.");
        }
        this.manager = manager;
    }

    public void save(String filePrefix) {
        try {
            manager.saveState(filePrefix);
            System.out.println("System state saved successfully using prefix: " + filePrefix);
        } catch (Exception e) {
            System.err.println("Failed to save state: " + e.getMessage());
        }
    }

    public void load(String filePrefix) {
        try {
            manager.loadState(filePrefix);
            System.out.println("System state loaded successfully using prefix: " + filePrefix);
        } catch (Exception e) {
            System.err.println("Failed to load state: " + e.getMessage());
        }
    }
}