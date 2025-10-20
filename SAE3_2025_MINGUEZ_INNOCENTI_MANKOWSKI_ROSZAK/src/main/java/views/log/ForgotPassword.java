package views.log;

import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import javax.swing.*;

import services.PasswordService;
import services.SQLService;
import models.Contact;

@SuppressWarnings("serial")
public class ForgotPassword extends JDialog {

    public ForgotPassword(SQLService serviceSQL) {
        setTitle("Réinitialiser le mot de passe");
        setModal(true);
        setSize(420, 360);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // === TITRE ===
        JLabel title = new JLabel("Réinitialiser le mot de passe");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(0, 0, 200));
        gbc.gridwidth = 2;
        panel.add(title, gbc);
        gbc.gridy++;

        gbc.gridwidth = 1;

        // === CHAMP EMAIL ===
        panel.add(new JLabel("Adresse mail :"), gbc);
        gbc.gridx = 1;
        JTextField mailField = new JTextField(20);
        panel.add(mailField, gbc);
        gbc.gridy++;
        gbc.gridx = 0;

        // === NOUVEAU MOT DE PASSE ===
        panel.add(new JLabel("Nouveau mot de passe :"), gbc);
        gbc.gridx = 1;
        JPasswordField newPwd = new JPasswordField(20);
        panel.add(newPwd, gbc);
        gbc.gridy++;
        gbc.gridx = 0;

        // === CONFIRMATION MOT DE PASSE ===
        panel.add(new JLabel("Confirmez le mot de passe :"), gbc);
        gbc.gridx = 1;
        JPasswordField confirmPwd = new JPasswordField(20);
        panel.add(confirmPwd, gbc);
        gbc.gridy++;
        gbc.gridx = 0;

        // === BOUTON VALIDATION ===
        JButton btnChange = new JButton("Changer le mot de passe");
        btnChange.setBackground(new Color(0, 0, 200));
        btnChange.setForeground(Color.WHITE);
        btnChange.setFocusPainted(false);

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(btnChange, gbc);

        add(panel, BorderLayout.CENTER);

        // === ACTION DU BOUTON ===
        btnChange.addActionListener(e -> {
            String mail = mailField.getText().trim();
            String pass1 = new String(newPwd.getPassword()).trim();
            String pass2 = new String(confirmPwd.getPassword()).trim();

            if (mail.isEmpty() || pass1.isEmpty() || pass2.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs !");
                return;
            }

            if (!pass1.equals(pass2)) {
                JOptionPane.showMessageDialog(this, "Les mots de passe ne correspondent pas !");
                return;
            }

            try {
                Contact contact = serviceSQL.getContactById(mail);
                if (contact == null) {
                    JOptionPane.showMessageDialog(this, "Aucun compte trouvé avec cet email !");
                    return;
                }

                // Hash du nouveau mot de passe
                String newHashed = PasswordService.hashPassword(pass1);

                // Nouveau contact avec mot de passe mis à jour
                Contact updated = new Contact(
                        contact.getFirstName(),
                        contact.getLastName(),
                        contact.getPhone(),
                        contact.getMail(),
                        newHashed,
                        contact.getAdress(),
                        contact.getPostalCode(),
                        contact.getCity(),
                        contact.getCountry()
                );

                serviceSQL.updateContact(updated);
                JOptionPane.showMessageDialog(this, "Mot de passe mis à jour avec succès !");
                dispose();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erreur lors de la mise à jour du mot de passe !");
            }
        });

        setVisible(true);
    }
}
