import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.nio.ByteOrder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ReflectionStringMain {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        try {
            String literal = "Hello World";
            System.out.println("До зміни (літерал): " + literal);
            System.out.print("Введіть нове значення для літералу (або Enter для 'Changed via Reflection'): ");
            String literalReplacement = scanner.nextLine();
            if (literalReplacement.isEmpty()) {
                literalReplacement = "Changed via Reflection";
            }
            modifyString(literal, literalReplacement);
            System.out.println("Після зміни (літерал): " + literal);
            System.out.print("Перевірка літералу \"Hello World\" у пулі рядків: ");
            System.out.println("Hello World");

            System.out.print("\nВведіть рядок з клавіатури: ");
            String userInput = scanner.nextLine();
            System.out.println("До зміни (введений рядок): " + userInput);
            System.out.print("Введіть нове значення для заміни: ");
            String inputReplacement = scanner.nextLine();
            modifyString(userInput, inputReplacement);
            System.out.println("Після зміни (введений рядок): " + userInput);
        } catch (InaccessibleObjectException e) {
            System.out.println("Помилка доступу рефлексії. Запустіть програму з прапором:");
            System.out.println("--add-opens java.base/java.lang=ALL-UNNAMED");
        } catch (ReflectiveOperationException e) {
            System.out.println("Помилка рефлексії: " + e.getMessage());
        }
    }

    private static void modifyString(String target, String replacement) throws ReflectiveOperationException {
        Field valueField = String.class.getDeclaredField("value");
        valueField.setAccessible(true);
        Object rawValue = valueField.get(target);

        if (rawValue instanceof char[]) {
            valueField.set(target, replacement.toCharArray());
        } else if (rawValue instanceof byte[]) {
            Field coderField = String.class.getDeclaredField("coder");
            coderField.setAccessible(true);

            boolean isLatin1 = true;
            for (int i = 0; i < replacement.length(); i++) {
                if (replacement.charAt(i) > 0xFF) {
                    isLatin1 = false;
                    break;
                }
            }

            if (isLatin1) {
                byte[] bytes = new byte[replacement.length()];
                for (int i = 0; i < replacement.length(); i++) {
                    bytes[i] = (byte) replacement.charAt(i);
                }
                valueField.set(target, bytes);
                coderField.setByte(target, (byte) 0);
            } else {
                Charset utf16 = ByteOrder.nativeOrder() == ByteOrder.BIG_ENDIAN
                        ? StandardCharsets.UTF_16BE
                        : StandardCharsets.UTF_16LE;
                valueField.set(target, replacement.getBytes(utf16));
                coderField.setByte(target, (byte) 1);
            }
        }
    }
}