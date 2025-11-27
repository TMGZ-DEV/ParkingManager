package controllers;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Calendar;
import java.util.Date;

import javax.swing.JOptionPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import models.Contact;
import models.Location;
import models.Vehicle;
import services.SQLService;
import views.ParkingManager;
import views.park.PaiementPanel;
import views.park.StationnementEnCours;

public class StationnementEnCoursController implements ActionListener, ChangeListener, PropertyChangeListener {

	private static final double TARIF_QUART_HEURE = 0.90;

    private StationnementEnCours view;
    private ParkingManager parent;
    private SQLService serviceSQL;
    private Contact contact;
    private Vehicle vehicule;
    private Location location;
    private Date dateArrivee;
    private int idStationnement;
    
    public StationnementEnCoursController(StationnementEnCours view, ParkingManager parent,
    		SQLService serviceSQL, Contact contact, String typeStationnement, int idStationnement, 
    		Vehicle vehicule, Location location, Date dateArrivee, int dureeEstimee) {
    	this.view = view;
    	this.parent = parent;
    	this.serviceSQL = serviceSQL;
    	this.contact = contact;
    	this.idStationnement = idStationnement;
    	this.vehicule = vehicule;
    	this.location = location;
    	this.dateArrivee = dateArrivee;
    	
    	// Calcul Initial
    	calculerPrix();
    }
    
 // --------- Listeners ---------

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.getBtnPayer()) {
            payerEtQuitter();
        }
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        Object src = e.getSource();
        if (src == view.getHeureDepartSpinner()) {
            calculerPrix();
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("date".equals(evt.getPropertyName()) &&
            evt.getSource() == view.getDateDepartChooser()) {
            calculerPrix();
        }
    }

    // --------- Logique de calcul du prix ---------

    private void calculerPrix() {
        try {
            Date dateDepart = view.getDateDepartChooser().getDate();
            Date heureDepart = (Date) view.getHeureDepartSpinner().getValue();

            if (dateDepart == null || heureDepart == null) {
                return;
            }

            Date depart = getDateTimeFromComponents(dateDepart, heureDepart);

            // Vérifier que le départ est après l'arrivée
            if (!depart.after(dateArrivee)) {
                view.getDureeLabel().setText("Durée : L'heure de départ doit être après l'arrivée");
                view.getDureeLabel().setForeground(Color.RED);
                view.getPrixLabel().setText("Prix à payer : --");
                view.getBtnPayer().setEnabled(false);
                return;
            }

            // Calcul de la durée en minutes
            long diffMillis = depart.getTime() - dateArrivee.getTime();
            long minutes = diffMillis / (60L * 1000L);

            // Arrondir au quart d'heure supérieur
            long quartsHeure = (minutes + 14) / 15;

            // Calcul du prix
            double prix = quartsHeure * TARIF_QUART_HEURE;

            // Affichage
            long heures = minutes / 60;
            long minutesRestantes = minutes % 60;

            view.getDureeLabel().setText(
                    String.format("Durée : %d h %02d min (%d quarts d'heure)",
                            heures, minutesRestantes, quartsHeure)
            );
            view.getDureeLabel().setForeground(Color.BLACK);

            view.getPrixLabel().setText(String.format("Prix à payer : %.2f €", prix));
            view.getBtnPayer().setEnabled(true);

        } catch (Exception ex) {
            view.getDureeLabel().setText("Durée : Erreur de calcul");
            view.getPrixLabel().setText("Prix à payer : --");
            view.getBtnPayer().setEnabled(false);
        }
    }

    private Date getDateTimeFromComponents(Date date, Date time) {
        Calendar calDate = Calendar.getInstance();
        calDate.setTime(date);

        Calendar calTime = Calendar.getInstance();
        calTime.setTime(time);

        calDate.set(Calendar.HOUR_OF_DAY, calTime.get(Calendar.HOUR_OF_DAY));
        calDate.set(Calendar.MINUTE, calTime.get(Calendar.MINUTE));
        calDate.set(Calendar.SECOND, 0);
        calDate.set(Calendar.MILLISECOND, 0);

        return calDate.getTime();
    }

    // --------- Paiement + navigation ---------

    private void payerEtQuitter() {
        Date dateDepart = view.getDateDepartChooser().getDate();
        Date heureDepart = (Date) view.getHeureDepartSpinner().getValue();

        if (dateDepart == null || heureDepart == null) {
            view.showMessage("Veuillez sélectionner une date de départ.",
                    "Date manquante", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date depart = getDateTimeFromComponents(dateDepart, heureDepart);

        if (!depart.after(dateArrivee)) {
            view.showMessage("L'heure de départ doit être après l'heure d'arrivée.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Calcul final
        long diff = depart.getTime() - dateArrivee.getTime();
        long minutes = diff / (60L * 1000L);
        long quartsHeure = (minutes + 14) / 15;

        double prix = quartsHeure * TARIF_QUART_HEURE;
        double dureeHeures = (quartsHeure * 15.0) / 60.0;

        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Procéder au paiement ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            PaiementPanel paiementPanel = new PaiementPanel(
			        parent,
			        serviceSQL,
			        contact,
			        "Paiement",
			        vehicule,
			        location,
			        dateArrivee,
			        depart,
			        dureeHeures,
			        prix,
			        idStationnement
			);

			parent.addView("Paiement", paiementPanel);
			parent.showView("Paiement");
        }
    }
    
}
