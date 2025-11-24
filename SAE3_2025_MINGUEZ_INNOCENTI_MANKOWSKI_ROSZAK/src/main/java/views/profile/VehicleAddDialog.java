package views.profile;

import services.SQLService;
import models.Contact;
import models.Vehicle;
import models.enums.VehicleType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.MaskFormatter;
import javax.swing.text.NumberFormatter;

import java.awt.*;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;

@SuppressWarnings("serial")
public class VehicleAddDialog extends JDialog {

    private final Profile profile;
    private final SQLService serviceSQL;
    private final Contact contact;

    private JFormattedTextField txtImmatriculation;
    private JTextField txtHauteur;
    private JComboBox<VehicleType> comboType;

    public VehicleAddDialog(Profile profile, SQLService serviceSQL, Contact contact) {
        super(SwingUtilities.getWindowAncestor(profile), "Ajouter un véhicule", ModalityType.APPLICATION_MODAL);
        this.profile = profile;
        this.serviceSQL = serviceSQL;
        this.contact = contact;

        loadContentPane();
        pack();
        setLocationRelativeTo(profile);
    }

    private void loadContentPane() {
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(Color.WHITE);

        // panel principal
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(Color.WHITE);

        // titre
        JLabel titleLabel = new JLabel("Ajouter un véhicule");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel infoLabel = new JLabel("<html>Veuillez renseigner les informations du véhicule.</html>");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(120, 120, 120));
        infoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(infoLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // champ immatriculation
        JLabel immatLabel = new JLabel("Immatriculation");
        immatLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        immatLabel.setForeground(new Color(100, 100, 100));
        immatLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(immatLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        try {
            MaskFormatter mask = new MaskFormatter("UU-###-UU");
            mask.setPlaceholderCharacter('_');
            txtImmatriculation = new JFormattedTextField(mask);
        } catch (java.text.ParseException e) {
            e.printStackTrace();
            txtImmatriculation = new JFormattedTextField();
        }

        styleTextField(txtImmatriculation);
        mainPanel.add(txtImmatriculation);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // bloquer les accents
        txtImmatriculation.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyTyped(java.awt.event.KeyEvent e) {
                char c = e.getKeyChar();
                if (c > 127) {
                    e.consume(); // ignore la saisie du caractère non ASCII
                }
            }
        });

        
        // champ hauteur
        addField(mainPanel, "Hauteur (m)", txtHauteur = createTextField());

        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // champ type
        JLabel typeLabel = new JLabel("Type de véhicule");
        typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        typeLabel.setForeground(new Color(100, 100, 100));
        typeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(typeLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        comboType = new JComboBox<>(VehicleType.values());
        comboType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboType.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        comboType.setFocusable(false);
        comboType.setBackground(Color.WHITE);
        comboType.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        comboType.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(comboType);

        add(mainPanel, BorderLayout.CENTER);

        // boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        buttonPanel.setBackground(Color.WHITE);

        JButton btnCancel = new JButton("Annuler");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnCancel.setPreferredSize(new Dimension(100, 40));
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        btnCancel.setFocusPainted(false);
        btnCancel.addActionListener(e -> dispose());

        JButton btnAdd = new JButton("Ajouter");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAdd.setPreferredSize(new Dimension(110, 40));
        btnAdd.setBackground(new Color(33, 150, 243));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFocusPainted(false);
        btnAdd.setBorderPainted(false);
        btnAdd.addActionListener(e -> handleAdd());

        buttonPanel.add(btnCancel);
        buttonPanel.add(btnAdd);

        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private JTextField createTextField() {
        JTextField textField = new JTextField();
        styleTextField(textField);
        return textField;
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void addField(JPanel panel, String labelText, JTextField textField) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(100, 100, 100));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);

        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(textField);
    }

    private void handleAdd() {
        String immatriculation = txtImmatriculation.getText().trim();
        String hauteurStr = txtHauteur.getText().trim();
        VehicleType type = (VehicleType) comboType.getSelectedItem();

        if (immatriculation.contains("_") || immatriculation.isEmpty() || hauteurStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Veuillez remplir tous les champs correctement.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double hauteur;
        try {
            hauteurStr = hauteurStr.replace(',', '.'); // remplace les virgules par des points pour pouvoir utiliser les 2 
            hauteur = Double.parseDouble(hauteurStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "La hauteur doit être un nombre valide.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            List<Vehicle> vehicules = serviceSQL.selectVehiculesByContact(contact);
            int defaut = vehicules.isEmpty() ? 1 : 0;

            serviceSQL.addVehicle(new Vehicle(
                immatriculation.toUpperCase(),
                hauteur,
                type,
                contact.getIdContact(),
                defaut
            ));

            JOptionPane.showMessageDialog(this,
                "Véhicule ajouté avec succès !",
                "Succès", JOptionPane.INFORMATION_MESSAGE);

            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Erreur lors de l'ajout du véhicule.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean hasVehicle() throws SQLException {
        List<Vehicle> vehicules = serviceSQL.selectVehiculesByContact(contact);
        return !vehicules.isEmpty();
    }
}
