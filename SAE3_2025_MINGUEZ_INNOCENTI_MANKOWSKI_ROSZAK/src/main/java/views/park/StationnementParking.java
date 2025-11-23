package views.park;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Date;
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
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import models.Contact;
import models.Location;
import models.Park;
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
    private JButton btnStationner;
    
    private boolean statutEvents = false;
    
    private JScrollPane scrollPane = null;
    
    
	public StationnementParking(ParkingManager parent, SQLService serviceSQL, Contact contact) throws SQLException {
		this.parent = parent;
        this.serviceSQL = serviceSQL;
        this.contact = contact;
        
        this.scrollPane = new JScrollPane(loadContentPane());
        this.scrollPane.setBorder(null);
        this.scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        this.scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);
        
	}

	private JPanel loadContentPane() throws SQLException {
		setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(30, 250, 30, 250));
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        // Titre
        JLabel titleLabel = new JLabel("Stationner en parking");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(titleLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Entrez dans un parking et commencez votre stationnement");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(subtitleLabel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Section Véhicule
        addLabel(formPanel, "Véhicule");
        
        this.vehiculeCmbb = new JComboBox<>();
        styleComboBox(this.vehiculeCmbb);
        formPanel.add(this.vehiculeCmbb);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Section Parking
        addLabel(formPanel, "Nom du parking");
        
        this.parkingCmbb = new JComboBox<>();
        styleComboBox(this.parkingCmbb);
        formPanel.add(this.parkingCmbb);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        this.vehiculeCmbb.addActionListener(e -> { 
            if (!statutEvents) verifierFormulaire(); 
        });
        this.parkingCmbb.addActionListener(e -> { 
            if (!statutEvents) verifierFormulaire(); 
        });
        
        this.statutEvents = true;
        loadVehicules();
        loadParkings();
        this.statutEvents = false;

        // Info tarification
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(240, 248, 255));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 220, 240), 1, true),
            new EmptyBorder(15, 15, 15, 15)
        ));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        
        JLabel infoTitle = new JLabel("Tarification");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoTitle);
        
        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        JLabel infoLabel1 = new JLabel("• Tarification au quart d'heure : 0,90 € par 15 minutes");
        infoLabel1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel1.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoLabel1);
        
        JLabel infoLabel2 = new JLabel("• Votre stationnement commence dès maintenant");
        infoLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel2.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoLabel2);
        
        JLabel infoLabel3 = new JLabel("• Vous pourrez choisir votre heure de départ après");
        infoLabel3.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel3.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoLabel3);
        
        formPanel.add(infoPanel);
        
        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Bouton stationner
        btnStationner = new JButton("Stationner dans le parking");
        btnStationner.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnStationner.setBackground(new Color(120, 120, 120));
        btnStationner.setForeground(Color.WHITE);
        btnStationner.setFocusPainted(false);
        btnStationner.setBorderPainted(false);
        btnStationner.setEnabled(false);
        btnStationner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnStationner.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnStationner.addActionListener(e -> commencerStationnement());
        
        formPanel.add(btnStationner);
        
        add(formPanel, BorderLayout.CENTER);
        
        return formPanel;
	}
	
	private void addLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
    }
    
    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        comboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
    }
    
    public void loadVehicules() throws SQLException {
        this.vehiculeCmbb.removeAllItems(); 
        this.vehiculeCmbb.addItem("Sélectionnez un véhicule");
        List<Vehicle> vehicules = this.serviceSQL.selectVehiclesByContact(this.contact);
        for (Vehicle v : vehicules) {
            this.vehiculeCmbb.addItem(v.getImmat());
        }
        this.vehiculeCmbb.setSelectedIndex(0);
    }
    
    public void loadParkings() throws SQLException {
        this.parkingCmbb.removeAllItems();  
        this.parkingCmbb.addItem("Sélectionnez un parking");
        List<Location> parkings = this.serviceSQL.selectParkings();
        for (Location p : parkings) {
            this.parkingCmbb.addItem(p.getLabel());
        }
        this.parkingCmbb.setSelectedIndex(0);  
    }
    
    private void verifierFormulaire() {
        int vehiculeIndex = vehiculeCmbb.getSelectedIndex();
        int parkingIndex = parkingCmbb.getSelectedIndex();
        
        if (vehiculeIndex > 0 && parkingIndex > 0) {
            btnStationner.setEnabled(true);
            btnStationner.setBackground(new Color(76, 175, 80)); // Vert
        } else {
            btnStationner.setEnabled(false);
            btnStationner.setBackground(new Color(120, 120, 120));
        }
    }
    
    private void commencerStationnement() {
		try {
	    	Park parkEnCours = this.serviceSQL.selectParkEnCours(this.contact);
	    	
			if (parkEnCours != null) {
				JOptionPane.showMessageDialog(
		                this,
		                "Un stationnement est déjà en cours.\n" +
		                "Veuillez terminer ce stationnement avant d'en commencer un nouveau.",
		                "Stationnement déjà en cours",
		                JOptionPane.WARNING_MESSAGE
		            );
				return;
			}
		} catch (SQLException e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(
		            this,
		            "Erreur lors de la vérification du stationnement en cours : " + e.getMessage(),
		            "Erreur",
		            JOptionPane.ERROR_MESSAGE
		        );
		        return;
		}
    	
        String parking = (String) parkingCmbb.getSelectedItem();
        String vehicule = (String) vehiculeCmbb.getSelectedItem();
        
        if (parking == null || parking.equals("Sélectionnez un parking")) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner un parking.",
                "Sélection requise", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Heure d'arrivée = maintenant
        Date arrivee = new Date();
        
        try {
        	
        	int idStationnement = this.serviceSQL.insertStationnementLocation(vehicule, arrivee, 1, 1, 
        			this.serviceSQL.selectLocationByName(parking).getIdLocation());
            
            parent.showStationnementEnCoursButton();
            
            parent.getContentPane().add(
                new StationnementEnCours(parent, serviceSQL, contact,
                    "Stationnement en parking", idStationnement, this.serviceSQL.selectVehicleByImmat(vehicule, contact), 
                    this.serviceSQL.selectLocationByName(parking), arrivee, 60), 
                "StationnementEnCours"
            );
            
            parent.showView("StationnementEnCours");
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur : " + ex.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
