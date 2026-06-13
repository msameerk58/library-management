package library.util;

/**
 * Generates unique IDs for library items and members.
 * Demonstrates: Static fields, Static methods, String formatting.
 *
 * JVM Note: Static fields like counters live in the Method Area (Class Area)
 * and are shared across all usages — effectively a single value per class.
 */
public class IdGenerator {

    // Counters for each entity type — static so they persist for the JVM session
    private static int bookCounter     = 100;
    private static int magazineCounter = 100;
    private static int memberCounter   = 100;

    private IdGenerator() {} // Prevent instantiation

    /** Generates the next Book ID (e.g., "B101", "B102"). */
    public static String nextBookId() {
        return "B" + (++bookCounter);
    }

    /** Generates the next Magazine ID (e.g., "MAG101"). */
    public static String nextMagazineId() {
        return "MAG" + (++magazineCounter);
    }

    /** Generates the next Member ID (e.g., "M101"). */
    public static String nextMemberId() {
        return "M" + (++memberCounter);
    }

    /**
     * Seeds the counters from loaded data so IDs never repeat after restart.
     * Called by the data loader after reading saved files.
     */
    public static void seedCounters(int maxBook, int maxMag, int maxMember) {
        bookCounter     = Math.max(bookCounter, maxBook);
        magazineCounter = Math.max(magazineCounter, maxMag);
        memberCounter   = Math.max(memberCounter, maxMember);
    }

    /**
     * Extracts the numeric portion of an ID string.
     * Used by seedCounters to find the highest existing counter.
     * e.g., "B142" → 142,  "MAG205" → 205
     */
    public static int extractNumber(String id) {
        try {
            String digits = id.replaceAll("[^0-9]", "");
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
