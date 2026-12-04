import java.util.List;

public class Main {
    public static void main(String[] args) {
        Subject oop = new Subject("ООП");
        Teacher teacher = new Teacher("Иванов И.И.");
        teacher.addSubject(oop);

        Group group = new Group("10.2");
        group.addStudent(new Student("Сидоров П."));

        Course course = new Course();
        course.addGroup(group);
        course.addToPlan(oop, 3);

        Schedule schedule = new Schedule();
        ScheduleGenerator generator = new ScheduleGenerator(schedule, List.of(new Room("292", 30)));
        List<Load> unplaced = generator.generate(List.of(course.createLoad(group, oop, teacher)));
        generator.improve();

        SchedulePrinter.print("По группам", schedule.byGroup());
        SchedulePrinter.print("По преподавателям", schedule.byTeacher());
        System.out.println("Нагрузка: " + schedule.teacherLoad());
        System.out.println("Окон: " + schedule.totalWindows());
        System.out.println("Не размещено: " + unplaced.size());
    }
}