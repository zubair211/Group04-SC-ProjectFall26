package model;

/** One customer order. Plain data only. */
public class BakeryOrder {
    public int id;
    public String customer;
    public String product;
    public int quantity;
    public int total;
    public String address;
    public String payment;
    public String status;
    /** Login username of the customer who placed the order, so customers only see their own orders. */
    public String username = "";

    public BakeryOrder(int id, String customer, String product, int quantity,
                       int total, String address, String payment) {
        this.id = id;
        this.customer = customer;
        this.product = product;
        this.quantity = quantity;
        this.total = total;
        this.address = address;
        this.payment = payment;
        this.status = "Order Placed";
    }

    public String toString() {
        return "Order #" + id + " | " + customer + " | " + product +
               " x " + quantity + " | Rs. " + total + " | " + status;
    }
}
