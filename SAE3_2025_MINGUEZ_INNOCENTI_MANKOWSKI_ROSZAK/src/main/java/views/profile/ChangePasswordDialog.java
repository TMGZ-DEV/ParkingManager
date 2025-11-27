package views.profile;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import controllers.ChangePasswordController;
import models.Contact;
import services.SQLService;

public class ChangePasswordDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	
	private SQLService serviceSQL;
    private Contact contact;
    
    private JPasswordField txtCurrentPassword;
    private JPasswordField txtNewPassword;
    private JPasswordField txtConfirmPassword;
    
    private JButton btnChange;
    private JButton btnCancel;

	public ChangePasswordDialog(Profile profile, SQLService serviceSQL, Contact contact) {
		super(SwingUtilities.getWindowAncestor(profile), "Changer le mot de passe", ModalityType.APPLICATION_MODAL);
        this.serviceSQL = serviceSQL;
        this.contact = contact;
        
        loadContentPane();
        pack();
        setLocationRelativeTo(profile);
        
        ChangePasswordController controller =
                new ChangePasswordController(this, serviceSQL, contact);

        btnChange.addActionListener(controller);
	}
	
	private void loadContentPane() {
		setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(Color.WHITE);
        
        // Titre
        JLabel titleLabel = new JLabel("Changer votre mot de passe");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        // Message informatif
        JLabel infoLabel = new JLabel("<html>Votre mot de passe doit contenir au moins 8 caractères.</html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(120, 120, 120));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(infoLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Mot de passe actuel
        addPasswordField(mainPanel, "Mot de passe actuel", txtCurrentPassword = createPasswordField());
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Nouveau mot de passe
        addPasswordField(mainPanel, "Nouveau mot de passe", txtNewPassword = createPasswordField());
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Confirmer le mot de passe
        addPasswordField(mainPanel, "Confirmer le nouveau mot de passe", txtConfirmPassword = createPasswordField());
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        buttonPanel.setBackground(Color.WHITE);
        
        btnCancel = new JButton("Annuler");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnCancel.setPreferredSize(new Dimension(100, 40));
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        btnCancel.setFocusPainted(false);
        
        btnChange = new JButton("Modifier");
        btnChange.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnChange.setPreferredSize(new Dimension(110, 40));
        btnChange.setBackground(new Color(33, 150, 243));
        btnChange.setForeground(Color.WHITE);
        btnChange.setFocusPainted(false);
        btnChange.setBorderPainted(false);
        
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnChange);
        
        add(buttonPanel, BorderLayout.SOUTH);
        
        setPreferredSize(new Dimension(540, 456));
	}
	
	private JPasswordField createPasswordField() {
        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        return passwordField;
    }
    
    private void addPasswordField(JPanel panel, String labelText, JPasswordField passwordField) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(100, 100, 100));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(passwordField);
    }
    
    // Méthodes pour controlleur
    
    public JPasswordField getTxtCurrentPassword() {
        return txtCurrentPassword;
    }

    public JPasswordField getTxtNewPassword() {
        return txtNewPassword;
    }

    public JPasswordField getTxtConfirmPassword() {
        return txtConfirmPassword;
    }

    public SQLService getServiceSQL() {
        return serviceSQL;
    }

    public Contact getContact() {
        return contact;
    }

    public void setContact(Contact contact) {
        this.contact = contact;
    }

    public void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    public void closeDialog() {
        dispose();
    }

}
