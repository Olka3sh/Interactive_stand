import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DefectDAO {

    public List<Defect> findByOperationId(int idOperation) throws SQLException {
        String sql = "SELECT d.id_defect, d.description, d.severity, d.type, d.found_date, d.fixed_date, d.status, " +
                "d.id_employee, d.id_operation " +
                "FROM defect d WHERE d.id_operation = ?";
        List<Defect> defects = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOperation);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int idDefect = rs.getInt("id_defect");
                String description = rs.getString("description");
                String severity = rs.getString("severity");
                String type = rs.getString("type");
                LocalDate foundDate = rs.getDate("found_date").toLocalDate();
                Date fixedDateSql = rs.getDate("fixed_date");
                LocalDate fixedDate = fixedDateSql != null ? fixedDateSql.toLocalDate() : null;
                String status = rs.getString("status");
                int idEmployee = rs.getInt("id_employee");

                Employee employeeStub = new Employee(idEmployee, "", "", "", "", null);
                Operation operationStub = new Operation(idOperation, "", null, null, "", 0.0, null, null);

                Defect defect;
                if ("hardware".equals(type)) {
                    defect = new HardwareDefect(idDefect, description, severity, foundDate, fixedDate, status, employeeStub, operationStub);
                } else {
                    defect = new SoftwareDefect(idDefect, description, severity, foundDate, fixedDate, status, employeeStub, operationStub);
                }
                defects.add(defect);
            }
        }
        return defects;
    }
}
