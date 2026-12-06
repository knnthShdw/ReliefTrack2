/**
 * Abstract base class for all relief goods.
 * Encapsulation: every attribute is private and changed only through validated setters.
 */
public abstract class ReliefItem {
    private final String itemId;
    private String name;
    private int quantity;
    private String unit;
    private String donorName;

    public ReliefItem(String itemId, String name, int quantity, String unit, String donorName) {
        this.itemId = itemId;
        setName(name);
        setQuantity(quantity);
        setUnit(unit);
        setDonorName(donorName);
    }

    // ---------- getters ----------
    public String getItemId()    { return itemId; }
    public String getName()      { return name; }
    public int getQuantity()     { return quantity; }
    public String getUnit()      { return unit; }
    public String getDonorName() { return donorName; }

    // ---------- validated setters ----------
    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name cannot be empty.");
        }
        this.name = name.trim();
    }

    public final void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.quantity = quantity;
    }

    public final void setUnit(String unit) {
        this.unit = (unit == null || unit.trim().isEmpty()) ? "pcs" : unit.trim();
    }

    public final void setDonorName(String donorName) {
        this.donorName = (donorName == null || donorName.trim().isEmpty()) ? "Anonymous" : donorName.trim();
    }

    // ---------- stock operations ----------
    public void addQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount to add must be greater than zero.");
        }
        quantity += amount;
    }

    /** Stock can never go below zero. */
    public void deductQuantity(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount to deduct must be greater than zero.");
        }
        if (amount > quantity) {
            throw new IllegalArgumentException("Not enough stock for " + name + ".");
        }
        quantity -= amount;
    }

    // ---------- behaviour that subclasses define or override (polymorphism) ----------
    /** Abstract: each kind of item describes itself. */
    public abstract String getDetails();

    /** Can this item be released? Subclasses may override (e.g. expired food). */
    public boolean isDistributable() {
        return true;
    }

    /** Is this item close to its expiry date? Only items that expire override this. */
    public boolean isExpiringWithin(int days) {
        return false;
    }

    /** Same name and same kind of item (used to merge donations into one stock line). */
    public boolean isSameKind(ReliefItem other) {
        return other != null && getClass() == other.getClass() && name.equalsIgnoreCase(other.name);
    }

    /** One line of text used by FileHandler to save the item. */
    public abstract String toFileLine();

    protected String baseDetails() {
        return name + " | " + quantity + " " + unit + " | Donor: " + donorName;
    }

    protected String baseFields() {
        return itemId + "|" + name + "|" + quantity + "|" + unit + "|" + donorName;
    }
}
