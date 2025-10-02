package views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import controllers.JButton;
import controllers.JPasswordField;
import controllers.JTextField;
import services.ConnectionService;

@SuppressWarnings("serial")
public class Register extends JPanel {


	public Register() {
		setLayout(new BorderLayout(25, 25));
		setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
		
		add(new controllers.JLabel("Welcome", 27, 1, Color.MAGENTA), BorderLayout.NORTH);
		
		JPanel center = new JPanel(new GridLayout(7, 2, 25, 25));
		
		center.add(new controllers.JLabel("Nom:", 20, 1, Color.BLACK));
		JTextField firstName = new JTextField(0, 20);
		center.add(firstName);
		
		center.add(new controllers.JLabel("Prénom:", 20, 1, Color.BLACK));
		JTextField lastName = new JTextField(0, 20);
		center.add(lastName);
		
		center.add(new controllers.JLabel("Tel:", 20, 1, Color.BLACK));
		JTextField phone = new JTextField(0, 20);
		center.add(phone);
		
		center.add(new controllers.JLabel("Mail:", 20, 1, Color.BLACK));
		JTextField mail = new JTextField(0, 20);
		center.add(mail);
		
		center.add(new controllers.JLabel("Mot de Passe:", 23, 1, Color.BLACK));
		JPasswordField password = new JPasswordField(0, 20);
		center.add(password);
		
		center.add(new controllers.JLabel("Confirmation:", 23, 1, Color.BLACK));
		JTextField confirmPassword = new JTextField(0, 20);
		center.add(confirmPassword);
		
		ActionListener loginAction = (e -> {
			NavigationMenu.switchTo(new Login(), 500, 720, false);
		});
		
		JButton login = new JButton("Login", 21, 1, loginAction, Color.GRAY, Color.BLACK);
		center.add(login);
		
		ActionListener createAccountAction = new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if (anyFieldIsEmpty(firstName.getText(), lastName.getText(), phone.getText(), 
						mail.getText(), new String(password.getPassword()), 
						confirmPassword.getText())) {
					// Error 
				} else if (ConnectionService.registerNotExist(mail.getText())) {
					// Naviguation
				} else {
					// login existant
				}
				

			}
		};
		
		JButton createAcc = new JButton("Create Account", 21, 1, createAccountAction, Color.MAGENTA, Color.BLACK);
		center.add(createAcc);
		
		add(center, BorderLayout.CENTER);
		
		JPanel panel = new JPanel();
		add(panel, BorderLayout.SOUTH);
		
		ActionListener temp = (e -> {
			ParkingManager frame = new ParkingManager();
			frame.setSize(1080, 720);
			frame.setVisible(true);
		
			closeWindow();
		});
		JButton btnNewButton = new JButton("New button", 21, 1 , temp, Color.gray,Color.black);

		
		panel.add(btnNewButton);
		
	}
	
	private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(Register.this);
        window.dispose();
	}
	
	
	public static boolean anyFieldIsEmpty(String firstName, String lastName, String phone, String mail, String pwd, String confirmPwd) {
		if (firstName == "" || firstName.isEmpty()) { return false; }
		if (lastName == "" || lastName.isEmpty()) {	return false; }
		if (phone == "" || phone.isEmpty()) { return false;	}
		if (mail == "" || mail.isEmpty()) {	return false;}
		if (pwd == "" || pwd.isEmpty()) { return false; }
		if (confirmPwd == "" || confirmPwd.isEmpty()) { return false; }
		return true;
	}
}
