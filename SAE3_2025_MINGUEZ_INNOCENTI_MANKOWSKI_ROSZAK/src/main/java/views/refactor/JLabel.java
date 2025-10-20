package views.refactor;

import java.awt.Color;
import java.awt.Font;

@SuppressWarnings("serial")
public class JLabel extends javax.swing.JLabel {
    public JLabel(String text, int size, int style, Color color) {
        super(text);
        setFont(new Font("Segoe UI", style, size));
        setHorizontalAlignment(LEFT);
        setForeground(color);
    }
}
