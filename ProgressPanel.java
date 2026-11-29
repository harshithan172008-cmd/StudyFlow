import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;

/** Progress screen: overall completion, subject-wise completion and weekly study time. */
public class ProgressPanel extends ModulePanel {

    private final TaskManager manager;
    private final JPanel content = new JPanel(new GridBagLayout());

    public ProgressPanel(TaskManager manager) {
        super("Progress", "How much of your workload is done");
        this.manager = manager;

        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        add(content, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { rebuild(); }
        });
        rebuild();
    }

    private void rebuild() {
        ArrayList<Task> all = manager.getAllTasks();
        int done = 0, pending = 0, overdue = 0;
        for (Task t : all) {
            if (t.isCompleted()) done++;
            else {
                pending++;
                if (t.isOverdue()) overdue++;
            }
        }
        int percent = all.isEmpty() ? 0 : done * 100 / all.size();   // Completion = done / total x 100
        int minutes = manager.getTotalStudyMinutes();

        content.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;

        c.gridy = 0; c.weighty = 0;
        content.add(row(
            new StatCard("Total Tasks", String.valueOf(all.size()), manager.getSubjects().size() + " subjects",
                    Theme.ACCENT, StatCard.Icon.LIST),
            new StatCard("Completed", String.valueOf(done), percent + "% complete",
                    Theme.ACCENT_TEAL, StatCard.Icon.CHECK),
            new StatCard("Pending", String.valueOf(pending), overdue + " overdue",
                    Theme.ACCENT_LIME, StatCard.Icon.ALERT),
            new StatCard("Study Time", (minutes / 60) + "h " + (minutes % 60) + "m",
                    manager.getSessions().size() + " sessions",
                    Theme.ACCENT_DARK, StatCard.Icon.CLOCK)
        ), c);

        c.gridy = 1; c.weighty = 1;
        content.add(row(
            new Donut(percent, done + " of " + all.size() + " tasks completed"),
            buildSubjectChart(all),
            buildWeeklyChart()
        ), c);

        content.revalidate();
        content.repaint();
    }

    private JPanel row(JComponent... items) {
        JPanel p = new JPanel(new GridLayout(1, items.length, 8, 0));
        p.setOpaque(false);
        for (JComponent item : items) p.add(item);
        return p;
    }

    /** Bar chart: completion % of each subject. */
    private ChartCard buildSubjectChart(ArrayList<Task> all) {
        ArrayList<String> subjects = manager.getSubjects();
        if (subjects.isEmpty()) {
            return new ChartCard("Subject Completion", "% of tasks done per subject", "Add subjects first",
                    Theme.ACCENT_TEAL, ChartCard.Type.BAR, new String[]{"-"}, new double[]{0}).setAxisMax(100);
        }
        String[] labels = new String[subjects.size()];
        double[] values = new double[subjects.size()];
        for (int i = 0; i < subjects.size(); i++) {
            String s = subjects.get(i);
            int total = 0, done = 0;
            for (Task t : all) {
                if (!t.getSubject().equals(s)) continue;
                total++;
                if (t.isCompleted()) done++;
            }
            labels[i] = s.length() > 6 ? s.substring(0, 5) + "." : s;
            values[i] = total == 0 ? 0 : done * 100.0 / total;
        }
        return new ChartCard("Subject Completion", "% of tasks done per subject", "All subjects",
                Theme.ACCENT_TEAL, ChartCard.Type.BAR, labels, values).setAxisMax(100);
    }

    /** Line chart: study hours for each of the last 7 days. */
    private ChartCard buildWeeklyChart() {
        LocalDate today = LocalDate.now();
        String[] labels = new String[7];
        double[] hours = new double[7];
        for (int i = 0; i < 7; i++) {
            LocalDate day = today.minusDays(6 - i);
            labels[i] = day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
            int mins = 0;
            for (TaskManager.StudySession s : manager.getSessions()) {
                if (s.date.equals(day)) mins += s.minutes;
            }
            hours[i] = mins / 60.0;
        }
        return new ChartCard("Weekly Progress", "Hours studied per day", "Last 7 days",
                Theme.ACCENT, ChartCard.Type.LINE, labels, hours);
    }

    /** Card with a big circular completion percentage. */
    private static class Donut extends JPanel {
        private final int percent;
        private final String caption;

        Donut(int percent, String caption) {
            this.percent = percent;
            this.caption = caption;
            setOpaque(false);
            setPreferredSize(new Dimension(300, 250));
            setMinimumSize(new Dimension(150, 200));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            CardPainter.paintCard(g2, w, h, 2);

            g2.setFont(Theme.CARD_TITLE);
            g2.setColor(Theme.TEXT_DARK);
            g2.drawString("Overall Completion", 24, 34);

            int d = Math.min(w - 40, h - 110);
            int x = (w - d) / 2, y = 50 + (h - 110 - d) / 2;
            g2.setStroke(new BasicStroke(16f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.ACCENT_SOFT);
            g2.drawOval(x, y, d, d);
            g2.setColor(Theme.ACCENT);
            g2.drawArc(x, y, d, d, 90, -(int) Math.round(360 * percent / 100.0));

            String text = percent + "%";
            g2.setFont(new Font("Segoe UI", Font.BOLD, 38));
            g2.setColor(Theme.TEXT_DARK);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (w - fm.stringWidth(text)) / 2, y + d / 2 + 13);

            g2.setFont(Theme.SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            fm = g2.getFontMetrics();
            g2.drawString(caption, (w - fm.stringWidth(caption)) / 2, h - 24);
            g2.dispose();
        }
    }
}