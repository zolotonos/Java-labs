import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CompanyRepository {
    private final DatabaseConnection dbConnection;

    public CompanyRepository(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public void printAllEmployees() throws SQLException {
        String sql = "SELECT e.employee_id, e.last_name, e.first_name, e.position, d.name AS department_name "
                + "FROM employees e "
                + "JOIN departments d ON e.department_id = d.department_id "
                + "ORDER BY e.employee_id";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            boolean found = false;
            System.out.println("\n=== Список усіх співробітників ===");
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d | %s %s | Посада: %s | Відділ: %s%n",
                        rs.getInt("employee_id"),
                        rs.getString("last_name"),
                        rs.getString("first_name"),
                        formatNullable(rs.getString("position")),
                        trimText(rs.getString("department_name")));
            }
            if (!found) {
                System.out.println("Співробітників не знайдено.");
            }
        }
    }

    public void printAllTasks() throws SQLException {
        String sql = "SELECT t.task_id, t.description, e.last_name, e.first_name "
                + "FROM tasks t "
                + "JOIN employees e ON t.employee_id = e.employee_id "
                + "ORDER BY t.task_id";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            boolean found = false;
            System.out.println("\n=== Список усіх завдань ===");
            while (rs.next()) {
                found = true;
                System.out.printf("ID: %d | %s | Виконавець: %s %s%n",
                        rs.getInt("task_id"),
                        rs.getString("description"),
                        rs.getString("last_name"),
                        rs.getString("first_name"));
            }
            if (!found) {
                System.out.println("Завдань не знайдено.");
            }
        }
    }

    public void printEmployeesByDepartment(int departmentId) throws SQLException {
        String sql = "SELECT e.employee_id, e.last_name, e.first_name, e.position, d.name AS department_name "
                + "FROM employees e "
                + "JOIN departments d ON e.department_id = d.department_id "
                + "WHERE e.department_id = ? "
                + "ORDER BY e.employee_id";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, departmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                boolean found = false;
                System.out.println("\n=== Співробітники відділу #" + departmentId + " ===");
                while (rs.next()) {
                    found = true;
                    System.out.printf("ID: %d | %s %s | Посада: %s | Відділ: %s%n",
                            rs.getInt("employee_id"),
                            rs.getString("last_name"),
                            rs.getString("first_name"),
                            formatNullable(rs.getString("position")),
                            trimText(rs.getString("department_name")));
                }
                if (!found) {
                    System.out.println("Співробітників у відділі #" + departmentId + " не знайдено.");
                }
            }
        }
    }

    public void addTask(int employeeId, String description) throws SQLException {
        if (description == null || description.isBlank()) {
            System.out.println("Опис завдання не може бути порожнім.");
            return;
        }
        String trimmed = description.trim();
        if (trimmed.length() > 50) {
            System.out.println("Опис завдання не повинен перевищувати 50 символів.");
            return;
        }
        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, new String[]{"task_id"})) {
            stmt.setString(1, trimmed);
            stmt.setInt(2, employeeId);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    System.out.println("Завдання успішно додано з ID: " + keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {
                System.out.println("Помилка: співробітника з ID " + employeeId + " не існує.");
            } else {
                throw e;
            }
        }
    }

    public void printTasksByEmployee(int employeeId) throws SQLException {
        String sql = "SELECT task_id, description FROM tasks WHERE employee_id = ? ORDER BY task_id";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, employeeId);
            try (ResultSet rs = stmt.executeQuery()) {
                boolean found = false;
                System.out.println("\n=== Завдання співробітника #" + employeeId + " ===");
                while (rs.next()) {
                    found = true;
                    System.out.printf("ID: %d | %s%n",
                            rs.getInt("task_id"),
                            rs.getString("description"));
                }
                if (!found) {
                    System.out.println("Завдань для співробітника #" + employeeId + " не знайдено.");
                }
            }
        }
    }

    public void deleteEmployee(int employeeId) throws SQLException {
        String sql = "DELETE FROM employees WHERE employee_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, employeeId);
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                System.out.println("Співробітника #" + employeeId + " видалено (разом із його завданнями).");
            } else {
                System.out.println("Співробітника #" + employeeId + " не знайдено.");
            }
        }
    }

    private String formatNullable(String value) {
        return value == null ? "-" : value.trim();
    }

    private String trimText(String value) {
        return value == null ? "" : value.trim();
    }
}