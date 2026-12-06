import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Keeps all relief goods. Other classes must use its methods; the list is private. */
public class Inventory {
    private final List<ReliefItem> items = new ArrayList<>();

    /** Read-only view so other classes cannot change the list directly. */
    public List<ReliefItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    // ---------- adding stock (overloaded) ----------

    /** Adds a donated item. If the same kind already exists, the quantity is merged. */
    public void addStock(ReliefItem newItem) {
        for (ReliefItem existing : items) {
            if (existing.isSameKind(newItem)) {
                existing.addQuantity(newItem.getQuantity());
                return;
            }
        }
        items.add(newItem);
    }

    /** Adds quantity to an existing item by name. Returns false if no such item. */
    public boolean addStock(String name, int quantity) {
        for (ReliefItem item : items) {
            if (item.getName().equalsIgnoreCase(name)) {
                item.addQuantity(quantity);
                return true;
            }
        }
        return false;
    }

    // ---------- stock counts ----------

    public boolean exists(String name) {
        for (ReliefItem item : items) {
            if (item.getName().equalsIgnoreCase(name)) return true;
        }
        return false;
    }

    /** Total in stock, including items that can no longer be released. */
    public int totalQuantity(String name) {
        int total = 0;
        for (ReliefItem item : items) {
            if (item.getName().equalsIgnoreCase(name)) total += item.getQuantity();
        }
        return total;
    }

    /** Quantity that can actually be released (expired goods are skipped). */
    public int availableQuantity(String name) {
        int total = 0;
        for (ReliefItem item : items) {
            if (item.getName().equalsIgnoreCase(name) && item.isDistributable()) {
                total += item.getQuantity();
            }
        }
        return total;
    }

    /** Takes stock out (oldest entries first). Returns false and changes nothing if not enough. */
    public boolean removeStock(String name, int quantity) {
        if (availableQuantity(name) < quantity) return false;
        int remaining = quantity;
        for (ReliefItem item : items) {
            if (remaining == 0) break;
            if (item.getName().equalsIgnoreCase(name) && item.isDistributable()) {
                int take = Math.min(item.getQuantity(), remaining);
                if (take > 0) {
                    item.deductQuantity(take);
                    remaining -= take;
                }
            }
        }
        return true;
    }

    // ---------- alerts ----------

    public List<ReliefItem> getLowStock(int level) {
        List<ReliefItem> result = new ArrayList<>();
        for (ReliefItem item : items) {
            if (item.getQuantity() < level) result.add(item);
        }
        return result;
    }

    public List<ReliefItem> getExpiringSoon(int days) {
        List<ReliefItem> result = new ArrayList<>();
        for (ReliefItem item : items) {
            if (item.isExpiringWithin(days)) result.add(item);
        }
        return result;
    }

    // ---------- searching (overloaded) ----------

    public List<ReliefItem> search(String keyword) {
        List<ReliefItem> result = new ArrayList<>();
        for (ReliefItem item : items) {
            if (item.getName().toLowerCase().contains(keyword.toLowerCase())) result.add(item);
        }
        return result;
    }

    public List<ReliefItem> search(Class<? extends ReliefItem> type) {
        List<ReliefItem> result = new ArrayList<>();
        for (ReliefItem item : items) {
            if (type.isInstance(item)) result.add(item);
        }
        return result;
    }

    // ---------- helpers ----------

    /** Next item ID for a prefix, for example F-001, F-002. */
    public String nextId(String prefix) {
        int max = 0;
        for (ReliefItem item : items) {
            String id = item.getItemId();
            if (id.startsWith(prefix + "-")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length() + 1)));
                } catch (NumberFormatException ignored) { }
            }
        }
        return String.format("%s-%03d", prefix, max + 1);
    }

    /** Stock report with low-stock and expiry alerts. */
    public void printStockReport(int lowLevel, int expiryDays) {
        System.out.println("\n--- STOCK REPORT ---");
        if (items.isEmpty()) {
            System.out.println("No items in stock yet.");
            return;
        }
        for (ReliefItem item : items) {
            System.out.println(item.getItemId() + " | " + item.getDetails());
        }
        System.out.println("\n--- ALERTS ---");
        boolean any = false;
        for (ReliefItem item : getLowStock(lowLevel)) {
            System.out.println("LOW STOCK : " + item.getName() + " (" + item.getQuantity() + " " + item.getUnit() + " left)");
            any = true;
        }
        for (ReliefItem item : getExpiringSoon(expiryDays)) {
            System.out.println("EXPIRING  : " + item.getName() + " (expires within " + expiryDays + " days)");
            any = true;
        }
        if (!any) System.out.println("No alerts.");
    }
}
