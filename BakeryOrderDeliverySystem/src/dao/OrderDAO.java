package dao;

import model.BakeryOrder;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DATA TIER - reads and writes the orders table. No business rules here, only SQL. */
public class OrderDAO {
    private static final String COLUMNS =
            "id, customer, product, quantity, total, address, payment, status, username";

    private static BakeryOrder read(ResultSet rs) throws SQLException {
        BakeryOrder o = new BakeryOrder(rs.getInt("id"), rs.getString("customer"), rs.getString("product"),
                rs.getInt("quantity"), rs.getInt("total"), rs.getString("address"), rs.getString("payment"));
        o.status = rs.getString("status");
        String username = rs.getString("username");
        o.username = username == null ? "" : username;
        return o;
    }

    private static List<BakeryOrder> query(String sql, String param) {
        List<BakeryOrder> list = new ArrayList<BakeryOrder>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(read(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
        return list;
    }

    public static List<BakeryOrder> findAll() {
        return query("SELECT " + COLUMNS + " FROM orders ORDER BY id", null);
    }

    public static List<BakeryOrder> findByUsername(String username) {
        return query("SELECT " + COLUMNS + " FROM orders WHERE LOWER(username) = LOWER(?) ORDER BY id", username);
    }

    public static BakeryOrder findById(int id) {
        return query("SELECT " + COLUMNS + " FROM orders WHERE id = " + id, null)
                .stream().findFirst().orElse(null);
    }

    /** Id of an order whose payment text contains this text (not case sensitive), or -1. */
    public static int findIdByPaymentText(String text) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM orders WHERE LOCATE(LOWER(?), LOWER(payment)) > 0 LIMIT 1")) {
            ps.setString(1, text);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    /** Id of an order for this product whose status is not the given one, or -1. */
    public static int findIdByProductNotStatus(String product, String status) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM orders WHERE LOWER(product) = LOWER(?) AND status <> ? LIMIT 1")) {
            ps.setString(1, product);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static int count() {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM orders");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static long sumTotal() {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(total), 0) FROM orders");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    /** Saves a new order and returns the id the database gave it. */
    public static int insert(BakeryOrder o) {
        String sql = "INSERT INTO orders (customer, product, quantity, total, address, payment, status, username) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, o.customer);
            ps.setString(2, o.product);
            ps.setInt(3, o.quantity);
            ps.setInt(4, o.total);
            ps.setString(5, o.address);
            ps.setString(6, o.payment);
            ps.setString(7, o.status);
            ps.setString(8, o.username);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
            throw new SQLException("No order id was returned.");
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static void updateStatus(int id, String status) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
