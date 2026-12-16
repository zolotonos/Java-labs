import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class MaxWordsLineFinder {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.print("Введіть шлях до файлу (або Enter для task5_1/sample.txt): ");
        String path = scanner.nextLine().trim();
        if (path.isEmpty()) {
            path = "task5_1/sample.txt";
        }

        String maxLine = null;
        int maxWords = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(path, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                int wordCount = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
                if (wordCount > maxWords) {
                    maxWords = wordCount;
                    maxLine = line;
                }
            }

            if (maxLine != null) {
                System.out.println("Рядок з максимальною кількістю слів (" + maxWords + "):");
                System.out.println(maxLine);
            } else {
                System.out.println("Файл порожній або не містить слів.");
            }
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage());
        }
    }
}