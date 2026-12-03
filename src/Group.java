import java.util.ArrayList;
import java.util.List;

public class Group {
    private final String number;
    private final List<Student> students = new ArrayList<>();

    public Group(String number) {
        this.number = number;
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public boolean hasStudent(Student student) {
        return students.contains(student);
    }

    @Override
    public String toString() {
        return number;
    }
}
