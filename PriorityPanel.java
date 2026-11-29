import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * Smart Priority screen.
 * Contains BOTH the scoring algorithm (calculateScore) and the screen that shows it,
 * so we don't need a separate PriorityCalculator file.
 *
 * Score = Deadline urgency + Importance + Duration   (rule-based, no AI)
 */
public class PriorityPanel extends ModulePanel {

    private static final int MAX_SCORE = 90;   // 60 (overdue) + 20 (high) + 10 (long task)
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final TaskManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public PriorityPanel(TaskManager manager) {
        super("Smart Priority", "Pending tasks ranked by urgency score - do the top one first");
        this.manager = manager;

        String[] cols = {"Rank", "Task", "Subject", "Deadline", "Due", "Priority", "Duration", "Score"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(Theme.ACCENT_SOFT);
        table.setDefaultRenderer(Object.class, new RowRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(7).setPreferredWidth(140);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Color.WHITE);
        header.setForeground(Theme.ACCENT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Color.WHITE);

        JLabel legend = new JLabel("<html><b>Score = Deadline + Importance + Duration</b><br>"
                + "Deadline: overdue 60, today 50, tomorrow 40, 2-3 days 30, 4-7 days 20, later 10 &nbsp;|&nbsp; "
                + "Importance: High 20, Medium 10, Low 5 &nbsp;|&nbsp; "
                + "Duration: 3h+ 10, 1-3h 5, under 1h 2</html>");
        legend.setFont(Theme.SMALL);
        legend.setForeground(Theme.TEXT_MUTED);

        JPanel card = new JPanel(new BorderLayout(0, 14)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                CardPainter.paintCard(g2, getWidth(), getHeight(), 2);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 24, 28));
        card.add(scroll, BorderLayout.CENTER);
        card.add(legend, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        // Tasks may have changed on another screen, so reload every time this screen is shown
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { refresh(); }
        });
        refresh();
    }

    // ================= THE ALGORITHM =================
    /** Calculates the priority score of one task: S = D + P + T. */
    public static int calculateScore(Task task) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), task.getDeadline());

        int d;                                    // D = deadline urgency
        if (days < 0)       d = 60;
        else if (days == 0) d = 50;
        else if (days == 1) d = 40;
        else if (days <= 3) d = 30;
        else if (days <= 7) d = 20;
        else                d = 10;

        int p;                                    // P = importance chosen by the student
        switch (task.getPriority()) {
            case HIGH:   p = 20; break;
            case MEDIUM: p = 10; break;
            default:     p = 5;
        }

        int minutes = task.getEstimatedMinutes(); // T = how long the task takes
        int t;
        if (minutes >= 180)     t = 10;
        else if (minutes >= 60) t = 5;
        else                    t = 2;

        return d + p + t;
    }

    // ================= Loading the table =================
    private void refresh() {
        ArrayList<Task> pending = new ArrayList<>();
        for (Task task : manager.getAllTasks()) {
            if (!task.isCompleted()) pending.add(task);
        }

        // COMPARATOR: highest score first; if equal, earlier deadline first
        pending.sort(Comparator.comparingInt((Task x) -> calculateScore(x)).reversed()
                .thenComparing(Task::getDeadline));

        tableModel.setRowCount(0);
        int rank = 1;
        for (Task task : pending) {
            tableModel.addRow(new Object[]{
                    rank++, task.getTitle(), task.getSubject(),
                    task.getDeadline().format(DATE_FMT), dueText(task),
                    task.getPriority(), formatDuration(task.getEstimatedMinutes()),
                    calculateScore(task)
            });
        }
    }

    private String dueText(Task task) {
        long days = ChronoUnit.DAYS.between(LocalDate.now(), task.getDeadline());
        if (days < 0)  return "Overdue by " + (-days) + (days == -1 ? " day" : " days");
        if (days == 0) return "Due today";
        if (days == 1) return "Due tomorrow";
        return "In " + days + " days";
    }

    private String formatDuration(int minutes) {
        int h = minutes / 60, m = minutes % 60;
        if (h == 0) return m + "m";
        if (m == 0) return h + "h";
        return h + "h " + m + "m";
    }

    // ================= Cell drawing =================
    /** Normal cells get padding + colours; the Score column is drawn as a coloured bar. */
    private class RowRenderer extends DefaultTableCellRenderer {
        private final JProgressBar bar = new JProgressBar(0, MAX_SCORE);

        RowRenderer() {
            bar.setStringPainted(true);
            bar.setBorder(BorderFactory.createEmptyBorder(9, 6, 9, 10));
            bar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean selected, boolean focus, int row, int col) {
            if (col == 7) {                                   // Score column
                int score = (Integer) value;
                bar.setValue(score);
                bar.setString(String.valueOf(score));
                bar.setForeground(score >= 70 ? Theme.HIGH : score >= 45 ? Theme.MEDIUM : Theme.LOW);
                bar.setBackground(selected ? Theme.ACCENT_SOFT : Color.WHITE);
                return bar;
            }

            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(Theme.BODY);
            setForeground(Theme.TEXT_DARK);

            String text = String.valueOf(value);
            if (col == 4 && text.startsWith("Overdue")) {
                setForeground(Theme.DANGER);
                setFont(Theme.BODY.deriveFont(Font.BOLD));
            } else if (col == 4 && text.equals("Due today")) {
                setForeground(Theme.MEDIUM);
                setFont(Theme.BODY.deriveFont(Font.BOLD));
            } else if (col == 5) {
                setForeground(text.equals("High") ? Theme.HIGH : text.equals("Medium") ? Theme.MEDIUM : Theme.LOW);
                setFont(Theme.BODY.deriveFont(Font.BOLD));
            } else if (col == 0) {
                setFont(Theme.BODY.deriveFont(Font.BOLD));
            }
            return this;
        }
    }
}