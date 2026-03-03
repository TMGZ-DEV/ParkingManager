package controllers;

import java.sql.SQLException;

import javax.swing.SwingUtilities;

import models.Contact;
import views.ParkingManager;
import views.map.MapView;
import views.park.StationnementParking;

/**
 * Contrôleur pour la vue MapView.
 * Gère les interactions utilisateur depuis la carte.
 */
@SuppressWarnings("unused")
public class MapViewController {

    private MapView view;
    private ParkingManager parentManager;
    private Contact contact;

    public MapViewController(MapView view, ParkingManager parent, Contact contact) {
        this.view = view;
        this.parentManager = parent;
        this.contact = contact;
    }

    public void init() {
    }

    /**
     * Navigation vers StationnementParking avec parking pré-sélectionné.
     * 
     * @param parkingName Nom du parking sélectionné
     */
    public void navigateToParking(String parkingName) {
        SwingUtilities.invokeLater(() -> {
            try {
                StationnementParking sp = new StationnementParking(parentManager, contact, parkingName);
                parentManager.replaceView("StationnementParkingFromMap", sp);
                parentManager.showView("StationnementParkingFromMap");
            } catch (SQLException ex) {
                System.err.println("[MapViewController] Erreur: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
    }

    public ParkingManager getParentManager() {
        return parentManager;
    }

    public Contact getContact() {
        return contact;
    }
}
