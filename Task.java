import java.time.LocalDate;

/**
 * One study task. Demonstrates: class/object, constructor,
 * ENCAPSULATION (private fields + getters/setters).
 */
public class Task {
    private int id;                    // unique number given by TaskManager
    private String title;
    private String subject;
    private String description;
    private TaskType type;
    private LocalDate deadline;
    private Priority priority;
    private int estimatedMinutes;
    private Status status;

    public Task(String title, String subject, String description, TaskType type,
                LocalDate deadline, Priority priority, int estimatedMinutes, Status status) {
        this.title = title;
        this.subject = subject;
        this.description = description;
        this.type = type;
        this.deadline = deadline;
        this.priority = priority;
        this.estimatedMinutes = estimatedMinutes;
        this.status = status;
    }

    // ----- getters -----
    public int getId()                { return id; }
    public String getTitle()          { return title; }
    public String getSubject()        { return subject; }
    public String getDescription()    { return description; }
    public TaskType getType()         { return type; }
    public LocalDate getDeadline()    { return deadline; }
    public Priority getPriority()     { return priority; }
    public int getEstimatedMinutes()  { return estimatedMinutes; }
    public Status getStatus()         { return status; }

    // ----- setters -----
    public void setId(int id)                      { this.id = id; }
    public void setTitle(String title)             { this.title = title; }
    public void setSubject(String subject)         { this.subject = subject; }
    public void setDescription(String description) { this.description = description; }
    public void setType(TaskType type)             { this.type = type; }
    public void setDeadline(LocalDate deadline)    { this.deadline = deadline; }
    public void setPriority(Priority priority)     { this.priority = priority; }
    public void setEstimatedMinutes(int minutes)   { this.estimatedMinutes = minutes; }
    public void setStatus(Status status)           { this.status = status; }

    // ----- helper methods -----
    public boolean isCompleted() { return status == Status.COMPLETED; }

    /** Overdue = still pending and the deadline is before today. */
    public boolean isOverdue() {
        return status == Status.PENDING && deadline.isBefore(LocalDate.now());
    }
}
