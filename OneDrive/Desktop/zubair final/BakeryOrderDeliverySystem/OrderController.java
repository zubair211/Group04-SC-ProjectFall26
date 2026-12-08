import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.regex.Pattern;

/** Controls placing orders (customer) and viewing them (customer and admin). */
public class OrderController {
    public static final String PAY_COD = "Cash on Delivery";
    public static final String PAY_ONLINE = "Online Payment";

    public static final int MAX_QUANTITY = 100;
    public static final int MAX_BOOKING_DAYS = 90;
    public static final int MAX_NAME = 50;
    public static final int MIN_ADDRESS = 5;
    public static final int MAX_ADDRESS = 120;

    /** Booking dates are typed like 20-12-2026 (a single digit day or month is accepted too). */
    private static final DateTimeFormatter DATE_IN =
            DateTimeFormatter.ofPattern("d-M-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_OUT = DateTimeFormatter.ofPattern("dd-MM-uuuu");
    private static final Pattern REFERENCE = Pattern.compile("[A-Za-z0-9_-]{4,30}");
    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L} .'-]+");

    /** Quantity must be a whole number from 1 to MAX_QUANTITY. */
    public static int parseQuantity(String text) {
        try {
            int q = Integer.parseInt(text == null ? "" : text.trim());
            if (q < 1 || q > MAX_QUANTITY) throw new NumberFormatException();
            return q;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid quantity between 1 and " + MAX_QUANTITY + ".");
        }
    }

    public static int calculateTotal(Product product, int quantity) {
        return product.price * quantity;
    }

    public static String validateCustomerName(String name) {
        name = name == null ? "" : name.trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Enter the customer name.");
        }
        if (name.length() > MAX_NAME || !NAME_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException("Enter a valid customer name (letters only, up to " + MAX_NAME + " characters).");
        }
        return name;
    }

    /** The address must be filled in and must be inside one of the bakery's delivery areas. */
    public static String validateAddress(String address) {
        address = address == null ? "" : address.trim();
        if (address.isEmpty()) {
            throw new IllegalArgumentException("Enter the delivery address.");
        }
        if (address.length() < MIN_ADDRESS || address.length() > MAX_ADDRESS) {
            throw new IllegalArgumentException("Delivery address must be " + MIN_ADDRESS + " to " + MAX_ADDRESS + " characters.");
        }
        if (!AppData.deliveryAreas.isEmpty()) {
            String lower = address.toLowerCase();
            boolean inArea = false;
            for (String area : AppData.deliveryAreas) {
                if (lower.contains(area.toLowerCase())) {
                    inArea = true;
                    break;
                }
            }
            if (!inArea) {
                throw new IllegalArgumentException("Sorry, we only deliver to: "
                        + String.join(", ", AppData.deliveryAreas) + ".\nInclude your area in the address.");
            }
        }
        return address;
    }

    /** Parses an advance booking date. It must be after today and within MAX_BOOKING_DAYS days. */
    public static LocalDate parseBookingDate(String text) {
        LocalDate date;
        try {
            date = LocalDate.parse(text == null ? "" : text.trim(), DATE_IN);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter a real date like 20-12-2026 (day-month-year).");
        }
        LocalDate today = LocalDate.now();
        if (!date.isAfter(today)) {
            throw new IllegalArgumentException("The booking date must be after today.");
        }
        if (date.isAfter(today.plusDays(MAX_BOOKING_DAYS))) {
            throw new IllegalArgumentException("Advance bookings can be made up to " + MAX_BOOKING_DAYS + " days ahead.");
        }
        return date;
    }

    /** A demo online payment needs a 4 to 30 character reference that has not been used before. */
    public static String validateReference(String reference) {
        reference = reference == null ? "" : reference.trim();
        if (!REFERENCE.matcher(reference).matches()) {
            throw new IllegalArgumentException("The transaction reference must be 4 to 30 letters or numbers, without spaces.");
        }
        String tag = "(Ref: " + reference + ")";
        for (BakeryOrder o : AppData.orders) {
            if (o.payment.toLowerCase().contains(tag.toLowerCase())) {
                throw new IllegalArgumentException("This transaction reference was already used for Order #" + o.id + ".");
            }
        }
        return reference;
    }

    /** Checks the product, customer name, quantity and address. Returns the validated quantity. */
    public static int validateBasics(Product product, String customerName, String quantityText, String address) {
        AuthController.requireRole("customer");
        if (product == null || !AppData.products.contains(product)) {
            throw new IllegalArgumentException("This product is not available. Please select another one.");
        }
        validateCustomerName(customerName);
        int quantity = parseQuantity(quantityText);
        validateAddress(address);
        return quantity;
    }

    /**
     * Validates everything again and then saves the order.
     * @param bookingDate null for a normal order, or the typed booking date for an advance booking
     * @param reference   the demo transaction reference, used only for online payment
     */
    public static BakeryOrder placeOrder(Product product, String customerName, String quantityText, String address,
                                         String paymentMethod, String reference, String bookingDate) {
        int quantity = validateBasics(product, customerName, quantityText, address);
        String name = validateCustomerName(customerName);
        String addr = validateAddress(address);

        String payment;
        if (PAY_COD.equals(paymentMethod)) {
            payment = PAY_COD;
        } else if (PAY_ONLINE.equals(paymentMethod)) {
            payment = PAY_ONLINE + " (Ref: " + validateReference(reference) + ")";
        } else {
            throw new IllegalArgumentException("Choose a payment method.");
        }

        String status = null;
        if (bookingDate != null) {
            status = DeliveryController.ADVANCE_PREFIX + parseBookingDate(bookingDate).format(DATE_OUT);
        }

        BakeryOrder order = new BakeryOrder(AppData.nextOrderId++, name, product.name, quantity,
                calculateTotal(product, quantity), addr, payment);
        order.username = AuthController.currentUsername();
        if (status != null) order.status = status;
        AppData.orders.add(order);
        return order;
    }

    /** Only the logged-in customer's own orders. */
    public static ArrayList<BakeryOrder> ordersForCurrentCustomer() {
        AuthController.requireRole("customer");
        ArrayList<BakeryOrder> mine = new ArrayList<BakeryOrder>();
        for (BakeryOrder o : AppData.orders) {
            if (o.username.equalsIgnoreCase(AuthController.currentUsername())) mine.add(o);
        }
        return mine;
    }

    /** Every order. Admin only. */
    public static ArrayList<BakeryOrder> allOrders() {
        AuthController.requireRole("admin");
        return new ArrayList<BakeryOrder>(AppData.orders);
    }

    public static long totalSales() {
        long sales = 0;
        for (BakeryOrder o : AppData.orders) sales += o.total;
        return sales;
    }
}
