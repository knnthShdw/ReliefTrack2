import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Starts the program: first-run setup, login, then the menu of the logged-in user. */
public class Main {
    static final int LOW_STOCK_LEVEL = 20;
    static final int EXPIRY_WARNING_DAYS = 7;

    static final Scanner in = new Scanner(System.in);
    static final List<User> users = new ArrayList<>();
    static final List<Household> households = new ArrayList<>();
    static final List<DistributionEvent> events = new ArrayList<>();
    static final Inventory inventory = new Inventory();
    static final FileHandler files = new FileHandler("data");

    public static void main(String[] args) {
        files.loadAll(users, households, inventory, events);
        System.out.println("=== RELIEFTRACK: A RELIEF GOODS DISTRIBUTION SYSTEM ===");
        if (users.isEmpty()) {
            firstRunSetup();
        }
        while (true) {
            User user = login();
            if (user == null) {
                save();
                System.out.println("Goodbye.");
                return;
            }
            System.out.println("Welcome, " + user.getUsername() + ".");
            user.displayMenu();
        }
    }

    // ================= setup and login =================

    private static void firstRunSetup() {
        System.out.println("No accounts found. First-time setup.\nCreate the first Administrator account.");
        String position = askText("Position: ");
        String username;
        while (true) {
            username = ask("Username: ");
            if (!username.isEmpty() && !username.contains(" ")) break;
            System.out.println("[FAIL] Username cannot be empty or contain spaces.");
        }
        String password = askNewPassword();
        users.add(new Administrator(username, password, position));
        save();
        System.out.println("Account created. Please log in.\n");
    }

    /** Returns the logged-in user, or null if the person typed "exit". */
    private static User login() {
        int attempts = 3;
        while (true) {
            String username = ask("\nUsername (or type exit to quit): ");
            if (username.equalsIgnoreCase("exit")) return null;
            String password = ask("Password: ");
            User user = findUser(username);
            if (user != null && user.verifyPassword(password)) {
                return user;
            }
            attempts--;
            System.out.println("Invalid username or password. Attempts left: " + attempts);
            if (attempts == 0) {
                System.out.println("Too many failed attempts.");
                return null;
            }
        }
    }

    // ================= shared lookups =================

    static User findUser(String username) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    static Household findHousehold(String id) {
        for (Household h : households) {
            if (h.getHouseholdId().equalsIgnoreCase(id)) return h;
        }
        return null;
    }

    /** Shows a numbered list of events and returns the chosen one, or null if none. */
    static DistributionEvent chooseEvent(boolean openOnly) {
        List<DistributionEvent> list = new ArrayList<>();
        for (DistributionEvent e : events) {
            if (!openOnly || e.isOpen()) list.add(e);
        }
        if (list.isEmpty()) {
            System.out.println(openOnly ? "There is no open event." : "There are no events yet.");
            return null;
        }
        System.out.println("\nEvents:");
        for (int i = 0; i < list.size(); i++) {
            System.out.println((i + 1) + ". " + list.get(i).getEventName() + " (" + list.get(i).getStatus() + ")");
        }
        return list.get(askInt("Choose event: ", 1, list.size()) - 1);
    }

    static void searchMenu() {
        System.out.println("\n1. Items by name   2. Items by type   3. Households by purok");
        int c = askInt("> ", 1, 3);
        if (c == 1) {
            printItems(inventory.search(askText("Name contains: ")));
        } else if (c == 2) {
            int t = askInt("Type (1 Food/Water, 2 Clothing/Hygiene supply): ", 1, 2);
            printItems(t == 1 ? inventory.search(FoodItem.class) : inventory.search(SupplyItem.class));
        } else {
            String purok = askText("Purok: ");
            boolean any = false;
            for (Household h : households) {
                if (h.getPurok().equalsIgnoreCase(purok)) {
                    System.out.println(h);
                    any = true;
                }
            }
            if (!any) System.out.println("No households found.");
        }
    }

    private static void printItems(List<ReliefItem> list) {
        if (list.isEmpty()) {
            System.out.println("No items found.");
            return;
        }
        for (ReliefItem item : list) {
            System.out.println(item.getItemId() + " | " + item.getDetails());
        }
    }

    static void save() {
        files.saveAll(users, households, inventory, events);
    }

    // ================= input helpers =================

    /** Reads a line. The | character is replaced because it separates fields in the data files. */
    static String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println("\nInput closed. Saving and exiting.");
            save();
            System.exit(0);
        }
        return in.nextLine().trim().replace('|', '/');
    }

    /** Like ask(), but also removes ; and = which the data files use inside lists. */
    static String askText(String prompt) {
        return ask(prompt).replace(';', ' ').replace('=', ' ').trim();
    }

    static int askInt(String prompt, int min, int max) {
        while (true) {
            String text = ask(prompt);
            try {
                int value = Integer.parseInt(text);
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    static LocalDate askDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(ask(prompt));
            } catch (DateTimeParseException ex) {
                System.out.println("Please use the format yyyy-MM-dd, for example 2027-01-15.");
            }
        }
    }

    static String askNewPassword() {
        while (true) {
            String p1 = ask("Password (at least 6 characters): ");
            if (p1.length() < 6) {
                System.out.println("[FAIL] Password must be at least 6 characters.");
                continue;
            }
            String p2 = ask("Confirm password: ");
            if (p1.equals(p2)) return p1;
            System.out.println("[FAIL] Passwords do not match.");
        }
    }
}
