import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Planner {
    private final List<Room> rooms;
    private final int attempts;
    private final int threads;

    public Planner(List<Room> rooms, int attempts, int threads) {
        this.rooms = rooms;
        this.attempts = attempts;
        this.threads = threads;
    }

    public Result attempt(List<Load> loads, long seed) {
        Schedule schedule = new Schedule();
        ScheduleGenerator generator = new ScheduleGenerator(schedule, rooms);
        List<Load> unplaced = seed < 0 ? generator.generate(loads) : generator.generate(loads, seed);
        generator.improve();
        return new Result(schedule, unplaced, ScheduleQuality.score(schedule, unplaced));
    }

    public Result findBest(List<Load> loads) throws InterruptedException, ExecutionException {
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        try {
            List<Future<Result>> futures = new ArrayList<>();
            for (int i = -1; i < attempts; i++) {
                long seed = i;
                futures.add(pool.submit(() -> attempt(loads, seed)));
            }
            List<Result> results = new ArrayList<>();
            for (Future<Result> future : futures) {
                results.add(future.get());
            }
            return results.stream()
                    .min(Comparator.comparingInt(Result::score))
                    .orElseThrow();
        } finally {
            pool.shutdown();
        }
    }
}