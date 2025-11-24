package views.log;

import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.*;

import models.Contact;
import models.Register;
import services.ConnectionService;
import services.PasswordService;
import services.SQLService;
import views.NavigationMenu;
import views.ParkingManager;
import views.refactor.JButton;
import views.refactor.JLabel;
import views.refactor.JPasswordField;
import views.refactor.JTextField;

@SuppressWarnings("serial")
public class RegisterView extends JPanel {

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
        JTextField firstName = new JTextField(0, 20);
        JTextField lastName = new JTextField(0, 20);
        JTextField phone = new JTextField(0, 20);
        JTextField mail = new JTextField(0, 20);
        JPasswordField password = new JPasswordField(0, 20);
        JPasswordField confirmPassword = new JPasswordField(0, 20);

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
        
        JComponent[] fields = (JComponent[]) card.getClientProperty("fields");
        JTextField firstName = (JTextField) fields[0];
        JTextField lastName = (JTextField) fields[1];
        JTextField phone = (JTextField) fields[2];
        JTextField mail = (JTextField) fields[3];
        JPasswordField password = (JPasswordField) fields[4];
        JPasswordField confirmPassword = (JPasswordField) fields[5];

        // === BOUTON LOGIN ===
        ActionListener loginAction = e -> NavigationMenu.switchTo(new LoginView(serviceSQL), false);
        JButton login = new JButton("Se Connecter", 21, Font.PLAIN, loginAction, Color.GRAY, Color.WHITE);
        login.setPreferredSize(new Dimension(180, 45));


        // === BOUTON CREATE ACCOUNT ===
        ActionListener createAccountAction = buildCreateAccount(serviceSQL, firstName, lastName, phone, mail, password, confirmPassword);
        JButton createAcc = new JButton("Créer un Compte", 21, Font.PLAIN, createAccountAction,
                new Color(0, 0, 220), Color.WHITE);
        createAcc.setPreferredSize(new Dimension(200, 45));
        
        /*
        // TEMP -> Connection vers ADMIN
        ActionListener adminCon = (e -> {
        	try {
                if (ConnectionService.loginIsOk(serviceSQL, "admin", "$iutinfo")) {
                    Contact contact = serviceSQL.selectContactByMail("admin");
                    ParkingManager frame = new ParkingManager(serviceSQL, contact);
                    frame.setSize(1080, 720);
                    frame.setVisible(true);
                    closeWindow();
                } else {
                    JOptionPane.showMessageDialog(this, "Le compte n'existe pas !");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });
        JButton adminBtn = new JButton("Admin", 21, Font.PLAIN, adminCon, new Color(220, 0, 0), Color.BLACK);
        */
        
        // TEMP -> FIN Connection vers ADMIN
        
        panel.add(login);
        panel.add(createAcc);
        //panel.add(adminBtn);
        
        return panel;
    }

    // ==============================================================
    // === LOGIQUE DU BOUTON CREATE ACCOUNT ===
    // ==============================================================

    private ActionListener buildCreateAccount(SQLService serviceSQL, JTextField firstName, JTextField lastName,
                                              JTextField phone, JTextField mail, JPasswordField password,
                                              JPasswordField confirmPassword) {
        return e -> {
            String pass = new String(password.getPassword());
            String confirm = new String(confirmPassword.getPassword());

            if (Register.anyFieldIsEmpty(firstName.getText(), lastName.getText(), phone.getText(),
                    mail.getText(), pass, confirm)) {
                JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs !");
                return;
            }

            if (!Register.confirmPasswordIsOk(pass, confirm)) {
                JOptionPane.showMessageDialog(this, "Le mot de passe de confirmation est incorrect !");
                return;
            }

            try {
                if (ConnectionService.registerNotExist(serviceSQL, mail.getText())) {
                    Contact contact = new Contact(
                            lastName.getText(), firstName.getText(), phone.getText(),
                            mail.getText(), PasswordService.hashPassword(pass.trim())
                    );
                    serviceSQL.insertContact(contact);

                    ParkingManager frame = new ParkingManager(serviceSQL, contact);
                    frame.setSize(1080, 720);
                    frame.setVisible(true);
                    closeWindow();
                } else {
                    JOptionPane.showMessageDialog(this, "Un compte avec cet email existe déjà !");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        };
    }

    // ==============================================================
    // === OUTILS ===
    // ==============================================================

    private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(RegisterView.this);
        if (window != null) window.dispose();
    }
}
