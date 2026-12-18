import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class SchedulePrinter {
    public static <T> String format(String title, Map<T, List<Lesson>> map) {
        StringBuilder text = new StringBuilder(title).append("\n");
        map.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().toString()))
                .forEach(entry -> {
                    text.append(entry.getKey()).append(":\n");
                    entry.getValue().forEach(lesson -> text.append("  ").append(lesson).append("\n"));
                });
        return text.toString();
    }

    public static <T> void print(String title, Map<T, List<Lesson>> map) {
        System.out.print(format(title, map));
    }
}