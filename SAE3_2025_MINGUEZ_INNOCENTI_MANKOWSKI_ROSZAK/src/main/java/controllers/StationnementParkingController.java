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
    private String preSelectedParking = null;

    public StationnementParkingController(StationnementParking view, ParkingManager parent, Contact contact) {
        this(view, parent, contact, null);
    }

    public StationnementParkingController(StationnementParking view, ParkingManager parent, Contact contact,
            String preSelectedParking) {
        this.view = view;
        this.parent = parent;
        this.contact = contact;
        this.preSelectedParking = preSelectedParking;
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
        int selectedIndex = 0;
        int index = 1;
        for (Location p : parkings) {
            combo.addItem(p.getLabel());
            if (preSelectedParking != null && p.getLabel().equals(preSelectedParking)) {
                selectedIndex = index;
            }
            index++;
        }
        combo.setSelectedIndex(selectedIndex);
    }

    // ---------- Vérification du formulaire ----------

    //Vérifie si un véhicule est trop grand pour entrer dans un parking.
    //Cette méthode est publique et statique pour permettre les tests unitaires.
    
    public static boolean isVehicleTooTall(double vehicleHeight, double parkingHeight) {
        if (parkingHeight <= 0 || vehicleHeight <= 0) {
            return false;
        }
        return vehicleHeight > parkingHeight;
    }

    //Calcule la distance entre deux points GPS en kilomètres (formule Haversine).
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        if (lat1 == 0 && lon1 == 0)
            return Double.MAX_VALUE;
        if (lat2 == 0 && lon2 == 0)
            return Double.MAX_VALUE;

        final double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    //Trouve le parking alternatif le plus proche où le véhicule peut entrer.
    private Location findNearestAlternativeParking(Location currentParking, double vehicleHeight) throws SQLException {
        List<Location> allParkings = daoLocation.findAllParking();
        Location nearestAlternative = null;
        double minDistance = Double.MAX_VALUE;

        for (Location p : allParkings) {
            // Ignorer le parking actuel
            if (p.getIdLocation() == currentParking.getIdLocation())
                continue;

            // Vérifier que le véhicule peut entrer
            if (isVehicleTooTall(vehicleHeight, p.getHeight()))
                continue;

            // Calculer la distance
            double distance = calculateDistance(
                    currentParking.getLatitude(), currentParking.getLongitude(),
                    p.getLatitude(), p.getLongitude());

            if (distance < minDistance) {
                minDistance = distance;
                nearestAlternative = p;
            }
        }
        return nearestAlternative;
    }

    private void verifierFormulaire() {
        int vehiculeIndex = view.getVehiculeCmbb().getSelectedIndex();
        int parkingIndex = view.getParkingCmbb().getSelectedIndex();

        // Vérifier d'abord si les deux sélections sont faites
        if (vehiculeIndex <= 0 || parkingIndex <= 0) {
            view.getBtnStationner().setEnabled(false);
            view.getBtnStationner().setBackground(new Color(120, 120, 120));
            view.setWarningVisible(false, "");
            return;
        }

        // Récupérer les données pour vérifier la hauteur
        try {
            String vehiculeImmat = (String) view.getVehiculeCmbb().getSelectedItem();
            String parkingName = (String) view.getParkingCmbb().getSelectedItem();

            Vehicle vehicule = daoVehicle.findById(vehiculeImmat, Integer.toString(contact.getIdContact()));
            Location parking = daoLocation.findByName(parkingName);

            if (vehicule != null && parking != null) {
                double vehicleHeight = vehicule.getHeight();
                double parkingHeight = parking.getHeight();

                if (isVehicleTooTall(vehicleHeight, parkingHeight)) {
                    // Véhicule trop grand - chercher une alternative
                    view.getBtnStationner().setEnabled(false);
                    view.getBtnStationner().setBackground(new Color(120, 120, 120));

                    StringBuilder message = new StringBuilder();
                    message.append(String.format(
                            "Votre véhicule (%.2f m) est trop haut pour ce parking (max: %.2f m).",
                            vehicleHeight, parkingHeight));

                    // Chercher un parking alternatif
                    Location alternative = findNearestAlternativeParking(parking, vehicleHeight);
                    if (alternative != null) {
                        double distance = calculateDistance(
                                parking.getLatitude(), parking.getLongitude(),
                                alternative.getLatitude(), alternative.getLongitude());
                        message.append(String.format(
                                "<br>Alternative : %s (%.2f m, à %.1f km)",
                                alternative.getLabel(), alternative.getHeight(), distance));
                    }

                    view.setWarningVisible(true, message.toString());
                    return;
                }
            }

            // Tout est OK
            view.getBtnStationner().setEnabled(true);
            view.getBtnStationner().setBackground(new Color(76, 175, 80)); // Vert
            view.setWarningVisible(false, "");

        } catch (SQLException e) {
            e.printStackTrace();
            // En cas d'erreur, désactiver par sécurité
            view.getBtnStationner().setEnabled(false);
            view.getBtnStationner().setBackground(new Color(120, 120, 120));
            view.setWarningVisible(false, "");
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
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage(
                    "Erreur lors de la vérification du stationnement en cours : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String parking = (String) view.getParkingCmbb().getSelectedItem();
        String vehicule = (String) view.getVehiculeCmbb().getSelectedItem();

        if (parking == null || "Sélectionnez un parking".equals(parking)) {
            view.showMessage(
                    "Veuillez sélectionner un parking.",
                    "Sélection requise",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (vehicule == null || "Sélectionnez un véhicule".equals(vehicule)) {
            view.showMessage(
                    "Veuillez sélectionner un véhicule.",
                    "Sélection requise",
                    JOptionPane.WARNING_MESSAGE);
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
                    Integer.toString(idLocation));

            parent.showStationnementEnCoursButton();

            StationnementEnCours sec = new StationnementEnCours(
                    parent,
                    contact,
                    "Stationnement en parking",
                    idStationnement,
                    this.daoVehicle.findById(vehicule, Integer.toString(this.contact.getIdContact())),
                    this.daoLocation.findByName(parking),
                    arrivee,
                    60);

            this.daoLocation.withdrawAPlace(this.daoLocation.findById(Integer.toString(idLocation)));
            ;

            parent.addView("StationnementEnCours", sec);
            parent.showView("StationnementEnCours");

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage(
                    "Erreur : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

}
