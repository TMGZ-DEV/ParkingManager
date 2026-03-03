package controllers;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

import models.Contact;
import models.Location;
import models.Park;
import models.Subscription;
import models.dao.DaoContact;
import models.dao.DaoLocation;
import models.dao.DaoPark;
import models.dao.DaoSubscription;
import models.dao.DaoVehicle;
import views.ParkingManager;
import views.contact.ContactManager;
import views.map.MapView;
import views.park.StationnementEnCours;
import views.park.StationnementParking;
import views.park.StationnementVoirie;
import views.profile.Profile;
import views.report.ReportManager;
import views.report.ReportPanel;
import views.subscription.SubscriptionPanel;

public class ParkingManagerController extends MouseAdapter implements ActionListener {

    private final Contact contact;
    private final ParkingManager view;
    private DaoContact daoContact;
    private DaoLocation daoLocation;
    private DaoPark daoPark;
    private DaoVehicle daoVehicle;
    private DaoSubscription daoSubscription;

    private MapView mapView;

    public ParkingManagerController(ParkingManager view, Contact contact) throws SQLException {
        this.view = view;
        this.contact = contact;
        this.daoContact = new DaoContact();
        this.daoLocation = new DaoLocation();
        this.daoPark = new DaoPark();
        this.daoVehicle = new DaoVehicle();
        this.daoSubscription = new DaoSubscription();

        // Initialisation de l'état stationnement en cours
        initStationnementEnCoursIfNeeded();

        // Initialisation de l'affichage abonnement
        updateSubscriptionStatus();

        MainController.center(view);
    }

    private void updateSubscriptionStatus() {
        try {
            List<Subscription> subscriptions = this.daoSubscription
                    .findByIdContact(String.valueOf(contact.getIdContact()));
            int activeCount = 0;
            boolean expiringSoon = false;
            Subscription singleActiveSub = null;

            if (subscriptions != null) {
                for (Subscription sub : subscriptions) {
                    if (sub.isActive()) {
                        activeCount++;
                        singleActiveSub = sub;
                        if (sub.isExpiringSoon()) {
                            expiringSoon = true;
                        }
                    }
                }
            }

            String statusText;
            java.awt.Color accentColor;
            java.awt.Color bgColor;

            if (activeCount == 0) {
                statusText = "Aucun abonnement";
                accentColor = new java.awt.Color(241, 196, 15); // Jaune
                bgColor = java.awt.Color.WHITE;
            } else if (activeCount == 1) {
                if (expiringSoon) {
                    statusText = "Expire dans " + singleActiveSub.getDaysRemaining() + " jours";
                    accentColor = new java.awt.Color(255, 152, 0); // Orange
                    bgColor = new java.awt.Color(255, 248, 225);
                } else {
                    statusText = "Abonnement actif";
                    accentColor = new java.awt.Color(76, 175, 80); // Vert
                    bgColor = new java.awt.Color(232, 245, 233);
                }
            } else {
                statusText = activeCount + " Abonnements actifs";
                accentColor = new java.awt.Color(76, 175, 80); // Vert
                bgColor = new java.awt.Color(232, 245, 233);
            }

            view.updateSubscriptionUI(statusText, accentColor, bgColor);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        try {
            switch (cmd) {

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

                case "Gestion des Contacts":
                    openContactManager();
                    break;

                case "Signaler":
                    openReportDialog();
                    break;

                case "Gestion des Signalements":
                    openReportManager();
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
        if (e.getSource() == view.getMenuSignaler()) {
            openReportDialog();
        }
    }

    // ----------------------------------------------------
    // Actions associées aux commandes
    // ----------------------------------------------------

    private void openParkingManager() {
        view.refreshDashboard();
        view.showView("ParkingManager");
    }

    private void openCarte() {
        try {
            // Toujours recréer la MapView pour éviter les problèmes après
            // déconnexion/reconnexion
            mapView = new MapView(view, contact);
            view.replaceView("MapView", mapView);
            view.showView("MapView");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openStationnementParking() {
        try {
            StationnementParking sp = new StationnementParking(view, contact);
            view.addView("StationnementParking", sp);
            view.showView("StationnementParking");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openStationnementVoirie() {
        try {
            StationnementVoirie sv = new StationnementVoirie(view, contact);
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
                    this.daoContact.findByMail(contact.getMail()));
            view.addView("Profile", profile);
            view.showView("Profile");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void showStationnementEnCours() {
        view.showView("StationnementEnCours");
    }

    private void openContactManager() {
        ContactManager contactManager = new ContactManager(view);
        view.addView("ContactManager", contactManager);
        view.showView("ContactManager");
    }

    private void openReportManager() {
        ReportManager reportManager = new ReportManager(view);
        view.addView("ReportManager", reportManager);
        view.showView("ReportManager");
    }

    private void logout() {
        MainController.initialize();
        view.dispose();
    }

    private void openReportDialog() {
        try {
            List<Location> locations = this.daoLocation.findAll();
            ReportPanel reportPanel = new ReportPanel(view, contact, locations);
            view.addView("Report", reportPanel);
            view.showView("Report");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void openSubscriptionPanel() {
        try {
            SubscriptionPanel subscriptionPanel = new SubscriptionPanel(contact, view);
            view.addView("SubscriptionPanel", subscriptionPanel);
            view.showView("SubscriptionPanel");
        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(view,
                    "Erreur lors de l'ouverture du panel abonnement : " + e.getMessage(),
                    "Erreur", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initStationnementEnCoursIfNeeded() throws SQLException {
        Park park = this.daoPark.findInProgress(Integer.toString(this.contact.getIdContact()));

        if (park != null) {
            view.showStationnementEnCoursButton();

            String nameStationnement;
            if (park.getType() == 1) {
                nameStationnement = "Stationnement en Parking";
            } else {
                nameStationnement = "Stationnement en Voirie";
            }

            // Mettre à jour le dashboard avec la carte de stationnement en cours
            view.refreshDashboard();

            StationnementEnCours sec = new StationnementEnCours(
                    view,
                    this.contact,
                    nameStationnement,
                    park.getIdPark(),
                    this.daoVehicle.findById(park.getVehicle().getImmat()),
                    this.daoLocation.findById(Integer.toString(park.getLocation().getIdLocation())),
                    park.getStartPark(),
                    park.getEstimatedTime());

            view.addView("StationnementEnCours", sec);
            // view.showView("StationnementEnCours");
        }
    }
}
