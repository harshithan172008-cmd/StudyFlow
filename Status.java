public enum Status {
    PENDING("Pending"), COMPLETED("Completed");

    private final String label;
    Status(String label) { this.label = label; }

    @Override public String toString() { return label; }
}
