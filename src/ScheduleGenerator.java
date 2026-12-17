import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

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
        List<Load> sorted = loads.stream()
                .sorted(Comparator.comparingInt((Load load) -> load.group().getSize()).reversed())
                .toList();
        return place(sorted);
    }

    public List<Load> generate(List<Load> loads, long seed) {
        List<Load> shuffled = new ArrayList<>(loads);
        Collections.shuffle(shuffled, new Random(seed));
        return place(shuffled);
    }

    private List<Load> place(List<Load> ordered) {
        List<Load> unplaced = new ArrayList<>();
        for (Load load : ordered) {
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
                int bestScore = ScheduleQuality.windowsPenalty(schedule);
                Lesson best = lesson;
                schedule.removeLesson(lesson);
                for (Lesson option : options(lesson.subject(), lesson.teacher(), lesson.group())) {
                    schedule.addLesson(option);
                    int score = ScheduleQuality.windowsPenalty(schedule);
                    if (score < bestScore) {
                        bestScore = score;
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