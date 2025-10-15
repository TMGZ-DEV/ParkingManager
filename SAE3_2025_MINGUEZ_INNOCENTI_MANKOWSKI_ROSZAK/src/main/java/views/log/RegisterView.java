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
import models.Register;
import services.ConnectionService;
import services.PasswordService;
import services.SQLService;
import views.NavigationMenu;
import views.ParkingManager;
import views.refactor.JButton;
import views.refactor.JLabel;
import views.refactor.JPasswordField;
import views.refactor.JTextField;

@SuppressWarnings("serial")
public class RegisterView extends JPanel {
	


	public RegisterView(SQLService serviceSQL) {
		setLayout(new BorderLayout(25, 25));
		setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
		
		add(new JLabel("Welcome", 27, 1, Color.MAGENTA), BorderLayout.NORTH);
		
		JPanel center = new JPanel(new GridLayout(7, 2, 25, 25));
		
		center.add(new JLabel("Nom:", 20, 1, Color.BLACK));
		JTextField firstName = new JTextField(0, 20);
		center.add(firstName);
		
		center.add(new JLabel("Prénom:", 20, 1, Color.BLACK));
		JTextField lastName = new JTextField(0, 20);
		center.add(lastName);
		
		center.add(new JLabel("Tel:", 20, 1, Color.BLACK));
		JTextField phone = new JTextField(0, 20);
		center.add(phone);
		
		center.add(new JLabel("Mail:", 20, 1, Color.BLACK));
		JTextField mail = new JTextField(0, 20);
		center.add(mail);
		
		center.add(new JLabel("Mot de Passe:", 23, 1, Color.BLACK));
		JPasswordField password = new JPasswordField(0, 20);
		center.add(password);
		
		center.add(new JLabel("Confirmation:", 23, 1, Color.BLACK));
		JPasswordField confirmPassword = new JPasswordField(0, 20);
		center.add(confirmPassword);
		
		ActionListener loginAction = (e -> {
			NavigationMenu.switchTo(new LoginView(serviceSQL), 500, 720, false);
		});
		
		JButton login = new JButton("Login", 21, 1, loginAction, Color.GRAY, Color.BLACK);
		center.add(login);
		
		ActionListener createAccountAction = buildCreateAccount(serviceSQL, firstName, lastName, phone, mail, password,
				confirmPassword);

		
		JButton createAcc = new JButton("Create Account", 21, 1, createAccountAction, Color.MAGENTA, Color.BLACK);
		center.add(createAcc);
		
		add(center, BorderLayout.CENTER);
		
		JPanel panel = new JPanel();
		add(panel, BorderLayout.SOUTH);
		
		ActionListener temp = (e -> {
			ParkingManager frame;
			try {
				frame = new ParkingManager(serviceSQL, serviceSQL.getContactById("admin"));
				frame.setSize(1080, 720);
				frame.setVisible(true);
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		
			closeWindow();
		});
		JButton btnNewButton = new JButton("New button", 21, 1 , temp, Color.gray,Color.black);

		
		panel.add(btnNewButton);
		
	}

	private ActionListener buildCreateAccount(SQLService serviceSQL, JTextField firstName, JTextField lastName,
			JTextField phone, JTextField mail, JPasswordField password, JPasswordField confirmPassword) {
		ActionListener createAccountAction = (e -> {			
			if (Register.anyFieldIsEmpty(firstName.getText(), lastName.getText(), phone.getText(), 
					mail.getText(), new String(password.getPassword()), 
					new String(confirmPassword.getPassword()))) {
				JOptionPane.showMessageDialog(this, "Remplir les champs !");
			} else {
				if (Register.confirmPasswordIsOk(new String(password.getPassword()), new String(confirmPassword.getPassword()))) {
					try {
						if (ConnectionService.registerNotExist(serviceSQL, mail.getText())) {
							Contact contact = new Contact(lastName.getText(), firstName.getText(), phone.getText(), mail.getText(), PasswordService.hashPassword(new String(password.getPassword()).trim()));
							serviceSQL.insertContact(contact);
							ParkingManager frame = new ParkingManager(serviceSQL, contact);
							frame.setSize(1080, 720);
							frame.setVisible(true);
							closeWindow();
						} else {
							JOptionPane.showMessageDialog(this, "Compte déjà existant !");
						}
					} catch (SQLException e1) {
						e1.printStackTrace();
					}
				} else {
					JOptionPane.showMessageDialog(this, "Le mot de passe de confirmation est incorrect !");
				}

			}
			
		});
		return createAccountAction;
	}
	
	private void closeWindow() {
        Window window = SwingUtilities.getWindowAncestor(RegisterView.this);
        window.dispose();
	}
	
	
}
