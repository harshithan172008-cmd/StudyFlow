import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Main window: a sidebar on the left (navigation) and
 * a CardLayout on the right that swaps between screens.
 */
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final ArrayList<NavButton> navButtons = new ArrayList<>();
    private final TaskManager taskManager = new TaskManager();   // ONE shared task list for the whole app

    public MainFrame() {
        setTitle("StudyFlow – Smart Study Planner");
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 700));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        if (!taskManager.load()) {          // no saved data = first run
            taskManager.addSampleTasks();   // example tasks (delete them whenever you like)
        }

        add(buildSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        contentPanel.add(new DashboardPanel(taskManager), "Dashboard");
        contentPanel.add(new TaskPanel(taskManager),      "My Tasks");
        contentPanel.add(new PriorityPanel(taskManager),  "Smart Priority");
        contentPanel.add(new TimerPanel(taskManager),     "Study Timer");
        contentPanel.add(new ProgressPanel(taskManager),  "Progress");
        contentPanel.add(new SubjectPanel(taskManager),   "Subjects");

        showPage("Dashboard", navButtons.get(0));
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.LINE),
                BorderFactory.createEmptyBorder(26, 14, 20, 14)));

        JLabel logo = new JLabel("StudyFlow");
        logo.setFont(Theme.LOGO);
        logo.setForeground(Theme.ACCENT);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 6, 2, 0));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);

        JLabel tag = new JLabel("Smart Study Planner");
        tag.setFont(Theme.SMALL);
        tag.setForeground(Theme.TEXT_MUTED);
        tag.setBorder(BorderFactory.createEmptyBorder(0, 8, 28, 0));
        tag.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(tag);

        String[] pages = {"Dashboard", "My Tasks", "Smart Priority",
                          "Study Timer", "Progress", "Subjects"};

        for (String page : pages) {
            NavButton btn = new NavButton(page);
            navButtons.add(btn);
            btn.addActionListener(e -> showPage(page, btn));   // EVENT HANDLING
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(6));
        }
        return sidebar;
    }

    /** Show a page and highlight its sidebar button. */
    private void showPage(String name, NavButton active) {
        cardLayout.show(contentPanel, name);
        for (NavButton b : navButtons) {
            b.setActive(b == active);
        }
    }

    /** Pop-up shown when the app opens: overdue, due today and upcoming (next 3 days). */
    public void showDeadlineAlerts() {
        LocalDate today = LocalDate.now();
        StringBuilder overdue = new StringBuilder(), dueToday = new StringBuilder(), upcoming = new StringBuilder();
        int nOverdue = 0, nToday = 0, nUpcoming = 0;

        for (Task t : taskManager.getAllTasks()) {            // LOOP + date comparisons
            if (t.isCompleted()) continue;
            LocalDate d = t.getDeadline();
            if (d.isBefore(today)) {
                nOverdue++;
                overdue.append("    - ").append(t.getTitle()).append("\n");
            } else if (d.equals(today)) {
                nToday++;
                dueToday.append("    - ").append(t.getTitle()).append("\n");
            } else if (!d.isAfter(today.plusDays(3))) {
                nUpcoming++;
                upcoming.append("    - ").append(t.getTitle()).append("  (").append(d).append(")\n");
            }
        }
        if (nOverdue + nToday + nUpcoming == 0) return;        // nothing to warn about

        StringBuilder msg = new StringBuilder();
        if (nOverdue > 0)  msg.append("OVERDUE (").append(nOverdue).append("):\n").append(overdue).append("\n");
        if (nToday > 0)    msg.append("DUE TODAY (").append(nToday).append("):\n").append(dueToday).append("\n");
        if (nUpcoming > 0) msg.append("UPCOMING - next 3 days (").append(nUpcoming).append("):\n").append(upcoming);

        JOptionPane.showMessageDialog(this, msg.toString(), "Deadline Alerts",
                nOverdue > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
    }
}