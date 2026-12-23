package controller;

import dao.ListDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import model.BakeryOrder;
import model.Product;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

/** BUSINESS TIER - placing orders (customer) and viewing them (customer and admin). */
public class OrderController {

    public static final String PAY_COD = "Cash on Delivery";
    public static final String PAY_ONLINE = "Online Payment";

    public static final int MAX_QUANTITY = 100;
    public static final int MAX_BOOKING_DAYS = 90;
    public static final int MAX_NAME = 50;

    public static final int MIN_ADDRESS = 5;
    public static final int MAX_ADDRESS = 120;

    private static final DateTimeFormatter DATE_IN =
            DateTimeFormatter.ofPattern("d-M-uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter DATE_OUT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private static final Pattern REFERENCE =
            Pattern.compile("[A-Za-z0-9_-]{4,30}");

    private static final Pattern NAME_PATTERN =
            Pattern.compile("[\\p{L} .'-]+");

    /** Quantity must be a whole number from 1 to MAX_QUANTITY. */
    public static int parseQuantity(String text) {
        try {
            int q = Integer.parseInt(text == null ? "" : text.trim());

            if (q < 1 || q > MAX_QUANTITY) {
                throw new NumberFormatException();
            }

            return q;

        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Enter a valid quantity between 1 and " +
                            MAX_QUANTITY + ".");
        }
    }

    public static int calculateTotal(Product product, int quantity) {
        return product.price * quantity;
    }

    public static String validateCustomerName(String name) {
        name = name == null ? "" : name.trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Enter the customer name.");
        }

        if (name.length() > MAX_NAME ||
                !NAME_PATTERN.matcher(name).matches()) {

            throw new IllegalArgumentException(
                    "Enter a valid customer name (letters only, up to " +
                            MAX_NAME + " characters).");
        }

        return name;
    }

    /**
     * Customer must select an existing delivery area
     * configured by the Admin.
     */
    public static String validateAddress(String address) {

        address = address == null ? "" : address.trim();

        if (address.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a delivery area.");
        }

        List<String> areas = ListDAO.findAll(ListDAO.AREA);

        if (areas.isEmpty()) {
            throw new IllegalArgumentException(
                    "No delivery areas are currently available. " +
                            "Please contact the bakery.");
        }

        for (String area : areas) {
            if (area.equalsIgnoreCase(address)) {
                return area;
            }
        }

        throw new IllegalArgumentException(
                "Please select a valid delivery area from the dropdown.");
    }

    /** Parses an advance booking date. */
    public static LocalDate parseBookingDate(String text) {

        LocalDate date;

        try {
            date = LocalDate.parse(
                    text == null ? "" : text.trim(), DATE_IN);

        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Enter a real date like 20-12-2026 (day-month-year).");
        }

        LocalDate today = LocalDate.now();

        if (!date.isAfter(today)) {
            throw new IllegalArgumentException(
                    "The booking date must be after today.");
        }

        if (date.isAfter(today.plusDays(MAX_BOOKING_DAYS))) {
            throw new IllegalArgumentException(
                    "Advance bookings can be made up to " +
                            MAX_BOOKING_DAYS + " days ahead.");
        }

        return date;
    }

    /** Validates online payment reference. */
    public static String validateReference(String reference) {

        reference = reference == null ? "" : reference.trim();

        if (!REFERENCE.matcher(reference).matches()) {
            throw new IllegalArgumentException(
                    "The transaction reference must be 4 to 30 " +
                            "letters or numbers, without spaces.");
        }

        int usedBy = OrderDAO.findIdByPaymentText(
                "(Ref: " + reference + ")");

        if (usedBy != -1) {
            throw new IllegalArgumentException(
                    "This transaction reference was already used for Order #" +
                            usedBy + ".");
        }

        return reference;
    }

    /** Checks the product, customer name, quantity and address. */
    public static int validateBasics(
            Product product,
            String customerName,
            String quantityText,
            String address) {

        AuthController.requireRole("customer");

        if (product == null ||
                ProductDAO.findByName(product.name) == null) {

            throw new IllegalArgumentException(
                    "This product is not available. Please select another one.");
        }

        validateCustomerName(customerName);

        int quantity = parseQuantity(quantityText);

        validateAddress(address);

        return quantity;
    }

    /**
     * Validates everything again and then saves the order.
     */
    public static BakeryOrder placeOrder(
            Product product,
            String customerName,
            String quantityText,
            String address,
            String paymentMethod,
            String reference,
            String bookingDate) {

        int quantity = validateBasics(
                product, customerName, quantityText, address);

        String name = validateCustomerName(customerName);

        String addr = validateAddress(address);

        String payment;

        if (PAY_COD.equals(paymentMethod)) {
            payment = PAY_COD;

        } else if (PAY_ONLINE.equals(paymentMethod)) {
            payment = PAY_ONLINE +
                    " (Ref: " + validateReference(reference) + ")";

        } else {
            throw new IllegalArgumentException(
                    "Choose a payment method.");
        }

        String status = null;

        if (bookingDate != null) {
            status = DeliveryController.ADVANCE_PREFIX +
                    parseBookingDate(bookingDate).format(DATE_OUT);
        }

        // Use current price saved in database.
        Product current = ProductDAO.findByName(product.name);

        BakeryOrder order = new BakeryOrder(
                0,
                name,
                current.name,
                quantity,
                calculateTotal(current, quantity),
                addr,
                payment
        );

        order.username = AuthController.currentUsername();

        if (status != null) {
            order.status = status;
        }

        order.id = OrderDAO.insert(order);

        return order;
    }

    /** Only the logged-in customer's own orders. */
    public static List<BakeryOrder> ordersForCurrentCustomer() {
        AuthController.requireRole("customer");
        return OrderDAO.findByUsername(
                AuthController.currentUsername());
    }

    /** Every order. Admin only. */
    public static List<BakeryOrder> allOrders() {
        AuthController.requireRole("admin");
        return OrderDAO.findAll();
    }

    /** Every order, for the delivery dashboard. Supplier only. */
    public static List<BakeryOrder> ordersForSupplier() {
        AuthController.requireRole("supplier");
        return OrderDAO.findAll();
    }

    public static int orderCount() {
        return OrderDAO.count();
    }

    public static long totalSales() {
        return OrderDAO.sumTotal();
    }
}