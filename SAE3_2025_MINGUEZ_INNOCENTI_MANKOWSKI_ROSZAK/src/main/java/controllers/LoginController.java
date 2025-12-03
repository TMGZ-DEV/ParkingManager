package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

import models.Contact;
import models.dao.DaoContact;
import services.ConnectionService;
import views.ParkingManager;
import views.log.ForgotPassword;
import views.log.LoginView;
import views.log.RegisterView;

public class LoginController implements ActionListener {

	private LoginView view;
	
	public LoginController(LoginView view) {
        this.view = view;
        
	}
	
	@Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        switch (cmd) {
            case "Login":
                Login();
                break;

            case "Create Account":
                CreateAccount();
                break;

            default:
                System.err.println("Commande inconnue LoginController : " + cmd);
        }
    }
	
	public MouseAdapter getForgotPasswordMouseListener() {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new ForgotPassword();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                view.getForgotPwdLink().setForeground(new java.awt.Color(255, 0, 0));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                view.getForgotPwdLink().setForeground(new java.awt.Color(0, 0, 200));
            }
        };
    }
	
	private void Login() {
        String identifiant = view.getIdentifiant();
        String pwd = view.getPassword();

        view.clearErrors();
        boolean hasError = false;

        if (identifiant.isEmpty()) {
            view.showMailError(true);
            hasError = true;
        }
        if (pwd.isEmpty()) {
            view.showPasswordError(true);
            hasError = true;
        }
        if (hasError) return;

        try {
            if (ConnectionService.loginIsOk(identifiant, pwd)) {
            	DaoContact dao = new DaoContact();
                Contact contact = dao.findByMail(identifiant);
                new ParkingManager(contact);
                view.closeWindow();
            } else {
                if (ConnectionService.registerNotExist(identifiant)) {
                    view.showMessage("Compte inexistant.");
                } else {
                    view.showMessage("Email ou mot de passe incorrect.");
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Erreur lors de la connexion à la base de données.");
        }
    }

    private void CreateAccount() {
        MainController.switchTo(new RegisterView(), false);
    }
}
