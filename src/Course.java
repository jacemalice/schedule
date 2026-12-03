import java.util.ArrayList;
import java.util.List;

public class Course {
    private final int year;
    private final List<Group> groups = new ArrayList<>();

    public Course(int year) {
        this.year = year;
    }

    public void addGroup(Group group) {
        groups.add(group);
    }

    public boolean hasGroup(Group group) {
        return groups.contains(group);
    }

    public int gerYear() {
        return year;
    }
}
