import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * VIEW: the custom AWT drawing component required by Assignment 3.
 *
 * It extends JPanel and overrides paintComponent(Graphics) to draw three horizontal bars:
 *   - Available Units   (green)
 *   - Busy Units        (orange)
 *   - Open Incidents    (red)
 *
 * Like any view in MVC it READS the model (DispatchManager) when it paints; it keeps no copy of
 * the data. Because Swing does not know when the model changes, the controller calls refresh()
 * (which calls repaint()) after every user action. repaint() schedules a new call to
 * paintComponent() on the event-dispatch thread.
 */
public class StatusPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Color AVAILABLE_COLOR = new Color(46, 160, 67);
    private static final Color BUSY_COLOR = new Color(230, 126, 34);
    private static final Color OPEN_COLOR = new Color(200, 50, 50);
    private static final Color TRACK_COLOR = new Color(232, 232, 232);

    private static final Font LABEL_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Font VALUE_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 13);

    private final DispatchManager model;

    public StatusPanel(DispatchManager model) {
        this.model = model;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 98));
        setBorder(BorderFactory.createTitledBorder("System status"));
    }

    /** Called by the controller after the model may have changed. */
    public void refresh() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);                       // paints the background
        Graphics2D g2 = (Graphics2D) g.create();       // work on a copy so the caller's settings are untouched
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Everything drawn below is derived from the model at paint time.
            int totalUnits = model.getUnitCount();
            int available = model.getAvailableUnits().size();
            int busy = totalUnits - available;
            int openIncidents = model.getIncidentsByStatus(Incident.OPEN).size();

            // All bars use one common scale (the larger of: units in the system, incidents in the system,
            // and 5), so every change - a unit becoming busy, an incident being resolved - shortens or
            // lengthens a bar. Without this the longest bar would always stay full width.
            int scale = Math.max(5, Math.max(totalUnits, model.getIncidentCount()));

            drawBars(g2, available, busy, openIncidents, scale);
        } finally {
            g2.dispose();
        }
    }

    private void drawBars(Graphics2D g2, int available, int busy, int openIncidents, int scale) {
        String[] labels = {"Available Units", "Busy Units", "Open Incidents"};
        int[] values = {available, busy, openIncidents};
        Color[] colors = {AVAILABLE_COLOR, BUSY_COLOR, OPEN_COLOR};

        // Leave room for the titled border and a small margin.
        int left = 16;
        int top = 24;
        int bottom = getHeight() - 10;
        int rowGap = 6;
        int rows = labels.length;
        int rowHeight = Math.max(10, (bottom - top - rowGap * (rows - 1)) / rows);

        g2.setFont(LABEL_FONT);
        FontMetrics labelMetrics = g2.getFontMetrics();
        int labelWidth = 0;
        for (String label : labels) labelWidth = Math.max(labelWidth, labelMetrics.stringWidth(label));

        int barX = left + labelWidth + 12;
        int barMaxWidth = Math.max(20, getWidth() - barX - 60);

        for (int i = 0; i < rows; i++) {
            int y = top + i * (rowHeight + rowGap);
            int barHeight = rowHeight - 2;

            // label
            g2.setFont(LABEL_FONT);
            g2.setColor(Color.DARK_GRAY);
            int textY = y + (barHeight + labelMetrics.getAscent() - labelMetrics.getDescent()) / 2;
            g2.drawString(labels[i], left, textY);

            // empty track, then the coloured bar on top of it
            g2.setColor(TRACK_COLOR);
            g2.fillRoundRect(barX, y, barMaxWidth, barHeight, 8, 8);
            int barLength = (int) Math.round(barMaxWidth * (values[i] / (double) scale));
            if (barLength > 0) {
                g2.setColor(colors[i]);
                g2.fillRoundRect(barX, y, Math.max(barLength, 8), barHeight, 8, 8);
            }

            // numeric value at the right-hand end of the track
            g2.setFont(VALUE_FONT);
            g2.setColor(Color.BLACK);
            g2.drawString(String.valueOf(values[i]), barX + barMaxWidth + 10, textY);
        }
    }
}
