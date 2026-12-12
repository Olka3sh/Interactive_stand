import java.sql.*;
import java.util.List;

public class OrderDAO {
    public void save(Order order) throws SQLException {
        String sqlOrder = "INSERT INTO production_order (id_order, id_customer, created_date, finish_date, status, total_cost, description) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlItem = "INSERT INTO order_component (id_order, id_component, quantity, cost) VALUES (?, ?, ?, ?)";

        Connection conn = DatabaseManager.getConnection();
        try {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlOrder)) {
                ps.setInt(1, order.getIdOrder());
                ps.setInt(2, order.getCustomer().getIdCustomer());
                ps.setDate(3, java.sql.Date.valueOf(order.getCreatedDate()));
                ps.setDate(4, java.sql.Date.valueOf(order.getFinishDate()));
                ps.setString(5, order.getStatus());
                ps.setDouble(6, order.getTotalCost());
                ps.setString(7, order.getDescription());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlItem)) {
                for (OrderComponent item : order.getItems()) {
                    ps.setInt(1, order.getIdOrder());
                    ps.setInt(2, item.getComponent().getIdComponent());
                    ps.setInt(3, item.getQuantity());
                    ps.setDouble(4, item.getCost());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
            conn.close();
        }
    }
}