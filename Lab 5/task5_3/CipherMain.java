import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class CipherMain {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        try {
            System.out.print("Введіть текст для шифрування: ");
            String sourceText = scanner.nextLine();

            System.out.print("Введіть ключовий символ: ");
            String keyInput = scanner.nextLine();
            if (keyInput.isEmpty()) {
                throw new IllegalArgumentException("Ключовий символ не введено.");
            }
            char keyChar = keyInput.charAt(0);

            String filePath = "task5_3/encrypted.txt";
            encrypt(sourceText, keyChar, filePath);

            String encryptedContent = Files.readString(Path.of(filePath), StandardCharsets.UTF_8);
            System.out.println("Зашифрований вміст файлу: " + encryptedContent);

            String decryptedText = decrypt(filePath, keyChar);
            System.out.println("Дешифрований текст: " + decryptedText);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }

    public static void encrypt(String text, char keyChar, String filePath) throws IOException {
        try (CipherFilterWriter writer = new CipherFilterWriter(new FileWriter(filePath, StandardCharsets.UTF_8), keyChar)) {
            writer.write(text);
        }
    }

    public static String decrypt(String filePath, char keyChar) throws IOException {
        StringBuilder result = new StringBuilder();
        try (CipherFilterReader reader = new CipherFilterReader(new FileReader(filePath, StandardCharsets.UTF_8), keyChar)) {
            char[] buffer = new char[64];
            int len;
            while ((len = reader.read(buffer, 0, buffer.length)) != -1) {
                result.append(buffer, 0, len);
            }
        }
        return result.toString();
    }
}