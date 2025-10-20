package models;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;

public class Style {

    // === COULEURS PRINCIPALES ===
    public static final Color WHITE = Color.WHITE;
    public static final Color LIGHT_GRAY = new Color(245, 245, 245);
    public static final Color GRAY_BORDER = new Color(200, 200, 200);
    public static final Color PRIMARY = new Color(0, 0, 200); // Bleu profond
    public static final Color TEXT_COLOR = Color.BLACK;

    // === TAILLES STANDARD ===
    public static final Dimension FIELD_SIZE = new Dimension(300, 30);
    public static final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 18);
    public static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 16);
    public static final Font BUTTON_FONT = new Font("Segoe UI", Font.PLAIN, 20);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 42);

    // === STYLE POUR LES LABELS ===
    public static void styleLabel(JLabel label) {
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_COLOR);
        label.setHorizontalAlignment(SwingConstants.LEFT);
        label.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0)); // petit espace au-dessus
    }

    // === STYLE POUR LES TEXTFIELDS ET PASSWORD FIELDS ===
    public static void styleTextField(JComponent field) {
        field.setFont(FIELD_FONT);
        field.setBackground(LIGHT_GRAY);
        field.setForeground(Color.BLACK);
        field.setPreferredSize(FIELD_SIZE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRAY_BORDER, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
    }

    // === STYLE POUR LES BOUTONS ===
    public static void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setFont(BUTTON_FONT);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(200, 50));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setOpaque(true);
    }

    // === STYLE POUR LES TITRES ===
    public static void styleTitle(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));
    }

    // === STYLE POUR LES CADRES (FORMULAIRES) ===
    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRAY_BORDER, 2, true), // cadre gris clair
                BorderFactory.createEmptyBorder(25, 40, 25, 40) // marges internes
        );
    }
}
