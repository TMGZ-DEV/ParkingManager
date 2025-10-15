package views.log;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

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
public class LoginView extends JPanel{
	
	public LoginView(SQLService serviceSQL) {
	
		setLayout(new BorderLayout(25, 25));
		setBorder(BorderFactory.createEmptyBorder(200, 50, 250, 50));
		
		add(new JLabel("Login", 30, 1, Color.MAGENTA), BorderLayout.NORTH);
		
		JPanel center = new JPanel(new GridLayout(4, 2, 25, 25));
		
		center.add(new JLabel("Mail:", 20, 1, Color.BLACK));
		JTextField mail = new JTextField(0, 20);
		center.add(mail);
		
		
		center.add(new JLabel("Mot de Passe:", 23, 1, Color.BLACK));
		JPasswordField password = new JPasswordField(0, 20);
		center.add(password);
		
		JLabel errorMail = new JLabel("Remplir le mail !", 14, 1, Color.RED);
		center.add(errorMail);
		errorMail.setVisible(false);
		
		JLabel errorPwd = new JLabel("Remplir le mot de passe !", 14, 1, Color.RED);
		center.add(errorPwd);
		errorPwd.setVisible(false);
		
		ActionListener createAccAction = (e -> {
			NavigationMenu.switchTo(new RegisterView(serviceSQL), 500, 720, false);
		});
		JButton createAcc = new JButton("Create Account", 21, 1, createAccAction, Color.GRAY, Color.BLACK);
		center.add(createAcc);
		
		
		ActionListener loginConnection = buildLoginConnection(serviceSQL, mail, password, errorMail, errorPwd);
		JButton login = new JButton("Login", 21, 1, loginConnection, Color.MAGENTA, Color.BLACK);
		center.add(login);
		
		
		add(center, BorderLayout.CENTER);
		
	}

	private ActionListener buildLoginConnection(SQLService serviceSQL, JTextField mail, JPasswordField password,
			JLabel errorMail, JLabel errorPwd) {
		ActionListener loginConnection = (e -> {
			String identifiant = mail.getText();
			String pwd = new String(password.getPassword());
			
			if (identifiant.equals("") || identifiant.isEmpty()) {
				errorMail.setVisible(true);
			}
			if (pwd.equals("") || pwd.isEmpty()) {
				errorPwd.setVisible(true);
			}
	
			try {
				if (ConnectionService.loginIsOk(serviceSQL, identifiant, pwd)) {
					Contact contact = serviceSQL.getContactById(identifiant);
					ParkingManager frame = new ParkingManager(serviceSQL, contact);
					frame.setSize(1080, 720);
					frame.setVisible(true);
					closeWindow();
				} else {
					JOptionPane.showMessageDialog(this, "Le compte n'existe pas!");
				}
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});
		return loginConnection;
	}
	
	private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(LoginView.this);
        window.dispose();
	}
}
