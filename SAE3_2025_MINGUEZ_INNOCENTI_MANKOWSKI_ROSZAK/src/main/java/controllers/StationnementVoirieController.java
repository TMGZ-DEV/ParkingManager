package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import models.Contact;
import models.Location;
import models.Park;
import models.Vehicle;
import models.dao.DaoLocation;
import models.dao.DaoPark;
import models.dao.DaoVehicle;
import services.TarifService;
import views.ParkingManager;
import views.park.StationnementEnCours;
import views.park.StationnementVoirie;

public class StationnementVoirieController implements ActionListener, ChangeListener {

	private final StationnementVoirie view;
    private final ParkingManager parent;
    private final Contact contact;
    private DaoLocation daoLocation;
    private DaoVehicle daoVehicle;
    private DaoPark daoPark;
    
    private double dureeEstimee;
    private int dureeMinutes;
    
    public StationnementVoirieController(StationnementVoirie view, ParkingManager parent, Contact contact) {
    	this.view = view;
        this.parent = parent;
        this.contact = contact;
        this.daoLocation = new DaoLocation();
        this.daoVehicle = new DaoVehicle();
        this.daoPark = new DaoPark();
        
        // Chargement initial des véhicules
        try {
            loadVehicules();
            loadAreas();
        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage("Erreur lors du chargement des véhicules : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }

        // Première vérification
        verifierFormulaire();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == view.getVehiculeCmbb() || src == view.getZoneCmbb()) {
            verifierFormulaire();
        } else if (src == view.getBtnPaiement()) {
            commencerStationnement();
        }
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        Object src = e.getSource();
        if (src == view.getDureeSpinner()) {
            verifierFormulaire();
        }
    }
    
 // ---------- Chargement véhicules et zones ----------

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
    
    private void loadAreas() throws SQLException {
        JComboBox<String> combo = view.getZoneCmbb();
        combo.removeAllItems();
        combo.addItem("Sélectionnez un parking");

        List<Location> areas = this.daoLocation.findAllArea();
        for (Location a : areas) {
            combo.addItem(a.getLabel());
        }
        combo.setSelectedIndex(0);
    }
    
 // ---------- Vérification du formulaire + calcul tarif ----------

    private void verifierFormulaire() {
        int vehIndex  = view.getVehiculeCmbb().getSelectedIndex();
        int zoneIndex = view.getZoneCmbb().getSelectedIndex();

        if (vehIndex <= 0 || zoneIndex == 0) {
            view.setReady(false);
            view.hideError();
            return;
        }

        String zone  = String.valueOf(view.getZoneCmbb().getSelectedItem());
        dureeEstimee = (double) view.getDureeSpinner().getValue();
        dureeMinutes = (int) (dureeEstimee * 60);

        // Validation métier via TarifService
        if (!TarifService.isDureeValide(zone, dureeEstimee)) {
            view.showError(
                    "Durée invalide : maximum autorisé pour cette zone = " +
                    TarifService.getDureeMaximale(zone) + " heure(s)."
            );
            view.setReady(false);
            return;
        }

        view.hideError();

        try {
            double prix = TarifService.calculerTarifVoirie(zone, dureeEstimee);
            view.updateRecap(zone, dureeEstimee, prix);
            view.setReady(true);
        } catch (Exception ex) {
            ex.printStackTrace();
            view.showMessage(
                    "Erreur lors du calcul du tarif : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
            view.setReady(false);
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

        String zone     = (String) view.getZoneCmbb().getSelectedItem();
        String vehicule = (String) view.getVehiculeCmbb().getSelectedItem();

        if (zone == null || zone.equals("Sélectionnez une zone")) {
            view.showMessage(
                    "Veuillez sélectionner une zone.",
                    "Sélection requise",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (vehicule == null || vehicule.equals("Sélectionnez un véhicule")) {
            view.showMessage(
                    "Veuillez sélectionner un véhicule.",
                    "Sélection requise",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date arrivee = new Date();

        try {
            int idLocation = this.daoLocation.findByName(zone).getIdLocation();

            int idStationnement = this.daoPark.create(
            		new Timestamp(arrivee.getTime()).toString(),
            		"EN_COURS",
                    Integer.toString(dureeMinutes),
                    "0",
                    vehicule,
                    Integer.toString(idLocation)
            );

            parent.showStationnementEnCoursButton();

            StationnementEnCours sec = new StationnementEnCours(
                    parent,
                    contact,
                    "Stationnement en voirie",
                    idStationnement,
                    this.daoVehicle.findById(vehicule, Integer.toString(this.contact.getIdContact())),
                    this.daoLocation.findByName(zone),
                    arrivee,
                    dureeMinutes
            );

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
