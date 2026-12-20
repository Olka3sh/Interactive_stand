import java.sql.*;
import java.util.Map;

public class OrderDAO {
    public int saveWithStock(Order order, Map<Integer, Integer> stockMap) throws SQLException {
        String sqlOrder = "INSERT INTO production_order " +
                "(id_customer, created_date, finish_date, status, total_cost, description) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_order";
        String sqlItem = "INSERT INTO order_component " +
                "(id_order, id_component, quantity, cost) VALUES (?, ?, ?, ?)";
        String sqlStock = "UPDATE component SET stock_quantity = ? WHERE id_component = ?";
        Connection conn = DatabaseManager.getConnection();
        try {
            conn.setAutoCommit(false);
            int generatedId;
            try (PreparedStatement ps = conn.prepareStatement(sqlOrder)) {
                ps.setInt(1, order.getCustomer().getIdCustomer());
                ps.setDate(2, java.sql.Date.valueOf(order.getCreatedDate()));
                ps.setDate(3, java.sql.Date.valueOf(order.getFinishDate()));
                ps.setString(4, order.getStatus());
                ps.setDouble(5, order.getTotalCost());
                ps.setString(6, order.getDescription());
                ResultSet rs = ps.executeQuery();
                rs.next();
                generatedId = rs.getInt("id_order");
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlItem)) {
                for (OrderComponent item : order.getItems()) {
                    ps.setInt(1, generatedId);
                    ps.setInt(2, item.getComponent().getIdComponent());
                    ps.setInt(3, item.getQuantity());
                    ps.setDouble(4, item.getCost());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
                for (Map.Entry<Integer, Integer> entry : stockMap.entrySet()) {
                    ps.setInt(1, entry.getValue());
                    ps.setInt(2, entry.getKey());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
            return generatedId;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
    public Order findById(int idOrder, Map<Integer, Customer> customers,
                          Map<Integer, Component> components) throws SQLException {
        String sqlOrder = "SELECT id_order, id_customer, created_date, finish_date, " +
                "status, total_cost, description FROM production_order WHERE id_order = ?";
        String sqlItems = "SELECT id_component, quantity, cost FROM order_component WHERE id_order = ?";

        Connection conn = DatabaseManager.getConnection();
        try {
            Order order = null;
            try (PreparedStatement ps = conn.prepareStatement(sqlOrder)) {
                ps.setInt(1, idOrder);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    Customer customer = customers.get(rs.getInt("id_customer"));
                    order = new Order(
                            rs.getInt("id_order"),
                            rs.getDate("created_date").toLocalDate(),
                            rs.getDate("finish_date").toLocalDate(),
                            rs.getString("status"),
                            rs.getString("description"),
                            customer
                    );
                }
            }
            if (order != null) {
                try (PreparedStatement ps = conn.prepareStatement(sqlItems)) {
                    ps.setInt(1, idOrder);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        Component comp = components.get(rs.getInt("id_component"));
                        order.addComponent(comp, rs.getInt("quantity"));
                    }
                }
            }
            return order;
        } finally {
            conn.close();
        }
    }
}