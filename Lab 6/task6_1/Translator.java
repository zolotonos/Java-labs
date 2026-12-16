import java.util.HashMap;
import java.util.Map;

public class Translator {
    private final Map<String, String> dictionary = new HashMap<>();

    public void addWord(String english, String ukrainian) {
        if (english != null && ukrainian != null) {
            String key = english.trim().toLowerCase();
            String value = ukrainian.trim();
            if (!key.isEmpty() && !value.isEmpty()) {
                dictionary.put(key, value);
            }
        }
    }

    public String translate(String phrase) {
        if (phrase == null || phrase.isBlank()) {
            return "";
        }
        String[] tokens = phrase.trim().split("\\s+");
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < tokens.length; i++) {
            if (i > 0) {
                result.append(" ");
            }
            result.append(translateToken(tokens[i]));
        }
        return result.toString();
    }

    private String translateToken(String token) {
        int start = 0;
        int end = token.length();
        while (start < end && !Character.isLetter(token.charAt(start))) {
            start++;
        }
        while (end > start && !Character.isLetter(token.charAt(end - 1))) {
            end--;
        }
        if (start >= end) {
            return token;
        }

        String prefix = token.substring(0, start);
        String word = token.substring(start, end);
        String suffix = token.substring(end);

        String translated = dictionary.get(word.toLowerCase());
        if (translated == null) {
            return token;
        }

        if (Character.isUpperCase(word.charAt(0)) && !translated.isEmpty()) {
            translated = Character.toUpperCase(translated.charAt(0)) + translated.substring(1);
        }
        return prefix + translated + suffix;
    }
}