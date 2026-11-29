import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;

/**
 * Study Timer: pick a task, set minutes, Start / Pause / Reset.
 * Uses javax.swing.Timer (fires every 1 second) so the GUI never freezes.
 */
public class TimerPanel extends ModulePanel {

    private final TaskManager manager;
    private final ArrayList<Task> pendingTasks = new ArrayList<>();
    private final JComboBox<String> taskBox = new JComboBox<>();
    private final JSpinner minutesSpinner = new JSpinner(new SpinnerNumberModel(25, 1, 180, 5));
    private final JLabel statsLabel = new JLabel();
    private final Ring ring = new Ring();
    private final Timer timer;

    private int total = 25 * 60;       // seconds in this session
    private int remaining = total;     // seconds left
    private boolean started = false;   // true once Start was pressed (until finished/reset)

    public TimerPanel(TaskManager manager) {
        super("Study Timer", "Pick a task, set the time and focus");
        this.manager = manager;

        // fires every 1000 ms; the code inside runs on the GUI thread
        timer = new Timer(1000, e -> tick());

        taskBox.setFont(Theme.BODY);
        taskBox.setPreferredSize(new Dimension(260, 30));
        minutesSpinner.addChangeListener(e -> {
            if (!started) {                       // only change the clock before a session begins
                total = (Integer) minutesSpinner.getValue() * 60;
                remaining = total;
                ring.repaint();
            }
        });

        JPanel picker = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        picker.setOpaque(false);
        picker.add(new JLabel("Task:"));
        picker.add(taskBox);
        picker.add(new JLabel("Minutes:"));
        picker.add(minutesSpinner);

        ActionButton start = new ActionButton("Start", Theme.ACCENT);
        ActionButton pause = new ActionButton("Pause", Theme.ACCENT_TEAL);
        ActionButton reset = new ActionButton("Reset", new Color(150, 160, 170));
        start.addActionListener(e -> startTimer());
        pause.addActionListener(e -> timer.stop());
        reset.addActionListener(e -> resetTimer());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(start);
        buttons.add(pause);
        buttons.add(reset);

        statsLabel.setFont(Theme.BODY);
        statsLabel.setForeground(Theme.TEXT_MUTED);
        statsLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 12));
        bottom.setOpaque(false);
        bottom.add(buttons);
        bottom.add(statsLabel);

        JPanel card = new JPanel(new BorderLayout(0, 10)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                CardPainter.paintCard(g2, getWidth(), getHeight(), 2);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(24, 22, 28, 28));
        card.add(picker, BorderLayout.NORTH);
        card.add(ring, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { loadTasks(); }
        });
        loadTasks();
        updateStats();
    }

    /** Fills the dropdown with pending tasks (skipped while a session is running). */
    private void loadTasks() {
        if (started) return;
        pendingTasks.clear();
        taskBox.removeAllItems();
        for (Task t : manager.getAllTasks()) {
            if (!t.isCompleted()) {
                pendingTasks.add(t);
                taskBox.addItem(t.getTitle() + "  (" + t.getSubject() + ")");
            }
        }
        updateStats();
    }

    private void startTimer() {
        if (timer.isRunning()) return;
        if (!started) {                                       // fresh start (not resuming a pause)
            if (taskBox.getSelectedIndex() < 0) {
                JOptionPane.showMessageDialog(this, "Add a pending task first, then pick it here.",
                        "No task selected", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            total = (Integer) minutesSpinner.getValue() * 60;
            remaining = total;
            started = true;
            taskBox.setEnabled(false);
            minutesSpinner.setEnabled(false);
        }
        timer.start();
    }

    private void resetTimer() {
        timer.stop();
        started = false;
        taskBox.setEnabled(true);
        minutesSpinner.setEnabled(true);
        total = (Integer) minutesSpinner.getValue() * 60;
        remaining = total;
        ring.repaint();
    }

    /** Called once per second while the timer runs. */
    private void tick() {
        remaining--;
        ring.repaint();
        if (remaining <= 0) {
            timer.stop();
            Task task = pendingTasks.get(taskBox.getSelectedIndex());
            int minutes = total / 60;
            manager.addSession(task.getTitle(), task.getSubject(), minutes);      // record the finished session
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(this,
                    "Session complete! " + minutes + " minutes on \"" + task.getTitle() + "\" recorded.",
                    "Well done", JOptionPane.INFORMATION_MESSAGE);
            resetTimer();
            updateStats();
        }
    }

    private void updateStats() {
        int mins = manager.getTotalStudyMinutes();
        statsLabel.setText("Sessions completed: " + manager.getSessions().size()
                + "   |   Total study time: " + (mins / 60) + "h " + (mins % 60) + "m");
    }

    /** Circular countdown drawn with Java 2D. */
    private class Ring extends JPanel {
        Ring() {
            setOpaque(false);
            setPreferredSize(new Dimension(300, 300));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int d = Math.min(getWidth(), getHeight()) - 40;
            int x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;

            g2.setStroke(new BasicStroke(14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.ACCENT_SOFT);
            g2.drawOval(x, y, d, d);

            double fraction = total == 0 ? 0 : (double) remaining / total;
            g2.setColor(Theme.ACCENT);
            g2.drawArc(x, y, d, d, 90, -(int) Math.round(360 * fraction));

            String time = String.format("%02d:%02d", remaining / 60, remaining % 60);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 52));
            g2.setColor(Theme.TEXT_DARK);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(time, (getWidth() - fm.stringWidth(time)) / 2, getHeight() / 2 + 14);

            g2.setFont(Theme.BODY);
            g2.setColor(Theme.TEXT_MUTED);
            String sub = started ? (timer.isRunning() ? "focus time" : "paused") : "ready";
            fm = g2.getFontMetrics();
            g2.drawString(sub, (getWidth() - fm.stringWidth(sub)) / 2, getHeight() / 2 + 44);
            g2.dispose();
        }
    }
}