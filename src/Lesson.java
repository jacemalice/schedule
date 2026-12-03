public record Lesson(TimeSlot slot, Subject subject, Teacher teacher, Group group, String room) {
    @Override
    public String toString() {
        return slot + " | " + subject + " | " + teacher + " | гр. " + group + " | ауд. " + room;
    }
}
