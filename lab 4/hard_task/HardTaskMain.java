import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class HardTaskMain {
    public static void main(String[] args) throws InterruptedException {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        MyList<Number> numbers = new MyArrayList<>();
        numbers.add(10.5);

        MyList<Integer> integers = new MyLinkedList<>();
        integers.add(20);
        integers.add(30);

        numbers.addAll(integers);
        System.out.println("MyArrayList<Number> після addAll(MyList<? extends Number>): " + Arrays.toString(numbers.toArray()));

        MyLinkedHashSet<CharSequence> texts = new MyLinkedHashSet<>();
        texts.add("Базовий рядок");
        MyList<String> extraStrings = new MyArrayList<>();
        extraStrings.add("Рядок 1");
        extraStrings.add("Рядок 2");
        extraStrings.add("Рядок 1");
        texts.addAll(extraStrings);
        System.out.println("MyLinkedHashSet<CharSequence>: " + Arrays.toString(texts.toArray()));

        MyCache<String, Integer> intCache = new MyCache<>(3, 2000);
        intCache.put("a", 100);
        intCache.put("b", 200);

        MyCache<String, Number> numberCache = new MyCache<>(3, 2000);
        numberCache.putAll(intCache);
        Number val = numberCache.get("a");
        System.out.println("MyCache<String, Number> після putAll(? extends K, ? extends V): a=" + val + ", size=" + numberCache.size());
    }
}