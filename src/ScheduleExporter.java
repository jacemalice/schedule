import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ScheduleExporter {
    public static void export(Schedule schedule, Path dir) throws IOException {
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("schedule.json"), ScheduleJson.toJson(schedule));
        Files.writeString(dir.resolve("groups.txt"),
                SchedulePrinter.format("По группам", schedule.byGroup()));
        Files.writeString(dir.resolve("teachers.txt"),
                SchedulePrinter.format("По преподавателям", schedule.byTeacher()));
    }
}