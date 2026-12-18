import java.util.Comparator;
import java.util.stream.Collectors;

public class ScheduleJson {
    public static String toJson(Schedule schedule) {
        String body = schedule.getLessons().stream()
                .sorted(Comparator.comparing(Lesson::slot))
                .map(ScheduleJson::lesson)
                .collect(Collectors.joining(",\n"));
        return "{\n  \"lessons\": [\n" + body + "\n  ]\n}\n";
    }

    private static String lesson(Lesson lesson) {
        return "    {\"day\": " + quote(lesson.slot().day().toString())
                + ", \"pair\": " + lesson.slot().pair()
                + ", \"subject\": " + quote(lesson.subject().toString())
                + ", \"teacher\": " + quote(lesson.teacher().toString())
                + ", \"group\": " + quote(lesson.group().toString())
                + ", \"room\": " + quote(lesson.room().number()) + "}";
    }

    private static String quote(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
}