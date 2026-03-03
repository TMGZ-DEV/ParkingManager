package views.log;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

import controllers.RegisterController;

@SuppressWarnings("serial")
public class RegisterView extends JPanel {

    private JTextField firstName;
    private JTextField lastName;
    private JTextField phone;
    private JTextField mail;
    private JPasswordField password;
    private JPasswordField confirmPassword;

    private JButton loginButton;
    private JButton createAccButton;
    private JButton adminButton;

    // === MEMOIRE POUR LIER CHAMPS <-> LABELS ===
    private Map<JComponent, JLabel> fieldToLabel = new HashMap<>();
    private Map<JComponent, String> originalLabelText = new HashMap<>();

    public RegisterView() {

        setPreferredSize(new Dimension(640, 780));
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 90, 30, 90));
        setBackground(Color.WHITE);

        // === TITRE ===
        JLabel title = createStyledLabel("Créer un Compte", 39, Font.BOLD, new Color(0, 0, 220));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);

        // === FORMULAIRE ===
        JPanel card = buildFormCard();
        add(card, BorderLayout.CENTER);

        // === BOUTONS ===
        JPanel buttonPanel = buildButtonPanel(card);
        add(buttonPanel, BorderLayout.SOUTH);

        RegisterController controller = new RegisterController(this);

        loginButton.addActionListener(controller);
        createAccButton.addActionListener(controller);
        adminButton.addActionListener(controller);

        // === LISTENERS POUR NETTOYAGE AUTO ===
        setupLiveErrorClearing();
    }

    private JPanel buildFormCard() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        firstName = createStyledTextField();
        lastName = createStyledTextField();
        phone = createStyledTextField();
        mail = createStyledTextField();
        password = createStyledPasswordField();
        confirmPassword = createStyledPasswordField();

        // On utilise la nouvelle méthode qui mémorise les labels
        addRow(formPanel, gbc, "Nom:", firstName);
        addRow(formPanel, gbc, "Prénom:", lastName);
        addRow(formPanel, gbc, "Tel:", phone);
        addRow(formPanel, gbc, "Mail:", mail);
        addRow(formPanel, gbc, "Mot de Passe:", password);
        addRow(formPanel, gbc, "Confirmation:", confirmPassword);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 5, 5, new Color(230, 230, 230)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true),
                        BorderFactory.createEmptyBorder(10, 40, 20, 40))));

        card.add(formPanel, BorderLayout.CENTER);
        return card;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field) {
        JLabel label = createStyledLabel(labelText, 20, Font.PLAIN, Color.BLACK);
        label.setHorizontalAlignment(SwingConstants.LEFT);

        // --- ICI : On sauvegarde le lien entre le champ et son label ---
        fieldToLabel.put(field, label);
        originalLabelText.put(field, labelText);

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(label, gbc);
        gbc.gridy++;

        field.setPreferredSize(new Dimension(300, 32));
        field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        panel.add(field, gbc);
        gbc.gridy++;
    }

    private JPanel buildButtonPanel(JPanel card) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        panel.setBackground(Color.WHITE);

        loginButton = createStyledButton("Se Connecter", Color.GRAY, Color.WHITE);
        loginButton.setPreferredSize(new Dimension(180, 45));
        loginButton.setActionCommand("Login");

        createAccButton = createStyledButton("Créer un Compte", new Color(0, 0, 220), Color.WHITE);
        createAccButton.setPreferredSize(new Dimension(200, 45));
        createAccButton.setActionCommand("Create Account");

        adminButton = createStyledButton("Admin", new Color(220, 0, 0), Color.BLACK);
        adminButton.setActionCommand("Admin Login");

        panel.add(loginButton);
        panel.add(createAccButton);
        panel.add(adminButton);

        return panel;
    }

    // === GETTERS ===
    public String getFirstName() {
        return firstName.getText().trim();
    }

    public String getLastName() {
        return lastName.getText().trim();
    }

    public String getPhone() {
        return phone.getText().trim();
    }

    public String getMail() {
        return mail.getText().trim();
    }

    public String getPassword() {
        return new String(password.getPassword()).trim();
    }

    public String getConfirmPassword() {
        return new String(confirmPassword.getPassword()).trim();
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(RegisterView.this);
        if (window != null)
            window.dispose();
    }

    // ==============================================================
    // === GESTION AVANCÉE DES ERREURS (TEXTE ROUGE + BORDURE) ===
    // ==============================================================

    private void setupLiveErrorClearing() {
        KeyAdapter clearAction = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                JComponent field = (JComponent) e.getSource();
                // 1. Remettre bordure normale
                field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));

                // 2. Remettre le texte du label original (sans le message rouge)
                JLabel label = fieldToLabel.get(field);
                String original = originalLabelText.get(field);
                if (label != null && original != null) {
                    label.setText(original);
                }
            }
        };

        firstName.addKeyListener(clearAction);
        lastName.addKeyListener(clearAction);
        phone.addKeyListener(clearAction);
        mail.addKeyListener(clearAction);
        password.addKeyListener(clearAction);
        confirmPassword.addKeyListener(clearAction);
    }

    /**
     * Vérifie chaque champ. S'il est vide -> Bordure Rouge + Texte Rouge
     */
    public void highlightEmptyFields() {
        checkAndMark(firstName);
        checkAndMark(lastName);
        checkAndMark(phone);
        checkAndMark(mail);
        checkAndMarkPwd(password);
        checkAndMarkPwd(confirmPassword);
    }

    private void checkAndMark(JTextField field) {
        if (field.getText().trim().isEmpty()) {
            setErrorState(field);
        }
    }

    private void checkAndMarkPwd(JPasswordField field) {
        if (field.getPassword().length == 0) {
            setErrorState(field);
        }
    }

    // C'est ici que la magie opère pour le texte rouge
    private void setErrorState(JComponent field) {
        // 1. Bordure Rouge
        field.setBorder(BorderFactory.createLineBorder(Color.RED, 2));

        // 2. Label avec texte rouge HTML
        JLabel label = fieldToLabel.get(field);
        String original = originalLabelText.get(field);

        if (label != null && original != null) {
            // On injecte du HTML pour mettre en rouge le message d'erreur à côté du titre
            label.setText("<html>" + original
                    + " <font color='red' size='3'><b>* veuillez remplir le champ</b></font></html>");
        }
    }

    public void showConfirmPasswordError(boolean hasError) {
        if (hasError) {
            confirmPassword.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
            JLabel label = fieldToLabel.get(confirmPassword);
            String original = originalLabelText.get(confirmPassword);
            if (label != null)
                label.setText("<html>" + original + " <font color='red'>* non identique</font></html>");
        } else {
            confirmPassword.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        }
    }

    public void clearErrors() {
        JComponent[] fields = { firstName, lastName, phone, mail, password, confirmPassword };
        for (JComponent field : fields) {
            field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
            // Reset text
            JLabel label = fieldToLabel.get(field);
            String original = originalLabelText.get(field);
            if (label != null)
                label.setText(original);
        }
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