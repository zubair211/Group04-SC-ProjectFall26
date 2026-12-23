package ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;

public class AdminPanel extends JPanel {
    private final ProductGrid products = new ProductGrid(true);
    private final JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));

    public AdminPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        JButton orders = Theme.yellowButton("View Orders");
        JButton logout = Theme.outlineButton("Logout");
        add(UI.header("Admin Dashboard - Manage Bakery", orders, logout), BorderLayout.NORTH);

        stats.setOpaque(false);
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(stats, BorderLayout.NORTH);
        center.add(UI.scroll(products), BorderLayout.CENTER);

        JButton add = Theme.button("Add Product");
        JButton remove = Theme.dangerButton("Remove Product");
        JButton categories = Theme.outlineButton("Manage Categories");
        JButton areas = Theme.outlineButton("Manage Delivery Areas");
        JButton discount = Theme.outlineButton("Manage Discounts");
        JButton deals = Theme.outlineButton("Manage Deals");
        RoundPanel tools = new RoundPanel(new GridBagLayout(), Theme.CARD);
        UI.addRow(tools, UI.label("Manage", Theme.heading(), Theme.INK), 0);
        for (JButton b : new JButton[]{add, remove, categories, areas, discount, deals}) UI.addRow(tools, b, 10);
        JPanel side = new JPanel(new BorderLayout());
        side.setOpaque(false);
        side.add(tools, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(8, 24, 16, 22));
        body.add(center, BorderLayout.CENTER);
        body.add(side, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        add.addActionListener(e -> addProduct());
        remove.addActionListener(e -> removeProduct());
        categories.addActionListener(e -> manageTextList(AdminController.CATEGORIES));
        areas.addActionListener(e -> manageTextList(AdminController.AREAS));
        discount.addActionListener(e -> manageTextList(AdminController.DISCOUNTS));
        deals.addActionListener(e -> manageTextList(AdminController.DEALS));
        orders.addActionListener(e -> {
            try {
                StringBuilder s = new StringBuilder();
                for (BakeryOrder o : OrderController.allOrders()) s.append(o).append("\nAddress: ").append(o.address).append("\n\n");
                UI.info(this, s.length() == 0 ? "No orders yet." : s.toString().trim());
            } catch (RuntimeException ex) {
                UI.info(this, ex.getMessage());
            }
        });
        logout.addActionListener(e -> frame.showPage("welcome"));
        refresh();
    }

    private void refresh() {
        products.refresh();
        stats.removeAll();
        try {
            addStats();
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
        stats.revalidate();
        stats.repaint();
    }

    private void addStats() {
        long sales = OrderController.totalSales();
        stats.add(stat("Products", String.valueOf(ProductController.count())));
        stats.add(stat("Orders", String.valueOf(OrderController.orderCount())));
        stats.add(stat("Order value", "Rs. " + sales));
        stats.add(stat("Delivery areas", String.valueOf(AdminController.getList(AdminController.AREAS).size())));
    }

    private JComponent stat(String name, String value) {
        RoundPanel box = new RoundPanel(new GridLayout(2, 1), Theme.CARD);
        box.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        box.add(UI.label(name, Theme.small(), Theme.MUTED));
        box.add(UI.label(value, Theme.heading(), Theme.INK));
        return box;
    }

    private void addProduct() {
        JTextField name = UI.style(new JTextField(22));
        JTextField category = UI.style(new JTextField(22));
        JTextField price = UI.style(new JTextField(22));
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 5));
        fields.setOpaque(false);
        fields.add(UI.label("Product name:")); fields.add(name);
        fields.add(UI.label("Category:")); fields.add(category);
        fields.add(UI.label("Price (Rs):")); fields.add(price);
        if (!UI.form(this, "Add Product", fields, "Add")) return;
        try {
            ProductController.add(name.getText(), category.getText(), price.getText());
            refresh();
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
    }

    private void removeProduct() {
        try {
            ProductController.remove(products.getSelectedIndex());
            refresh();
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
    }

    private void manageTextList(String title) {
        String value = UI.ask(this, "Enter a new " + title.toLowerCase() + " item:");
        if (value != null && !value.trim().isEmpty()) {
            try {
                AdminController.addToList(title, value);
                refresh();
                UI.info(this, title + ": " + String.join(", ", AdminController.getList(title)));
            } catch (RuntimeException ex) {
                UI.info(this, ex.getMessage());
            }
        }
    }
}
