import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Scanner;
import java.util.function.BiPredicate;

public class LambdaStringTask {
    public static double calculateAverageLength(String[] input) {
        if (input == null || input.length == 0) {
            return 0.0;
        }
        return Arrays.stream(input)
                .filter(s -> s != null)
                .mapToInt(s -> s.length())
                .average()
                .orElse(0.0);
    }

    public static String[] filterByLength(String[] input, BiPredicate<Integer, Double> condition) {
        if (input == null || input.length == 0) {
            return new String[0];
        }
        double average = calculateAverageLength(input);
        return Arrays.stream(input)
                .filter(s -> s != null && condition.test(s.length(), average))
                .toArray(size -> new String[size]);
    }

    public static String[] getStringsShorterThanAverage(String[] input) {
        return filterByLength(input, (len, avg) -> len < avg);
    }

    public static String[] getStringsLongerThanAverage(String[] input) {
        return filterByLength(input, (len, avg) -> len > avg);
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.print("Введіть рядки через кому (або Enter для тестового масиву): ");
        String line = scanner.nextLine().trim();

        String[] input;
        if (line.isEmpty()) {
            input = new String[]{"Кіт", "Собака", "Слон", "Миша", "Крокодил", "Лев"};
        } else {
            input = Arrays.stream(line.split(","))
                    .map(s -> s.trim())
                    .filter(s -> !s.isEmpty())
                    .toArray(size -> new String[size]);
        }

        double average = calculateAverageLength(input);
        System.out.println("\nВхідний масив: " + Arrays.toString(input));
        System.out.printf("Середня довжина рядків: %.2f%n", average);

        String[] shorter = getStringsShorterThanAverage(input);
        System.out.println("\nРядки, довжина яких менша за середню:");
        Arrays.stream(shorter).forEach(s -> System.out.println(s));

        String[] longer = getStringsLongerThanAverage(input);
        System.out.println("\nРядки, довжина яких більша за середню:");
        Arrays.stream(longer).forEach(s -> System.out.println(s));
    }
}