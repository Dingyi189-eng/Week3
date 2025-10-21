import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class Seven {
    public static void main(String[] args) throws Exception {
        Set<String> stop = Stream.concat(Arrays.stream(Files.readString(Paths.get("stop_words.txt")).split(",")), "abcdefghijklmnopqrstuvwxyz".chars().mapToObj(c -> "" + (char)c)).map(String::toLowerCase).collect(Collectors.toSet());
        Map<String, Long> counts = Arrays.stream(Files.readString(Paths.get(args[0])).split("[^a-zA-Z]+")).map(String::toLowerCase).filter(w -> !stop.contains(w) && w.length() >= 1).collect(Collectors.groupingBy(w -> w, Collectors.counting()));
        counts.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue(Comparator.reverseOrder())).limit(25).forEach(e -> System.out.println(e.getKey()+" - "+e.getValue()));
    }
}

