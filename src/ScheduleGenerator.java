import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ScheduleGenerator {
    private final Schedule schedule;
    private final List<Room> rooms;

    public ScheduleGenerator(Schedule schedule, List<Room> rooms) {
        this.schedule = schedule;
        this.rooms = rooms.stream()
                .sorted(Comparator.comparingInt(Room::capacity))
                .toList();
    }

    public List<Load> generate(List<Load> loads) {
        List<Load> unplaced = new ArrayList<>();
        List<Load> sorted = loads.stream()
                .sorted(Comparator.comparingInt((Load load) -> load.group().getSize()).reversed())
                .toList();
        for (Load load : sorted) {
            for (int i = 0; i < load.pairs(); i++) {
                List<Lesson> options = options(load.subject(), load.teacher(), load.group());
                if (options.isEmpty()) {
                    unplaced.add(load);
                } else {
                    schedule.addLesson(options.get(0));
                }
            }
        }
        return unplaced;
    }

    public void improve() {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Lesson lesson : schedule.getLessons()) {
                int bestScore = schedule.totalWindows();
                Lesson best = lesson;
                schedule.removeLesson(lesson);
                for (Lesson option : options(lesson.subject(), lesson.teacher(), lesson.group())) {
                    schedule.addLesson(option);
                    if (schedule.totalWindows() < bestScore) {
                        bestScore = schedule.totalWindows();
                        best = option;
                        changed = true;
                    }
                    schedule.removeLesson(option);
                }
                schedule.addLesson(best);
            }
        }
    }

    private List<Lesson> options(Subject subject, Teacher teacher, Group group) {
        List<Lesson> result = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            if (day == DayOfWeek.SUNDAY) {
                continue;
            }
            for (int pair = 1; pair <= 6; pair++) {
                for (Room room : rooms) {
                    Lesson lesson = new Lesson(new TimeSlot(day, pair), subject, teacher, group, room);
                    if (schedule.findConflict(lesson) == null) {
                        result.add(lesson);
                    }
                }
            }
        }
        return result;
    }
}