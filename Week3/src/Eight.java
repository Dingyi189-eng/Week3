import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Eight {

    public static void parseStopWords(char[] chars, int index, Set<String> stopWords, StringBuilder currentWord) {
        if (index >= chars.length) {
            if (currentWord.length() > 0) {
                stopWords.add(currentWord.toString().toLowerCase());
            }
            return;
        }

        char c = chars[index];
        if (c == ',') {
            if (currentWord.length() > 0) {
                stopWords.add(currentWord.toString().toLowerCase());
                currentWord.setLength(0);
            }
        } else {
            currentWord.append(c);
        }

        parseStopWords(chars, index + 1, stopWords, currentWord);
    }

    private static final int MAX_DEPTH = 1000;
    public static boolean parseWords(Reader reader, List<String> words, Set<String> stopWords, StringBuilder currentWord, int depth) throws IOException {
        if (depth >= MAX_DEPTH) {
            return true;
        }

        int ch = reader.read();
        if (ch == -1) {
            if (currentWord.length() >= 2) {
                String w = currentWord.toString();
                if (!stopWords.contains(w)) words.add(w);
            }
            return false;
        }

        char c = (char) ch;
        if (Character.isLetter(c)) {
            currentWord.append(Character.toLowerCase(c));
        } else {
            if (currentWord.length() >= 2) {
                String w = currentWord.toString();
                if (!stopWords.contains(w)) words.add(w);
            }
            currentWord.setLength(0);
        }

        return parseWords(reader, words, stopWords, currentWord, depth + 1);
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Usage: java Eight <inputfile>");
            return;
        }

        String stopWordsContent = new String(Files.readAllBytes(Paths.get("stop_words.txt")));
        Set<String> stopWords = new HashSet<>();
        parseStopWords(stopWordsContent.toCharArray(), 0, stopWords, new StringBuilder());


        List<String> words = new ArrayList<>();

        try (Reader reader = new BufferedReader(new FileReader(args[0]))) {
            StringBuilder currentWord = new StringBuilder();
            boolean more = true;
            while (more) {
                more = parseWords(reader, words, stopWords, currentWord, 0);
            }
        }

        Map<String, Integer> freqs = new HashMap<>();
        for (String w : words) {
            freqs.put(w, freqs.getOrDefault(w, 0) + 1);
        }

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(freqs.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        for (int i = 0; i < Math.min(25, sorted.size()); i++) {
            Map.Entry<String, Integer> e = sorted.get(i);
            System.out.println(e.getKey() + " - " + e.getValue());
        }
    }
}
