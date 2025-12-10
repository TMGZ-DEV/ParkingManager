package controllers;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;

import models.Contact;
import models.Location;
import models.Park;
import models.Vehicle;
import models.dao.DaoLocation;
import models.dao.DaoPark;
import models.dao.DaoVehicle;
import views.ParkingManager;
import views.park.StationnementEnCours;
import views.park.StationnementParking;

public class StationnementParkingController implements ActionListener {

	private StationnementParking view;
	private ParkingManager parent;
	private Contact contact;
	private DaoLocation daoLocation;
	private DaoVehicle daoVehicle;
	private DaoPark daoPark;
	
	private boolean statutEvents = false;
	
	public StationnementParkingController(StationnementParking view, ParkingManager parent, Contact contact) {
		this.view = view;
		this.parent = parent;
		this.contact = contact;
		this.daoLocation = new DaoLocation();
		this.daoVehicle = new DaoVehicle();
		this.daoPark = new DaoPark();
		
		try {
            statutEvents = true;
            loadVehicules();
            loadParkings();
        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage("Erreur lors du chargement des données : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        } finally {
            statutEvents = false;
            verifierFormulaire();
        }
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		Object src = e.getSource();

        if (src == view.getVehiculeCmbb() || src == view.getParkingCmbb()) {
            if (!statutEvents) {
                verifierFormulaire();
            }
        } else if (src == view.getBtnStationner()) {
            commencerStationnement();
        }
		
	}
	
	// ---------- Chargement des données ----------

    private void loadVehicules() throws SQLException {
        JComboBox<String> combo = view.getVehiculeCmbb();
        combo.removeAllItems();
        combo.addItem("Sélectionnez un véhicule");

        List<Vehicle> vehicules = this.daoVehicle.findByIdContact(Integer.toString(this.contact.getIdContact()));
        for (Vehicle v : vehicules) {
            combo.addItem(v.getImmat());
        }
        combo.setSelectedIndex(0);
    }

    private void loadParkings() throws SQLException {
        JComboBox<String> combo = view.getParkingCmbb();
        combo.removeAllItems();
        combo.addItem("Sélectionnez un parking");

        List<Location> parkings = daoLocation.findAllParking();
        for (Location p : parkings) {
            combo.addItem(p.getLabel());
        }
        combo.setSelectedIndex(0);
    }
    
 // ---------- Vérification du formulaire ----------

    private void verifierFormulaire() {
        int vehiculeIndex = view.getVehiculeCmbb().getSelectedIndex();
        int parkingIndex  = view.getParkingCmbb().getSelectedIndex();

        if (vehiculeIndex > 0 && parkingIndex > 0) {
            view.getBtnStationner().setEnabled(true);
            view.getBtnStationner().setBackground(new Color(76, 175, 80)); // Vert
        } else {
            view.getBtnStationner().setEnabled(false);
            view.getBtnStationner().setBackground(new Color(120, 120, 120));
        }
    }
    
 // ---------- Démarrage du stationnement ----------

    private void commencerStationnement() {
        try {
            Park parkEnCours = this.daoPark.findInProgress(Integer.toString(this.contact.getIdContact()));

            if (parkEnCours != null) {
                view.showMessage(
                        "Un stationnement est déjà en cours.\n" +
                        "Veuillez terminer ce stationnement avant d'en commencer un nouveau.",
                        "Stationnement déjà en cours",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage(
                    "Erreur lors de la vérification du stationnement en cours : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        String parking  = (String) view.getParkingCmbb().getSelectedItem();
        String vehicule = (String) view.getVehiculeCmbb().getSelectedItem();

        if (parking == null || "Sélectionnez un parking".equals(parking)) {
            view.showMessage(
                    "Veuillez sélectionner un parking.",
                    "Sélection requise",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (vehicule == null || "Sélectionnez un véhicule".equals(vehicule)) {
            view.showMessage(
                    "Veuillez sélectionner un véhicule.",
                    "Sélection requise",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Heure d'arrivée = maintenant
        Date arrivee = new Date();

        try {
            int idLocation = this.daoLocation.findByName(parking).getIdLocation();

            int idStationnement = this.daoPark.create(
            		new Timestamp(arrivee.getTime()).toString(),
                    "EN_COURS",
                    "60",
                    "1",
                    vehicule,
                    Integer.toString(idLocation)
            );

            parent.showStationnementEnCoursButton();

            StationnementEnCours sec = new StationnementEnCours(
                    parent,
                    contact,
                    "Stationnement en parking",
                    idStationnement,
                    this.daoVehicle.findById(vehicule, Integer.toString(this.contact.getIdContact())),
                    this.daoLocation.findByName(parking),
                    arrivee,
                    60
            );
            
            this.daoLocation.withdrawAPlace(this.daoLocation.findById(Integer.toString(idLocation)));;

            parent.addView("StationnementEnCours", sec);
            parent.showView("StationnementEnCours");

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage(
                    "Erreur : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

}
