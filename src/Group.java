import java.util.HashSet;
import java.util.Set;

public class Group {
    private final String number;
    private final Set<Student> students = new HashSet<>();

    public Group(String number) {
        this.number = number;
    }

    public void addStudent(Student student) {
        students.add(student);
    }

    public boolean hasStudent(Student student) {
        return students.contains(student);
    }

    public int getSize() {
        return students.size();
    }

    @Override
    public String toString() {
        return number;
    }
}