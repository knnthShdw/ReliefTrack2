import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One relief operation. It keeps its affected areas, its package, and the list of
 * households already served, and it does the eligibility check and the release of goods.
 */
public class DistributionEvent {
    private final String eventName;
    private final List<String> affectedAreas = new ArrayList<>();
    private final Map<String, Integer> packageContents = new LinkedHashMap<>();
    private final List<String> servedHouseholdIds = new ArrayList<>();
    private String status = "OPEN";
    private final List<String> lastChecks = new ArrayList<>();
    private String reason = "";

    public DistributionEvent(String eventName, List<String> affectedAreas, Map<String, Integer> packageContents) {
        if (eventName == null || eventName.trim().isEmpty()) {
            throw new IllegalArgumentException("Event name cannot be empty.");
        }
        if (affectedAreas == null || affectedAreas.isEmpty()) {
            throw new IllegalArgumentException("At least one affected area is required.");
        }
        if (packageContents == null || packageContents.isEmpty()) {
            throw new IllegalArgumentException("The package cannot be empty.");
        }
        this.eventName = eventName.trim();
        this.affectedAreas.addAll(affectedAreas);
        this.packageContents.putAll(packageContents);
    }

    // ---------- getters (read-only views) ----------
    public String getEventName()                    { return eventName; }
    public String getStatus()                       { return status; }
    public boolean isOpen()                         { return status.equals("OPEN"); }
    public List<String> getAffectedAreas()          { return Collections.unmodifiableList(affectedAreas); }
    public Map<String, Integer> getPackageContents(){ return Collections.unmodifiableMap(packageContents); }
    public List<String> getServedHouseholdIds()     { return Collections.unmodifiableList(servedHouseholdIds); }
    public String getReason()                       { return reason; }

    /** Used by FileHandler when loading a saved event. */
    void restore(String status, List<String> servedIds) {
        this.status = status;
        this.servedHouseholdIds.clear();
        this.servedHouseholdIds.addAll(servedIds);
    }

    public String getPackageText() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> e : packageContents.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey()).append(" x").append(e.getValue());
        }
        return sb.toString();
    }

    public boolean hasServed(Household h) {
        return h != null && servedHouseholdIds.contains(h.getHouseholdId());
    }

    private boolean isInAffectedArea(Household h) {
        for (String area : affectedAreas) {
            if (area.equalsIgnoreCase(h.getPurok())) return true;
        }
        return false;
    }

    /**
     * Eligibility check: registered, event open, in an affected area, not yet served.
     * Stops at the first failed check and remembers the reason.
     */
    public boolean canServe(Household h) {
        lastChecks.clear();
        reason = "";
        if (h == null) {
            return fail("[FAIL] Household is not registered.");
        }
        lastChecks.add("[PASS] Household is registered.");
        if (!isOpen()) {
            return fail("[FAIL] This event is closed.");
        }
        lastChecks.add("[PASS] Event is open.");
        if (!isInAffectedArea(h)) {
            return fail("[FAIL] " + h.getPurok() + " is not an affected area.");
        }
        lastChecks.add("[PASS] " + h.getPurok() + " is an affected area.");
        if (hasServed(h)) {
            return fail("[FAIL] Already served in this event.");
        }
        lastChecks.add("[PASS] Not yet served in this event.");
        return true;
    }

    private boolean fail(String message) {
        lastChecks.add(message);
        reason = message.replace("[FAIL] ", "");
        return false;
    }

    /**
     * Checks the household, checks stock, then releases the package and records the household.
     * If anything fails, nothing is deducted.
     */
    public boolean distribute(Household h, Inventory inventory) {
        boolean eligible = canServe(h);
        for (String line : lastChecks) System.out.println(line);
        if (!eligible) {
            System.out.println("NOT SERVED. No stock deducted.");
            return false;
        }

        // Check stock for the whole package before deducting anything.
        boolean enough = true;
        for (Map.Entry<String, Integer> e : packageContents.entrySet()) {
            int available = inventory.availableQuantity(e.getKey());
            if (available < e.getValue()) {
                String note = inventory.totalQuantity(e.getKey()) > available ? " (expired goods are skipped)" : "";
                System.out.println("[FAIL] Not enough stock: " + e.getKey() + " needs " + e.getValue()
                        + ", only " + available + " available" + note + ".");
                enough = false;
            }
        }
        if (!enough) {
            reason = "Not enough stock.";
            System.out.println("NOT SERVED. No stock deducted.");
            return false;
        }
        System.out.println("[PASS] Stock is enough.");

        for (Map.Entry<String, Integer> e : packageContents.entrySet()) {
            inventory.removeStock(e.getKey(), e.getValue());
        }
        servedHouseholdIds.add(h.getHouseholdId());
        System.out.println("Released: " + getPackageText());
        System.out.println("Record saved for " + h.getHouseholdId() + " (" + h.getHeadName() + ").");
        return true;
    }

    public void close() {
        status = "CLOSED";
    }

    public void printReport(List<Household> allHouseholds) {
        System.out.println("\n--- EVENT REPORT ---");
        System.out.println("Event            : " + eventName + " (" + status + ")");
        System.out.println("Affected areas   : " + String.join(", ", affectedAreas));
        System.out.println("Package          : " + getPackageText());
        System.out.println("Households served: " + servedHouseholdIds.size());
        if (!servedHouseholdIds.isEmpty()) {
            StringBuilder given = new StringBuilder();
            for (Map.Entry<String, Integer> e : packageContents.entrySet()) {
                if (given.length() > 0) given.append(", ");
                given.append(e.getKey()).append(" ").append(e.getValue() * servedHouseholdIds.size());
            }
            System.out.println("Total goods given: " + given);
        }
        System.out.println("Registered households in affected areas not yet served:");
        boolean any = false;
        for (Household h : allHouseholds) {
            if (isInAffectedArea(h) && !hasServed(h)) {
                System.out.println("  " + h);
                any = true;
            }
        }
        if (!any) System.out.println("  (none)");
    }
}
