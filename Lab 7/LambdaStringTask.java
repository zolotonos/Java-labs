import java.util.Arrays;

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

    public static void main(String[] args) {
        String[] input = {"Кіт", "Собака", "Слон", "Миша", "Крокодил", "Лев"};
        double average = calculateAverageLength(input);
        System.out.printf("Середня довжина рядків: %.2f%n", average);
    }
}