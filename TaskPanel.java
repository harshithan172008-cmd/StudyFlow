import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/** My Tasks screen: search, filter, sort, table and Add / Edit / Complete / Delete buttons. */
public class TaskPanel extends ModulePanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final TaskManager manager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private ArrayList<Task> currentList = new ArrayList<>();   // same order as the table rows

    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> subjectBox = new JComboBox<>();
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"All Status", "Pending", "Completed"});
    private final JComboBox<String> priorityBox =
            new JComboBox<>(new String[]{"All Priority", "High", "Medium", "Low"});
    private final JCheckBox sortBox = new JCheckBox("Sort by deadline");
    private final JLabel countLabel = new JLabel();
    private boolean updating = false;   // stops filters firing while we rebuild the subject list

    public TaskPanel(TaskManager manager) {
        super("My Tasks", "Add, edit and manage assignments, revisions and exams");
        this.manager = manager;

        // ----- table -----
        String[] cols = {"Title", "Subject", "Type", "Deadline", "Priority", "Duration", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(Theme.ACCENT_SOFT);
        table.setDefaultRenderer(Object.class, new TaskCellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(220);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setBackground(Color.WHITE);
        header.setForeground(Theme.ACCENT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Color.WHITE);

        // ----- white card holding everything -----
        JPanel card = new JPanel(new BorderLayout(0, 14)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                CardPainter.paintCard(g2, getWidth(), getHeight(), 2);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(18, 22, 24, 28));
        card.add(buildToolbar(), BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(buildButtons(), BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        // ----- EVENT HANDLING: any change in search/filters reloads the table -----
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { refresh(); }
            public void removeUpdate(DocumentEvent e)  { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        subjectBox.addActionListener(e -> refresh());
        statusBox.addActionListener(e -> refresh());
        priorityBox.addActionListener(e -> refresh());
        sortBox.addActionListener(e -> refresh());

        refreshSubjects();
    }

    // ================= UI builders =================
    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        JLabel search = new JLabel("Search:");
        search.setFont(Theme.BODY);
        sortBox.setOpaque(false);
        sortBox.setFont(Theme.BODY);
        bar.add(search);
        bar.add(searchField);
        bar.add(subjectBox);
        bar.add(statusBox);
        bar.add(priorityBox);
        bar.add(sortBox);
        return bar;
    }

    private JPanel buildButtons() {
        ActionButton add = new ActionButton("+ Add Task", Theme.ACCENT);
        ActionButton edit = new ActionButton("Edit", Theme.ACCENT_TEAL);
        ActionButton done = new ActionButton("Mark Completed", Theme.ACCENT_DARK);
        ActionButton delete = new ActionButton("Delete", Theme.DANGER);

        add.addActionListener(e -> addTask());
        edit.addActionListener(e -> editTask());
        done.addActionListener(e -> completeTask());
        delete.addActionListener(e -> deleteTask());

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(add);
        left.add(edit);
        left.add(done);
        left.add(delete);

        countLabel.setFont(Theme.SMALL);
        countLabel.setForeground(Theme.TEXT_MUTED);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(left, BorderLayout.WEST);
        bar.add(countLabel, BorderLayout.EAST);
        return bar;
    }

    // ================= Actions =================
    private void addTask() {
        if (manager.getSubjects().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add a subject first on the Subjects page.",
                    "No subjects yet", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        TaskDialog dialog = new TaskDialog(SwingUtilities.getWindowAncestor(this), null, manager.getSubjects());
        Task t = dialog.showDialog();
        if (t != null) {
            manager.addTask(t);
            refreshSubjects();
        }
    }

    private void editTask() {
        Task selected = getSelectedTask();
        if (selected == null) return;
        TaskDialog dialog = new TaskDialog(SwingUtilities.getWindowAncestor(this), selected, manager.getSubjects());
        Task updated = dialog.showDialog();
        if (updated != null) {
            manager.updateTask(updated);
            refreshSubjects();
        }
    }

    private void completeTask() {
        Task selected = getSelectedTask();
        if (selected == null) return;
        manager.markCompleted(selected.getId());
        refresh();
    }

    private void deleteTask() {
        Task selected = getSelectedTask();
        if (selected == null) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + selected.getTitle() + "\"?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            manager.deleteTask(selected.getId());
            refreshSubjects();
        }
    }

    /** Returns the task for the selected row, or shows a message and returns null. */
    private Task getSelectedTask() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a task in the table first.",
                    "No task selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return currentList.get(row);
    }

    // ================= Refreshing the table =================
    /** Rebuilds the subject filter list (new subjects may have appeared), then the table. */
    private void refreshSubjects() {
        updating = true;
        Object selected = subjectBox.getSelectedItem();
        subjectBox.removeAllItems();
        subjectBox.addItem("All Subjects");
        for (String s : manager.getSubjects()) subjectBox.addItem(s);
        if (selected != null) subjectBox.setSelectedItem(selected);
        updating = false;
        refresh();
    }

    /** Reads the search box + filters, asks TaskManager for matching tasks, fills the table. */
    private void refresh() {
        if (updating) return;

        Object sub = subjectBox.getSelectedItem();
        String subject = (sub == null || sub.equals("All Subjects")) ? null : sub.toString();

        Status status = null;
        for (Status s : Status.values()) {
            if (s.toString().equals(statusBox.getSelectedItem())) status = s;
        }
        Priority priority = null;
        for (Priority p : Priority.values()) {
            if (p.toString().equals(priorityBox.getSelectedItem())) priority = p;
        }

        currentList = manager.getFiltered(searchField.getText().trim(), subject,
                status, priority, sortBox.isSelected());

        tableModel.setRowCount(0);
        for (Task t : currentList) {
            tableModel.addRow(new Object[]{
                    t.getTitle(), t.getSubject(), t.getType(),
                    t.getDeadline().format(DATE_FMT), t.getPriority(),
                    formatDuration(t.getEstimatedMinutes()), t.getStatus()
            });
        }
        countLabel.setText("Showing " + currentList.size() + " of "
                + manager.getAllTasks().size() + " tasks");
    }

    private String formatDuration(int minutes) {
        int h = minutes / 60, m = minutes % 60;
        if (h == 0) return m + "m";
        if (m == 0) return h + "h";
        return h + "h " + m + "m";
    }

    // ================= Cell colouring =================
    /** Colours overdue deadlines red, priorities red/orange/green, status orange/green. */
    private class TaskCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value,
                boolean selected, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(Theme.BODY);
            setForeground(Theme.TEXT_DARK);

            if (row < currentList.size()) {
                Task task = currentList.get(row);
                if (col == 3 && task.isOverdue()) {
                    setForeground(Theme.DANGER);
                    setFont(Theme.BODY.deriveFont(Font.BOLD));
                } else if (col == 4) {
                    setForeground(priorityColor(task.getPriority()));
                    setFont(Theme.BODY.deriveFont(Font.BOLD));
                } else if (col == 6) {
                    setForeground(task.isCompleted() ? Theme.LOW : Theme.MEDIUM);
                    setFont(Theme.BODY.deriveFont(Font.BOLD));
                }
            }
            return this;
        }

        private Color priorityColor(Priority p) {
            switch (p) {
                case HIGH:   return Theme.HIGH;
                case MEDIUM: return Theme.MEDIUM;
                default:     return Theme.LOW;
            }
        }
    }
}