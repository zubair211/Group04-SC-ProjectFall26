package ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;

public class CustomerPanel extends JPanel {
    private final ProductGrid products = new ProductGrid(true);
    private final JLabel chosen = UI.label("Click a product to select it", Theme.bold(), Theme.BLUE);
    private final JTextField quantity = new JTextField("1", 5);

    // Delivery area dropdown
    private final JComboBox<String> address = createDeliveryAreaCombo();

    private final JTextField customer = new JTextField(18);
    private final JComboBox<String> payment = new JComboBox<String>(
            new String[]{OrderController.PAY_COD, OrderController.PAY_ONLINE});
    private final JTextArea cart = new JTextArea(4, 18);

    private JComboBox<String> createDeliveryAreaCombo() {
        JComboBox<String> combo = new JComboBox<String>();

        combo.addItem("Select Delivery Area");

        for (String area : AdminController.getList(AdminController.AREAS)) {
            combo.addItem(area);
        }

        combo.setFont(Theme.normal());
        combo.setBackground(Theme.CARD);
        combo.setForeground(Theme.INK);

        return combo;
    }

    public CustomerPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        JButton categories = Theme.outlineButton("View Categories");
        JButton areas = Theme.outlineButton("View Delivery Areas");
        JButton track = Theme.yellowButton("Track My Orders");
        JButton logout = Theme.outlineButton("Logout");

        add(UI.header("Customer Dashboard", categories, areas, track, logout),
                BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(UI.label("Available Products", Theme.heading(), Theme.INK),
                BorderLayout.NORTH);
        left.add(UI.scroll(products), BorderLayout.CENTER);

        RoundPanel order = new RoundPanel(new GridBagLayout(), Theme.CARD);

        UI.addRow(order, UI.label("Your order", Theme.heading(), Theme.INK), 0);
        UI.addRow(order, chosen, 2);

        addField(order, "Customer name", UI.style(customer));
        addField(order, "Quantity", UI.style(quantity));

        // Dropdown instead of manually typing delivery address
        addField(order, "Delivery area", address);

        payment.setFont(Theme.normal());
        payment.setBackground(Theme.CARD);
        addField(order, "Payment method", payment);

        JButton addCart = Theme.yellowButton("Add to Cart");
        JButton place = Theme.button("Place Order");
        JButton booking = Theme.outlineButton("Advance Booking");

        UI.addRow(order, addCart, 12);
        UI.addRow(order, place, 6);
        UI.addRow(order, booking, 6);

        cart.setEditable(false);
        cart.setLineWrap(true);
        cart.setWrapStyleWord(true);
        cart.setFont(Theme.small());
        cart.setBackground(Theme.BACKGROUND);
        cart.setForeground(Theme.INK);
        cart.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        UI.addRow(order, UI.label("Cart / Order Summary", Theme.bold(), Theme.INK), 10);

        JScrollPane cartScroll = new JScrollPane(cart);
        cartScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        cartScroll.setMinimumSize(new Dimension(200, 74));

        UI.addRow(order, cartScroll, 4);

        JPanel orderHolder = new TopAligned(order);
        JScrollPane orderScroll = UI.scroll(orderHolder);
        orderScroll.setPreferredSize(new Dimension(310, 400));

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(6, 24, 14, 16));
        body.add(left, BorderLayout.CENTER);
        body.add(orderScroll, BorderLayout.EAST);

        add(body, BorderLayout.CENTER);

        customer.setText(AuthController.currentFullName());

        products.setOnSelect(() ->
                chosen.setText("Selected: " +
                        ProductController.get(products.getSelectedIndex()).name));

        addCart.addActionListener(e -> addSelectedToCart());
        place.addActionListener(e -> placeOrder(false));
        booking.addActionListener(e -> placeOrder(true));

        categories.addActionListener(e ->
                UI.info(this, "Categories: " +
                        String.join(", ",
                                AdminController.getList(AdminController.CATEGORIES))));

        areas.addActionListener(e ->
                UI.info(this, "Delivery areas: " +
                        String.join(", ",
                                AdminController.getList(AdminController.AREAS))));

        track.addActionListener(e -> showOrders());
        logout.addActionListener(e -> frame.showPage("welcome"));
    }

    /** Keeps the order box at the top and as wide as the side column. */
    private static class TopAligned extends JPanel implements Scrollable {
        TopAligned(JComponent content) {
            super(new BorderLayout());
            setBackground(Theme.BACKGROUND);
            add(content, BorderLayout.NORTH);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) {
            return r.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private void addField(JPanel panel, String name, JComponent input) {
        UI.addRow(panel, UI.label(name, Theme.bold(), Theme.INK), 8);
        UI.addRow(panel, input, 3);
    }

    private Product selectedProduct() {
        try {
            return ProductController.get(products.getSelectedIndex());
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
            return null;
        }
    }

    private void addSelectedToCart() {
        Product p = selectedProduct();
        if (p == null) return;

        try {
            int q = OrderController.parseQuantity(quantity.getText());

            cart.append(p.name + " x " + q + " = Rs. " +
                    OrderController.calculateTotal(p, q) + "\n");

        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
    }

    private void placeOrder(boolean advance) {
        Product p = selectedProduct();
        if (p == null) return;

        String name = customer.getText();

        // Get selected delivery area
        String addr = address.getSelectedIndex() > 0
                ? (String) address.getSelectedItem()
                : "";

        try {
            OrderController.validateBasics(
                    p, name, quantity.getText(), addr);

            String bookingDate = null;

            if (advance) {
                bookingDate = UI.ask(this,
                        "Enter booking date (e.g. 20-12-2026):");

                if (bookingDate == null || bookingDate.trim().isEmpty()) return;

                OrderController.parseBookingDate(bookingDate);
            }

            String pay = (String) payment.getSelectedItem();
            String txn = null;

            if (OrderController.PAY_ONLINE.equals(pay)) {
                txn = UI.ask(this,
                        "Demo online payment: enter transaction/reference ID:");

                if (txn == null || txn.trim().isEmpty()) return;

                OrderController.validateReference(txn);
            }

            BakeryOrder order = OrderController.placeOrder(
                    p, name, quantity.getText(), addr,
                    pay, txn, bookingDate);

            UI.info(this,
                    "Order submitted successfully!\nOrder ID: " +
                            order.id + "\nTotal: Rs. " + order.total);

            cart.append("Placed Order #" + order.id + "\n");

        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
    }

    private void showOrders() {
        try {
            StringBuilder s = new StringBuilder();

            for (BakeryOrder o : OrderController.ordersForCurrentCustomer()) {
                s.append(o).append("\n\n");
            }

            UI.info(this,
                    s.length() == 0
                            ? "You have no orders yet."
                            : s.toString().trim());

        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
    }
}