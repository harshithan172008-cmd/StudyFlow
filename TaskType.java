public enum TaskType {
    ASSIGNMENT("Assignment"), EXAM("Exam"), REVISION("Revision"), PROJECT("Project"), OTHER("Other");

    private final String label;
    TaskType(String label) { this.label = label; }

    @Override public String toString() { return label; }
}
