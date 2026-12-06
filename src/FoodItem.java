import java.time.LocalDate;

/** Food and drinking water: goods that can expire. */
public class FoodItem extends ReliefItem {
    private LocalDate expiryDate;

    public FoodItem(String itemId, String name, int quantity, String unit, String donorName, LocalDate expiryDate) {
        super(itemId, name, quantity, unit, donorName);
        setExpiryDate(expiryDate);
    }

    public LocalDate getExpiryDate() { return expiryDate; }

    public final void setExpiryDate(LocalDate expiryDate) {
        if (expiryDate == null) {
            throw new IllegalArgumentException("Expiry date is required for food and water.");
        }
        this.expiryDate = expiryDate;
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expiryDate);
    }

    @Override
    public String getDetails() {
        return baseDetails() + " | Expires " + expiryDate + (isExpired() ? " (EXPIRED)" : "");
    }

    /** Overridden: expired food and water cannot be released. */
    @Override
    public boolean isDistributable() {
        return !isExpired();
    }

    @Override
    public boolean isExpiringWithin(int days) {
        return !isExpired() && !expiryDate.isAfter(LocalDate.now().plusDays(days));
    }

    /** Two food batches are the same only if they also have the same expiry date. */
    @Override
    public boolean isSameKind(ReliefItem other) {
        return super.isSameKind(other) && expiryDate.equals(((FoodItem) other).expiryDate);
    }

    @Override
    public String toFileLine() {
        return "FOOD|" + baseFields() + "|" + expiryDate;
    }
}
