package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import javax.swing.JOptionPane;

import models.Contact;
import models.dao.DaoContact;
import services.PasswordService;
import views.profile.ChangePasswordDialog;

public class ChangePasswordController implements ActionListener {

    private ChangePasswordDialog view;
    private Contact contact;
    private DaoContact daoContact;

    public ChangePasswordController(ChangePasswordDialog view, Contact contact) {
        this.view = view;
        this.contact = contact;
        this.daoContact = new DaoContact();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("Modifier".equals(cmd)) {
            ChangePassword();
        }

        if ("Annuler".equals(cmd)) {
            close();
        }
    }

    private void ChangePassword() {
        String currentPassword = new String(view.getTxtCurrentPassword().getPassword());
        String newPassword = new String(view.getTxtNewPassword().getPassword());
        String confirmPassword = new String(view.getTxtConfirmPassword().getPassword());

        // Validation de base - afficher les astérisques rouges pour les champs vides
        boolean currentEmpty = currentPassword.isEmpty();
        boolean newEmpty = newPassword.isEmpty();
        boolean confirmEmpty = confirmPassword.isEmpty();

        if (currentEmpty || newEmpty || confirmEmpty) {
            view.showFieldErrors(currentEmpty, newEmpty, confirmEmpty);
            return;
        }

        // Effacer les erreurs si tous les champs sont remplis
        view.clearFieldErrors();

        // Vérifier mot de passe actuel (BCrypt)
        if (!PasswordService.verify(currentPassword, contact.getPasswordHash())) {
            view.showMessage(
                    "Le mot de passe actuel est incorrect.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Longueur minimale
        if (newPassword.length() < 8) {
            view.showMessage(
                    "Le nouveau mot de passe doit contenir au moins 8 caractères.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirmation
        if (!newPassword.equals(confirmPassword)) {
            view.showMessage(
                    "Les nouveaux mots de passe ne correspondent pas.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Mise à jour en base
        try {
            String newHash = PasswordService.hashPassword(newPassword);
            this.daoContact.updatePasswordByMail(contact.getMail(), newHash);

            // On met à jour aussi l'objet contact en mémoire si besoin
            contact = new Contact(
                    contact.getIdContact(),
                    contact.getFirstName(),
                    contact.getLastName(),
                    contact.getPhone(),
                    contact.getMail(),
                    newHash,
                    contact.getAddress(),
                    contact.getPostalCode(),
                    contact.getCity(),
                    contact.getCountry());
            view.setContact(contact);

            view.showMessage(
                    "Mot de passe modifié avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);

            view.closeDialog();

        } catch (SQLException ex) {
            view.showMessage(
                    "Erreur lors de la modification du mot de passe : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void close() {
        this.view.closeDialog();
    }
}
