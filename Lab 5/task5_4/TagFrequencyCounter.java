import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TagFrequencyCounter {
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.print("Введіть URL (або Enter для https://example.com): ");
        String urlInput = scanner.nextLine().trim();
        if (urlInput.isEmpty()) {
            urlInput = "https://example.com";
        }

        try {
            String html = fetchHtml(urlInput);
            Map<String, Integer> frequencyMap = countTags(html);

            System.out.println("\n=== а) Теги в лексикографічному порядку ===");
            Map<String, Integer> sortedByName = new TreeMap<>(frequencyMap);
            for (Map.Entry<String, Integer> entry : sortedByName.entrySet()) {
                System.out.println(entry.getKey() + " : " + entry.getValue());
            }

            System.out.println("\n=== б) Теги в порядку зростання частоти появи ===");
            List> sortedByFrequency = new ArrayList<>(frequencyMap.entrySet());
            sortedByFrequency.sort(Map.Entry.<String, Integer>comparingByValue()
                    .thenComparing(Map.Entry.comparingByKey()));
            for (Map.Entry<String, Integer> entry : sortedByFrequency) {
                System.out.println(entry.getKey() + " : " + entry.getValue());
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Помилка завантаження сторінки: " + e.getMessage());
        }
    }

    private static String fetchHtml(String urlString) throws IOException {
        URL url = URI.create(urlString).toURL();
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(url.openStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append('\n');
            }
        }
        return content.toString();
    }

    private static Map<String, Integer> countTags(String html) {
        Map<String, Integer> counts = new HashMap<>();
        Pattern pattern = Pattern.compile("<\\s*([a-zA-Z][a-zA-Z0-9]*)\\b[^>]*>");
        Matcher matcher = pattern.matcher(html);
        while (matcher.find()) {
            String tag = matcher.group(1).toLowerCase();
            counts.put(tag, counts.getOrDefault(tag, 0) + 1);
        }
        return counts;
    }
}