import java.util.List;

public record Result(Schedule schedule, List<Load> unplaced, int score) {
}