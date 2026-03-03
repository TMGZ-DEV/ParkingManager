package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import models.Contact;
import models.Location;
import models.Report;
import models.dao.DaoContact;
import models.dao.DaoLocation;
import models.dao.DaoReport;
import views.report.ReportManager;

/**
 * Contrôleur pour la gestion des signalements.
 * Gère les actions de la vue ReportManager.
 */
public class ReportManagerController implements ActionListener, ListSelectionListener {

    private ReportManager view;
    private DaoReport daoReport;
    private DaoContact daoContact;
    private DaoLocation daoLocation;

    // Liste complète des signalements (pour le filtrage)
    private List<Report> allReports;

    public ReportManagerController(ReportManager view) {
        this.view = view;
        this.daoReport = new DaoReport();
        this.daoContact = new DaoContact();
        this.daoLocation = new DaoLocation();
        this.allReports = new ArrayList<>();
    }

    /**
     * Initialise les données de la vue
     */
    public void init() {
        loadReports();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        try {
            switch (cmd) {
                case "Rafraîchir":
                    refreshReports();
                    break;

                case "Retour":
                    goBack();
                    break;

                case "Enregistrer":
                    saveChanges();
                    break;

                case "Filtrer":
                    filterReports();
                    break;

                default:
                    System.err.println("Commande inconnue ReportManagerController : " + cmd);
                    break;
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            showDetail();
        }
    }

    // ===================================================================
    // === MÉTHODES MÉTIER ===
    // ===================================================================

    /**
     * Charge tous les signalements depuis la base de données
     */
    private void loadReports() {
        DefaultTableModel model = view.getTableModel();
        model.setRowCount(0);

        try {
            allReports = daoReport.findAll();

            if (allReports == null) {
                allReports = new ArrayList<>();
            }

            for (Report report : allReports) {
                addReportToTable(report, model);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Erreur lors du chargement des signalements : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Ajoute un signalement à la table
     */
    private void addReportToTable(Report report, DefaultTableModel model) {
        String contactName = getContactName(report.getIdContact());
        String locationName = getLocationName(report.getIdLocation());

        Object[] row = {
                report.getIdSignalement(),
                report.getTitre(),
                report.getDateCreation(),
                report.getStatut() != null ? report.getStatut() : "En attente",
                contactName,
                locationName
        };
        model.addRow(row);
    }

    /**
     * Récupère le nom du contact par son ID
     */
    private String getContactName(int idContact) {
        try {
            Contact contact = daoContact.findById(Integer.toString(idContact));
            if (contact != null) {
                return contact.getFirstName() + " " + contact.getLastName();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Contact #" + idContact;
    }

    /**
     * Récupère le nom du lieu par son ID
     */
    private String getLocationName(Integer idLocation) {
        if (idLocation == null) {
            return "Non spécifié";
        }
        try {
            Location location = daoLocation.findById(Integer.toString(idLocation));
            if (location != null) {
                return location.getLabel();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Lieu #" + idLocation;
    }

    /**
     * Rafraîchit la liste des signalements
     */
    private void refreshReports() {
        view.getFilterComboBox().setSelectedIndex(0); // Reset filtre
        loadReports();
        view.getDetailTextArea().setText("Sélectionnez un signalement pour voir son contenu détaillé.");
        view.showMessage("Liste des signalements actualisée.",
                "Rafraîchissement", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Filtre les signalements par statut
     */
    private void filterReports() {
        String selectedFilter = (String) view.getFilterComboBox().getSelectedItem();
        DefaultTableModel model = view.getTableModel();
        model.setRowCount(0);

        for (Report report : allReports) {
            if (selectedFilter.equals("Tous") || report.getStatut().equals(selectedFilter)) {
                addReportToTable(report, model);
            }
        }
    }

    /**
     * Affiche le détail du signalement sélectionné
     */
    private void showDetail() {
        int selectedRow = view.getReportTable().getSelectedRow();

        if (selectedRow >= 0) {
            int idSignalement = (int) view.getTableModel().getValueAt(selectedRow, 0);

            // Trouver le signalement correspondant
            for (Report report : allReports) {
                if (report.getIdSignalement() == idSignalement) {
                    StringBuilder detail = new StringBuilder();
                    detail.append("TITRE : ").append(report.getTitre()).append("\n\n");
                    detail.append("DATE : ").append(report.getDateCreation()).append("\n");
                    detail.append("STATUT : ").append(report.getStatut()).append("\n");
                    detail.append("CONTACT : ").append(getContactName(report.getIdContact())).append("\n");
                    detail.append("LIEU : ").append(getLocationName(report.getIdLocation())).append("\n\n");
                    detail.append("CONTENU :\n").append(report.getContenu());

                    view.getDetailTextArea().setText(detail.toString());
                    view.getDetailTextArea().setCaretPosition(0);
                    break;
                }
            }
        }
    }

    /**
     * Sauvegarde les modifications de statut
     */
    private void saveChanges() {
        DefaultTableModel model = view.getTableModel();

        try {
            int updatedCount = 0;

            for (int row = 0; row < model.getRowCount(); row++) {
                int idSignalement = (int) model.getValueAt(row, 0);
                String newStatut = (String) model.getValueAt(row, 3);

                // Trouver le statut actuel
                for (Report report : allReports) {
                    if (report.getIdSignalement() == idSignalement) {
                        if (!report.getStatut().equals(newStatut)) {
                            // Mettre à jour en base
                            daoReport.updateStatus(newStatut, Integer.toString(idSignalement));
                            // Mettre à jour le cache local
                            report.setStatut(newStatut);
                            updatedCount++;
                        }
                        break;
                    }
                }
            }

            if (updatedCount > 0) {
                view.showMessage(updatedCount + " signalement(s) mis à jour avec succès !",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                view.showMessage("Aucune modification à enregistrer.",
                        "Information", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Erreur lors de la sauvegarde : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Retourne à la page principale
     */
    private void goBack() {
        view.getParentView().showView("ParkingManager");
    }
}
