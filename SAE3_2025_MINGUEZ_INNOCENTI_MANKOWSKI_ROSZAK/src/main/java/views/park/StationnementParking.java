package views.park;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;

import models.Contact;
import models.Parking;
import models.Vehicle;
import services.SQLService;
import views.ParkingManager;

public class StationnementParking extends JPanel {

	private static final long serialVersionUID = 1L;

	private SQLService serviceSQL;
    private Contact contact;
    private ParkingManager parent;
    
    private JComboBox<String> vehiculeCmbb;
    private JComboBox<String> parkingCmbb;
    private JSpinner heureArriveeSpin;
    private JSpinner heureDepartSpin;
    private JButton btnPaiement;
    
    
	public StationnementParking(ParkingManager parent, SQLService serviceSQL, Contact contact) throws SQLException {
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
        JLabel titleLabel = new JLabel("Stationner en parking");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(titleLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Réservez votre place dans un parking avec horaires d'arrivée et de départ");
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
        
        // Section Nom du parking
        JLabel parkingLabel = new JLabel("Nom du parking");
        parkingLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        parkingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(parkingLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        
        // Ajout du btn de paiement ici pour éviter les problèmes avec la verif du formulaire
        this.btnPaiement = new JButton("Procéder au paiement");
        
        // ComboBox Parking
        this.parkingCmbb = new JComboBox<>();
        this.parkingCmbb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        this.parkingCmbb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        this.parkingCmbb.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.parkingCmbb.addActionListener(e -> verifierFormulaire());
        formPanel.add(this.parkingCmbb);
        loadParkings();
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Section Heure d'arrivée
        JLabel heureArriveeLabel = new JLabel("Heure d'arrivée");
        heureArriveeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        heureArriveeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(heureArriveeLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // Spinner heure d'arrivée
        SpinnerDateModel arrivalModel = new SpinnerDateModel();
        this.heureArriveeSpin = new JSpinner(arrivalModel);
        JSpinner.DateEditor arrivalEditor = new JSpinner.DateEditor(this.heureArriveeSpin, "dd/MM/yyyy HH:mm");
        this.heureArriveeSpin.setEditor(arrivalEditor);
        this.heureArriveeSpin.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        this.heureArriveeSpin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        this.heureArriveeSpin.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.heureArriveeSpin.addChangeListener(e -> verifierFormulaire());
        formPanel.add(this.heureArriveeSpin);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Section Heure de départ
        JLabel heureDepartLabel = new JLabel("Heure de départ");
        heureDepartLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        heureDepartLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(heureDepartLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        // Spinner heure de départ
        SpinnerDateModel departModel = new SpinnerDateModel();
        this.heureDepartSpin = new JSpinner(departModel);
        JSpinner.DateEditor departEditor = new JSpinner.DateEditor(this.heureDepartSpin, "dd/MM/yyyy HH:mm");
        this.heureDepartSpin.setEditor(departEditor);
        this.heureDepartSpin.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        this.heureDepartSpin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        this.heureDepartSpin.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.heureDepartSpin.addChangeListener(e -> verifierFormulaire());
        formPanel.add(this.heureDepartSpin);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Bouton procéder au paiement
        this.btnPaiement.setFont(new Font("Segoe UI", Font.BOLD, 15));
        this.btnPaiement.setBackground(new Color(120, 120, 120));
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
	
	public void loadParkings() throws SQLException {
		List<Parking> parkings = this.serviceSQL.selectParkings();
		for (Parking p : parkings) {
			this.parkingCmbb.addItem(p.getLabel());
		}
	}
	
	private void verifierFormulaire() {
        int parkingIndex = this.parkingCmbb.getSelectedIndex();
        
        if (parkingIndex > 0) {
            this.btnPaiement.setEnabled(true);
            this.btnPaiement.setBackground(new Color(45, 45, 48));
        } else {
        	this.btnPaiement.setEnabled(false);
        	this.btnPaiement.setBackground(new Color(120, 120, 120));
        }
    }
	
	private void procederAuPaiement() {
        String parking = (String) this.parkingCmbb.getSelectedItem();
        String vehicule = (String) this.vehiculeCmbb.getSelectedItem();
        
        if (parking == null || parking.equals("Sélectionnez un parking")) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un parking.",
                "Sélection requise", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        double prix = 0;
        
        try {
            // Naviguer vers la page de paiement
            this.parent.getContentPane().add(
                new PaiementPanel(this.parent, serviceSQL, contact, 
                    "Stationnement en parking", vehicule, parking, 0, prix), 
                "Paiement"
            );
            
            this.parent.showView("Paiement");
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur : " + ex.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
