import javax.swing.SwingUtilities;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Background task representing the handling of an ASSIGNED incident by its dispatched unit.
 * Executes on a dedicated worker Thread so the Swing Event Dispatch Thread remains responsive.
 */
public class IncidentResponseTask implements Runnable {

    private final DispatchManager manager;
    private final String incidentId;
    private final long delayMillis;
    private final Consumer<String> onStarted;
    private final Consumer<String> onCompleted;
    private final Consumer<String> onInterrupted;
    private final BiConsumer<String, String> onFailed;
    private final Runnable onUiRefresh;

    public IncidentResponseTask(DispatchManager manager,
                                String incidentId,
                                long delayMillis,
                                Consumer<String> onStarted,
                                Consumer<String> onCompleted,
                                Consumer<String> onInterrupted,
                                BiConsumer<String, String> onFailed,
                                Runnable onUiRefresh) {
        if (manager == null) throw new IllegalArgumentException("DispatchManager cannot be null.");
        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Incident ID cannot be empty.");
        }
        if (delayMillis < 0) throw new IllegalArgumentException("Delay cannot be negative.");

        this.manager = manager;
        this.incidentId = incidentId.trim();
        this.delayMillis = delayMillis;
        this.onStarted = onStarted;
        this.onCompleted = onCompleted;
        this.onInterrupted = onInterrupted;
        this.onFailed = onFailed;
        this.onUiRefresh = onUiRefresh;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public long getDelayMillis() {
        return delayMillis;
    }

    @Override
    public void run() {
        if (onStarted != null) {
            SwingUtilities.invokeLater(() -> onStarted.accept(incidentId));
        }

        try {
            Thread.sleep(delayMillis);

            // Delegate resolution to the existing synchronized model method
            manager.resolveIncident(incidentId);

            if (onCompleted != null) {
                SwingUtilities.invokeLater(() -> onCompleted.accept(incidentId));
            }
        } catch (InterruptedException e) {
            // Restore interrupt status and leave the incident in its ASSIGNED state
            Thread.currentThread().interrupt();
            if (onInterrupted != null) {
                SwingUtilities.invokeLater(() -> onInterrupted.accept(incidentId));
            }
        } catch (RuntimeException e) {
            String msg = (e.getMessage() == null || e.getMessage().isEmpty())
                    ? e.getClass().getSimpleName() : e.getMessage();
            if (onFailed != null) {
                SwingUtilities.invokeLater(() -> onFailed.accept(incidentId, msg));
            }
        } finally {
            manager.endResponseSimulation(incidentId);
            if (onUiRefresh != null) {
                SwingUtilities.invokeLater(onUiRefresh);
            }
        }
    }
}
