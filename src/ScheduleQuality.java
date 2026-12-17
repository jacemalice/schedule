import java.util.List;

public class ScheduleQuality {
    public static int windowsPenalty(Schedule schedule) {
        return schedule.totalWindows() * 10 + schedule.teacherWindows();
    }

    public static int score(Schedule schedule, List<Load> unplaced) {
        return unplaced.size() * 1000 + windowsPenalty(schedule);
    }
}