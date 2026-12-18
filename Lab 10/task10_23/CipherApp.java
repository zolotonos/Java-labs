import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class CipherApp {
    private static final Logger LOGGER = Logger.getLogger(CipherApp.class.getName());
    private static final String FILE_PATH = "task10_23/encrypted.txt";
    private static final String LOG_PATH = "task10_23/cipher_app.log";
    private static FileHandler fileHandler;

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        try {
            setupLogger();
            LOGGER.finest("Діагностичне повідомлення рівня FINEST (відсіюється логером).");
            LOGGER.finer("Службове повідомлення рівня FINER (відсіюється логером).");
            LOGGER.fine("Ініціалізовано роботу з файлом: " + FILE_PATH);
            LOGGER.info("Програму шифрування запущено.");

            System.out.print("Введіть текст для шифрування: ");
            String sourceText = scanner.nextLine();

            System.out.print("Введіть ключовий символ: ");
            String keyInput = scanner.nextLine();
            if (keyInput.isEmpty()) {
                LOGGER.warning("Спроба запустити шифрування без ключового символу.");
                throw new IllegalArgumentException("Ключовий символ не введено.");
            }
            char keyChar = keyInput.charAt(0);

            encrypt(sourceText, keyChar, FILE_PATH);
            String encryptedContent = Files.readString(Path.of(FILE_PATH), StandardCharsets.UTF_8);
            System.out.println("Зашифрований вміст файлу: " + encryptedContent);

            String decryptedText = decrypt(FILE_PATH, keyChar);
            System.out.println("Дешифрований текст: " + decryptedText);
            LOGGER.info("Роботу програми завершено.");
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.log(Level.SEVERE, "Виникла помилка під час роботи програми: " + e.getMessage());
        } finally {
            if (fileHandler != null) {
                fileHandler.close();
            }
        }
    }

    private static void setupLogger() throws IOException {
        LOGGER.setUseParentHandlers(false);
        LOGGER.setLevel(Level.FINE);

        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.INFO);
        consoleHandler.setEncoding(StandardCharsets.UTF_8.name());
        consoleHandler.setFormatter(new SimpleFormatter());
        LOGGER.addHandler(consoleHandler);

        fileHandler = new FileHandler(LOG_PATH, true);
        fileHandler.setLevel(Level.FINE);
        fileHandler.setEncoding(StandardCharsets.UTF_8.name());
        fileHandler.setFormatter(new SimpleFormatter());
        LOGGER.addHandler(fileHandler);
    }

    public static void encrypt(String text, char keyChar, String filePath) throws IOException {
        LOGGER.fine("Початок шифрування тексту довжиною " + text.length() + ", ключ='" + keyChar + "'");
        try (CipherFilterWriter writer = new CipherFilterWriter(new FileWriter(filePath, StandardCharsets.UTF_8), keyChar)) {
            writer.write(text);
        }
        LOGGER.info("Текст успішно зашифровано у файл: " + filePath);
    }

    public static String decrypt(String filePath, char keyChar) throws IOException {
        LOGGER.fine("Початок дешифрування з файлу: " + filePath + ", ключ='" + keyChar + "'");
        StringBuilder result = new StringBuilder();
        try (CipherFilterReader reader = new CipherFilterReader(new FileReader(filePath, StandardCharsets.UTF_8), keyChar)) {
            char[] buffer = new char[64];
            int len;
            while ((len = reader.read(buffer, 0, buffer.length)) != -1) {
                result.append(buffer, 0, len);
            }
        }
        LOGGER.info("Текст успішно дешифровано з файлу: " + filePath);
        return result.toString();
    }
}