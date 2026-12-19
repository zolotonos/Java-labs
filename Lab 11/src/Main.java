import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        DatabaseConnection dbConnection;
        try {
            dbConnection = new DatabaseConnection();
        } catch (IOException | IllegalStateException e) {
            System.out.println("Помилка ініціалізації підключення: " + e.getMessage());
            return;
        }

        CompanyRepository repository = new CompanyRepository(dbConnection);

        while (true) {
            System.out.println("\n1 - Отримати список усіх співробітників");
            System.out.println("2 - Отримати список усіх завдань");
            System.out.println("3 - Отримати список співробітників відділу");
            System.out.println("4 - Додати завдання для співробітника");
            System.out.println("5 - Отримати завдання співробітника");
            System.out.println("6 - Видалити співробітника");
            System.out.println("0 - Вихід");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine().trim();

            try {
                if ("1".equals(choice)) {
                    repository.printAllEmployees();
                } else if ("2".equals(choice)) {
                    repository.printAllTasks();
                } else if ("3".equals(choice)) {
                    Integer deptId = readInt(scanner, "Введіть номер відділу: ");
                    if (deptId != null) {
                        repository.printEmployeesByDepartment(deptId);
                    }
                } else if ("4".equals(choice)) {
                    Integer empId = readInt(scanner, "Введіть номер співробітника: ");
                    if (empId != null) {
                        System.out.print("Введіть опис завдання (до 50 символів): ");
                        String desc = scanner.nextLine();
                        repository.addTask(empId, desc);
                    }
                } else if ("5".equals(choice)) {
                    Integer empId = readInt(scanner, "Введіть номер співробітника: ");
                    if (empId != null) {
                        repository.printTasksByEmployee(empId);
                    }
                } else if ("6".equals(choice)) {
                    Integer empId = readInt(scanner, "Введіть номер співробітника для видалення: ");
                    if (empId != null) {
                        repository.deleteEmployee(empId);
                    }
                } else if ("0".equals(choice)) {
                    break;
                } else {
                    System.out.println("Невірний пункт меню.");
                }
            } catch (SQLException e) {
                System.out.println("Помилка SQL: " + e.getMessage());
            }
        }
    }

    private static Integer readInt(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String raw = scanner.nextLine().trim();
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            System.out.println("Потрібно ввести ціле число.");
            return null;
        }
    }
}