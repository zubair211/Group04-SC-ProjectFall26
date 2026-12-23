package controller;

import dao.OrderDAO;
import model.BakeryOrder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** BUSINESS TIER - the delivery flow: Order Placed -> Out for Delivery -> Delivered (supplier only). */
public class DeliveryController {
    public static final String PLACED = "Order Placed";
    public static final String OUT = "Out for Delivery";
    public static final String DELIVERED = "Delivered";
    public static final String ADVANCE_PREFIX = "Advance Booking: ";

    private static final DateTimeFormatter DATE_IN =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void updateStatus(BakeryOrder order, String newStatus) {
        AuthController.requireRole("supplier");
        if (order == null) {
            throw new IllegalArgumentException("Order not found.");
        }
        if (!OUT.equals(newStatus) && !DELIVERED.equals(newStatus)) {
            throw new IllegalArgumentException("Invalid delivery status.");
        }
        // Use the status saved in the database, not the possibly out-of-date one on screen.
        BakeryOrder saved = OrderDAO.findById(order.id);
        if (saved == null) {
            throw new IllegalArgumentException("Order not found.");
        }
        String current = saved.status;
        if (DELIVERED.equals(current)) {
            throw new IllegalArgumentException("Order #" + order.id + " is already delivered and cannot be changed.");
        }
        if (newStatus.equals(current)) {
            throw new IllegalArgumentException("Order #" + order.id + " is already marked as: " + current + ".");
        }
        if (OUT.equals(newStatus) && current.startsWith(ADVANCE_PREFIX)) {
            LocalDate bookingDate = bookingDateOf(current);
            if (bookingDate != null && bookingDate.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("Order #" + order.id + " is booked for "
                        + current.substring(ADVANCE_PREFIX.length()) + ". It cannot go out for delivery before that date.");
            }
        }
        if (DELIVERED.equals(newStatus) && !OUT.equals(current)) {
            throw new IllegalArgumentException("Order #" + order.id + " must be \"" + OUT
                    + "\" before it can be marked Delivered.");
        }
        OrderDAO.updateStatus(order.id, newStatus);
        order.status = newStatus;
    }

    private static LocalDate bookingDateOf(String status) {
        try {
            return LocalDate.parse(status.substring(ADVANCE_PREFIX.length()).trim(), DATE_IN);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
