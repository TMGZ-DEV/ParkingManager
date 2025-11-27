package views.log;

import java.awt.*;
import javax.swing.*;

import controllers.RegisterController;
import services.SQLService;
import views.refactor.JButton;
import views.refactor.JLabel;
import views.refactor.JPasswordField;
import views.refactor.JTextField;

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
	
    public RegisterView(SQLService serviceSQL) {
        
    	setPreferredSize(new Dimension(640, 780));
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 90, 30, 90));
        setBackground(Color.WHITE);
        

        // === TITRE ===
        JLabel title = new JLabel("Gestionnaire de Parking", 39, Font.BOLD, new Color(0, 0, 220));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title, BorderLayout.NORTH);

        // === FORMULAIRE DANS UNE "CARTE" ===
        JPanel card = buildFormCard(serviceSQL);
        add(card, BorderLayout.CENTER);

        // === BOUTONS (en dessous du cadre) ===
        JPanel buttonPanel = buildButtonPanel(serviceSQL, card);
        add(buttonPanel, BorderLayout.SOUTH);
        
        RegisterController controller = new RegisterController(this, serviceSQL);

        loginButton.addActionListener(controller);
        createAccButton.addActionListener(controller);
        adminButton.addActionListener(controller);
    }

    // ==============================================================
    // === CONSTRUCTION DU FORMULAIRE DANS UN CADRE ===
    // ==============================================================

    private JPanel buildFormCard(SQLService serviceSQL) {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // CHAMP DE SAISIE 
        firstName = new JTextField(0, 20);
        lastName = new JTextField(0, 20);
        phone = new JTextField(0, 20);
        mail = new JTextField(0, 20);
        password = new JPasswordField(0, 20);
        confirmPassword = new JPasswordField(0, 20);

        addRow(formPanel, gbc, "Nom:", firstName);
        addRow(formPanel, gbc, "Prénom:", lastName);
        addRow(formPanel, gbc, "Tel:", phone);
        addRow(formPanel, gbc, "Mail:", mail);
        addRow(formPanel, gbc, "Mot de Passe:", password);
        addRow(formPanel, gbc, "Confirmation:", confirmPassword);

        // === "CARTE" AVEC CADRE ET OMBRE ===
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 5, 5, new Color(230, 230, 230)),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true),
                        BorderFactory.createEmptyBorder(10, 40, 20, 40)
                )
        ));

        card.add(formPanel, BorderLayout.CENTER);
        card.putClientProperty("fields", new JComponent[]{firstName, lastName, phone, mail, password, confirmPassword});
        return card;
    }

    // ==============================================================
    // === AJOUT D’UNE LIGNE (LABEL + CHAMP) ===
    // ==============================================================

    private void addRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText, 20, Font.PLAIN, Color.BLACK);
        label.setHorizontalAlignment(SwingConstants.LEFT);

        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(label, gbc);
        gbc.gridy++;

        field.setPreferredSize(new Dimension(300, 32));
        panel.add(field, gbc);
        gbc.gridy++;
    }

    // ==============================================================
    // === PANNEAU DES BOUTONS ===
    // ==============================================================

    private JPanel buildButtonPanel(SQLService serviceSQL, JPanel card) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15));
        panel.setBackground(Color.WHITE);
        
        // === BOUTON LOGIN ===
        loginButton = new JButton("Se Connecter", 21, Font.PLAIN, null, Color.GRAY, Color.WHITE);
        loginButton.setPreferredSize(new Dimension(180, 45));
        loginButton.setActionCommand("Login");

        // === BOUTON CREATE ACCOUNT ===
        createAccButton = new JButton("Créer un Compte", 21, Font.PLAIN, null,
                new Color(0, 0, 220), Color.WHITE);
        createAccButton.setPreferredSize(new Dimension(200, 45));
        createAccButton.setActionCommand("Create Account");
        
        // TEMP -> Connection vers ADMIN
        adminButton = new JButton("Admin", 21, Font.PLAIN, null, new Color(220, 0, 0), Color.BLACK);
        adminButton.setActionCommand("Admin Login");
        
        panel.add(loginButton);
        panel.add(createAccButton);
        panel.add(adminButton);
        
        return panel;
    }


    // ==============================================================
    // === OUTILS ===
    // ==============================================================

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
        if (window != null) window.dispose();
    }
}
