package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import javax.swing.JOptionPane;

import models.Contact;
import services.PasswordService;
import services.SQLService;
import views.profile.ChangePasswordDialog;

public class ChangePasswordController implements ActionListener{

	private ChangePasswordDialog view;
    private SQLService serviceSQL;
    private Contact contact;
    
    public ChangePasswordController(ChangePasswordDialog view, SQLService serviceSQL,
            Contact contact) {
    	this.view = view;
    	this.serviceSQL = serviceSQL;
    	this.contact = contact;
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("Modifier".equals(cmd)) {
            ChangePassword();
        }
    }
    
    private void ChangePassword() {
        String currentPassword =
                new String(view.getTxtCurrentPassword().getPassword());
        String newPassword =
                new String(view.getTxtNewPassword().getPassword());
        String confirmPassword =
                new String(view.getTxtConfirmPassword().getPassword());

        // Validation de base
        if (currentPassword.isEmpty() ||
            newPassword.isEmpty() ||
            confirmPassword.isEmpty()) {

            view.showMessage(
                    "Tous les champs sont requis.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Vérifier mot de passe actuel (BCrypt)
        if (!PasswordService.verify(currentPassword, contact.getPasswordHash())) {
            view.showMessage(
                    "Le mot de passe actuel est incorrect.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Longueur minimale
        if (newPassword.length() < 8) {
            view.showMessage(
                    "Le nouveau mot de passe doit contenir au moins 8 caractères.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Confirmation
        if (!newPassword.equals(confirmPassword)) {
            view.showMessage(
                    "Les nouveaux mots de passe ne correspondent pas.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Mise à jour en base
        try {
            String newHash = PasswordService.hashPassword(newPassword);
            serviceSQL.updatePasswordHashByMail(contact.getMail(), newHash);

            // On met à jour aussi l'objet contact en mémoire si besoin
            contact = new Contact(
                    contact.getIdContact(),
                    contact.getFirstName(),
                    contact.getLastName(),
                    contact.getPhone(),
                    contact.getMail(),
                    newHash,
                    contact.getAdress(),
                    contact.getPostalCode(),
                    contact.getCity(),
                    contact.getCountry()
            );
            view.setContact(contact);

            view.showMessage(
                    "Mot de passe modifié avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE
            );

            view.closeDialog();

        } catch (SQLException ex) {
            view.showMessage(
                    "Erreur lors de la modification du mot de passe : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
