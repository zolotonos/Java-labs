import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class TranslatorMain {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        Translator translator = new Translator();
        translator.addWord("hello", "привіт");
        translator.addWord("world", "світ");
        translator.addWord("i", "я");
        translator.addWord("love", "люблю");
        translator.addWord("programming", "програмування");
        translator.addWord("in", "на");
        translator.addWord("java", "Java");
        translator.addWord("this", "це");
        translator.addWord("is", "є");
        translator.addWord("a", "");
        translator.addWord("great", "чудова");
        translator.addWord("language", "мова");
        translator.addWord("student", "студент");
        translator.addWord("reads", "читає");
        translator.addWord("book", "книгу");

        while (true) {
            System.out.println("\n1 - Додати нову пару слів до словника");
            System.out.println("2 - Перекласти фразу з англійської на українську");
            System.out.println("0 - Вихід");
            System.out.print("Ваш вибір: ");
            String choice = scanner.nextLine().trim();

            if ("1".equals(choice)) {
                System.out.print("Введіть англійське слово: ");
                String en = scanner.nextLine().trim();
                System.out.print("Введіть український переклад: ");
                String ua = scanner.nextLine().trim();
                if (!en.isEmpty() && !ua.isEmpty()) {
                    translator.addWord(en, ua);
                    System.out.println("Пару слів додано: " + en + " -> " + ua);
                } else {
                    System.out.println("Слово та переклад не можуть бути порожніми.");
                }
            } else if ("2".equals(choice)) {
                System.out.print("Введіть фразу англійською мовою: ");
                String phrase = scanner.nextLine();
                String translated = translator.translate(phrase).replaceAll("\\s{2,}", " ").trim();
                System.out.println("Переклад українською: " + translated);
            } else if ("0".equals(choice)) {
                break;
            } else {
                System.out.println("Невірний вибір.");
            }
        }
    }
}