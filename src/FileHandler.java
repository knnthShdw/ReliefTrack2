import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Saves and loads all data as simple text files (one record per line, fields separated by |). */
public class FileHandler {
    private final Path dir;

    public FileHandler(String folderName) {
        this.dir = Paths.get(folderName);
    }

    // ================= SAVE =================
    public void saveAll(List<User> users, List<Household> households, Inventory inventory, List<DistributionEvent> events) {
        try {
            Files.createDirectories(dir);

            List<String> lines = new ArrayList<>();
            for (User u : users) {
                lines.add(u.getRoleName() + "|" + u.getUsername() + "|" + u.getPasswordForStorage() + "|" + u.getExtraInfo());
            }
            Files.write(dir.resolve("users.txt"), lines);

            lines = new ArrayList<>();
            for (Household h : households) {
                lines.add(h.getHouseholdId() + "|" + h.getHeadName() + "|" + h.getPurok() + "|" + h.getMemberCount());
            }
            Files.write(dir.resolve("households.txt"), lines);

            lines = new ArrayList<>();
            for (ReliefItem item : inventory.getItems()) {
                lines.add(item.toFileLine());
            }
            Files.write(dir.resolve("inventory.txt"), lines);

            lines = new ArrayList<>();
            for (DistributionEvent e : events) {
                List<String> pkg = new ArrayList<>();
                for (Map.Entry<String, Integer> p : e.getPackageContents().entrySet()) {
                    pkg.add(p.getKey() + "=" + p.getValue());
                }
                lines.add(e.getEventName() + "|" + e.getStatus() + "|" + String.join(";", e.getAffectedAreas())
                        + "|" + String.join(";", pkg) + "|" + String.join(";", e.getServedHouseholdIds()));
            }
            Files.write(dir.resolve("events.txt"), lines);
        } catch (IOException ex) {
            System.out.println("Could not save data: " + ex.getMessage());
        }
    }

    // ================= LOAD =================
    public void loadAll(List<User> users, List<Household> households, Inventory inventory, List<DistributionEvent> events) {
        for (String line : readLines("users.txt")) {
            try {
                String[] f = line.split("\\|", -1);
                if (f[0].equals("ADMIN")) users.add(new Administrator(f[1], f[2], f[3]));
                else                      users.add(new Volunteer(f[1], f[2], f[3]));
            } catch (Exception ex) { skipped("users.txt", line); }
        }
        for (String line : readLines("households.txt")) {
            try {
                String[] f = line.split("\\|", -1);
                households.add(new Household(f[0], f[1], f[2], Integer.parseInt(f[3])));
            } catch (Exception ex) { skipped("households.txt", line); }
        }
        for (String line : readLines("inventory.txt")) {
            try {
                String[] f = line.split("\\|", -1);
                int qty = Integer.parseInt(f[3]);
                if (f[0].equals("FOOD")) {
                    inventory.addStock(new FoodItem(f[1], f[2], qty, f[4], f[5], LocalDate.parse(f[6])));
                } else {
                    inventory.addStock(new SupplyItem(f[1], f[2], qty, f[4], f[5], f[6]));
                }
            } catch (Exception ex) { skipped("inventory.txt", line); }
        }
        for (String line : readLines("events.txt")) {
            try {
                String[] f = line.split("\\|", -1);
                Map<String, Integer> pkg = new LinkedHashMap<>();
                for (String part : f[3].split(";")) {
                    if (part.isEmpty()) continue;
                    String[] kv = part.split("=");
                    pkg.put(kv[0], Integer.parseInt(kv[1]));
                }
                DistributionEvent event = new DistributionEvent(f[0], splitList(f[2]), pkg);
                event.restore(f[1], splitList(f[4]));
                events.add(event);
            } catch (Exception ex) { skipped("events.txt", line); }
        }
    }

    private List<String> readLines(String fileName) {
        Path file = dir.resolve(fileName);
        try {
            if (Files.exists(file)) return Files.readAllLines(file);
        } catch (IOException ex) {
            System.out.println("Could not read " + fileName + ": " + ex.getMessage());
        }
        return new ArrayList<>();
    }

    private List<String> splitList(String text) {
        List<String> result = new ArrayList<>();
        for (String s : text.split(";")) {
            if (!s.isEmpty()) result.add(s);
        }
        return result;
    }

    private void skipped(String file, String line) {
        System.out.println("Skipped a damaged line in " + file + ": " + line);
    }
}
