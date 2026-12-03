import java.time.DayOfWeek;

public record TimeSlot(DayOfWeek day, int pair) implements Comparable<TimeSlot> {
    @Override
    public int compareTo(TimeSlot other) {
        if (day != other.day) {
            return day.compareTo(other.day);
        }
        return Integer.compare(pair, other.pair);
    }

    @Override
    public String toString() {
        return day + ", пара " + pair;
    }
}
