import java.util.Comparator;

/**
 * Comparator to sort Incidents by priority weight descending.
 * Tie-breaker 1: Distance from base ascending (closer to base first).
 * Tie-breaker 2: Incident ID ascending (lexicographical).
 */
public class IncidentPriorityComparator implements Comparator<Incident> {
    @Override
    public int compare(Incident i1, Incident i2) {
        // Primary: Descending by priority weight
        int priorityComp = Double.compare(i2.getPriorityWeight(), i1.getPriorityWeight());
        if (priorityComp != 0) {
            return priorityComp;
        }
        // Tie-breaker 1: Ascending by distance from base (closer first)
        int distanceComp = Double.compare(i1.getDistanceFromBase(), i2.getDistanceFromBase());
        if (distanceComp != 0) {
            return distanceComp;
        }
        // Tie-breaker 2: Ascending by Incident ID lexicographically
        return i1.getId().compareTo(i2.getId());
    }
}