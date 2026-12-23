import java.util.regex.Pattern;
import java.sql.*;

/**
 * Controls login, sign up, the logged-in session and who may open which page.
 * Every method throws IllegalArgumentException with a message that is safe to show to the user.
 */
public class AuthController {
    public static final int MIN_PASSWORD = 6;
    public static final int MAX_PASSWORD = 64;
    public static final int MIN_USERNAME = 3;
    public static final int MAX_USERNAME = 30;
    public static final int MAX_NAME = 50;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("[A-Za-z0-9._@+-]+");
    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L} .'-]+");

    /** The logged-in user: {username, password, role[, full name]}. Null when nobody is logged in. */
    private static String[] currentUser = null;

    /** Checks the credentials and starts the session. Returns the user (index 2 is the role). */
    public static String[] login(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty() || password.isEmpty()) {
            throw new IllegalArgumentException("Enter your username and password.");
        }
        String[] user = dbLogin(username.trim(), password);
        if (user == null) {
            throw new IllegalArgumentException("Incorrect username or password.");
        }
        currentUser = user;
        return user;
    }

    /** Validates the sign up form and creates a customer account. */
    public static void register(String fullName, String username, String password, String confirm) {
        fullName = fullName == null ? "" : fullName.trim();
        username = username == null ? "" : username.trim();
        password = password == null ? "" : password;
        confirm = confirm == null ? "" : confirm;

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            throw new IllegalArgumentException("Please complete all fields.");
        }
        if (fullName.length() > MAX_NAME || !NAME_PATTERN.matcher(fullName).matches()) {
            throw new IllegalArgumentException("Enter a valid full name (letters only, up to " + MAX_NAME + " characters).");
        }
        if (username.contains(" ")) {
            throw new IllegalArgumentException("Email / Username cannot contain spaces.");
        }
        if (username.length() < MIN_USERNAME || username.length() > MAX_USERNAME) {
            throw new IllegalArgumentException("Email / Username must be " + MIN_USERNAME + " to " + MAX_USERNAME + " characters.");
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new IllegalArgumentException("Email / Username can only use letters, numbers and . _ @ + -");
        }
        if (dbUserExists(username)) {
            throw new IllegalArgumentException("This username already exists.");
        }
        if (password.length() < MIN_PASSWORD) {
            throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD + " characters.");
        }
        if (password.length() > MAX_PASSWORD) {
            throw new IllegalArgumentException("Password can be at most " + MAX_PASSWORD + " characters.");
        }
        if (password.equalsIgnoreCase(username)) {
            throw new IllegalArgumentException("Password must be different from your username.");
        }
        if (!password.equals(confirm)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }dbAddUser(username, password, fullName);
    }
private static String[] dbLogin(String username, String password) {
    String sql = "SELECT email, password, role, name FROM users WHERE email = ? AND password = ?";
    try (Connection c = DB.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, username);
        ps.setString(2, password);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new String[]{rs.getString("email"), rs.getString("password"),
                                    rs.getString("role"), rs.getString("name")};
            }
        }
    } catch (SQLException e) {
        throw new IllegalArgumentException("Database error: " + e.getMessage());
    }
    return null;
}

private static boolean dbUserExists(String username) {
    try (Connection c = DB.getConnection();
         PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users WHERE email = ?")) {
        ps.setString(1, username);
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    } catch (SQLException e) {
        throw new IllegalArgumentException("Database error: " + e.getMessage());
    }
}

private static void dbAddUser(String username, String password, String fullName) {
    String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, 'customer')";
    try (Connection c = DB.getConnection();
         PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setString(1, fullName);
        ps.setString(2, username);
        ps.setString(3, password);
        ps.executeUpdate();
    } catch (SQLException e) {
        throw new IllegalArgumentException("Database error: " + e.getMessage());
    }
}
    public static void logout() {
        currentUser = null;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static String currentRole() {
        return currentUser == null ? null : currentUser[2];
    }

    public static String currentUsername() {
        return currentUser == null ? "" : currentUser[0];
    }

    public static String currentFullName() {
        if (currentUser == null) return "";
        return currentUser.length > 3 ? currentUser[3] : currentUser[0];
    }

    /** Guests may only see the welcome, guest, login and sign up pages. Dashboards need the matching role. */
    public static boolean canAccess(String page) {
        if ("customer".equals(page) || "admin".equals(page) || "supplier".equals(page)) {
            return page.equals(currentRole());
        }
        return true;
    }

    /** Stops an action unless the logged-in user has the given role. */
    public static void requireRole(String role) {
        if (!role.equals(currentRole())) {
            throw new IllegalArgumentException("You do not have permission to do this. Please login as " + role + ".");
        }
    }
}
