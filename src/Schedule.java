import java.util.ArrayList;
import java.util.List;

public class Schedule {
    private final List<Lesson> lessons = new ArrayList<>();

    public String findConflict(Lesson lesson) {
        if (!lesson.teacher().canTeach(lesson.subject())) {
            return "Преподаватель не ведет этот предмет";
        }
        if (lesson.group().getSize() > lesson.room().capacity()) {
            return "Группа не помещается в аудиторию";
        }
        for (Lesson other : lessons) {
            if (!other.slot().equals(lesson.slot())) {
                continue;
            }
            if (other.teacher() == lesson.teacher()) {
                return "Преподаватель занят";
            }
            if (other.group() == lesson.group()) {
                return "Группа занята";
            }
            if (other.room().equals(lesson.room())) {
                return "Аудитория занята";
            }
        }
        return null;
    }

    public void addLesson(Lesson lesson) {
        String conflict = findConflict(lesson);
        if (conflict != null) {
            throw new ScheduleException(conflict);
        }
        lessons.add(lesson);
    }

    public void removeLesson(Lesson lesson) {
        lessons.remove(lesson);
    }

    public List<Lesson> getLessons() {
        return List.copyOf(lessons);
    }
}