import java.util.Comparator;

/**
 * Orders visitors by name and, for visitors sharing a name, by age.
 *
 * <p>{@link Visitor} already defines one ordering through {@code Comparable} (by age),
 * and a class can only have one natural order. A separate {@code Comparator} is what
 * Java provides for a second, independent ordering.</p>
 *
 * @author Shuo Lu (25259133)
 */
public class VisitorNameAgeComparator implements Comparator<Visitor> {

    /**
     * Names are compared ignoring case; the age, then the ID, break ties.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return negative if {@code first} comes first, positive if {@code second} does
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int byName = first.getName().compareToIgnoreCase(second.getName());
        if (byName != 0) {
            return byName;
        }
        int byAge = Integer.compare(first.getAge(), second.getAge());
        if (byAge != 0) {
            return byAge;
        }
        return first.getId().compareTo(second.getId());
    }

    /**
     * @return a description of this ordering, used in console headings
     */
    @Override
    public String toString() {
        return "name (A-Z), then age (youngest first)";
    }
}
