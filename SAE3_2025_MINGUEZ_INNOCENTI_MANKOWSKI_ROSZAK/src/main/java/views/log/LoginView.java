package views.log;

import java.awt.*;
import javax.swing.*;

import controllers.LoginController;

@SuppressWarnings("serial")
public class LoginView extends JPanel {

    private JTextField mail;
    private JPasswordField password;
    private JLabel errorMail;
    private JLabel errorPwd;
    private JLabel forgotPwdLink;

    private JButton loginButton;
    private JButton createAccButton;

    public LoginView() {

        setPreferredSize(new Dimension(660, 580));
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 90, 30, 90));
        setBackground(Color.WHITE);

        // === TITRE ===
        JLabel title = createStyledLabel("Se Connecter", 50, Font.BOLD, new Color(0, 0, 220));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);

        // === FORMULAIRE DANS UNE "CARTE" ===
        JPanel card = buildFormCard();
        add(card, BorderLayout.CENTER);

        // === BOUTONS ===
        JPanel buttonPanel = buildButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);

        LoginController controller = new LoginController(this);
        loginButton.addActionListener(controller);
        createAccButton.addActionListener(controller);
        forgotPwdLink.addMouseListener(controller.getForgotPasswordMouseListener());
    }

    // ==============================================================
    // === FORMULAIRE AVEC CADRE ===
    // ==============================================================
    private JPanel buildFormCard() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // === CHAMPS ===
        mail = createStyledTextField();
        password = createStyledPasswordField();

        addRow(formPanel, gbc, "Mail:", mail);
        addRow(formPanel, gbc, "Mot de Passe:", password);

        // === LABELS D’ERREUR ===
        // MODIFICATION ICI : On utilise Color.RED et Font.BOLD pour que ça ressorte
        // comme sur Register
        errorMail = createStyledLabel("Remplir le mail !", 14, Font.BOLD, Color.RED);
        errorPwd = createStyledLabel("Remplir le mot de passe !", 14, Font.BOLD, Color.RED);

        errorMail.setVisible(false);
        errorPwd.setVisible(false);

        gbc.gridwidth = 2;
        formPanel.add(errorMail, gbc);
        gbc.gridy++;
        formPanel.add(errorPwd, gbc);
        gbc.gridy++;

        // === LIEN MOT DE PASSE OUBLIÉ ===
        forgotPwdLink = createStyledLabel("Mot de passe oublié ?", 16, Font.PLAIN, new Color(0, 0, 200));
        forgotPwdLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        formPanel.add(forgotPwdLink, gbc);
        gbc.gridy++;

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 5, 5, new Color(230, 230, 230)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true),
                        BorderFactory.createEmptyBorder(25, 40, 25, 40))));

        card.add(formPanel, BorderLayout.CENTER);
        // On garde ça pour compatibilité
        card.putClientProperty("fields", new JComponent[] { mail, password, errorMail, errorPwd });
        return card;
    }

    // ==============================================================
    // === AJOUT D'UNE LIGNE LABEL + CHAMP ===
    // ==============================================================
    private void addRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field) {
        JLabel label = createStyledLabel(labelText, 20, Font.PLAIN, Color.BLACK);
        label.setHorizontalAlignment(SwingConstants.LEFT);

        gbc.gridwidth = 2;
        panel.add(label, gbc);
        gbc.gridy++;

        field.setPreferredSize(new Dimension(300, 32));
        // Bordure grise par défaut
        field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        panel.add(field, gbc);
        gbc.gridy++;
    }

    // ==============================================================
    // === BOUTONS EN DESSOUS DU CADRE ===
    // ==============================================================
    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        panel.setBackground(Color.WHITE);

        // === BOUTON LOGIN ===
        loginButton = createStyledButton("Se Connecter", Color.GRAY, Color.WHITE);
        loginButton.setPreferredSize(new Dimension(180, 45));
        loginButton.setActionCommand("Login");

        // === BOUTON CREATE ACCOUNT ===
        createAccButton = createStyledButton("Créer un Compte", new Color(0, 0, 220), Color.WHITE);
        createAccButton.setPreferredSize(new Dimension(200, 45));
        createAccButton.setActionCommand("Create Account");

        panel.add(loginButton);
        panel.add(createAccButton);
        return panel;
    }

    public String getIdentifiant() {
        return this.mail.getText().trim();
    }

    public String getPassword() {
        return new String(this.password.getPassword()).trim();
    }

    public void clearErrors() {
        this.errorMail.setVisible(false);
        this.errorPwd.setVisible(false);
        // Remet les bordures normales (gris)
        this.mail.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        this.password.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
    }

    public void showMailError(boolean visible) {
        this.errorMail.setVisible(visible);
        if (visible) {
            // Bordure Rouge
            this.mail.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        } else {
            // Bordure Grise
            this.mail.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        }
    }

    public void showPasswordError(boolean visible) {
        this.errorPwd.setVisible(visible);
        if (visible) {
            // Bordure Rouge
            this.password.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        } else {
            // Bordure Grise
            this.password.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        }
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, "<html><center>" + message + "</center></html>");
    }

    public JLabel getForgotPwdLink() {
        return forgotPwdLink;
    }

    public void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(LoginView.this);
        if (window != null)
            window.dispose();
    }

    // ==============================================================
    // === MÉTHODES UTILITAIRES DE STYLING ===
    // ==============================================================
    private JLabel createStyledLabel(String text, int size, int style, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", style, size));
        label.setForeground(color);
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        field.setBackground(new Color(245, 245, 245));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(1, 10, 1, 10)));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        field.setBackground(new Color(245, 245, 245));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(1, 10, 1, 10)));
        return field;
    }

    private JButton createStyledButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 21));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background.darker(), 1),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)));
        button.setOpaque(true);

        // Effet hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(background.brighter());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(background);
            }
        });
        return button;
    }
}