import java.util.ArrayList;

/** Controls the admin's text lists: categories, delivery areas, discounts and deals. */
public class AdminController {
    public static final int MAX_ITEM_LENGTH = 60;

    /** Adds one item to a list after checking it is not empty, too long or a duplicate. */
    public static String addToList(String title, ArrayList<String> values, String value) {
        AuthController.requireRole("admin");
        value = value == null ? "" : value.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Enter a value to add to " + title + ".");
        }
        if (value.length() > MAX_ITEM_LENGTH) {
            throw new IllegalArgumentException("Each item can be at most " + MAX_ITEM_LENGTH + " characters.");
        }
        for (String existing : values) {
            if (existing.equalsIgnoreCase(value)) {
                throw new IllegalArgumentException(title + " already contains \"" + existing + "\".");
            }
        }
        values.add(value);
        return value;
    }
}
