import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        Subject oop = new Subject("ООП");
        Subject math = new Subject("Матанализ");
        Subject law = new Subject("Право");

        Teacher ivanov = new Teacher("Иванов И.И.");
        ivanov.addSubject(oop);
        Teacher petrova = new Teacher("Петрова А.С.");
        petrova.addSubject(math);
        Teacher sidorov = new Teacher("Сидоров А.А.");
        sidorov.addSubject(law);

        Group first = new Group("10.1");
        first.addStudent(new Student("Кузнецов П."));
        first.addStudent(new Student("Смирнов Д."));
        Group second = new Group("10.2");
        second.addStudent(new Student("Попова Е."));
        second.addStudent(new Student("Орлов К."));
        Group third = new Group("10.3");
        third.addStudent(new Student("Лебедев И."));

        Course course = new Course();
        course.addGroup(first);
        course.addGroup(second);
        course.addGroup(third);
        course.addToPlan(oop, 3);
        course.addToPlan(math, 2);
        course.addToPlan(law, 1);

        List<Load> loads = new ArrayList<>();
        for (Group group : List.of(first, second, third)) {
            loads.add(course.createLoad(group, oop, ivanov));
            loads.add(course.createLoad(group, math, petrova));
            loads.add(course.createLoad(group, law, sidorov));
        }

        List<Room> rooms = List.of(new Room("292", 30), new Room("305", 30), new Room("110", 1));

        Planner planner = new Planner(rooms, 20, 4);
        Result base = planner.attempt(loads, -1);
        Result best = planner.findBest(loads);

        SchedulePrinter.print("По группам", best.schedule().byGroup());
        SchedulePrinter.print("По преподавателям", best.schedule().byTeacher());
        System.out.println("Нагрузка: " + best.schedule().teacherLoad());
        System.out.println("Штраф жадного: " + base.score());
        System.out.println("Штраф лучшего: " + best.score());
        System.out.println("Не размещено: " + best.unplaced().size());

        ScheduleExporter.export(best.schedule(), Path.of("out"));
        System.out.println("Файлы записаны в папку out");
    }
}