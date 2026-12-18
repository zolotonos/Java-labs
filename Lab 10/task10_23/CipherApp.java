import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.ResourceBundle;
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
    private static ResourceBundle bundle;

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        setLanguage(Locale.forLanguageTag("uk"));

        try {
            setupLogger();
            LOGGER.finest("Діагностичне повідомлення рівня FINEST (відсіюється логером).");
            LOGGER.finer("Службове повідомлення рівня FINER (відсіюється логером).");
            LOGGER.fine("Ініціалізовано роботу з файлом: " + FILE_PATH);
            LOGGER.info(bundle.getString("log.started"));

            while (true) {
                System.out.println("\n" + bundle.getString("menu.title"));
                System.out.println(bundle.getString("menu.encrypt"));
                System.out.println(bundle.getString("menu.decrypt"));
                System.out.println(bundle.getString("menu.language"));
                System.out.println(bundle.getString("menu.exit"));
                System.out.print(bundle.getString("menu.choice") + " ");
                String choice = scanner.nextLine().trim();

                if ("1".equals(choice)) {
                    handleEncrypt(scanner);
                } else if ("2".equals(choice)) {
                    handleDecrypt(scanner);
                } else if ("3".equals(choice)) {
                    handleLanguageChange(scanner);
                } else if ("0".equals(choice)) {
                    LOGGER.info(bundle.getString("log.finished"));
                    break;
                } else {
                    LOGGER.warning(bundle.getString("menu.invalid") + " [" + choice + "]");
                }
            }
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, bundle.getString("error.io") + " " + e.getMessage());
        } finally {
            if (fileHandler != null) {
                fileHandler.close();
            }
        }
    }

    private static void handleEncrypt(Scanner scanner) {
        System.out.print(bundle.getString("prompt.text") + " ");
        String sourceText = scanner.nextLine();
        System.out.print(bundle.getString("prompt.key") + " ");
        String keyInput = scanner.nextLine();

        if (keyInput.isEmpty()) {
            LOGGER.warning(bundle.getString("error.empty_key"));
            return;
        }

        try {
            encrypt(sourceText, keyInput.charAt(0), FILE_PATH);
            String encryptedContent = Files.readString(Path.of(FILE_PATH), StandardCharsets.UTF_8);
            System.out.println(bundle.getString("result.encrypted") + " " + encryptedContent);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, bundle.getString("error.io") + " " + e.getMessage());
        }
    }

    private static void handleDecrypt(Scanner scanner) {
        System.out.print(bundle.getString("prompt.key") + " ");
        String keyInput = scanner.nextLine();

        if (keyInput.isEmpty()) {
            LOGGER.warning(bundle.getString("error.empty_key"));
            return;
        }

        try {
            String decryptedText = decrypt(FILE_PATH, keyInput.charAt(0));
            System.out.println(bundle.getString("result.decrypted") + " " + decryptedText);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, bundle.getString("error.io") + " " + e.getMessage());
        }
    }

    private static void handleLanguageChange(Scanner scanner) {
        System.out.println("\n" + bundle.getString("lang.title"));
        System.out.println(bundle.getString("lang.uk"));
        System.out.println(bundle.getString("lang.en"));
        System.out.print(bundle.getString("lang.choice") + " ");
        String choice = scanner.nextLine().trim();

        if ("1".equals(choice)) {
            setLanguage(Locale.forLanguageTag("uk"));
            System.out.println(bundle.getString("lang.changed"));
            LOGGER.info(bundle.getString("log.lang_changed") + " uk");
        } else if ("2".equals(choice)) {
            setLanguage(Locale.forLanguageTag("en"));
            System.out.println(bundle.getString("lang.changed"));
            LOGGER.info(bundle.getString("log.lang_changed") + " en");
        } else {
            LOGGER.warning(bundle.getString("lang.invalid"));
        }
    }

    private static void setLanguage(Locale locale) {
        bundle = ResourceBundle.getBundle("location.messages", locale);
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
        LOGGER.fine("Encrypt start: length=" + text.length() + ", key='" + keyChar + "'");
        try (CipherFilterWriter writer = new CipherFilterWriter(new FileWriter(filePath, StandardCharsets.UTF_8), keyChar)) {
            writer.write(text);
        }
        LOGGER.info("File written: " + filePath);
    }

    public static String decrypt(String filePath, char keyChar) throws IOException {
        LOGGER.fine("Decrypt start: file=" + filePath + ", key='" + keyChar + "'");
        StringBuilder result = new StringBuilder();
        try (CipherFilterReader reader = new CipherFilterReader(new FileReader(filePath, StandardCharsets.UTF_8), keyChar)) {
            char[] buffer = new char[64];
            int len;
            while ((len = reader.read(buffer, 0, buffer.length)) != -1) {
                result.append(buffer, 0, len);
            }
        }
        LOGGER.info("File read: " + filePath);
        return result.toString();
    }
}