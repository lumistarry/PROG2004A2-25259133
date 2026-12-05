import java.util.Comparator;



//age-independent ordering: name, then height, then ID as a tie-breaker
public class VisitorNameHeightComparator implements Comparator<Visitor> {

    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        int byHeight = Integer.compare(first.getHeightCm(), second.getHeightCm());
        return byHeight != 0 ? byHeight : first.getId().compareTo(second.getId());
    }

    @Override
    public String toString() {
        return "name (A-Z), then height (shortest first)";
    }
}




