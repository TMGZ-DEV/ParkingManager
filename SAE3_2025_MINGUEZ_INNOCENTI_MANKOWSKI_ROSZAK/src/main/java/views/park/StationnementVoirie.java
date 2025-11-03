package views.park;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

import models.Contact;
import models.Vehicle;
import services.SQLService;
import services.TarifService;
import views.ParkingManager;

public class StationnementVoirie extends JPanel {

	private static final long serialVersionUID = 1L;

	private SQLService serviceSQL;
	private Contact contact;
	private ParkingManager parent;
	
	private JComboBox<String> vehiculeCmbb;
	private JComboBox<String> zoneCmbb;
	private JSpinner dureeSpinner;
	private JLabel recapZoneLabel;
	private JLabel recapDureeLabel;
	private JLabel recapPrixLabel;
	private JButton btnPaiement;
	private JPanel recapPanel;
	
	public StationnementVoirie(ParkingManager parent, SQLService serviceSQL, Contact contact) throws SQLException {
		this.parent = parent;
		this.serviceSQL = serviceSQL;
		this.contact = contact;
		
		loadContentPane();
	}
	
	private void loadContentPane() throws SQLException {
		setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(30, 250, 30, 250));
        
        // Panel principal avec le formulaire
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        // Titre
        JLabel titleLabel = new JLabel("Stationner en voirie");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(titleLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Sélectionnez une zone et la durée de votre stationnement");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(subtitleLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Section Véhicule
        JLabel vehiculeLabel = new JLabel("Véhicule");
        vehiculeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        vehiculeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(vehiculeLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // ComboBox véhicule
        this.vehiculeCmbb = new JComboBox<>();
        this.vehiculeCmbb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        this.vehiculeCmbb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        this.vehiculeCmbb.setAlignmentX(Component.LEFT_ALIGNMENT);
        loadVehicules();
        formPanel.add(this.vehiculeCmbb);
        
        // Bouton ajouter véhicule
        JButton addVehiculeBtn = new JButton("+");
        addVehiculeBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        addVehiculeBtn.setMaximumSize(new Dimension(50, 40));
        addVehiculeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        addVehiculeBtn.setToolTipText("Ajouter un véhicule");
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        formPanel.add(addVehiculeBtn);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Section Zone de stationnement
        JLabel zoneLabel = new JLabel("Zone de stationnement");
        zoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        zoneLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(zoneLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // ComboBox zone
        this.zoneCmbb = new JComboBox<>(new String[]{
            "Sélectionnez une zone",
            "Zone 1 - Centre-ville",
            "Zone 2 - Faubourgs",
            "Zone 3 - Faubourg Commerçant",
            "Zone 4 - Moyenne Durée",
            "Zone 5 - Gratuite"
        });
        this.zoneCmbb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        this.zoneCmbb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        this.zoneCmbb.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.zoneCmbb.addActionListener(e -> calculerTarif());
        formPanel.add(this.zoneCmbb);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Section Durée
        JLabel dureeLabel = new JLabel("Durée de stationnement (en heures)");
        dureeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dureeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(dureeLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // Spinner durée
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1.0, 0.5, 10.0, 0.5);
        dureeSpinner = new JSpinner(spinnerModel);
        dureeSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dureeSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        dureeSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) dureeSpinner.getEditor();
        editor.getTextField().setHorizontalAlignment(JTextField.LEFT);
        dureeSpinner.addChangeListener(e -> calculerTarif());
        formPanel.add(dureeSpinner);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Panel récapitulatif
        recapPanel = new JPanel();
        recapPanel.setLayout(new BoxLayout(recapPanel, BoxLayout.Y_AXIS));
        recapPanel.setBackground(new Color(240, 248, 255));
        recapPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 220, 240), 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));
        recapPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        recapPanel.setVisible(false);
        
        JLabel recapTitleLabel = new JLabel("Récapitulatif :");
        recapTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        recapTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(recapTitleLabel);
        
        recapPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        recapZoneLabel = new JLabel();
        recapZoneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        recapZoneLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(recapZoneLabel);
        
        recapDureeLabel = new JLabel();
        recapDureeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        recapDureeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(recapDureeLabel);
        
        recapPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        recapPrixLabel = new JLabel();
        recapPrixLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recapPrixLabel.setForeground(new Color(34, 139, 34));
        recapPrixLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(recapPrixLabel);
        
        formPanel.add(recapPanel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Bouton procéder au paiement
        this.btnPaiement = new JButton("Procéder au paiement");
        this.btnPaiement.setFont(new Font("Segoe UI", Font.BOLD, 15));
        this.btnPaiement.setBackground(new Color(45, 45, 48));
        this.btnPaiement.setForeground(Color.WHITE);
        this.btnPaiement.setFocusPainted(false);
        this.btnPaiement.setBorderPainted(false);
        this.btnPaiement.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        this.btnPaiement.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.btnPaiement.setEnabled(false);
        this.btnPaiement.addActionListener(e -> procederAuPaiement());
        formPanel.add(this.btnPaiement);
        
        add(formPanel, BorderLayout.CENTER);
	}
	
	public void loadVehicules() throws SQLException {
		List<Vehicle> vehicules = this.serviceSQL.selectVehiculesByContact(this.contact);
		for (Vehicle v : vehicules) {
			this.vehiculeCmbb.addItem(v.getImmat());
		}
	}
	
	private void calculerTarif() {
        int zoneIndex = this.zoneCmbb.getSelectedIndex();
        
        if (zoneIndex == 0) {
            recapPanel.setVisible(false);
            this.btnPaiement.setEnabled(false);
            return;
        }
        
        String zone = (String) this.zoneCmbb.getSelectedItem();
        double duree = (Double) dureeSpinner.getValue();
        
        try {
            double prix = TarifService.calculerTarifVoirie(zone, duree);
            
            recapZoneLabel.setText("Zone : " + zone);
            recapDureeLabel.setText("Durée : " + duree + " heure(s)");
            recapPrixLabel.setText("Prix estimé : " + prix + " €");
            
            recapPanel.setVisible(true);
            this.btnPaiement.setEnabled(true);
            
            // Vérifier si durée valide
            if (!TarifService.isDureeValide(zone, duree)) {
                recapPrixLabel.setForeground(Color.RED);
                JOptionPane.showMessageDialog(this, 
                    "Attention : La durée maximale pour cette zone est de " + 
                    TarifService.getDureeMaximale(zone) + " heures.",
                    "Durée excessive", 
                    JOptionPane.WARNING_MESSAGE);
            } else {
                recapPrixLabel.setForeground(new Color(34, 139, 34));
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur lors du calcul du tarif : " + ex.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
	
	private void procederAuPaiement() {
        String zone = (String) this.zoneCmbb.getSelectedItem();
        double duree = (Double) dureeSpinner.getValue();
        String vehicule = (String) this.vehiculeCmbb.getSelectedItem();
        
        try {
            double prix = TarifService.calculerTarifVoirie(zone, duree);
            
            // Naviguer vers la page de paiement
            this.parent.getContentPane().add(
                new PaiementPanel(this.parent, serviceSQL, contact, 
                    "Stationnement en voirie", vehicule, zone, duree, prix), 
                "Paiement"
            );
            
            try {
                this.parent.showView("Paiement");
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur : " + ex.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

}
