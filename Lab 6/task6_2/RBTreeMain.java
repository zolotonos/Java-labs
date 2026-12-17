import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class RBTreeMain {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        int[] randomNumbers = generateRandomArray(10, 1, 99);
        System.out.println("=== 1. Додавання чисел у довільному порядку ===");
        System.out.println("Масив випадкових чисел: " + Arrays.toString(randomNumbers));

        RedBlackTree randomTree = new RedBlackTree();
        for (int num : randomNumbers) {
            randomTree.insert(num);
        }
        randomTree.printInOrder();
        System.out.println("Відображення червоно-чорного дерева (R - червоний, B - чорний):");
        randomTree.printTree();

        int[] sortedNumbers = Arrays.copyOf(randomNumbers, randomNumbers.length);
        Arrays.sort(sortedNumbers);
        System.out.println("\n=== 2. Додавання чисел у впорядкованому вигляді (за зростанням) ===");
        System.out.println("Впорядкований масив: " + Arrays.toString(sortedNumbers));

        RedBlackTree sortedTree = new RedBlackTree();
        for (int num : sortedNumbers) {
            sortedTree.insert(num);
        }
        sortedTree.printInOrder();
        System.out.println("Відображення червоно-чорного дерева після впорядкованого додавання:");
        sortedTree.printTree();

        System.out.println("\n=== 3. Введення та видалення елементів з клавіатури ===");
        RedBlackTree userTree = new RedBlackTree();
        System.out.print("Введіть цілі числа через пробіл для додавання в дерево: ");
        String line = scanner.nextLine().trim();
        if (!line.isEmpty()) {
            for (String token : line.split("\\s+")) {
                try {
                    userTree.insert(Integer.parseInt(token));
                } catch (NumberFormatException e) {
                    System.out.println("Пропущено некоректне значення: " + token);
                }
            }
        }
        userTree.printInOrder();
        userTree.printTree();

        System.out.print("\nВведіть число для видалення з дерева (або Enter щоб пропустити): ");
        String deleteInput = scanner.nextLine().trim();
        if (!deleteInput.isEmpty()) {
            try {
                int target = Integer.parseInt(deleteInput);
                if (userTree.delete(target)) {
                    System.out.println("Елемент " + target + " видалено. Оновлене дерево:");
                    userTree.printInOrder();
                    userTree.printTree();
                } else {
                    System.out.println("Елемент " + target + " не знайдено у дереві.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Некоректне число.");
            }
        }
    }

    private static int[] generateRandomArray(int size, int min, int max) {
        Random random = new Random();
        int[] result = new int[size];
        for (int i = 0; i < size; i++) {
            result[i] = random.nextInt(max - min + 1) + min;
        }
        return result;
    }
}