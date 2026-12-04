import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Course {
    private final Set<Group> groups = new HashSet<>();
    private final Map<Subject, Integer> plan = new HashMap<>();

    public void addGroup(Group group) {
        groups.add(group);
    }

    public boolean hasGroup(Group group) {
        return groups.contains(group);
    }

    public void addToPlan(Subject subject, int pairs) {
        plan.put(subject, pairs);
    }

    public Load createLoad(Group group, Subject subject, Teacher teacher) {
        if (!hasGroup(group) || !plan.containsKey(subject)) {
            throw new IllegalArgumentException("Нет такой группы или предмета в плане");
        }
        return new Load(group, subject, teacher, plan.get(subject));
    }
}