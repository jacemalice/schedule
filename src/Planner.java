import java.util.List;

public class Planner {
    private final List<Room> rooms;

    public Planner(List<Room> rooms) {
        this.rooms = rooms;
    }

    public Result attempt(List<Load> loads, long seed) {
        Schedule schedule = new Schedule();
        ScheduleGenerator generator = new ScheduleGenerator(schedule, rooms);
        List<Load> unplaced = seed < 0 ? generator.generate(loads) : generator.generate(loads, seed);
        generator.improve();
        return new Result(schedule, unplaced, ScheduleQuality.score(schedule, unplaced));
    }
}