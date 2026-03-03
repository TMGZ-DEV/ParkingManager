package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JOptionPane;

import models.Contact;
import models.Location;
import models.Report;
import models.dao.DaoReport;
import views.report.ReportPanel;

/**
 * Contrôleur pour gérer les signalements.
 */
public class ReportController implements ActionListener {

    private views.report.ReportPanel view;
    private Contact contact;
    private DaoReport daoReport;

    public ReportController(ReportPanel view, Contact contact) {
        this.view = view;
        this.contact = contact;
        this.daoReport = new DaoReport();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("Envoyer le signalement".equals(cmd)) {
            submitReport();
        } else if ("Annuler".equals(cmd)) {
            goBack();
        }
    }

    private void submitReport() {
        String titre = (String) view.getComboType().getSelectedItem();
        Location selectedLocation = view.getSelectedLocation();
        String description = view.getTxtDescription().getText().trim();

        // Validation du type
        if (titre == null || titre.startsWith("Sélectionnez")) {
            view.showMessage(
                    "Veuillez sélectionner un type de problème.",
                    "Champ requis",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validation de la description
        if (description.isEmpty()) {
            view.showMessage(
                    "Veuillez décrire le problème rencontré.",
                    "Champ requis",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (description.length() < 10) {
            view.showMessage(
                    "La description doit contenir au moins 10 caractères.",
                    "Description trop courte",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Le contenu ne contient plus la localisation (FK séparée)
            String contenu = description;

            // Récupérer l'ID de location si sélectionné
            Integer idLocation = null;
            if (selectedLocation != null) {
                idLocation = selectedLocation.getIdLocation();
            }

            // Création de l'objet Report avec la FK location
            Report report = new Report(
                    titre,
                    contenu,
                    contact.getIdContact(),
                    idLocation);

            // Sauvegarde en base de données
            daoReport.create(report);

            System.out.println("Signalement créé et enregistré en base : " + report);

            String locationInfo = selectedLocation != null
                    ? selectedLocation.getLabel() + " - " + selectedLocation.getCity()
                    : "Non spécifiée";

            view.showMessage(
                    "Votre signalement a été envoyé avec succès !\n\n" +
                            "Type : " + titre + "\n" +
                            "Localisation : " + locationInfo + "\n\n" +
                            "Nous traiterons votre demande dans les plus brefs délais.",
                    "Signalement envoyé",
                    JOptionPane.INFORMATION_MESSAGE);

            // Retour à la page d'accueil et nettoyage du formulaire
            view.clearForm();
            view.getParentFrame().showView("ParkingManager");

        } catch (Exception ex) {
            ex.printStackTrace();
            view.showMessage(
                    "Une erreur est survenue lors de l'envoi du signalement : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void goBack() {
        view.clearForm();
        view.getParentFrame().showView("ParkingManager");
    }
}
