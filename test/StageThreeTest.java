import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StageThreeTest {
    private final Subject oop = new Subject("ООП");
    private final Subject math = new Subject("Матанализ");
    private final Teacher ivanov = teacher("Иванов", oop);
    private final Teacher petrova = teacher("Петрова", math);
    private final Group first = new Group("10.1");
    private final Group second = new Group("10.2");
    private final List<Room> rooms = List.of(new Room("1", 30), new Room("2", 30));
    private final List<Load> loads = List.of(
            new Load(first, oop, ivanov, 3),
            new Load(second, oop, ivanov, 3),
            new Load(first, math, petrova, 2),
            new Load(second, math, petrova, 2));

    private Teacher teacher(String name, Subject subject) {
        Teacher result = new Teacher(name);
        result.addSubject(subject);
        return result;
    }

    private Lesson lesson(Subject subject, Teacher teacher) {
        return new Lesson(new TimeSlot(DayOfWeek.MONDAY, 1), subject, teacher, first, rooms.get(0));
    }

    @Test
    void bestIsNotWorseThanGreedy() throws Exception {
        Planner planner = new Planner(rooms, 10, 4);
        assertTrue(planner.findBest(loads).score() <= planner.attempt(loads, -1).score());
    }

    @Test
    void allPairsArePlaced() throws Exception {
        Result result = new Planner(rooms, 10, 4).findBest(loads);
        assertTrue(result.unplaced().isEmpty());
        assertEquals(10, result.schedule().getLessons().size());
    }

    @Test
    void resultDoesNotDependOnThreads() throws Exception {
        int one = new Planner(rooms, 10, 1).findBest(loads).score();
        int four = new Planner(rooms, 10, 4).findBest(loads).score();
        assertEquals(one, four);
    }

    @Test
    void unplacedPairsArePenalized() {
        Schedule schedule = new Schedule();
        List<Load> unplaced = List.of(new Load(first, oop, ivanov, 1));
        int difference = ScheduleQuality.score(schedule, unplaced) - ScheduleQuality.score(schedule, List.of());
        assertEquals(1000, difference);
    }

    @Test
    void jsonContainsLesson() {
        Schedule schedule = new Schedule();
        schedule.addLesson(lesson(oop, ivanov));
        String json = ScheduleJson.toJson(schedule);
        assertTrue(json.contains("\"pair\": 1"));
        assertTrue(json.contains("\"room\": \"1\""));
    }

    @Test
    void jsonEscapesQuotes() {
        Subject quoted = new Subject("А\"Б");
        Schedule schedule = new Schedule();
        schedule.addLesson(lesson(quoted, teacher("Т", quoted)));
        assertTrue(ScheduleJson.toJson(schedule).contains("А\\\"Б"));
    }

    @Test
    void exportCreatesFiles(@TempDir Path dir) throws Exception {
        Schedule schedule = new Schedule();
        schedule.addLesson(lesson(oop, ivanov));
        ScheduleExporter.export(schedule, dir);
        assertTrue(Files.exists(dir.resolve("schedule.json")));
        assertTrue(Files.exists(dir.resolve("groups.txt")));
        assertTrue(Files.exists(dir.resolve("teachers.txt")));
    }
}