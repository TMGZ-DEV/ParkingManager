package views;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import views.refactor.JButton;
import views.refactor.JPasswordField;
import views.refactor.JTextField;

@SuppressWarnings("serial")
public class Register extends JPanel {


	public Register() {
		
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
		JTextField tel = new JTextField(0, 20);
		center.add(tel);
		
		center.add(new views.refactor.JLabel("Mail:", 20, 1, Color.BLACK));
		JTextField mail = new JTextField(0, 20);
		center.add(mail);
		
		center.add(new views.refactor.JLabel("Mot de Passe:", 23, 1, Color.BLACK));
		JPasswordField password = new JPasswordField(0, 20);
		center.add(password);
		
		center.add(new views.refactor.JLabel("Confirmation:", 23, 1, Color.BLACK));
		JTextField confirmPassword = new JTextField(0, 20);
		center.add(confirmPassword);
		
		ActionListener loginAction = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				NavigationMenu.switchTo(new Login());
			}
		};
		
		JButton login = new JButton("Login", 21, 1, loginAction, Color.GRAY, Color.BLACK);
		center.add(login);
		
		JButton createAcc = new JButton("Create Account", 21, 1, null, Color.MAGENTA, Color.BLACK);
		center.add(createAcc);
		
		add(center, BorderLayout.CENTER);
		
	}
}
