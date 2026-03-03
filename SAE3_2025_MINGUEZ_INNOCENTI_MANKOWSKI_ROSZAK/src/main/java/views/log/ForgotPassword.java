package views.log;

import java.awt.*;
import javax.swing.*;

import controllers.ForgotPasswordController;

@SuppressWarnings("serial")
public class ForgotPassword extends JDialog {

	private JTextField mail;
    private JPasswordField newPwd;
    private JPasswordField confirmPwd;
    private JButton btnChange;
	
    public ForgotPassword() {
        setTitle("Réinitialiser le mot de passe");
        setModal(true);
        setSize(420, 360);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;

        // === TITRE ===
        JLabel title = new JLabel("Réinitialiser le mot de passe");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(0, 0, 200));
        gbc.gridwidth = 2;
        panel.add(title, gbc);
        gbc.gridy++;

        gbc.gridwidth = 1;

        // === CHAMP EMAIL ===
        panel.add(new JLabel("Adresse mail :"), gbc);
        gbc.gridx = 1;
        mail = new JTextField(20);
        panel.add(mail, gbc);
        gbc.gridy++;
        gbc.gridx = 0;

        // === NOUVEAU MOT DE PASSE ===
        panel.add(new JLabel("Nouveau mot de passe :"), gbc);
        gbc.gridx = 1;
        newPwd = new JPasswordField(20);
        panel.add(newPwd, gbc);
        gbc.gridy++;
        gbc.gridx = 0;

        // === CONFIRMATION MOT DE PASSE ===
        panel.add(new JLabel("Confirmez le mot de passe :"), gbc);
        gbc.gridx = 1;
        confirmPwd = new JPasswordField(20);
        panel.add(confirmPwd, gbc);
        gbc.gridy++;
        gbc.gridx = 0;

        // === BOUTON VALIDATION ===
        btnChange = new JButton("Changer le mot de passe");
        btnChange.setBackground(new Color(0, 0, 200));
        btnChange.setForeground(Color.WHITE);
        btnChange.setFocusPainted(false);
        btnChange.setActionCommand("Change Password");

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(btnChange, gbc);

        add(panel, BorderLayout.CENTER);

        ForgotPasswordController controller = new ForgotPasswordController(this);
        btnChange.addActionListener(controller);
        
        setVisible(true);
    }
    
    // Méthodes utiles
    
    public String getMail() {
        return this.mail.getText().trim();
    }

    public String getNewPassword() {
        return new String(this.newPwd.getPassword()).trim();
    }

    public String getConfirmPassword() {
        return new String(this.confirmPwd.getPassword()).trim();
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    public void closeDialog() {
        dispose();
    }
}
