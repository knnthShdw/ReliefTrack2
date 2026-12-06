/**
 * Abstract base class for people who log in.
 * The password is private and can only be checked with verifyPassword().
 */
public abstract class User {
    private final String username;
    private final String password;

    public User(String username, String password) {
        if (username == null || username.trim().isEmpty() || username.contains(" ")) {
            throw new IllegalArgumentException("Username cannot be empty or contain spaces.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        this.username = username.trim();
        this.password = password;
    }

    public String getUsername() { return username; }

    public boolean verifyPassword(String attempt) {
        return password.equals(attempt);
    }

    /** Package-private: only FileHandler needs this, to save accounts. */
    String getPasswordForStorage() { return password; }

    /** Each role shows and runs its own menu. */
    public abstract void displayMenu();

    public abstract String getRoleName();

    /** Extra role-specific text (position or assigned area). */
    public abstract String getExtraInfo();
}
