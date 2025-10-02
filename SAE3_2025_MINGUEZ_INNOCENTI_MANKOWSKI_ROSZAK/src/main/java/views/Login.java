package views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import controllers.JButton;
import controllers.JLabel;
import controllers.JPasswordField;
import controllers.JTextField;
import services.ConnectionService;

@SuppressWarnings("serial")
public class Login extends JPanel{
	
	public Login() {
	
		setLayout(new BorderLayout(25, 25));
		setBorder(BorderFactory.createEmptyBorder(200, 50, 250, 50));
		
		add(new controllers.JLabel("Login", 30, 1, Color.MAGENTA), BorderLayout.NORTH);
		
		JPanel center = new JPanel(new GridLayout(4, 2, 25, 25));
		
		center.add(new controllers.JLabel("Mail:", 20, 1, Color.BLACK));
		JTextField mail = new JTextField(0, 20);
		center.add(mail);
		
		
		center.add(new controllers.JLabel("Mot de Passe:", 23, 1, Color.BLACK));
		JPasswordField password = new JPasswordField(0, 20);
		center.add(password);
		
		JLabel errorMail = new JLabel("Remplir le mail !", 14, 1, Color.RED);
		center.add(errorMail);
		errorMail.setVisible(false);
		
		JLabel errorPwd = new JLabel("Remplir le mot de passe !", 14, 1, Color.RED);
		center.add(errorPwd);
		errorPwd.setVisible(false);
		
		ActionListener createAccAction = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				NavigationMenu.switchTo(new Register(), 500, 720, false);
				
			}
		};
		JButton createAcc = new JButton("Create Account", 21, 1, createAccAction, Color.GRAY, Color.BLACK);
		center.add(createAcc);
		
		
		ActionListener loginConnection = new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				String identifiant = mail.getText();
				String pwd = new String(password.getPassword());
				
				if (identifiant == "" || identifiant.isEmpty()) {
					errorMail.setVisible(true);
				}
				if (pwd == "" || pwd.isEmpty()) {
					errorPwd.setVisible(true);
				}
		
				if (ConnectionService.loginIsOk(identifiant, pwd)) {
					//NavigationMenu.switchTo(ParkingManager.getParkingManager(), 1080, 720, true);
				} else {

				}
				
				
				
				
			}
			
		};
		JButton login = new JButton("Login", 21, 1, loginConnection, Color.MAGENTA, Color.BLACK);
		center.add(login);
		
		
		add(center, BorderLayout.CENTER);
		
	}
}
