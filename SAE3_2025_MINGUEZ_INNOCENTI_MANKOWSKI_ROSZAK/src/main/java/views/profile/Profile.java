package views.profile;

import views.ParkingManager;
import services.SQLService;

import models.Contact;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

import controllers.ProfileController;

import java.awt.BorderLayout;
import java.awt.*;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

public class Profile extends JPanel {

    private static final long serialVersionUID = 1L;

    private Contact contact;

    // Champs profil
    private JTextField txtLastName, txtFirstName, txtMail, txtPhone;
    private JTextField txtAdress, txtCP, txtCity;
    private JComboBox<String> cmbCountry;

    // Boutons compte
    private JButton btnEdit;
    private JButton btnSave;
    private JButton btnCancel;
    private JButton btnChangePassword;
    
    // Vehicules
    JScrollPane scrollPane = null;
    private JPanel vehiclesPanel;
    private JButton btnAddVehicle;
    
    // Paiements / transactions
    private JTable tblPayments, tblTransactions;
    private DefaultTableModel paymentsModel, transactionsModel;
    private JButton btnAddCard, btnEditCard, btnDeleteCard, btnSwitchStatus;

    public Profile(ParkingManager parent, SQLService serviceSQL, Contact contact) {
        this.contact = contact;

        setLayout(new BorderLayout());

        this.scrollPane = new JScrollPane(buildMainPanel());
        this.scrollPane.setBorder(null);
        this.scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        this.scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        ProfileController controller = new ProfileController(this, serviceSQL, contact);
        
        // Bouton Compte
        btnEdit.addActionListener(controller);
        btnSave.addActionListener(controller);
        btnCancel.addActionListener(controller);
        btnChangePassword.addActionListener(controller);
        
        // Bouton véhicules
        btnAddVehicle.addActionListener(controller);
        
        // Bouton paiements
        btnAddCard.addActionListener(controller);
        btnEditCard.addActionListener(controller);
        btnDeleteCard.addActionListener(controller);
        btnSwitchStatus.addActionListener(controller);
        
        // Sélection de la table paiements
        tblPayments.getSelectionModel().addListSelectionListener(controller);
        
        controller.init();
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

        btnEdit = new JButton("Modifier");
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnEdit.setBackground(new Color(33, 150, 243));
        btnEdit.setFocusPainted(false);
        btnEdit.setBorderPainted(false);
        btnEdit.setPreferredSize(new Dimension(130, 40));
        btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnSave = new JButton("Enregistrer");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSave.setBackground(new Color(76, 175, 80));
        btnSave.setFocusPainted(false);
        btnSave.setBorderPainted(false);
        btnSave.setPreferredSize(new Dimension(140, 40));
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.setVisible(false);

        btnCancel = new JButton("Annuler");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnCancel.setBackground(Color.WHITE);
        btnCancel.setForeground(Color.BLACK);
        btnCancel.setFocusPainted(false);
        btnCancel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        btnCancel.setPreferredSize(new Dimension(110, 40));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancel.setVisible(false);

        btnChangePassword = new JButton("Mot de passe");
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

        return section;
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
        btnAddVehicle = new JButton("+ Ajouter un véhicule");
        btnAddVehicle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAddVehicle.setBackground(Color.BLACK);
        btnAddVehicle.setForeground(Color.WHITE);
        btnAddVehicle.setFocusPainted(false);
        btnAddVehicle.setBorderPainted(false);
        btnAddVehicle.setPreferredSize(new Dimension(200, 45));
        btnAddVehicle.setCursor(new Cursor(Cursor.HAND_CURSOR));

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

        // Masquer la colonne ID
        tblPayments.getColumnModel().getColumn(0).setMinWidth(0);
        tblPayments.getColumnModel().getColumn(0).setMaxWidth(0);
        tblPayments.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPayments = new JScrollPane(tblPayments);
        scrollPayments.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230), 1));
        paymentPanel.add(scrollPayments, BorderLayout.CENTER);

        // Boutons pour les moyens de paiement
        JPanel paymentButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        btnAddCard = new JButton("Ajouter");
        btnAddCard.setActionCommand("Ajouter Carte");
        styleButton(btnAddCard, new Color(76, 175, 80), Color.WHITE);
        
        btnEditCard = new JButton("Modifier");
        btnEditCard.setActionCommand("Modifier Carte");
        styleButton(btnEditCard, new Color(33, 150, 243), Color.WHITE);
        btnEditCard.setEnabled(false);
        
        btnDeleteCard = new JButton("Supprimer");
        btnDeleteCard.setActionCommand("Supprimer Carte ");
        styleButton(btnDeleteCard, new Color(244, 67, 54), Color.WHITE);
        btnDeleteCard.setEnabled(false);
        
        btnSwitchStatus = new JButton("Activer/Désactiver");
        btnSwitchStatus.setActionCommand("Switch Statut");
        styleButton(btnSwitchStatus, new Color(255, 152, 0), Color.WHITE);
        btnSwitchStatus.setEnabled(false);

        paymentButtons.add(btnAddCard);
        //paymentButtons.add(btnEditCard);
        paymentButtons.add(btnDeleteCard);
        paymentButtons.add(btnSwitchStatus);

        paymentPanel.add(paymentButtons, BorderLayout.NORTH);
        
        tabbedPane.addTab("Moyens de paiement", paymentPanel);


        // Tab 2: Transactions
        JPanel transactionsPanel = new JPanel(new BorderLayout(10, 10));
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
    
    // Méthodes utiles
    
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

    public void setFieldsEditable(boolean editable) {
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

    public void cancelEdit() {
    	this.txtFirstName.setText(contact.getFirstName());
    	this.txtLastName.setText(contact.getLastName());
    	this.txtPhone.setText(contact.getPhone());
    	this.txtMail.setText(contact.getMail());
    	this.txtAdress.setText(contact.getAdress());
    	this.txtCP.setText(contact.getPostalCode());
    	this.txtCity.setText(contact.getCity());
        buildSelectCountry();
    }
    
    public void buildSelectCountry() {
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
    
    private void styleButton(JButton button, Color bgColor, Color fgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(150, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
    
    // Méthodes pour controleur

    public Contact getContact() {
        return contact;
    }

    public void setContact(Contact contact) {
        this.contact = contact;
    }

    public JTextField getTxtLastName() { return txtLastName; }
    public JTextField getTxtFirstName() { return txtFirstName; }
    public JTextField getTxtMail() { return txtMail; }
    public JTextField getTxtPhone() { return txtPhone; }
    public JTextField getTxtAdress() { return txtAdress; }
    public JTextField getTxtCP() { return txtCP; }
    public JTextField getTxtCity() { return txtCity; }
    public JComboBox<String> getCmbCountry() { return cmbCountry; }

    public JButton getBtnEdit() { return btnEdit; }
    public JButton getBtnSave() { return btnSave; }
    public JButton getBtnCancel() { return btnCancel; }
    public JButton getBtnChangePassword() { return btnChangePassword; }

    public JPanel getVehiclesPanel() { return vehiclesPanel; }
    public JButton getBtnAddVehicle() { return btnAddVehicle; }

    public JTable getTblPayments() { return tblPayments; }
    public DefaultTableModel getPaymentsModel() { return paymentsModel; }
    public JTable getTblTransactions() { return tblTransactions; }
    public DefaultTableModel getTransactionsModel() { return transactionsModel; }

    public JButton getBtnAddCard() { return btnAddCard; }
    public JButton getBtnEditCard() { return btnEditCard; }
    public JButton getBtnDeleteCard() { return btnDeleteCard; }
    public JButton getBtnSwitchStatus() { return btnSwitchStatus; }

    public void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}
