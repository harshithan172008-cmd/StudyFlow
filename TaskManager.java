import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Holds all tasks in an ArrayList and does the CRUD work:
 * Create, Read, Update, Delete (+ search, filter, sort).
 * No GUI code in here - that is what makes it "backend".
 */
public class TaskManager {
    private final ArrayList<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    // ----- CREATE -----
    public Task addTask(Task task) {
        task.setId(nextId++);
        tasks.add(task);
        save();
        return task;
    }

    // ----- READ -----
    public ArrayList<Task> getAllTasks() {
        return new ArrayList<>(tasks);   // a copy, so outside code can't break our list
    }

    /** Returns tasks matching the search text and filters. null = "don't filter on this". */
    public ArrayList<Task> getFiltered(String query, String subject, Status status,
                                       Priority priority, boolean sortByDeadline) {
        ArrayList<Task> result = new ArrayList<>();
        String q = query == null ? "" : query.toLowerCase();

        for (Task t : tasks) {                                   // LOOP + conditionals
            if (!t.getTitle().toLowerCase().contains(q)) continue;
            if (subject != null && !t.getSubject().equals(subject)) continue;
            if (status != null && t.getStatus() != status) continue;
            if (priority != null && t.getPriority() != priority) continue;
            result.add(t);
        }

        if (sortByDeadline) {                                    // COMPARATOR: custom ordering
            result.sort(Comparator.comparing(Task::getDeadline));
        }
        return result;
    }

    // ================= SUBJECTS (created by the user) =================
    private final ArrayList<String> subjectList = new ArrayList<>();

    /** Adds a subject. Returns false if the name is empty or already exists. */
    public boolean addSubject(String name) {
        if (name == null || name.trim().isEmpty()) return false;
        name = name.trim();
        for (String s : subjectList) {
            if (s.equalsIgnoreCase(name)) return false;
        }
        subjectList.add(name);
        save();
        return true;
    }

    /** Renames a subject and updates every task and session that used the old name. */
    public boolean renameSubject(String oldName, String newName) {
        if (newName == null || newName.trim().isEmpty()) return false;
        newName = newName.trim();
        for (String s : subjectList) {
            if (s.equalsIgnoreCase(newName) && !s.equals(oldName)) return false;
        }
        int index = subjectList.indexOf(oldName);
        if (index < 0) return false;
        subjectList.set(index, newName);
        for (Task t : tasks) {
            if (t.getSubject().equals(oldName)) t.setSubject(newName);
        }
        for (StudySession s : sessions) {
            if (s.subject.equals(oldName)) s.subject = newName;
        }
        save();
        return true;
    }

    /** Removes a subject only if no task uses it. */
    public boolean removeSubject(String name) {
        for (Task t : tasks) {
            if (t.getSubject().equals(name)) return false;
        }
        boolean removed = subjectList.remove(name);
        if (removed) save();
        return removed;
    }

    /** All subjects, A-Z. */
    public ArrayList<String> getSubjects() {
        ArrayList<String> copy = new ArrayList<>(subjectList);
        Collections.sort(copy);
        return copy;
    }

    // ----- UPDATE -----
    public void updateTask(Task updated) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == updated.getId()) {
                tasks.set(i, updated);
                save();
                return;
            }
        }
    }

    public void markCompleted(int id) {
        for (Task t : tasks) {
            if (t.getId() == id) t.setStatus(Status.COMPLETED);
        }
        save();
    }

    // ----- DELETE -----
    public void deleteTask(int id) {
        tasks.removeIf(t -> t.getId() == id);
        save();
    }

    /** A few example tasks so the app isn't empty. We'll remove this when file saving is added. */
    public void addSampleTasks() {
        LocalDate today = LocalDate.now();
        addSubject("DSA");
        addSubject("Chemistry");
        addSubject("Java");
        addSubject("Mathematics");
        addTask(new Task("DSA Assignment", "DSA", "Linked list problems", TaskType.ASSIGNMENT,
                today, Priority.HIGH, 180, Status.PENDING));
        addTask(new Task("Chemistry Revision", "Chemistry", "Organic reactions", TaskType.REVISION,
                today.plusDays(1), Priority.MEDIUM, 120, Status.PENDING));
        addTask(new Task("Java Lab", "Java", "Swing lab record", TaskType.PROJECT,
                today.plusDays(2), Priority.HIGH, 90, Status.COMPLETED));
        addTask(new Task("Java Practice", "Java", "Collections practice", TaskType.REVISION,
                today.plusDays(5), Priority.LOW, 30, Status.PENDING));
    }

    // ================= STUDY SESSIONS (used by the Study Timer) =================
    /** One finished study session. A nested class, so it needs no file of its own. */
    public static class StudySession {
        public final String taskTitle;
        public String subject;
        public final LocalDate date;
        public final int minutes;
        public StudySession(String taskTitle, String subject, LocalDate date, int minutes) {
            this.taskTitle = taskTitle;
            this.subject = subject;
            this.date = date;
            this.minutes = minutes;
        }
    }

    private final ArrayList<StudySession> sessions = new ArrayList<>();

    public void addSession(String taskTitle, String subject, int minutes) {
        sessions.add(new StudySession(taskTitle, subject, LocalDate.now(), minutes));
        save();
    }

    public ArrayList<StudySession> getSessions() { return new ArrayList<>(sessions); }

    public int getTotalStudyMinutes() {
        int total = 0;
        for (StudySession s : sessions) total += s.minutes;
        return total;
    }

    // ================= SAVING & LOADING (FILE HANDLING) =================
    // Data is stored as plain text, one record per line, fields separated by TAB.
    // File location: <your user folder>/.studyflow/data.txt
    private static final Path DATA_FILE = Paths.get(System.getProperty("user.home"), ".studyflow", "data.txt");

    /** Writes subjects, tasks and sessions to the file. Called automatically after every change. */
    private void save() {
        try {
            Files.createDirectories(DATA_FILE.getParent());
            ArrayList<String> lines = new ArrayList<>();
            for (String s : subjectList) {
                lines.add("SUBJECT\t" + escape(s));
            }
            for (Task t : tasks) {
                lines.add(String.join("\t", "TASK", String.valueOf(t.getId()),
                        escape(t.getTitle()), escape(t.getSubject()), escape(t.getDescription()),
                        t.getType().name(), t.getDeadline().toString(), t.getPriority().name(),
                        String.valueOf(t.getEstimatedMinutes()), t.getStatus().name()));
            }
            for (StudySession s : sessions) {
                lines.add(String.join("\t", "SESSION", escape(s.taskTitle), escape(s.subject),
                        s.date.toString(), String.valueOf(s.minutes)));
            }
            lines.add("NEXTID\t" + nextId);
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {                         // EXCEPTION HANDLING
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    /** Reads the file. Returns false if there is no saved data yet (first run). */
    public boolean load() {
        if (!Files.exists(DATA_FILE)) return false;
        try {
            for (String line : Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8)) {
                String[] p = line.split("\t", -1);
                try {
                    switch (p[0]) {
                        case "SUBJECT":
                            subjectList.add(unescape(p[1]));
                            break;
                        case "TASK": {
                            Task t = new Task(unescape(p[2]), unescape(p[3]), unescape(p[4]),
                                    TaskType.valueOf(p[5]), LocalDate.parse(p[6]),
                                    Priority.valueOf(p[7]), Integer.parseInt(p[8]), Status.valueOf(p[9]));
                            t.setId(Integer.parseInt(p[1]));
                            tasks.add(t);
                            break;
                        }
                        case "SESSION":
                            sessions.add(new StudySession(unescape(p[1]), unescape(p[2]),
                                    LocalDate.parse(p[3]), Integer.parseInt(p[4])));
                            break;
                        case "NEXTID":
                            nextId = Integer.parseInt(p[1]);
                            break;
                        default:
                            break;
                    }
                } catch (RuntimeException e) {             // a damaged line should not crash the app
                    System.out.println("Skipped a damaged line in the data file.");
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Could not load data: " + e.getMessage());
            return false;
        }
    }

    /** Makes text safe to store on one line (tabs and new lines are escaped). */
    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n").replace("\r", "");
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                sb.append(next == 't' ? '\t' : next == 'n' ? '\n' : next);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}