/** Controls the product list: selecting, adding (admin) and removing (admin). */
public class ProductController {
    public static final int MAX_PRICE = 100000;
    public static final int MAX_NAME = 40;
    public static final int MAX_CATEGORY = 30;

    /** Returns the product at the selected position, or fails if nothing valid is selected. */
    public static Product get(int index) {
        if (index < 0 || index >= AppData.products.size()) {
            throw new IllegalArgumentException("Please select a product first.");
        }
        return AppData.products.get(index);
    }

    public static Product add(String name, String category, String priceText) {
        AuthController.requireRole("admin");
        name = name == null ? "" : name.trim();
        category = category == null ? "" : category.trim();
        priceText = priceText == null ? "" : priceText.trim();

        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty()) {
            throw new IllegalArgumentException("Enter a product name, category and price.");
        }
        if (name.length() > MAX_NAME) {
            throw new IllegalArgumentException("Product name can be at most " + MAX_NAME + " characters.");
        }
        if (category.length() > MAX_CATEGORY) {
            throw new IllegalArgumentException("Category can be at most " + MAX_CATEGORY + " characters.");
        }
        int price;
        try {
            price = Integer.parseInt(priceText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Price must be a whole number, for example 250.");
        }
        if (price <= 0 || price > MAX_PRICE) {
            throw new IllegalArgumentException("Price must be between Rs. 1 and Rs. " + MAX_PRICE + ".");
        }
        for (Product p : AppData.products) {
            if (p.name.equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("A product named \"" + p.name + "\" already exists.");
            }
        }

        // Reuse the existing spelling of a category instead of creating "cakes" next to "Cakes".
        String finalCategory = category;
        boolean known = false;
        for (String c : AppData.categories) {
            if (c.equalsIgnoreCase(category)) {
                finalCategory = c;
                known = true;
                break;
            }
        }
        if (!known) AppData.categories.add(category);

        Product product = new Product(name, finalCategory, price);
        AppData.products.add(product);
        return product;
    }

    /** Removes a product, unless a customer still has an undelivered order for it. */
    public static void remove(int index) {
        AuthController.requireRole("admin");
        Product product = get(index);
        for (BakeryOrder o : AppData.orders) {
            if (o.product.equalsIgnoreCase(product.name) && !DeliveryController.DELIVERED.equals(o.status)) {
                throw new IllegalArgumentException("\"" + product.name + "\" cannot be removed because Order #"
                        + o.id + " for it is not delivered yet.");
            }
        }
        AppData.products.remove(index);
    }
}
