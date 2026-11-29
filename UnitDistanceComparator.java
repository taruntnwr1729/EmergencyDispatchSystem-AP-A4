import java.util.Comparator;

/**
 * Comparator to sort ResponseUnits by total distance travelled descending.
 * Tie-breaker: Unit ID ascending (lexicographical).
 */
public class UnitDistanceComparator implements Comparator<ResponseUnit> {
    @Override
    public int compare(ResponseUnit u1, ResponseUnit u2) {
        // Primary: Descending by total distance travelled
        int distanceComp = Double.compare(u2.getTotalDistanceTravelled(), u1.getTotalDistanceTravelled());
        if (distanceComp != 0) {
            return distanceComp;
        }
        // Tie-breaker: Ascending by Unit ID lexicographically
        return u1.getId().compareTo(u2.getId());
    }
}