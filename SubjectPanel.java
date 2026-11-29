import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;

/**
 * Subjects screen. LEFT: the user adds / renames / removes their own subjects.
 * RIGHT: automatic analysis of every subject (tasks, overdue, study time, completion).
 */
public class SubjectPanel extends ModulePanel {

    private final TaskManager manager;
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> subjectList = new JList<>(listModel);
    private final JTextField nameField = new JTextField();
    private final DefaultTableModel tableModel;
    private final JLabel insights = new JLabel();

    public SubjectPanel(TaskManager manager) {
        super("Subjects", "Add your subjects, then see how each one is going");
        this.manager = manager;

        // ---------- LEFT CARD: manage subjects ----------
        JLabel leftTitle = new JLabel("My Subjects");
        leftTitle.setFont(Theme.CARD_TITLE);

        subjectList.setFont(Theme.BODY);
        subjectList.setFixedCellHeight(34);
        subjectList.setSelectionBackground(Theme.ACCENT_SOFT);
        subjectList.setSelectionForeground(Theme.TEXT_DARK);
        subjectList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                JLabel label = (JLabel) super.getListCellRendererComponent(l, v, i, sel, false);
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return label;
            }
        });
        JScrollPane listScroll = new JScrollPane(subjectList);
        listScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));

        ActionButton add = new ActionButton("+ Add Subject", Theme.ACCENT);
        ActionButton rename = new ActionButton("Rename", Theme.ACCENT_TEAL);
        ActionButton remove = new ActionButton("Remove", Theme.DANGER);
        add.addActionListener(e -> addSubject());
        nameField.addActionListener(e -> addSubject());       // pressing Enter also adds
        rename.addActionListener(e -> renameSubject());
        remove.addActionListener(e -> removeSubject());

        JLabel hint = new JLabel("New subject name:");
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.TEXT_MUTED);
        nameField.setFont(Theme.BODY);

        JPanel controls = new JPanel(new GridLayout(0, 1, 0, 8));
        controls.setOpaque(false);
        controls.add(hint);
        controls.add(nameField);
        controls.add(add);
        controls.add(rename);
        controls.add(remove);

        JPanel left = CardPainter.card(new BorderLayout(0, 12));
        left.setPreferredSize(new Dimension(290, 0));
        left.add(leftTitle, BorderLayout.NORTH);
        left.add(listScroll, BorderLayout.CENTER);
        left.add(controls, BorderLayout.SOUTH);

        // ---------- RIGHT CARD: analysis ----------
        JLabel rightTitle = new JLabel("Subject Analysis");
        rightTitle.setFont(Theme.CARD_TITLE);

        String[] cols = {"Subject", "Tasks", "Done", "Pending", "Overdue", "Study Time", "Completion"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(Theme.ACCENT_SOFT);
        table.setDefaultRenderer(Object.class, new AnalysisRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Color.WHITE);
        header.setForeground(Theme.ACCENT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        tableScroll.getViewport().setBackground(Color.WHITE);

        insights.setFont(Theme.BODY);
        insights.setForeground(Theme.TEXT_DARK);
        insights.setVerticalAlignment(SwingConstants.TOP);
        insights.setPreferredSize(new Dimension(10, 110));

        JPanel right = CardPainter.card(new BorderLayout(0, 12));
        right.add(rightTitle, BorderLayout.NORTH);
        right.add(tableScroll, BorderLayout.CENTER);
        right.add(insights, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout(8, 0));
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        wrapper.add(left, BorderLayout.WEST);
        wrapper.add(right, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { refresh(); }
        });
        refresh();
    }

    // ================= Actions =================
    private void addSubject() {
        String name = nameField.getText().trim();
        if (manager.addSubject(name)) {
            nameField.setText("");
            refresh();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Type a new subject name. It cannot be empty or a duplicate.",
                    "Cannot add subject", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void renameSubject() {
        String selected = subjectList.getSelectedValue();
        if (selected == null) { pickFirst(); return; }
        String newName = JOptionPane.showInputDialog(this, "New name for \"" + selected + "\":", selected);
        if (newName == null) return;                         // cancelled
        if (manager.renameSubject(selected, newName)) {
            refresh();
        } else {
            JOptionPane.showMessageDialog(this, "That name is empty or already used.",
                    "Cannot rename", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void removeSubject() {
        String selected = subjectList.getSelectedValue();
        if (selected == null) { pickFirst(); return; }
        int choice = JOptionPane.showConfirmDialog(this, "Remove subject \"" + selected + "\"?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        if (manager.removeSubject(selected)) {
            refresh();
        } else {
            JOptionPane.showMessageDialog(this,
                    "\"" + selected + "\" still has tasks. Delete or change those tasks first.",
                    "Cannot remove", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void pickFirst() {
        JOptionPane.showMessageDialog(this, "Please select a subject in the list first.",
                "No subject selected", JOptionPane.INFORMATION_MESSAGE);
    }

    // ================= Analysis =================
    private void refresh() {
        ArrayList<String> subjects = manager.getSubjects();
        ArrayList<Task> tasks = manager.getAllTasks();
        ArrayList<TaskManager.StudySession> sessions = manager.getSessions();

        listModel.clear();
        for (String s : subjects) listModel.addElement(s);
        tableModel.setRowCount(0);

        String mostPending = null, mostStudied = null;
        int maxPending = 0, maxMinutes = 0;
        ArrayList<String> overdueSubjects = new ArrayList<>();
        ArrayList<String> notStudied = new ArrayList<>();

        for (String s : subjects) {                                   // LOOP: one row per subject
            int total = 0, done = 0, pending = 0, overdue = 0, minutes = 0;
            for (Task t : tasks) {
                if (!t.getSubject().equals(s)) continue;
                total++;
                if (t.isCompleted()) done++;
                else {
                    pending++;
                    if (t.isOverdue()) overdue++;
                }
            }
            for (TaskManager.StudySession ss : sessions) {
                if (ss.subject.equals(s)) minutes += ss.minutes;
            }
            int percent = total == 0 ? 0 : done * 100 / total;
            tableModel.addRow(new Object[]{s, total, done, pending, overdue, formatTime(minutes), percent});

            if (pending > maxPending) { maxPending = pending; mostPending = s; }
            if (minutes > maxMinutes) { maxMinutes = minutes; mostStudied = s; }
            if (overdue > 0) overdueSubjects.add(s + " (" + overdue + ")");
            if (pending > 0 && minutes == 0) notStudied.add(s);
        }

        // ----- build the "insights" text -----
        StringBuilder sb = new StringBuilder("<html><b>Insights</b><br>");
        if (subjects.isEmpty()) {
            sb.append("Add your first subject on the left to start tracking your progress.");
        } else if (tasks.isEmpty()) {
            sb.append("No tasks yet. Add tasks on My Tasks and pick one of your subjects.");
        } else {
            if (mostPending != null)
                sb.append("&bull; Most pending work: <b>").append(mostPending).append("</b> (")
                  .append(maxPending).append(" tasks)<br>");
            if (mostStudied != null)
                sb.append("&bull; Most studied: <b>").append(mostStudied).append("</b> (")
                  .append(formatTime(maxMinutes)).append(")<br>");
            else
                sb.append("&bull; No study sessions yet - try the Study Timer.<br>");
            if (!overdueSubjects.isEmpty())
                sb.append("&bull; <font color='#e53935'>Overdue tasks in: ")
                  .append(String.join(", ", overdueSubjects)).append("</font><br>");
            if (!notStudied.isEmpty() && mostStudied != null)
                sb.append("&bull; Not studied yet but has pending tasks: ")
                  .append(String.join(", ", notStudied));
        }
        sb.append("</html>");
        insights.setText(sb.toString());
    }

    private String formatTime(int minutes) {
        if (minutes == 0) return "0m";
        int h = minutes / 60, m = minutes % 60;
        if (h == 0) return m + "m";
        return m == 0 ? h + "h" : h + "h " + m + "m";
    }

    // ================= Cell drawing =================
    private class AnalysisRenderer extends DefaultTableCellRenderer {
        private final JProgressBar bar = new JProgressBar(0, 100);

        AnalysisRenderer() {
            bar.setStringPainted(true);
            bar.setBorder(BorderFactory.createEmptyBorder(10, 6, 10, 10));
            bar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean selected, boolean focus, int row, int col) {
            if (col == 6) {                                        // completion bar
                int percent = (Integer) value;
                bar.setValue(percent);
                bar.setString(percent + "%");
                bar.setForeground(percent >= 70 ? Theme.LOW : percent >= 40 ? Theme.MEDIUM : Theme.HIGH);
                bar.setBackground(selected ? Theme.ACCENT_SOFT : Color.WHITE);
                return bar;
            }
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(col == 0 ? Theme.BODY.deriveFont(Font.BOLD) : Theme.BODY);
            setForeground(Theme.TEXT_DARK);
            if (col == 4 && !String.valueOf(value).equals("0")) {   // overdue count in red
                setForeground(Theme.DANGER);
                setFont(Theme.BODY.deriveFont(Font.BOLD));
            }
            return this;
        }
    }
}