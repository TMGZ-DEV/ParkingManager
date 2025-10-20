package views.log;

import java.awt.*;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.*;

import models.Contact;
import services.ConnectionService;
import services.SQLService;
import views.NavigationMenu;
import views.ParkingManager;
import views.refactor.JButton;
import views.refactor.JLabel;
import views.refactor.JPasswordField;
import views.refactor.JTextField;

@SuppressWarnings("serial")
public class LoginView extends JPanel {

    public LoginView(SQLService serviceSQL) {

    	setPreferredSize(new Dimension(660, 580));
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 90, 30, 90)); // mms marges que RegisterView
        setBackground(Color.WHITE);

        // === TITRE ===
        JLabel title = new JLabel("Login", 50, Font.BOLD, new Color(0, 0, 220)); // mm taille que RegisterView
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
    // === FORMULAIRE AVEC CADRE ===
    // ==============================================================
    private JPanel buildFormCard(SQLService serviceSQL) {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8); // mêmes espacements que RegisterView
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // === CHAMPS ===
        JTextField mail = new JTextField(0, 20);
        JPasswordField password = new JPasswordField(0, 20);

        addRow(formPanel, gbc, "Mail:", mail);
        addRow(formPanel, gbc, "Mot de Passe:", password);

        // === LABELS D’ERREUR ===
        JLabel errorMail = new JLabel("Remplir le mail !", 14, Font.PLAIN, Color.RED);
        JLabel errorPwd  = new JLabel("Remplir le mot de passe !", 14, Font.PLAIN, Color.RED);
        errorMail.setVisible(false);
        errorPwd.setVisible(false);

        gbc.gridwidth = 2;
        formPanel.add(errorMail, gbc);
        gbc.gridy++;
        formPanel.add(errorPwd, gbc);
        gbc.gridy++;
     // === LIEN MOT DE PASSE OUBLIÉ ===
        JLabel forgotPwdLink = new JLabel("Mot de passe oublié ?", 16, Font.PLAIN, new Color(0, 0, 200));
        forgotPwdLink.setCursor(new Cursor(Cursor.HAND_CURSOR));

        forgotPwdLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                forgotPwdLink.setForeground(new Color(255, 0, 0)); // rouge au survol
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                forgotPwdLink.setForeground(new Color(0, 0, 200)); // redevient bleu
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new ForgotPassword(serviceSQL);
            }
        });

        formPanel.add(forgotPwdLink, gbc);
        gbc.gridy++;




        // cadre avec ombre
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 1, 5, 5, new Color(230, 230, 230)), 
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 200, 200), 2, true),
                        BorderFactory.createEmptyBorder(25, 40, 25, 40) 
                )
        ));

        card.add(formPanel, BorderLayout.CENTER);
        card.putClientProperty("fields", new JComponent[]{ mail, password, errorMail, errorPwd });
        return card;
    }

    // ==============================================================
    // === AJOUT D'UNE LIGNE LABEL + CHAMP ===
    // ==============================================================
    private void addRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText, 20, Font.PLAIN, Color.BLACK);
        label.setHorizontalAlignment(SwingConstants.LEFT);

        gbc.gridwidth = 2;
        panel.add(label, gbc);
        gbc.gridy++;

        field.setPreferredSize(new Dimension(300, 32)); // mm dimensions que RegisterView
        panel.add(field, gbc);
        gbc.gridy++;
    }

    // ==============================================================
    // === BOUTONS EN DESSOUS DU CADRE ===
    // ==============================================================
    private JPanel buildButtonPanel(SQLService serviceSQL, JPanel card) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 15)); // mm espacements
        panel.setBackground(Color.WHITE);

        JComponent[] fields = (JComponent[]) card.getClientProperty("fields");
        JTextField mail = (JTextField) fields[0];
        JPasswordField pwd = (JPasswordField) fields[1];
        JLabel errorMail = (JLabel) fields[2];
        JLabel errorPwd = (JLabel) fields[3];

        // === BOUTON LOGIN ===
        ActionListener loginAction = buildLoginConnection(serviceSQL, mail, pwd, errorMail, errorPwd);
        JButton login = new JButton("Login", 21, Font.PLAIN, loginAction, Color.GRAY, Color.BLACK);
        login.setPreferredSize(new Dimension(160, 45)); // mm que  RegisterView

     // === BOUTON CREATE ACCOUNT ===
        ActionListener createAccAction = e -> NavigationMenu.switchTo(new RegisterView(serviceSQL), false);
        JButton createAcc = new JButton("Create Account", 21, Font.PLAIN, createAccAction,
                new Color(0, 0, 220), Color.BLACK);
        createAcc.setPreferredSize(new Dimension(200, 45));

        panel.add(login);
        panel.add(createAcc);
        return panel;

    }

    // ==============================================================
    // === LOGIQUE DU LOGIN ===
    // ==============================================================
    private ActionListener buildLoginConnection(SQLService serviceSQL, JTextField mail, JPasswordField password,
                                                JLabel errorMail, JLabel errorPwd) {
        return e -> {
            String identifiant = mail.getText().trim();
            String pwd = new String(password.getPassword()).trim();

            errorMail.setVisible(false);
            errorPwd.setVisible(false);

            boolean hasError = false;

            if (identifiant.isEmpty()) { errorMail.setVisible(true); hasError = true; }
            if (pwd.isEmpty()) { errorPwd.setVisible(true); hasError = true; }
            if (hasError) return;

            try {
                if (ConnectionService.loginIsOk(serviceSQL, identifiant, pwd)) {
                    Contact contact = serviceSQL.getContactById(identifiant);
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
        };
    }

    // ==============================================================
    // === OUTIL DE FERMETURE ===
    // ==============================================================
    private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(LoginView.this);
        if (window != null) window.dispose();
    }
}
