import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Pop-up form used for both "Add Task" and "Edit Task". */
public class TaskDialog extends JDialog {
    private final JTextField titleField = new JTextField(22);
    private final JComboBox<String> subjectBox = new JComboBox<>();
    private final JTextArea descArea = new JTextArea(3, 22);
    private final JComboBox<TaskType> typeBox = new JComboBox<>(TaskType.values());
    private final JTextField dateField = new JTextField(10);
    private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
    private final JSpinner durationSpinner = new JSpinner(new SpinnerNumberModel(60, 5, 1000, 5));
    private final JComboBox<Status> statusBox = new JComboBox<>(Status.values());

    private final Task existing;   // null when adding a new task
    private Task result = null;     // stays null if the user cancels

    public TaskDialog(Window owner, Task existing, List<String> subjects) {
        super(owner, existing == null ? "Add Task" : "Edit Task", Dialog.ModalityType.APPLICATION_MODAL);
        this.existing = existing;

        subjectBox.setEditable(false);                // subjects are managed on the Subjects page
        for (String s : subjects) subjectBox.addItem(s);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        if (existing != null) {                       // EDIT mode: fill the form
            titleField.setText(existing.getTitle());
            subjectBox.setSelectedItem(existing.getSubject());
            descArea.setText(existing.getDescription());
            typeBox.setSelectedItem(existing.getType());
            dateField.setText(existing.getDeadline().toString());
            priorityBox.setSelectedItem(existing.getPriority());
            durationSpinner.setValue(existing.getEstimatedMinutes());
            statusBox.setSelectedItem(existing.getStatus());
        } else {                                      // ADD mode: default deadline = tomorrow
            dateField.setText(LocalDate.now().plusDays(1).toString());
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        addRow(form, 0, "Title", titleField);
        addRow(form, 1, "Subject", subjectBox);
        addRow(form, 2, "Description", new JScrollPane(descArea));
        addRow(form, 3, "Type", typeBox);
        addRow(form, 4, "Deadline (yyyy-MM-dd)", dateField);
        addRow(form, 5, "Priority", priorityBox);
        addRow(form, 6, "Duration (minutes)", durationSpinner);
        addRow(form, 7, "Status", statusBox);

        ActionButton save = new ActionButton("Save", Theme.ACCENT);
        ActionButton cancel = new ActionButton("Cancel", new Color(150, 160, 170));
        save.addActionListener(e -> onSave());
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttons.setBackground(Color.WHITE);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 14, 10, 14));
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getContentPane().setBackground(Color.WHITE);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel p, int row, String label, JComponent comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.gridx = 0;
        c.insets = new Insets(7, 0, 7, 16);
        JLabel l = new JLabel(label);
        l.setFont(Theme.BODY);
        p.add(l, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(7, 0, 7, 0);
        p.add(comp, c);
    }

    /** Validates the form (EXCEPTION HANDLING for the date) and builds the Task. */
    private void onSave() {
        String title = titleField.getText().trim();
        Object subjectObj = subjectBox.getSelectedItem();
        String subject = subjectObj == null ? "" : subjectObj.toString().trim();

        if (title.isEmpty() || subject.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title and subject are required.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate deadline;
        try {
            deadline = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter the date as yyyy-MM-dd, for example 2026-12-05.",
                    "Invalid date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Task t = new Task(title, subject, descArea.getText().trim(),
                (TaskType) typeBox.getSelectedItem(), deadline,
                (Priority) priorityBox.getSelectedItem(),
                (Integer) durationSpinner.getValue(),
                (Status) statusBox.getSelectedItem());
        if (existing != null) t.setId(existing.getId());   // keep the same id when editing
        result = t;
        dispose();
    }

    /** Shows the dialog and waits. Returns the new/edited Task, or null if cancelled. */
    public Task showDialog() {
        setVisible(true);
        return result;
    }
}