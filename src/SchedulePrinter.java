import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class SchedulePrinter {
    public static <T> void print(String title, Map<T, List<Lesson>> map) {
        System.out.println(title);
        map.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().toString()))
                .forEach(entry -> {
                    System.out.println(entry.getKey() + ":");
                    entry.getValue().forEach(System.out::println);
                });
    }
}