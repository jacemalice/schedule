import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScheduleTest {
    private final Subject subject = new Subject("ООП");
    private final Teacher teacher = createTeacher();
    private final Group group = new Group("10.2");
    private final Room room = new Room("292", 30);
    private final Schedule schedule = new Schedule();

    private Teacher createTeacher() {
        Teacher result = new Teacher("Иванов");
        result.addSubject(subject);
        return result;
    }

    private Lesson lesson(int pair, Room place) {
        return new Lesson(new TimeSlot(DayOfWeek.MONDAY, pair), subject, teacher, group, place);
    }

    @Test
    void busyTimeIsRejected() {
        schedule.addLesson(lesson(1, room));
        assertThrows(ScheduleException.class, () -> schedule.addLesson(lesson(1, room)));
    }

    @Test
    void smallRoomIsRejected() {
        group.addStudent(new Student("Первый"));
        group.addStudent(new Student("Второй"));
        assertThrows(ScheduleException.class, () -> schedule.addLesson(lesson(1, new Room("1", 1))));
    }

    @Test
    void windowsAreCounted() {
        schedule.addLesson(lesson(1, room));
        schedule.addLesson(lesson(3, room));
        assertEquals(1, schedule.windows(group));
    }

    @Test
    void improveRemovesWindow() {
        schedule.addLesson(lesson(1, room));
        schedule.addLesson(lesson(3, room));
        new ScheduleGenerator(schedule, List.of(room)).improve();
        assertEquals(0, schedule.totalWindows());
    }

    @Test
    void generatorPlacesAllPairs() {
        new ScheduleGenerator(schedule, List.of(room))
                .generate(List.of(new Load(group, subject, teacher, 3)));
        assertEquals(3, schedule.getLessons().size());
    }
}