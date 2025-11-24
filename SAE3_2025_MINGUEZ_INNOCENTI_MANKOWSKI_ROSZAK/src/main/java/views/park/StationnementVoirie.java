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
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;

import models.Contact;
import models.Park;
import models.Vehicle;
import services.SQLService;
import services.TarifService;
import views.ParkingManager;

public class StationnementVoirie extends JPanel {

    private static final long serialVersionUID = 1L;

    private final SQLService serviceSQL;
    private final Contact contact;
    private final ParkingManager parent;

    private JComboBox<String> vehiculeCmbb;
    private JComboBox<String> zoneCmbb;
    private JSpinner dureeSpinner;
    private double dureeEstimee;
    private int duree;

    private JPanel recapPanel;
    private JLabel recapZoneLabel;
    private JLabel recapDureeLabel;
    private JLabel recapPrixLabel;
    private JLabel dureeErrorLabel;

    private JButton btnPaiement;

    private JScrollPane scrollPane;

    public StationnementVoirie(ParkingManager parent, SQLService serviceSQL, Contact contact) throws SQLException {
        this.parent    = parent;
        this.serviceSQL = serviceSQL;
        this.contact    = contact;

        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(30, 250, 30, 250));

        JPanel formPanel = buildFormPanel();
        this.scrollPane = new JScrollPane(formPanel);
        this.scrollPane.setBorder(null);
        this.scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        this.scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        add(this.scrollPane, BorderLayout.CENTER);

        // Pré-charge la liste des véhicules
        loadVehicules();
    }

    private JPanel buildFormPanel() throws SQLException {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Titre
        JLabel titleLabel = new JLabel("Stationner en voirie");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(titleLabel);

        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JLabel subtitleLabel = new JLabel("Sélectionnez une zone et la durée de votre stationnement");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(subtitleLabel);

        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Véhicule
        addLabel(formPanel, "Véhicule");
        vehiculeCmbb = new JComboBox<>();
        vehiculeCmbb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        vehiculeCmbb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        vehiculeCmbb.setAlignmentX(Component.LEFT_ALIGNMENT);
        vehiculeCmbb.addItem("Sélectionnez un véhicule"); // placeholder
        vehiculeCmbb.addActionListener(e -> verifierFormulaire());
        formPanel.add(vehiculeCmbb);

        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Zone
        addLabel(formPanel, "Zone de stationnement");
        zoneCmbb = new JComboBox<>(new String[] {
            "Sélectionnez une zone",
            "Zone Centre Ville",
            "Zone Faubourgs",
            "Zone Faubourg Commerçant",
            "Zone Moyenne Durée",
            "Zone Gratuite"
        });
        zoneCmbb.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        zoneCmbb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        zoneCmbb.setAlignmentX(Component.LEFT_ALIGNMENT);
        zoneCmbb.addActionListener(e -> verifierFormulaire());
        formPanel.add(zoneCmbb);

        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Durée
        addLabel(formPanel, "Durée de stationnement (en heures)");
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1.0, 0.5, 10.0, 0.5);
        dureeSpinner = new JSpinner(spinnerModel);
        dureeSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dureeSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        dureeSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        ((JSpinner.DefaultEditor) dureeSpinner.getEditor()).getTextField().setHorizontalAlignment(JTextField.LEFT);
        dureeSpinner.addChangeListener(e -> verifierFormulaire());
        formPanel.add(dureeSpinner);

        formPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Label d'erreur (durée hors bornes de la zone)
        dureeErrorLabel = new JLabel("La durée saisie n’est pas autorisée pour la zone sélectionnée.");
        dureeErrorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dureeErrorLabel.setForeground(new Color(200, 0, 0));
        dureeErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dureeErrorLabel.setVisible(false);
        formPanel.add(dureeErrorLabel);

        formPanel.add(Box.createRigidArea(new Dimension(0, 17)));

        // Récapitulatif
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

        btnPaiement = new JButton("Stationner en voirie");
        btnPaiement.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnPaiement.setBackground(new Color(120, 120, 120));
        btnPaiement.setForeground(Color.WHITE);
        btnPaiement.setFocusPainted(false);
        btnPaiement.setBorderPainted(false);
        btnPaiement.setEnabled(false);

        Dimension btnSize = new Dimension(Integer.MAX_VALUE, 45);
        btnPaiement.setMinimumSize(new Dimension(200, 45));
        btnPaiement.setPreferredSize(new Dimension(200, 45));
        btnPaiement.setMaximumSize(btnSize);
        btnPaiement.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnPaiement.addActionListener(e -> commencerStationnement());
        formPanel.add(btnPaiement);

        return formPanel;
    }

    private void addLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
    }

    private void verifierFormulaire() {
        int vehIndex  = vehiculeCmbb.getSelectedIndex();
        int zoneIndex = zoneCmbb.getSelectedIndex();

        if (vehIndex <= 0 || zoneIndex == 0) {
            setReady(false);
            hideError();
            return;
        }

        String zone  = String.valueOf(zoneCmbb.getSelectedItem());
        dureeEstimee = (double) dureeSpinner.getValue();
        
        this.duree = (int) (dureeEstimee * 60);

        // Validation métier via TarifService
        if (!TarifService.isDureeValide(zone, dureeEstimee)) {
            showError("Durée invalide : maximum autorisé pour cette zone = " +
                      TarifService.getDureeMaximale(zone) + " heure(s).");
            setReady(false);
            return;
        }

        hideError();

        try {
            double prix = TarifService.calculerTarifVoirie(zone, dureeEstimee);

            recapZoneLabel.setText("Zone : " + zone);
            recapDureeLabel.setText(String.format("Durée : %.1f heure(s)", dureeEstimee));
            recapPrixLabel.setText(String.format("Prix estimé : %.2f €", prix));
            recapPrixLabel.setForeground(new Color(34, 139, 34));

            setReady(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur lors du calcul du tarif : " + ex.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE);
            setReady(false);
        }
    }

    private void setReady(boolean ok) {
        if (recapPanel != null) recapPanel.setVisible(ok);
        if (btnPaiement != null) {
            btnPaiement.setEnabled(ok);
            btnPaiement.setBackground(ok ? new Color(45, 45, 48) : new Color(120, 120, 120));
        }
    }

    private void showError(String msg) {
        if (dureeErrorLabel != null) {
            dureeErrorLabel.setText(msg);
            dureeErrorLabel.setVisible(true);
        }
    }

    private void hideError() {
        if (dureeErrorLabel != null) {
            dureeErrorLabel.setText("");
            dureeErrorLabel.setVisible(false);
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
    	
        String zone = (String) zoneCmbb.getSelectedItem();
        String vehicule = (String) vehiculeCmbb.getSelectedItem();
        
        if (zone == null || zone.equals("Sélectionnez une zone")) {
            JOptionPane.showMessageDialog(this, 
                "Veuillez sélectionner une zone.",
                "Sélection requise", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date arrivee = new Date();

        try {
            int idStationnement = this.serviceSQL.insertStationnementLocation(vehicule, arrivee, this.duree, 0,
                this.serviceSQL.selectLocationByName(zone).getIdLocation());
            
            parent.showStationnementEnCoursButton();
            
            parent.getContentPane().add(
                new StationnementEnCours(
                    parent, 
                    serviceSQL, 
                    contact,
                    "Stationnement en voirie", idStationnement,
                    this.serviceSQL.selectVehicleByImmat(vehicule, contact), 
                    this.serviceSQL.selectLocationByName(zone), 
                    arrivee,
                    this.duree
                ), 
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

    private void loadVehicules() throws SQLException {
        vehiculeCmbb.removeAllItems();
        vehiculeCmbb.addItem("Sélectionnez un véhicule");
        List<Vehicle> vehicules = this.serviceSQL.selectVehiclesByContact(this.contact);
        for (Vehicle v : vehicules) {
            vehiculeCmbb.addItem(v.getImmat());
        }
        vehiculeCmbb.setSelectedIndex(0);
        verifierFormulaire();
    }
}
