package views.profile;

import services.SQLService;
import models.Contact;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import controllers.PaymentMethodAddController;

import java.awt.*;

public class PaymentMethodAddDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	
	private final SQLService serviceSQL;
    private final Contact contact;

    private JTextField txtHolder;
    private JTextField txtNumber;
    private JTextField txtExpMonth;
    private JTextField txtExpYear;
    private JTextField txtCvc;

    private JButton btnSave;
    private JButton btnCancel;
    
    private boolean saved = false;

    public PaymentMethodAddDialog(Profile profile, Contact contact, SQLService serviceSQL) {
        super(SwingUtilities.getWindowAncestor(profile), "Ajouter une carte de paiement", ModalityType.APPLICATION_MODAL);
        this.serviceSQL = serviceSQL;
        this.contact = contact;

        loadContentPane();
        pack();
        setLocationRelativeTo(profile);
        
        PaymentMethodAddController controller =
                new PaymentMethodAddController(this, serviceSQL, contact);

        btnSave.addActionListener(controller);
    }

    private void loadContentPane() {
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);

        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(Color.WHITE);

        // Titre
        JLabel titleLabel = new JLabel("Ajouter une carte de paiement");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Message informatif
        JLabel infoLabel = new JLabel("<html>Veuillez saisir les informations de votre carte ci-dessous.</html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(120, 120, 120));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(infoLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Champs
        addTextField(mainPanel, "Nom du titulaire", txtHolder = createTextField());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        addTextField(mainPanel, "Numéro de carte", txtNumber = createTextField());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        addTextField(mainPanel, "Mois d'expiration (MM)", txtExpMonth = createTextField());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        addTextField(mainPanel, "Année d'expiration (YYYY)", txtExpYear = createTextField());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        addTextField(mainPanel, "CVC", txtCvc = createTextField());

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

        btnSave = new JButton("Ajouter");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setPreferredSize(new Dimension(110, 40));
        btnSave.setBackground(new Color(33, 150, 243));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setBorderPainted(false);

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);
        add(buttonPanel, BorderLayout.SOUTH);


    }

    private JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        textField.setAlignmentX(Component.LEFT_ALIGNMENT);
        return textField;
    }

    private void addTextField(JPanel panel, String labelText, JTextField textField) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(100, 100, 100));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);

        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(textField);
    }

    // Méthodes pour controleur
    
    public JTextField getTxtHolder() {
        return txtHolder;
    }

    public JTextField getTxtNumber() {
        return txtNumber;
    }

    public JTextField getTxtExpMonth() {
        return txtExpMonth;
    }

    public JTextField getTxtExpYear() {
        return txtExpYear;
    }

    public JTextField getTxtCvc() {
        return txtCvc;
    }

    public SQLService getServiceSQL() {
        return serviceSQL;
    }

    public Contact getContact() {
        return contact;
    }

    public void setSaved(boolean saved) {
        this.saved = saved;
    }

    public boolean isSaved() {
        return saved;
    }

    public void showMessage(String msg, String title, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }

    public void closeDialog() {
        dispose();
    }
}
