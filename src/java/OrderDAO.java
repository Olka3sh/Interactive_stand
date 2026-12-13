import java.sql.*;

public class OrderDAO {
    public int save(Order order) throws SQLException {
        String sqlOrder = "INSERT INTO production_order " +
                "(id_customer, created_date, finish_date, status, total_cost, description) " +
                "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_order";
        String sqlItem = "INSERT INTO order_component " +
                "(id_order, id_component, quantity, cost) VALUES (?, ?, ?, ?)";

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
}