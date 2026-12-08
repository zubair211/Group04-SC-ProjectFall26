import java.util.ArrayList;
import java.util.Arrays;

public class AppData {
    public static ArrayList<Product> products = new ArrayList<Product>();
    public static ArrayList<String> categories = new ArrayList<String>(
        Arrays.asList("Cakes", "Cupcakes", "Donuts", "Cookies", "Bread"));
    public static ArrayList<String> deliveryAreas = new ArrayList<String>(
        Arrays.asList("Taxila", "Wah Cantt", "Islamabad", "Rawalpindi"));
    public static ArrayList<String> discounts = new ArrayList<String>(
        Arrays.asList("WELCOME10 - 10% off"));
    public static ArrayList<String> deals = new ArrayList<String>(
        Arrays.asList("Weekend Bakery Deal"));
    public static ArrayList<BakeryOrder> orders = new ArrayList<BakeryOrder>();
    public static ArrayList<String[]> users = new ArrayList<String[]>();
    public static int nextOrderId = 1001;

    static {
        products.add(new Product("Chocolate Cake", "Cakes", 1500));
        products.add(new Product("Vanilla Cake", "Cakes", 1200));
        products.add(new Product("Cupcakes", "Cupcakes", 300));
        products.add(new Product("Donuts", "Donuts", 150));
        products.add(new Product("Cookies", "Cookies", 250));
        products.add(new Product("Bread", "Bread", 200));
        users.add(new String[]{"admin", "admin123", "admin"});
        users.add(new String[]{"supplier", "supplier123", "supplier"});
    }

    public static boolean userExists(String username) {
        for (String[] user : users) {
            if (user[0].equalsIgnoreCase(username)) return true;
        }
        return false;
    }

    public static String[] login(String username, String password) {
        for (String[] user : users) {
            if (user[0].equalsIgnoreCase(username) && user[1].equals(password)) return user;
        }
        return null;
    }
}
