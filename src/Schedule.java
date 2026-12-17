import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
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

    public List<Lesson> forStudent(Student student) {
        return find(lesson -> lesson.group().hasStudent(student));
    }

    public List<Lesson> forCourse(Course course) {
        return find(lesson -> course.hasGroup(lesson.group()));
    }

    private List<Lesson> find(Predicate<Lesson> condition) {
        return lessons.stream()
                .filter(condition)
                .sorted(Comparator.comparing(Lesson::slot))
                .toList();
    }

    public Map<Group, List<Lesson>> byGroup() {
        return groupBy(Lesson::group);
    }

    public Map<Teacher, List<Lesson>> byTeacher() {
        return groupBy(Lesson::teacher);
    }

    private <T> Map<T, List<Lesson>> groupBy(Function<Lesson, T> key) {
        return lessons.stream()
                .sorted(Comparator.comparing(Lesson::slot))
                .collect(Collectors.groupingBy(key));
    }

    public Map<Teacher, Long> teacherLoad() {
        return lessons.stream()
                .collect(Collectors.groupingBy(Lesson::teacher, Collectors.counting()));
    }

    public int windows(Group group) {
        return lessons.stream()
                .filter(lesson -> lesson.group() == group)
                .collect(Collectors.groupingBy(lesson -> lesson.slot().day(),
                        Collectors.mapping(lesson -> lesson.slot().pair(), Collectors.toList())))
                .values().stream()
                .mapToInt(pairs -> Collections.max(pairs) - Collections.min(pairs) + 1 - pairs.size())
                .sum();
    }

    public int totalWindows() {
        return lessons.stream()
                .map(Lesson::group)
                .distinct()
                .mapToInt(this::windows)
                .sum();
    }

    public int teacherWindows() {
        return lessons.stream()
                .collect(Collectors.groupingBy(Lesson::teacher))
                .values().stream()
                .mapToInt(this::gaps)
                .sum();
    }

    private int gaps(List<Lesson> list) {
        return list.stream()
                .collect(Collectors.groupingBy(lesson -> lesson.slot().day(),
                        Collectors.mapping(lesson -> lesson.slot().pair(), Collectors.toList())))
                .values().stream()
                .mapToInt(pairs -> Collections.max(pairs) - Collections.min(pairs) + 1 - pairs.size())
                .sum();
    }
}