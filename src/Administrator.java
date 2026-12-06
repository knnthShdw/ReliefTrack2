import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Barangay official: controls accounts, events, the package, and reports. */
public class Administrator extends User {
    private final String position;

    public Administrator(String username, String password, String position) {
        super(username, password);
        this.position = (position == null || position.trim().isEmpty()) ? "Official" : position.trim();
    }

    public String getPosition() { return position; }

    @Override public String getRoleName()  { return "ADMIN"; }
    @Override public String getExtraInfo() { return position; }

    @Override
    public void displayMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== ADMINISTRATOR MENU (" + getUsername() + ") ===");
            System.out.println("1. Manage users   2. Create event   3. Close event");
            System.out.println("4. Inventory      5. Reports        6. Search   7. Logout");
            switch (Main.askInt("> ", 1, 7)) {
                case 1: manageUsers(); break;
                case 2: createEventFlow(); break;
                case 3: closeEventFlow(); break;
                case 4: Main.inventory.printStockReport(Main.LOW_STOCK_LEVEL, Main.EXPIRY_WARNING_DAYS); break;
                case 5: reportsFlow(); break;
                case 6: Main.searchMenu(); break;
                default: running = false; break;
            }
        }
        System.out.println("Logged out.");
    }

    /** Adds a user account. Returns false if the username is already taken. */
    public boolean addUser(User newUser) {
        if (Main.findUser(newUser.getUsername()) != null) return false;
        Main.users.add(newUser);
        return true;
    }

    /** Creates a new event and its package. */
    public DistributionEvent createEvent(String name, List<String> areas, Map<String, Integer> pkg) {
        DistributionEvent event = new DistributionEvent(name, areas, pkg);
        Main.events.add(event);
        return event;
    }

    // ---------- menu actions ----------

    private void manageUsers() {
        System.out.println("\n1. Add user   2. View users");
        int c = Main.askInt("> ", 1, 2);
        if (c == 2) {
            System.out.println("\nUsername        Role            Details");
            for (User u : Main.users) {
                System.out.printf("%-15s %-15s %s%n", u.getUsername(), u.getRoleName(), u.getExtraInfo());
            }
            return;
        }
        int role = Main.askInt("Role (1 Administrator, 2 Volunteer): ", 1, 2);
        String username = Main.ask("Username: ");
        if (username.isEmpty() || username.contains(" ")) {
            System.out.println("[FAIL] Username cannot be empty or contain spaces.");
            return;
        }
        if (Main.findUser(username) != null) {
            System.out.println("[FAIL] Username already exists. Choose another.");
            return;
        }
        String password = Main.askNewPassword();
        try {
            User created;
            if (role == 1) {
                created = new Administrator(username, password, Main.askText("Position: "));
            } else {
                created = new Volunteer(username, password, Main.askText("Assigned area: "));
            }
            addUser(created);
            Main.save();
            System.out.println(created.getRoleName().equals("ADMIN") ? "Administrator account created." : "Volunteer account created.");
        } catch (IllegalArgumentException ex) {
            System.out.println("[FAIL] " + ex.getMessage());
        }
    }

    private void createEventFlow() {
        String name = Main.askText("Event name: ");
        if (name.isEmpty()) {
            System.out.println("[FAIL] Event name cannot be empty.");
            return;
        }
        List<String> areas = new ArrayList<>();
        for (String a : Main.askText("Affected areas (comma-separated): ").split(",")) {
            if (!a.trim().isEmpty()) areas.add(a.trim());
        }
        if (areas.isEmpty()) {
            System.out.println("[FAIL] At least one affected area is required.");
            return;
        }
        Map<String, Integer> pkg = new LinkedHashMap<>();
        System.out.println("Set the package each household will receive. Leave the item name blank to finish.");
        while (true) {
            String item = Main.askText("Package item name: ");
            if (item.isEmpty()) break;
            if (!Main.inventory.exists(item)) {
                String ok = Main.ask("  '" + item + "' is not in the inventory yet. Add anyway? (Y/N): ");
                if (!ok.equalsIgnoreCase("Y")) continue;
            }
            pkg.put(item, Main.askInt("  Quantity per household: ", 1, 1000000));
        }
        if (pkg.isEmpty()) {
            System.out.println("[FAIL] The package cannot be empty. Event not created.");
            return;
        }
        createEvent(name, areas, pkg);
        Main.save();
        System.out.println("Event created and set to OPEN.");
    }

    private void closeEventFlow() {
        DistributionEvent event = Main.chooseEvent(true);
        if (event == null) return;
        event.close();
        Main.save();
        System.out.println("Event \"" + event.getEventName() + "\" is now CLOSED.");
    }

    private void reportsFlow() {
        System.out.println("\n1. Stock report   2. Event report");
        if (Main.askInt("> ", 1, 2) == 1) {
            Main.inventory.printStockReport(Main.LOW_STOCK_LEVEL, Main.EXPIRY_WARNING_DAYS);
        } else {
            DistributionEvent event = Main.chooseEvent(false);
            if (event != null) event.printReport(Main.households);
        }
    }
}
