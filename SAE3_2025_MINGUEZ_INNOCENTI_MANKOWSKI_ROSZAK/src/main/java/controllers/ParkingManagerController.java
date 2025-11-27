package controllers;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

import models.Contact;
import models.Park;
import services.SQLService;
import views.ParkingManager;
import views.map.MapView;
import views.park.StationnementEnCours;
import views.park.StationnementParking;
import views.park.StationnementVoirie;
import views.profile.Profile;

public class ParkingManagerController extends MouseAdapter implements ActionListener {

	private final SQLService serviceSQL;
    private final Contact contact;
    private final ParkingManager view;
    
    private MapView mapView;
    
    public ParkingManagerController(ParkingManager view, SQLService serviceSQL, Contact contact) throws SQLException {
    	this.view = view;
        this.serviceSQL = serviceSQL;
        this.contact = contact;

        // Initialisation de l'état stationnement en cours
        initStationnementEnCoursIfNeeded();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        try {
            switch (cmd) {            		
                case "Quitter":
                    exitView();
                    break;

                case "Ouvrir la Carte":
                    openCarte();
                    break;

                case "Stationnement en Parking":
                    openStationnementParking();
                    break;

                case "Stationnement en Voirie":
                    openStationnementVoirie();
                    break;

                case "Profil":
                    openProfile();
                    break;

                case "Se déconnecter":
                    logout();
                    break;

                default:
                    System.err.println("Commande inconnue : " + cmd);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    
    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getSource() == view.getMenuStationnementEnCours()) {
            showStationnementEnCours();
        }
        if (e.getSource() == view.getMenuParkingManager()) {
        	openParkingManager();
        }
    }
    
    // ----------------------------------------------------
    //   Actions associées aux commandes
    // ----------------------------------------------------

    private void openParkingManager() {
    	view.showView("ParkingManager");
    }
    
    private void exitView() {
        System.exit(0);
    }

    private void openCarte() {
        try {
            if (mapView == null) {
                mapView = new MapView(view, serviceSQL);
                view.addView("MapView", mapView);
            }
            view.showView("MapView");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openStationnementParking() {
        try {
            StationnementParking sp = new StationnementParking(view, serviceSQL, contact);
            view.addView("StationnementParking", sp);
            view.showView("StationnementParking");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openStationnementVoirie() {
        try {
            StationnementVoirie sv = new StationnementVoirie(view, serviceSQL, contact);
            view.addView("StationnementVoirie", sv);
            view.showView("StationnementVoirie");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openProfile() {
        try {
            Profile profile = new Profile(
                    view,
                    serviceSQL,
                    serviceSQL.selectContactByMail(contact.getMail())
            );
            view.addView("Profile", profile);
            view.showView("Profile");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showStationnementEnCours() {
        view.showView("StationnementEnCours");
    }

    private void logout() {
        MainController.initialize(serviceSQL);
        view.dispose();
    }
    
    private void initStationnementEnCoursIfNeeded() throws SQLException {
        Park park = this.serviceSQL.selectParkEnCours(this.contact);

        if (park != null) {
            view.showStationnementEnCoursButton();

            String nameStationnement;
            if (park.getType() == 1) {
                nameStationnement = "Stationnement en Parking";
            } else {
                nameStationnement = "Stationnement en Voirie";
            }

            StationnementEnCours sec = new StationnementEnCours(
                    view,
                    this.serviceSQL,
                    this.contact,
                    nameStationnement,
                    park.getIdPark(),
                    this.serviceSQL.selectVehicleByImmat(
                            park.getVehicle().getImmat(), this.contact),
                    this.serviceSQL.selectLocationById(park.getLocation().getIdLocation()),
                    park.getStartPark(),
                    park.getEstimatedTime()
            );

            view.addView("StationnementEnCours", sec);
            //view.showView("StationnementEnCours");
        }
    }
}
