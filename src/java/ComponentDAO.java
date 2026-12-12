import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComponentDAO {

    public List<Component> findAll() throws SQLException {
        String sql = "SELECT id_component, name, type, unit, price_per_unit, stock_quantity FROM component";
        List<Component> components = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                components.add(new Component(
                        rs.getInt("id_component"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getString("unit"),
                        rs.getDouble("price_per_unit"),
                        rs.getInt("stock_quantity")
                ));
            }
        }
        return components;
    }

    public void updateStock(int idComponent, int newStock) throws SQLException {
        String sql = "UPDATE component SET stock_quantity = ? WHERE id_component = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, idComponent);
            ps.executeUpdate();
        }
    }
}
