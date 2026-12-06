import java.time.LocalDate;

/** Distribution staff: registers households, records donations, and releases goods. */
public class Volunteer extends User {
    private final String assignedArea;

    public Volunteer(String username, String password, String assignedArea) {
        super(username, password);
        this.assignedArea = (assignedArea == null || assignedArea.trim().isEmpty()) ? "-" : assignedArea.trim();
    }

    public String getAssignedArea() { return assignedArea; }

    @Override public String getRoleName()  { return "VOLUNTEER"; }
    @Override public String getExtraInfo() { return assignedArea; }

    @Override
    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== VOLUNTEER MENU (" + getUsername() + ") ===");
            System.out.println("1. Record donation   2. Register household");
            System.out.println("3. Distribute goods  4. Inventory   5. Search   6. Logout");
            switch (Main.askInt("> ", 1, 6)) {
                case 1: recordDonationFlow(); break;
                case 2: registerHouseholdFlow(); break;
                case 3: distributeFlow(); break;
                case 4: Main.inventory.printStockReport(Main.LOW_STOCK_LEVEL, Main.EXPIRY_WARNING_DAYS); break;
                case 5: Main.searchMenu(); break;
                default: running = false; break;
            }
        }
        System.out.println("Logged out.");
    }

    /** Creates a household with an automatic ID such as H-001. */
    public Household registerHousehold(String headName, String purok, int memberCount) {
        int max = 0;
        for (Household h : Main.households) {
            try {
                max = Math.max(max, Integer.parseInt(h.getHouseholdId().substring(2)));
            } catch (NumberFormatException ignored) { }
        }
        Household household = new Household(String.format("H-%03d", max + 1), headName, purok, memberCount);
        Main.households.add(household);
        return household;
    }

    // ---------- menu actions ----------

    private void registerHouseholdFlow() {
        String head = Main.askText("Head of household: ");
        String purok = Main.askText("Purok: ");
        int members = Main.askInt("Members: ", 1, 1000);
        try {
            Household h = registerHousehold(head, purok, members);
            Main.save();
            System.out.println("Registered. Household ID: " + h.getHouseholdId());
        } catch (IllegalArgumentException ex) {
            System.out.println("[FAIL] " + ex.getMessage());
        }
    }

    private void recordDonationFlow() {
        int type = Main.askInt("Item type (1 Food/Water, 2 Clothing/Hygiene supply): ", 1, 2);
        String name = Main.askText("Item name: ");
        if (name.isEmpty()) {
            System.out.println("[FAIL] Item name cannot be empty.");
            return;
        }
        int qty = Main.askInt("Quantity: ", 1, 1000000);
        String unit = Main.askText("Unit (for example pcs, L, kg): ");
        String donor = Main.askText("Donor name: ");
        try {
            ReliefItem item;
            if (type == 1) {
                LocalDate expiry = Main.askDate("Expiry date (yyyy-MM-dd): ");
                item = new FoodItem(Main.inventory.nextId("F"), name, qty, unit, donor, expiry);
            } else {
                String description = Main.askText("Description (size, kit contents, etc.): ");
                item = new SupplyItem(Main.inventory.nextId("S"), name, qty, unit, donor, description);
            }
            Main.inventory.addStock(item);
            Main.save();
            System.out.println("Stock updated. " + name + " now: " + Main.inventory.totalQuantity(name));
        } catch (IllegalArgumentException ex) {
            System.out.println("[FAIL] " + ex.getMessage());
        }
    }

    private void distributeFlow() {
        DistributionEvent event = Main.chooseEvent(true);
        if (event == null) return;
        System.out.println("Event: " + event.getEventName() + " | Package: " + event.getPackageText());
        while (true) {
            String id = Main.ask("\nEnter household ID (blank to stop): ").toUpperCase();
            if (id.isEmpty()) break;
            Household h = Main.findHousehold(id);
            if (event.distribute(h, Main.inventory)) {
                Main.save();
            }
        }
    }
}
