import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * VIEW: the third main area of the window - a scrollable text display for results, reports,
 * errors and system information (a JTextArea inside a JScrollPane).
 *
 * The panel only knows how to append and clear text; it never talks to the model.
 * The controller decides what text to show.
 */
public class OutputPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextArea textArea = new JTextArea(13, 56);

    public OutputPanel() {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createTitledBorder("Output"));

        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        add(new JScrollPane(textArea), BorderLayout.CENTER);

        // "Clear" only changes this view, so the panel handles its own button.
        JButton clearButton = new JButton("Clear Output");
        clearButton.addActionListener(e -> clear());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(clearButton);
        add(south, BorderLayout.SOUTH);
    }

    /** Appends one line of text and scrolls to it. */
    public void appendLine(String line) {
        textArea.append(line + "\n");
        scrollToEnd();
    }

    /** Appends a multi-line block (for example a report) that already contains its own line breaks. */
    public void appendBlock(String block) {
        textArea.append(block.endsWith("\n") ? block : block + "\n");
        scrollToEnd();
    }

    /** Starts a new section: inserts a blank line, unless the area is still empty. */
    public void startSection() {
        if (textArea.getDocument().getLength() > 0) textArea.append("\n");
    }

    /** Appends a section heading (after a blank line). */
    public void appendHeading(String title) {
        startSection();
        appendLine("---- " + title + " ----");
    }

    public void appendInfo(String message) {
        appendLine(">> " + message);
    }

    public void appendError(String message) {
        appendLine("ERROR: " + message);
    }

    public void clear() {
        textArea.setText("");
    }

    public String getText() {
        return textArea.getText();
    }

    private void scrollToEnd() {
        textArea.setCaretPosition(textArea.getDocument().getLength());
    }
}
