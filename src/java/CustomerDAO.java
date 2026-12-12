import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT id_customer, name, inn, contact_person, phone, email FROM customer";
        List<Customer> customers = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                customers.add(new Customer(
                        rs.getInt("id_customer"),
                        rs.getString("name"),
                        rs.getString("inn"),
                        rs.getString("contact_person"),
                        rs.getString("phone"),
                        rs.getString("email")
                ));
            }
        }
        return customers;
    }

    public Customer findById(int id) throws SQLException {
        String sql = "SELECT id_customer, name, inn, contact_person, phone, email " +
                "FROM customer WHERE id_customer = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Customer(
                        rs.getInt("id_customer"),
                        rs.getString("name"),
                        rs.getString("inn"),
                        rs.getString("contact_person"),
                        rs.getString("phone"),
                        rs.getString("email")
                );
            }
            return null;
        }
    }
}