package views.profile;

import services.SQLService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

@SuppressWarnings("serial")
public class PaymentMethodEditDialog extends JDialog {

    private final SQLService serviceSQL;
    private final int idPaymentMethod;
    private final Profile profile;

    private JTextField txtBrand, txtMasked, txtExpMonth, txtExpYear;
    private JComboBox<String> cmbStatus;
    private boolean saved = false;

    public PaymentMethodEditDialog(Profile profile, SQLService serviceSQL,
                                   int idPaymentMethod, String brand, String masked,
                                   int expMonth, int expYear, String status) {

        super(SwingUtilities.getWindowAncestor(profile), "Modifier une carte de paiement", ModalityType.APPLICATION_MODAL);
        this.serviceSQL = serviceSQL;
        this.idPaymentMethod = idPaymentMethod;
        this.profile = profile;

        loadContentPane(brand, masked, expMonth, expYear, status);
        pack();
        setLocationRelativeTo(profile);
    }

    private void loadContentPane(String brand, String masked, int expMonth, int expYear, String status) {
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(Color.WHITE);

        // Titre
        JLabel titleLabel = new JLabel("Modifier une carte de paiement");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel infoLabel = new JLabel("<html>Vous pouvez mettre à jour les informations d'expiration ou désactiver cette carte.</html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(120, 120, 120));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(infoLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // Champs
        txtBrand = createTextField(brand);
        txtBrand.setEditable(false);
        addField(mainPanel, "Marque", txtBrand);

        txtMasked = createTextField(masked);
        txtMasked.setEditable(false);
        addField(mainPanel, "Numéro de carte (masqué)", txtMasked);

        txtExpMonth = createTextField(String.format("%02d", expMonth));
        addField(mainPanel, "Mois d'expiration (MM)", txtExpMonth);

        txtExpYear = createTextField(String.valueOf(expYear));
        addField(mainPanel, "Année d'expiration (YYYY)", txtExpYear);

        cmbStatus = new JComboBox<>(new String[]{"ACTIVE", "DISABLED"});
        cmbStatus.setSelectedItem(status);
        cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbStatus.setMaximumSize(new Dimension(300, 40)); // même taille que les champs
        cmbStatus.setPreferredSize(new Dimension(300, 40));
        cmbStatus.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(5, 10, 5, 10)
        ));
        addField(mainPanel, "Statut", cmbStatus);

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

        JButton btnSave = new JButton("Enregistrer");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setPreferredSize(new Dimension(120, 40));
        btnSave.setBackground(new Color(33, 150, 243));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setBorderPainted(false);
        btnSave.addActionListener(e -> onSave());

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSave);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JTextField createTextField(String text) {
        JTextField textField = new JTextField(text);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textField.setMaximumSize(new Dimension(300, 40));
        textField.setPreferredSize(new Dimension(300, 40));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        textField.setAlignmentX(Component.LEFT_ALIGNMENT);
        return textField;
    }

    private void addField(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(100, 100, 100));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);

        panel.add(Box.createRigidArea(new Dimension(0, 5)));

        // on place le champ dans un sous-panel pour qu'il garde la même largeur
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(field, BorderLayout.CENTER);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(wrapper);

        panel.add(Box.createRigidArea(new Dimension(0, 15)));
    }

    private void onSave() {
        try {
            int mm = Integer.parseInt(txtExpMonth.getText().trim());
            int yy = Integer.parseInt(txtExpYear.getText().trim());

            if (mm < 1 || mm > 12)
                throw new IllegalArgumentException("Le mois doit être compris entre 01 et 12.");
            if (yy < 2000 || yy > 2100)
                throw new IllegalArgumentException("L'année doit être comprise entre 2000 et 2100.");

            String status = String.valueOf(cmbStatus.getSelectedItem());
            this.serviceSQL.updatePaymentCard(idPaymentMethod, mm, yy, status);

            saved = true;
            JOptionPane.showMessageDialog(this, "Carte mise à jour avec succès !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur de validation", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
