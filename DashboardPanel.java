import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

/** Dashboard: everything on this screen is calculated from the real tasks and study sessions. */
public class DashboardPanel extends ModulePanel {

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd MMM");

    private final TaskManager manager;
    private final JPanel content = new JPanel(new GridBagLayout());

    public DashboardPanel(TaskManager manager) {
        super("Dashboard", "Your academic workload at a glance");
        this.manager = manager;

        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        add(content, BorderLayout.CENTER);

        // rebuild every time the Dashboard is opened, so it always shows fresh numbers
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { rebuild(); }
        });
        rebuild();
    }

    private void rebuild() {
        content.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;
        c.gridy = 0; c.weighty = 0;   content.add(buildStatRow(), c);
        c.gridy = 1; c.weighty = 0.5; content.add(buildChartRow(), c);
        c.gridy = 2; c.weighty = 0.5; content.add(buildBottomRow(), c);
        content.revalidate();
        content.repaint();
    }

    private JPanel row(JComponent... items) {
        JPanel p = new JPanel(new GridLayout(1, items.length, 8, 0));
        p.setOpaque(false);
        for (JComponent item : items) p.add(item);
        return p;
    }

    // ================= Row 1: statistic cards =================
    private JPanel buildStatRow() {
        ArrayList<Task> all = manager.getAllTasks();
        LocalDate today = LocalDate.now();
        int pending = 0, completed = 0, dueToday = 0, overdue = 0;

        for (Task t : all) {                                   // LOOP + conditionals
            if (t.isCompleted()) {
                completed++;
            } else {
                pending++;
                if (t.getDeadline().equals(today)) dueToday++;
                if (t.isOverdue()) overdue++;
            }
        }
        int percent = all.isEmpty() ? 0 : completed * 100 / all.size();   // calculation
        int minutes = manager.getTotalStudyMinutes();

        return row(
            new StatCard("Pending Tasks", String.valueOf(pending), dueToday + " due today",
                    Theme.ACCENT, StatCard.Icon.LIST),
            new StatCard("Completed", percent + "%", completed + " of " + all.size() + " tasks done",
                    Theme.ACCENT_TEAL, StatCard.Icon.CHECK),
            new StatCard("Study Time", String.format("%.1f h", minutes / 60.0),
                    manager.getSessions().size() + " sessions recorded",
                    Theme.ACCENT_LIME, StatCard.Icon.CLOCK),
            new StatCard("Overdue", String.valueOf(overdue),
                    overdue == 0 ? "All clear" : "Needs attention",
                    Theme.DANGER, StatCard.Icon.ALERT)
        );
    }

    // ================= Row 2: charts =================
    private JPanel buildChartRow() {
        LocalDate today = LocalDate.now();
        ArrayList<TaskManager.StudySession> sessions = manager.getSessions();
        ArrayList<Task> all = manager.getAllTasks();

        // chart 1: study hours for each of the last 7 days
        String[] studyLabels = new String[7];
        double[] studyHours = new double[7];
        for (int i = 0; i < 7; i++) {
            LocalDate day = today.minusDays(6 - i);
            studyLabels[i] = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            int mins = 0;
            for (TaskManager.StudySession s : sessions) {
                if (s.date.equals(day)) mins += s.minutes;
            }
            studyHours[i] = mins / 60.0;
        }

        // chart 2: pending tasks by priority
        double high = 0, medium = 0, low = 0;
        for (Task t : all) {
            if (t.isCompleted()) continue;
            if (t.getPriority() == Priority.HIGH) high++;
            else if (t.getPriority() == Priority.MEDIUM) medium++;
            else low++;
        }

        // chart 3: pending tasks due on each of the next 7 days
        String[] dueLabels = new String[7];
        double[] dueCounts = new double[7];
        for (int i = 0; i < 7; i++) {
            LocalDate day = today.plusDays(i);
            dueLabels[i] = String.valueOf(day.getDayOfMonth());
            for (Task t : all) {
                if (!t.isCompleted() && t.getDeadline().equals(day)) dueCounts[i]++;
            }
        }

        return row(
            new ChartCard("Weekly Study Time", "Hours studied per day", "Last 7 days",
                    Theme.ACCENT, ChartCard.Type.LINE, studyLabels, studyHours),
            new ChartCard("Pending by Priority", "Unfinished tasks", "Updated just now",
                    Theme.ACCENT_TEAL, ChartCard.Type.BAR,
                    new String[]{"High", "Medium", "Low"}, new double[]{high, medium, low}),
            new ChartCard("Deadline Load", "Pending tasks due per day", "Next 7 days (day of month)",
                    Theme.ACCENT_DARK, ChartCard.Type.LINE, dueLabels, dueCounts)
        );
    }

    // ================= Row 3: today's tasks + upcoming deadlines =================
    private JPanel buildBottomRow() {
        ArrayList<Task> pending = new ArrayList<>();
        for (Task t : manager.getAllTasks()) {
            if (!t.isCompleted()) pending.add(t);
        }
        pending.sort(Comparator.comparing(Task::getDeadline));

        return row(
            new HeaderCard("Today's Tasks", "Due today or overdue - tick to complete",
                    Theme.ACCENT_TEAL, buildTodayList(pending)),
            new HeaderCard("Upcoming Deadlines", "Closest deadlines first",
                    Theme.ACCENT, buildDeadlineTable(pending))
        );
    }

    private JComponent buildTodayList(ArrayList<Task> pending) {
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        LocalDate today = LocalDate.now();
        int shown = 0;

        for (Task t : pending) {
            if (t.getDeadline().isAfter(today) || shown >= 5) continue;
            JCheckBox box = new JCheckBox(t.getTitle() + (t.isOverdue() ? "  (overdue)" : ""));
            box.setFont(Theme.BODY);
            box.setForeground(t.isOverdue() ? Theme.DANGER : Theme.TEXT_DARK);
            box.setOpaque(false);
            box.setFocusPainted(false);
            box.setAlignmentX(Component.LEFT_ALIGNMENT);
            box.addActionListener(e -> {                 // EVENT: ticking completes the task
                manager.markCompleted(t.getId());
                rebuild();
            });
            list.add(box);
            list.add(Box.createVerticalStrut(6));
            shown++;
        }
        if (shown == 0) {
            JLabel none = new JLabel("Nothing due today - enjoy your day!");
            none.setFont(Theme.BODY);
            none.setForeground(Theme.TEXT_MUTED);
            list.add(none);
        }
        return list;
    }

    private JComponent buildDeadlineTable(ArrayList<Task> pending) {
        String[] cols = {"Task", "Subject", "Deadline", "Priority"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < pending.size() && i < 5; i++) {
            Task t = pending.get(i);
            model.addRow(new Object[]{t.getTitle(), t.getSubject(),
                    t.getDeadline().format(SHORT_DATE), t.getPriority()});
        }

        JTable table = new JTable(model);
        table.setFont(Theme.BODY);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(Theme.ACCENT_SOFT);
        table.setSelectionForeground(Theme.TEXT_DARK);
        table.getColumnModel().getColumn(3).setCellRenderer(new PriorityRenderer());

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Color.WHITE);
        header.setForeground(Theme.ACCENT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    /** Colours the Priority cell: High = red, Medium = orange, Low = green. */
    private static class PriorityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean selected, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            setFont(getFont().deriveFont(Font.BOLD));
            String s = String.valueOf(value);
            if (s.equals("High"))        setForeground(Theme.HIGH);
            else if (s.equals("Medium")) setForeground(Theme.MEDIUM);
            else                         setForeground(Theme.LOW);
            return this;
        }
    }
}