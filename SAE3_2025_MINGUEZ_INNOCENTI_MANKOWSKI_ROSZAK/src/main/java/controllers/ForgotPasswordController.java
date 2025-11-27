package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import models.Contact;
import services.PasswordService;
import services.SQLService;
import views.log.ForgotPassword;

public class ForgotPasswordController implements ActionListener {

	private ForgotPassword view;
	private SQLService serviceSQL;
	
	public ForgotPasswordController(ForgotPassword view, SQLService serviceSQL) {
		this.view = view;
		this.serviceSQL = serviceSQL;
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

        if ("Change Password".equals(cmd)) {
            ChangePassword();
        } else {
            System.err.println("Commande inconnue ForgotPasswordController : " + cmd);
        }
	}
	
	 private void ChangePassword() {
	        String mail = view.getMail();
	        String pass1 = view.getNewPassword();
	        String pass2 = view.getConfirmPassword();

	        if (mail.isEmpty() || pass1.isEmpty() || pass2.isEmpty()) {
	            view.showMessage("Veuillez remplir tous les champs !");
	            return;
	        }

	        if (!pass1.equals(pass2)) {
	            view.showMessage("Les mots de passe ne correspondent pas !");
	            return;
	        }

	        try {
	            Contact contact = serviceSQL.selectContactByMail(mail);
	            if (contact == null) {
	                view.showMessage("Aucun compte trouvé avec cet email !");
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
	            view.showMessage("Mot de passe mis à jour avec succès !");
	            view.closeDialog();

	        } catch (SQLException ex) {
	            ex.printStackTrace();
	            view.showMessage("Erreur lors de la mise à jour du mot de passe !");
	        }
	    }

}
