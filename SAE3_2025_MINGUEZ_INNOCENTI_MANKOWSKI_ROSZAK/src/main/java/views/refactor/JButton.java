package views.refactor;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;

@SuppressWarnings("serial")
public class JButton extends javax.swing.JButton {

    public JButton(String text, int size, int style, ActionListener onClick, Color background, Color foreground) {
        super(text);
        setFont(new Font("Segoe UI", style, size));
        addActionListener(onClick);
        setBackground(background);
        setForeground(foreground);
        setFocusPainted(false);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(background.darker(), 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        setOpaque(true);

        // effet hover
        addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                setBackground(background.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                setBackground(background);
            }
        });
    }

    public JButton(String text) {
        super(text);
    }
}
