package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import models.Contact;
import models.Register;
import models.dao.DaoContact;
import services.ConnectionService;
import services.PasswordService;
import views.ParkingManager;
import views.log.LoginView;
import views.log.RegisterView;

public class RegisterController implements ActionListener {

	private RegisterView view;
	
	public RegisterController(RegisterView view) {
		this.view = view;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();

        switch (cmd) {
            case "Login":
                GoToLogin();
                break;

            case "Create Account":
                CreateAccount();
                break;

            case "Admin Login":
                AdminLogin();
                break;

            default:
                System.err.println("Commande inconnue RegisterController : " + cmd);
        }
		
	}
	
	// ---------- NAVIGATION : retour à la page Login ----------
    private void GoToLogin() {
        MainController.switchTo(new LoginView(), false);
    }

    // ---------- LOGIQUE DE CRÉATION DE COMPTE ----------
    private void CreateAccount() {
        String firstName = view.getFirstName();
        String lastName  = view.getLastName();
        String phone     = view.getPhone();
        String mail      = view.getMail();
        String pass      = view.getPassword();
        String confirm   = view.getConfirmPassword();

        // Vérif champs vides
        if (Register.anyFieldIsEmpty(firstName, lastName, phone, mail, pass, confirm)) {
            view.showMessage("Veuillez remplir tous les champs !");
            return;
        }

        // Vérif confirmation mot de passe
        if (!Register.confirmPasswordIsOk(pass, confirm)) {
            view.showMessage("Le mot de passe de confirmation est incorrect !");
            return;
        }

        try {
            // Vérifier que le mail n'existe pas déjà
            if (ConnectionService.registerNotExist(mail)) {

                Contact contact = new Contact(
                        lastName,
                        firstName,
                        phone,
                        mail,
                        PasswordService.hashPassword(pass.trim())
                );

                DaoContact dao = new DaoContact();
                dao.create(contact);

                // On ouvre directement l'app principale
                new ParkingManager(contact);
                view.closeWindow();

            } else {
                view.showMessage("Un compte avec cet email existe déjà !");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Erreur lors de la création du compte.");
        }
    }

    // ---------- LOGIN ADMIN TEMPORAIRE ----------
    private void AdminLogin() {
        try {
            if (ConnectionService.loginIsOk("admin", "$iutinfo")) {
            	DaoContact dao = new DaoContact();
                Contact contact = dao.findByMail("admin");
                ParkingManager parent = new ParkingManager(contact);
                parent.setVisible(true);
                view.closeWindow();
            } else {
                view.showMessage("Le compte n'existe pas !");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Erreur lors de la connexion admin.");
        }
    }
}
