/** ENUM: a fixed set of allowed values. Safer than using plain Strings. */
public enum Priority {
    HIGH("High"), MEDIUM("Medium"), LOW("Low");

    private final String label;
    Priority(String label) { this.label = label; }

    @Override public String toString() { return label; }   // what the GUI shows
}
