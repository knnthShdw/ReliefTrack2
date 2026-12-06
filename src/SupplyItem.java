/** Clothing and hygiene kits: goods that do not expire. */
public class SupplyItem extends ReliefItem {
    private String description;

    public SupplyItem(String itemId, String name, int quantity, String unit, String donorName, String description) {
        super(itemId, name, quantity, unit, donorName);
        setDescription(description);
    }

    public String getDescription() { return description; }

    public final void setDescription(String description) {
        this.description = (description == null || description.trim().isEmpty()) ? "-" : description.trim();
    }

    @Override
    public String getDetails() {
        return baseDetails() + " | " + description;
    }

    @Override
    public String toFileLine() {
        return "SUPPLY|" + baseFields() + "|" + description;
    }
}
