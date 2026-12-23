package ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;

public class SupplierPanel extends JPanel {
    private final JPanel list = new JPanel(new GridBagLayout());

    public SupplierPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        JButton refresh = Theme.yellowButton("Refresh Orders");
        JButton logout = Theme.outlineButton("Logout");
        add(UI.header("Supplier / Delivery Dashboard", refresh, logout), BorderLayout.NORTH);

        list.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Theme.BACKGROUND);
        top.add(list, BorderLayout.NORTH);
        JScrollPane scroll = UI.scroll(top);
        scroll.setBorder(BorderFactory.createEmptyBorder(8, 24, 16, 22));
        scroll.setBackground(Theme.BACKGROUND);
        scroll.setOpaque(true);
        add(scroll, BorderLayout.CENTER);

        refresh.addActionListener(e -> refresh());
        logout.addActionListener(e -> frame.showPage("welcome"));
        refresh();
    }

    private void refresh() {
        list.removeAll();
        try {
            java.util.List<BakeryOrder> orders = OrderController.ordersForSupplier();
            if (orders.isEmpty())
                UI.addRow(list, UI.label("No orders yet. New orders will appear here.", Theme.normal(), Theme.MUTED), 8);
            for (BakeryOrder o : orders) UI.addRow(list, card(o), 10);
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
        list.revalidate();
        list.repaint();
    }

    private JComponent card(BakeryOrder o) {
        RoundPanel card = new RoundPanel(new BorderLayout(16, 8), Theme.CARD);
        card.add(new Art(Art.kindFor(new Product(o.product, "", 0)), false, 90, 74), BorderLayout.WEST);

        JPanel words = new JPanel(new GridLayout(0, 1, 0, 2));
        words.setOpaque(false);
        words.add(UI.label("Order #" + o.id + "   " + o.customer, Theme.font(Font.BOLD, 16), Theme.INK));
        words.add(UI.label(o.product + " x " + o.quantity + "   |   Rs. " + o.total, Theme.normal(), Theme.INK));
        words.add(UI.label(o.address + "   |   " + o.payment, Theme.small(), Theme.MUTED));
        Color color = DeliveryController.DELIVERED.equals(o.status) ? Theme.GREEN : Theme.BLUE;
        words.add(UI.label("Status: " + o.status, Theme.bold(), color));
        card.add(words, BorderLayout.CENTER);

        JButton update = Theme.button("Out for Delivery");
        JButton delivered = Theme.yellowButton("Mark Delivered");
        update.addActionListener(e -> changeStatus(o, DeliveryController.OUT));
        delivered.addActionListener(e -> changeStatus(o, DeliveryController.DELIVERED));
        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 6));
        buttons.setOpaque(false);
        buttons.add(update);
        buttons.add(delivered);
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setOpaque(false);
        holder.add(buttons);
        card.add(holder, BorderLayout.EAST);
        return card;
    }

    private void changeStatus(BakeryOrder order, String status) {
        try {
            DeliveryController.updateStatus(order, status);
            refresh();
            UI.info(this, "Order status updated to: " + status);
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
    }
}
