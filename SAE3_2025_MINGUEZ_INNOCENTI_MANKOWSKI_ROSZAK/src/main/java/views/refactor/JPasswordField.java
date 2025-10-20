package views.refactor;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;

@SuppressWarnings("serial")
public class JPasswordField extends javax.swing.JPasswordField {

    public JPasswordField(int style, int size) {
        super();
        setFont(new Font("Segoe UI", style, size));
        setHorizontalAlignment(LEFT);
        setBackground(new Color(245, 245, 245)); // gris clair
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(1, 10, 1, 10)
        ));
    }
}
