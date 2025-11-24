package views.profile;

import views.ParkingManager;
import services.SQLService;

import models.Contact;
import models.Vehicle;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.*;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Profile extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ParkingManager parent;
    private final SQLService serviceSQL;
    private Contact contact;

    private JTextField txtLastName, txtFirstName, txtMail, txtPhone;
    private JTextField txtAdress, txtCP, txtCity;
    private JComboBox<String> cmbCountry;
    private boolean isEditingProfile = false;

    private JButton btnSave, btnCancel, btnExit;

    private JPanel vehiclesPanel, cardsPanel, transactionsPanel;
    
    private JTable tblPayments, tblTransactions;
    private DefaultTableModel paymentsModel, transactionsModel;

    public Profile(ParkingManager parent, SQLService serviceSQL, Contact contact) {
        this.parent = parent;
        this.serviceSQL = serviceSQL;
        this.contact = contact;

        setLayout(new BorderLayout());

        JScrollPane scrollPane = new JScrollPane(buildMainPanel());
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        
        loadVehicles();
        loadPaymentCardsAndTransact();
    }

    private JPanel buildMainPanel() {
    	JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(40, 80, 40, 80));

        // Section Mon compte
        mainPanel.add(buildAccountSection());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Section Mes véhicules
        mainPanel.add(buildVehiclesSection());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Section Cartes et Transactions
        mainPanel.add(buildPaymentAndTransactionsSection());


        return mainPanel;
    }

    private JPanel buildAccountSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Titre de section avec icône et bouton modifier
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // Partie gauche : icône + titre + sous-titre
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));


        JLabel titleLabel = new JLabel("Mon compte");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleRow.add(titleLabel);

        leftPanel.add(titleRow);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JLabel subtitleLabel = new JLabel("Gérez vos informations personnelles et vos véhicules");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(120, 120, 120));
        leftPanel.add(subtitleLabel);

        headerPanel.add(leftPanel, BorderLayout.WEST);

        // Boutons Modifier / Enregistrer / Annuler
        JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));

        JButton btnEdit = new JButton("Modifier");
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnEdit.setBackground(new Color(33, 150, 243));
        btnEdit.setFocusPainted(false);
        btnEdit.setBorderPainted(false);
        btnEdit.setPreferredSize(new Dimension(130, 40));
        btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton btnSave = new JButton("Enregistrer");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setBackground(new Color(76, 175, 80));
        btnSave.setFocusPainted(false);
        btnSave.setBorderPainted(false);
        btnSave.setPreferredSize(new Dimension(140, 40));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.setVisible(false);

        JButton btnCancel = new JButton("Annuler");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setForeground(Color.BLACK);
        btnCancel.setFocusPainted(false);
        btnCancel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        btnCancel.setPreferredSize(new Dimension(110, 40));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.setVisible(false);

        JButton btnChangePassword = new JButton("Mot de passe");
        btnChangePassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnChangePassword.setBackground(Color.WHITE);
        btnChangePassword.setForeground(Color.BLACK);
        btnChangePassword.setFocusPainted(false);
        btnChangePassword.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        btnChangePassword.setPreferredSize(new Dimension(150, 40));
        btnChangePassword.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonContainer.add(btnChangePassword);
        buttonContainer.add(btnCancel);
        buttonContainer.add(btnSave);
        buttonContainer.add(btnEdit);

        headerPanel.add(buttonContainer, BorderLayout.EAST);

        section.add(headerPanel);
        section.add(Box.createRigidArea(new Dimension(0, 20)));

        // Panel avec bordure pour les infos
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridBagLayout());
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 15, 15);
        gbc.weightx = 1.0;

        // Initialisation des champs
        this.txtFirstName = createStyledTextField(contact.getFirstName());
        this.txtLastName = createStyledTextField(contact.getLastName());
        this.txtPhone = createStyledTextField(contact.getPhone());
        this.txtMail = createStyledTextField(contact.getMail());
        this.txtAdress = createStyledTextField(contact.getAdress());
        this.txtCP = createStyledTextField(contact.getPostalCode());
        this.txtCity = createStyledTextField(contact.getCity());
        
        this.cmbCountry = new JComboBox<>(new String[] {
            "--- SELECT ---", "France", "United States", "Spain", "Germany", 
            "United Kingdom", "Italy", "Other"
        });
        this.cmbCountry.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        this.cmbCountry.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        this.cmbCountry.setEnabled(false);
        buildSelectCountry();

        // Désactiver les champs par défaut
        setFieldsEditable(false);

        int row = 0;
        
        // Ligne 1 : Prénom et Nom
        gbc.gridx = 0; gbc.gridy = row;
        infoPanel.add(createFieldPanel("Prénom", this.txtFirstName), gbc);
        gbc.gridx = 1;
        infoPanel.add(createFieldPanel("Nom", this.txtLastName), gbc);

        // Ligne 2 : Téléphone et Email
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        infoPanel.add(createFieldPanel("Téléphone", this.txtPhone), gbc);
        gbc.gridx = 1;
        infoPanel.add(createFieldPanel("Email", this.txtMail), gbc);

        // Ligne 3 : Ville et Pays
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        infoPanel.add(createFieldPanel("Ville", this.txtCity), gbc);
        gbc.gridx = 1;
        infoPanel.add(createFieldPanel("Pays", this.cmbCountry), gbc);

        // Ligne 4 : Code Postal
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.insets = new Insets(0, 0, 0, 15);
        infoPanel.add(createFieldPanel("Code Postal", this.txtCP), gbc);

        // Ligne 5 : Adresse (sur toute la largeur)
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 0, 0, 0);
        infoPanel.add(createFieldPanel("Adresse", this.txtAdress), gbc);

        section.add(infoPanel);

        // Actions des boutons
        btnEdit.addActionListener(e -> {
            isEditingProfile = true;
            setFieldsEditable(true);
            btnEdit.setVisible(false);
            btnSave.setVisible(true);
            btnCancel.setVisible(true);
            btnChangePassword.setVisible(false);
        });

        btnCancel.addActionListener(e -> {
            isEditingProfile = false;
            cancelEdit();
            setFieldsEditable(false);
            btnEdit.setVisible(true);
            btnSave.setVisible(false);
            btnCancel.setVisible(false);
            btnChangePassword.setVisible(true);
        });

        btnSave.addActionListener(e -> {
            if (saveProfile()) {
                isEditingProfile = false;
                setFieldsEditable(false);
                btnEdit.setVisible(true);
                btnSave.setVisible(false);
                btnCancel.setVisible(false);
                btnChangePassword.setVisible(true);
            }
        });

        btnChangePassword.addActionListener(e -> openChangePasswordDialog());

        return section;
    }
    
    private JTextField createStyledTextField(String text) {
        JTextField textField = new JTextField(text);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(8, 12, 8, 12)
            ));
        return textField;
    }

    private JPanel createFieldPanel(String labelText, JComponent component) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(100, 100, 100));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);

        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(component);

        return panel;
    }

    private void setFieldsEditable(boolean editable) {
    	this.txtFirstName.setEnabled(editable);
    	this.txtLastName.setEnabled(editable);
    	this.txtPhone.setEnabled(editable);
    	this.txtMail.setEnabled(editable);
    	this.txtAdress.setEnabled(editable);
    	this.txtCP.setEnabled(editable);
    	this.txtCity.setEnabled(editable);
    	this.cmbCountry.setEnabled(editable);

        // Changer la couleur de fond
        Color bgColor = editable ? Color.WHITE : new Color(250, 250, 250);
        this.txtFirstName.setBackground(bgColor);
        this.txtLastName.setBackground(bgColor);
        this.txtPhone.setBackground(bgColor);
        this.txtMail.setBackground(bgColor);
        this.txtAdress.setBackground(bgColor);
        this.txtCP.setBackground(bgColor);
        this.txtCity.setBackground(bgColor);
    }

    private void cancelEdit() {
    	this.txtFirstName.setText(contact.getFirstName());
    	this.txtLastName.setText(contact.getLastName());
    	this.txtPhone.setText(contact.getPhone());
    	this.txtMail.setText(contact.getMail());
    	this.txtAdress.setText(contact.getAdress());
    	this.txtCP.setText(contact.getPostalCode());
    	this.txtCity.setText(contact.getCity());
        buildSelectCountry();
    }

    private boolean saveProfile() {
        try {
            // Validation
            String firstName = this.txtFirstName.getText().trim();
            String lastName = this.txtLastName.getText().trim();
            String phone = this.txtPhone.getText().trim();
            String mail = this.txtMail.getText().trim();
            String adress = this.txtAdress.getText().trim();
            String postalCode = this.txtCP.getText().trim();
            String city = this.txtCity.getText().trim();
            String country = String.valueOf(this.cmbCountry.getSelectedItem());

            if (firstName.isEmpty()) {
                throw new IllegalArgumentException("Le prénom est requis.");
            }
            if (lastName.isEmpty()) {
                throw new IllegalArgumentException("Le nom est requis.");
            }
            if (!isValidEmail(mail)) {
                throw new IllegalArgumentException("L'email est invalide.");
            }
            if (!phone.isEmpty() && !isValidPhone(phone)) {
                throw new IllegalArgumentException("Le numéro de téléphone est invalide.");
            }
            if (!postalCode.isEmpty() && !isValidPostalCode(postalCode)) {
                throw new IllegalArgumentException("Le code postal est invalide.");
            }

            // Mise à jour du contact
            Contact updatedContact = new Contact(
                contact.getIdContact(),
                firstName, lastName, phone, mail,
                contact.getPasswordHash(),
                adress, postalCode, city, country
            );

            serviceSQL.updateContact(updatedContact);
            this.contact = updatedContact;

            JOptionPane.showMessageDialog(this,
                "Profil enregistré avec succès !",
                "Succès", JOptionPane.INFORMATION_MESSAGE);

            return true;

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Erreur de validation", JOptionPane.WARNING_MESSAGE);
            return false;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur lors de l'enregistrement : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void openChangePasswordDialog() {
        ChangePasswordDialog dialog = new ChangePasswordDialog(this, serviceSQL, contact);
        dialog.setVisible(true);
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isValidPhone(String phone) {
        return phone != null && phone.matches("^[0-9+ ()-]{6,20}$");
    }

    private boolean isValidPostalCode(String postalCode) {
        return postalCode != null && postalCode.matches("^\\d{5}$");
    }

    private void buildSelectCountry() {
        if (contact.getCountry() != null && !contact.getCountry().isEmpty()) {
            String userCountry = contact.getCountry().trim();
            boolean found = false;
            for (int i = 0; i < cmbCountry.getItemCount(); i++) {
                if (cmbCountry.getItemAt(i).equalsIgnoreCase(userCountry)) {
                    cmbCountry.setSelectedIndex(i);
                    found = true;
                    break;
                }
            }
            if (!found) cmbCountry.setSelectedItem("Other");
        } else {
            cmbCountry.setSelectedIndex(0);
        }
    }
    
    private JPanel buildVehiclesSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Header avec titre et bouton
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // Partie gauche : titre + sous-titre
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setAlignmentY(Component.CENTER_ALIGNMENT);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        JLabel titleLabel = new JLabel("Mes véhicules");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleRow.add(titleLabel);

        leftPanel.add(titleRow);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JLabel subtitleLabel = new JLabel("Gérez vos véhicules et définissez un véhicule par défaut");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(120, 120, 120));
        leftPanel.add(subtitleLabel);

        // Bouton Ajouter à droite
        JButton btnAddVehicle = new JButton("+ Ajouter un véhicule");
        btnAddVehicle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAddVehicle.setBackground(Color.BLACK);
        btnAddVehicle.setForeground(Color.WHITE);
        btnAddVehicle.setFocusPainted(false);
        btnAddVehicle.setBorderPainted(false);
        btnAddVehicle.setPreferredSize(new Dimension(200, 45));
        btnAddVehicle.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAddVehicle.addActionListener(e -> openAddVehicleDialog());

        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(btnAddVehicle, BorderLayout.EAST);

        section.add(headerPanel);
        section.add(Box.createRigidArea(new Dimension(0, 20)));

        // Panel pour les véhicules
        vehiclesPanel = new JPanel();
        vehiclesPanel.setLayout(new BoxLayout(vehiclesPanel, BoxLayout.Y_AXIS));
        vehiclesPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        section.add(vehiclesPanel);

        return section;
    }
    
    private void loadVehicles() {
        vehiclesPanel.removeAll();
        List<Vehicle> vehicles;

        try {
            vehicles = this.serviceSQL.selectVehiculesByContact(this.contact); 
            if (vehicles.isEmpty()) {
                JLabel emptyLabel = new JLabel("Aucun véhicule enregistré");
                emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                emptyLabel.setForeground(new Color(150, 150, 150));
                emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                vehiclesPanel.add(emptyLabel);
            } else {
                for (Vehicle vehicle : vehicles) {
                    vehiclesPanel.add(createVehicleCard(vehicle));
                    vehiclesPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                }
            }

            vehiclesPanel.revalidate();
            vehiclesPanel.repaint();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur lors du chargement des véhicules : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel createVehicleCard(Vehicle vehicle) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                new EmptyBorder(15, 20, 15, 20) 
            ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.setBackground(Color.WHITE);

        // Informations véhicule
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        
        // Plaque d'immatriculation
        JPanel platePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        JLabel plateLabel = new JLabel(vehicle.getImmat());
        plateLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        platePanel.add(plateLabel);
        platePanel.setBackground(Color.WHITE);
        
        platePanel.add(Box.createRigidArea(new Dimension(15, 0)));
        
        // Bouton pour changer véhicule Par Défaut
        if (vehicle.isDefault()) {
            JLabel defaultBadge = new JLabel("Par défaut");
            defaultBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
            defaultBadge.setForeground(new Color(33, 150, 243));
            defaultBadge.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(33, 150, 243), 1, true),
                new EmptyBorder(2, 8, 2, 8)
            ));
            platePanel.add(defaultBadge);
        } else {
            JButton btnMakeDefault = new JButton("Définir par défaut");
            btnMakeDefault.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btnMakeDefault.setForeground(new Color(100, 100, 100)); 
            btnMakeDefault.setBackground(new Color(245, 245, 245));
            btnMakeDefault.setFocusPainted(false);
            btnMakeDefault.setBorder(BorderFactory.createCompoundBorder(
                 new LineBorder(new Color(200, 200, 200), 1, true),
                 new EmptyBorder(2, 8, 2, 8)
            ));
            btnMakeDefault.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            btnMakeDefault.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btnMakeDefault.setForeground(new Color(33, 150, 243));
                    btnMakeDefault.setBorder(new LineBorder(new Color(33, 150, 243), 1, true));
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btnMakeDefault.setForeground(new Color(100, 100, 100));
                    btnMakeDefault.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));
                }
            });
            btnMakeDefault.addActionListener(e -> changeDefaultVehicle(vehicle));
            
            platePanel.add(btnMakeDefault);
        }
        
        infoPanel.add(platePanel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        

        // Hauteur et type
        JLabel detailsLabel = new JLabel(
            "Hauteur : " + vehicle.getHeight() + "m | Type : " + vehicle.getVehicleType().getDesignation());
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsLabel.setForeground(new Color(120, 120, 120));
        infoPanel.add(detailsLabel);

        card.add(infoPanel, BorderLayout.CENTER);

        // Bouton supprimer
        JButton btnDelete = new JButton("Supprimer");
        btnDelete.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        btnDelete.setForeground(new Color(244, 67, 54));
        btnDelete.setBackground(Color.WHITE);
        btnDelete.setFocusPainted(false);
        btnDelete.setBorderPainted(false);
        btnDelete.setContentAreaFilled(false);
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDelete.setToolTipText("Supprimer ce véhicule");
        btnDelete.addActionListener(e -> deleteVehicle(vehicle));

        card.add(btnDelete, BorderLayout.EAST);

        return card;
    }
    
    private void openAddVehicleDialog() {
        VehicleAddDialog dialog = new VehicleAddDialog(this, serviceSQL, contact);
        dialog.setVisible(true);
        
        loadVehicles();
    }
    
    private void deleteVehicle(Vehicle vehicle) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Êtes-vous sûr de vouloir supprimer le véhicule " + vehicle.getImmat() + " ?",
            "Confirmation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean wasDefault = vehicle.isDefault();

                this.serviceSQL.deleteVehicle(vehicle);

                if (wasDefault) {
                    List<Vehicle> remainingVehicles = this.serviceSQL.selectVehiculesByContact(this.contact);
                    
                    if (!remainingVehicles.isEmpty()) {
                        Vehicle newDefault = remainingVehicles.get(0);
                        newDefault.setDefault(true);

                        this.serviceSQL.updateVehicle(newDefault); 
                    }
                }

                loadVehicles();
                JOptionPane.showMessageDialog(this, "Véhicule supprimé avec succès.");
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "Erreur lors de la suppression : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void changeDefaultVehicle(Vehicle newDefault) {
        try {
            this.serviceSQL.setVehicleAsDefault(newDefault);
            
            loadVehicles();
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur lors du changement de véhicule par défaut : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private JPanel buildPaymentAndTransactionsSection() {
        JPanel section = new JPanel();
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Titre de la section
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

        JLabel titleLabel = new JLabel("Paiement et Transactions");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headerPanel.add(titleLabel);

        section.add(headerPanel);
        section.add(Box.createRigidArea(new Dimension(0, 20)));

        // Onglets
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Tab 1: Moyens de paiement
        JPanel paymentPanel = new JPanel(new BorderLayout(10, 10));
        //paymentPanel.setBackground(Color.WHITE);
        paymentPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        paymentsModel = new DefaultTableModel(
            new Object[][] {},
            new String[] { "Id", "Marque", "Numéro masqué", "Expiration", "Statut" }
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblPayments = new JTable(paymentsModel);
        tblPayments.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblPayments.setRowHeight(35);
        tblPayments.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPayments.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        //tblPayments.getTableHeader().setBackground(new Color(245, 245, 245));

        // Masquer la colonne ID
        tblPayments.getColumnModel().getColumn(0).setMinWidth(0);
        tblPayments.getColumnModel().getColumn(0).setMaxWidth(0);
        tblPayments.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPayments = new JScrollPane(tblPayments);
        scrollPayments.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        paymentPanel.add(scrollPayments, BorderLayout.CENTER);

        // Boutons pour les moyens de paiement
        JPanel paymentButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        //paymentButtons.setBackground(Color.WHITE);

        JButton btnAddCard = new JButton("Ajouter");
        styleButton(btnAddCard, new Color(76, 175, 80), Color.WHITE);
        
        JButton btnEditCard = new JButton("Modifier");
        styleButton(btnEditCard, new Color(33, 150, 243), Color.WHITE);
        btnEditCard.setEnabled(false);
        
        JButton btnDeleteCard = new JButton("Supprimer");
        styleButton(btnDeleteCard, new Color(244, 67, 54), Color.WHITE);
        btnDeleteCard.setEnabled(false);
        
        JButton btnSwitchStatus = new JButton("Activer/Désactiver");
        styleButton(btnSwitchStatus, new Color(255, 152, 0), Color.WHITE);
        btnSwitchStatus.setEnabled(false);

        paymentButtons.add(btnAddCard);
        paymentButtons.add(btnEditCard);
        paymentButtons.add(btnDeleteCard);
        paymentButtons.add(btnSwitchStatus);

        paymentPanel.add(paymentButtons, BorderLayout.NORTH);

        // Événements de sélection
        tblPayments.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSel = tblPayments.getSelectedRow() != -1;
            btnEditCard.setEnabled(hasSel);
            btnDeleteCard.setEnabled(hasSel);
            btnSwitchStatus.setEnabled(hasSel);
        });

        // Action : Ajouter
        btnAddCard.addActionListener(e -> {
            PaymentMethodAddDialog dlg = new PaymentMethodAddDialog(this, this.contact, this.serviceSQL);
            dlg.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if (dlg.isSaved()) loadTableCard();
                }
            });
            dlg.setVisible(true);
        });

        // Action : Modifier
        btnEditCard.addActionListener(e -> {
            int row = tblPayments.getSelectedRow();
            if (row == -1) return;
            int modelRow = tblPayments.convertRowIndexToModel(row);

            int id = (int) paymentsModel.getValueAt(modelRow, 0);
            String brand = String.valueOf(paymentsModel.getValueAt(modelRow, 1));
            String maskedNumber = String.valueOf(paymentsModel.getValueAt(modelRow, 2));
            String exp = String.valueOf(paymentsModel.getValueAt(modelRow, 3));
            String status = String.valueOf(paymentsModel.getValueAt(modelRow, 4));

            int mm = 1, yy = 2099;
            try {
                String[] parts = exp.split("/");
                mm = Integer.parseInt(parts[0]);
                yy = Integer.parseInt(parts[1]);
            } catch (Exception ignore) {}

            PaymentMethodEditDialog dlg = new PaymentMethodEditDialog(this, this.serviceSQL, id, brand, maskedNumber, mm, yy, status);
            dlg.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    if (dlg.isSaved()) loadTableCard();
                }
            });
            dlg.setVisible(true);
        });

        // Action : Supprimer
        btnDeleteCard.addActionListener(e -> {
            int row = tblPayments.getSelectedRow();
            if (row == -1) return;
            int modelRow = tblPayments.convertRowIndexToModel(row);
            int id = (int) paymentsModel.getValueAt(modelRow, 0);

            int confirm = JOptionPane.showConfirmDialog(
                this, "Supprimer ce moyen de paiement ?", "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                this.serviceSQL.deletePaymentMethod(id);
                loadTableCard();
                JOptionPane.showMessageDialog(this, "Moyen de paiement supprimé.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Suppression échouée : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Action : Activer/Désactiver
        btnSwitchStatus.addActionListener(e -> {
            int row = tblPayments.getSelectedRow();
            if (row == -1) return;
            int modelRow = tblPayments.convertRowIndexToModel(row);
            int id = (int) paymentsModel.getValueAt(modelRow, 0);

            String exp = String.valueOf(paymentsModel.getValueAt(modelRow, 3));
            String status = String.valueOf(paymentsModel.getValueAt(modelRow, 4));

            status = status.equals("ACTIVE") ? "DISABLED" : "ACTIVE";

            int mm = 1, yy = 2099;
            try {
                String[] parts = exp.split("/");
                mm = Integer.parseInt(parts[0]);
                yy = Integer.parseInt(parts[1]);
            } catch (Exception ignore) {}

            try {
                this.serviceSQL.updatePaymentCard(id, mm, yy, status);
                loadTableCard();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        tabbedPane.addTab("Moyens de paiement", paymentPanel);

        // Tab 2: Transactions
        JPanel transactionsPanel = new JPanel(new BorderLayout(10, 10));
        //transactionsPanel.setBackground(Color.WHITE);
        transactionsPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        transactionsModel = new DefaultTableModel(
            new Object[][] {},
            new String[] { "Date", "Montant (€)", "Référence" }
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        tblTransactions = new JTable(transactionsModel);
        tblTransactions.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tblTransactions.setRowHeight(35);
        tblTransactions.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTransactions.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tblTransactions.getTableHeader().setBackground(new Color(245, 245, 245));

        JScrollPane scrollTransactions = new JScrollPane(tblTransactions);
        scrollTransactions.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        transactionsPanel.add(scrollTransactions, BorderLayout.CENTER);

        tabbedPane.addTab("Transactions", transactionsPanel);

        section.add(tabbedPane);

        return section;
    }

    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    private void loadTableCard() {
        if (paymentsModel == null) return;
        paymentsModel.setRowCount(0);

        final String sqlQuery =
            "SELECT IdMethodeCP, Marque, QuatreDerniers, MoisExpiration, AnneeExpiration, Status " +
            "FROM MethodeCartePaiement " +
            "WHERE IdContact = ?;";

        try (PreparedStatement ps = this.serviceSQL.getConnectionDB().prepareStatement(sqlQuery)) {
            ps.setInt(1, this.contact.getIdContact());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("IdMethodeCP");
                    String brand = rs.getString("Marque");
                    String last4 = rs.getString("QuatreDerniers");
                    int mm = rs.getInt("MoisExpiration");
                    int yy = rs.getInt("AnneeExpiration");
                    String st = rs.getString("Status");
                    String masked = "**** **** **** " + last4;
                    String exp = String.format("%02d/%d", mm, yy);

                    paymentsModel.addRow(new Object[] { id, brand, masked, exp, st });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Chargement cartes impossible : " + ex.getMessage());
        }
        
    }
    
    private void loadTableTransac() {
        if (transactionsModel == null) return;
        transactionsModel.setRowCount(0);

        final String sqlQuery =
            "SELECT t.MontantCentimes, t.Reference, t.DateTransaction " +
            "FROM Transaction t " +
            "JOIN MethodeCartePaiement pm ON pm.IdMethodeCP = t.IdMethodeCP " +
            "WHERE pm.IdContact = ? " +
            "ORDER BY t.DateTransaction DESC";

        try (PreparedStatement ps = serviceSQL.getConnectionDB().prepareStatement(sqlQuery)) {
            ps.setInt(1, this.contact.getIdContact());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("DateTransaction");
                    int amountCents = rs.getInt("MontantCentimes");
                    String reference = rs.getString("Reference");

                    String dateStr = (ts == null) ? "" :
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                            .format(ts.toLocalDateTime());
                    String amountStr = String.format("%.2f", amountCents / 100.0);

                    transactionsModel.addRow(new Object[] { dateStr, amountStr, reference });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Chargement transactions impossible : " + ex.getMessage());
        }
    }

    private void loadPaymentCardsAndTransact() {
        loadTableCard();
        loadTableTransac();
    }
}
