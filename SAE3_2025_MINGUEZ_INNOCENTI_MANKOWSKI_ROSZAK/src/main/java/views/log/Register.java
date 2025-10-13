package views.log;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import services.ConnectionService;
import services.SQLService;
import views.NavigationMenu;
import views.ParkingManager;
import views.refactor.JButton;
import views.refactor.JPasswordField;
import views.refactor.JTextField;

@SuppressWarnings("serial")
public class Register extends JPanel {


	public Register(SQLService serviceSQL) {
		setLayout(new BorderLayout(25, 25));
		setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
		
		add(new views.refactor.JLabel("Welcome", 27, 1, Color.MAGENTA), BorderLayout.NORTH);
		
		JPanel center = new JPanel(new GridLayout(7, 2, 25, 25));
		
		center.add(new views.refactor.JLabel("Nom:", 20, 1, Color.BLACK));
		JTextField firstName = new JTextField(0, 20);
		center.add(firstName);
		
		center.add(new views.refactor.JLabel("Prénom:", 20, 1, Color.BLACK));
		JTextField lastName = new JTextField(0, 20);
		center.add(lastName);
		
		center.add(new views.refactor.JLabel("Tel:", 20, 1, Color.BLACK));
		JTextField phone = new JTextField(0, 20);
		center.add(phone);
		
		center.add(new views.refactor.JLabel("Mail:", 20, 1, Color.BLACK));
		JTextField mail = new JTextField(0, 20);
		center.add(mail);
		
		center.add(new views.refactor.JLabel("Mot de Passe:", 23, 1, Color.BLACK));
		JPasswordField password = new JPasswordField(0, 20);
		center.add(password);
		
		center.add(new views.refactor.JLabel("Confirmation:", 23, 1, Color.BLACK));
		JTextField confirmPassword = new JTextField(0, 20);
		center.add(confirmPassword);
		
		ActionListener loginAction = (e -> {
			NavigationMenu.switchTo(new Login(serviceSQL), 500, 720, false);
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
				} else
					try {
						if (ConnectionService.registerNotExist(serviceSQL, mail.getText())) {
							// Naviguation
						} else {
							// login existant
						}
					} catch (SQLException e1) {
						// TODO Auto-generated catch block
						e1.printStackTrace();
					}
				

			}
		};
		
		JButton createAcc = new JButton("Create Account", 21, 1, createAccountAction, Color.MAGENTA, Color.BLACK);
		center.add(createAcc);
		
		add(center, BorderLayout.CENTER);
		
		JPanel panel = new JPanel();
		add(panel, BorderLayout.SOUTH);
		
		ActionListener temp = (e -> {
			ParkingManager frame = new ParkingManager(serviceSQL);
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
