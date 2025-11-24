package views.profile;

import services.CardService;
import services.SQLService;
import models.Contact;
import models.PaymentCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.UUID;

@SuppressWarnings("serial")
public class PaymentMethodAddDialog extends JDialog {

    private final SQLService serviceSQL;
    private final Contact contact;

    private JTextField txtHolder, txtNumber, txtExpMonth, txtExpYear, txtCvc;
    private boolean saved = false;

    public PaymentMethodAddDialog(Profile profile, Contact contact, SQLService serviceSQL) {
        super(SwingUtilities.getWindowAncestor(profile), "Ajouter une carte de paiement", ModalityType.APPLICATION_MODAL);
        this.serviceSQL = serviceSQL;
        this.contact = contact;

        loadContentPane();
        pack();
        setLocationRelativeTo(profile);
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

        JButton btnCancel = new JButton("Annuler");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnCancel.setPreferredSize(new Dimension(100, 40));
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton("Ajouter");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setPreferredSize(new Dimension(110, 40));
        btnSave.setBackground(new Color(33, 150, 243));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setBorderPainted(false);
        btnSave.addActionListener(e -> onSave());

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

    private void onSave() {
        try {
            String holder = txtHolder.getText().trim();
            String number = txtNumber.getText().replaceAll("\\s+", "");
            int mm = Integer.parseInt(txtExpMonth.getText().trim());
            int yy = Integer.parseInt(txtExpYear.getText().trim());
            String cvc = txtCvc.getText().trim();

            if (holder.isEmpty()) throw new IllegalArgumentException("Le nom du titulaire est requis.");
            if (!CardService.isValid(number)) throw new IllegalArgumentException("Numéro de carte invalide.");
            if (yy < 2100 || yy > 2025) throw new IllegalArgumentException("L'année doit être compris entre 2025 et 2100");
            if (mm < 1 || mm > 12) throw new IllegalArgumentException("Le mois doit être compris entre 01 et 12.");
            CardService.ensureNotExpired(mm, yy);
            if (cvc.length() < 3 || cvc.length() > 4) throw new IllegalArgumentException("CVC invalide.");

            String brand = CardService.detectBrand(number);
            String last4 = CardService.last4(number);
            String token = "tok_" + UUID.randomUUID().toString().replace("-", "");

            this.serviceSQL.insertPaymentCard(contact.getIdContact(), new PaymentCard(brand, last4, mm, yy, holder, token, "ACTIVE", this.contact));
            saved = true;
            JOptionPane.showMessageDialog(this, "Carte ajoutée avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur de validation", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
}
