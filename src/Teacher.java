import java.util.ArrayList;
import java.util.List;

public class Teacher extends Person{
    private final List<Subject> subjects = new ArrayList<>();

    public Teacher(String name) {
        super(name);
    }

    public void addSubject(Subject subject) {
        subjects.add(subject);
    }

    public boolean canTeach(Subject subject) {
        return subjects.contains(subject);
    }
}
