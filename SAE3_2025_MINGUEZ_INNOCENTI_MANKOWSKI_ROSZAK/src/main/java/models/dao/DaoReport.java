package models.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import models.Report;
import models.dao.requetes.RequeteInsertReport;
import models.dao.requetes.RequeteSelectReport;
import models.dao.requetes.RequeteSelectReportById;
import models.dao.requetes.RequeteUpdateReportStatus;

/**
 * DAO pour la gestion des signalements en base de données.
 */
public class DaoReport extends DaoModele<Report> {

    @Override
    public void create(Report donnees) throws SQLException {
        try {
            update(new RequeteInsertReport(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion du signalement", e);
        }
    }

    @Override
    public void update(Report donnees) throws SQLException {
        try {
            update(new RequeteUpdateReportStatus(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du signalement", e);
        }
    }

    /**
     * Met à jour le statut d'un signalement
     * 
     * @param newStatus     Le nouveau statut ("En attente", "En cours", "Résolu")
     * @param idSignalement L'identifiant du signalement
     * @throws SQLException
     */
    public void updateStatus(String... id) throws SQLException {
        try {
            update(new RequeteUpdateReportStatus(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du statut", e);
        }
    }

    @Override
    public void delete(Report donnees) throws SQLException {
        // TODO: Implémenter si nécessaire
    }

    @Override
    public Report findById(String... id) throws SQLException {
        return findById(new RequeteSelectReportById(), id);
    }

    @Override
    public List<Report> findAll() throws SQLException {
        return find(new RequeteSelectReport());
    }

    @Override
    protected Report creerInstance(ResultSet curseur) throws SQLException {
        int idSignalement = curseur.getInt("IdSignalement");
        String titre = curseur.getString("Titre");
        String contenu = curseur.getString("Contenu");
        String dateCreation = curseur.getString("DateCréation");
        String statut = curseur.getString("Statut");
        int idContact = curseur.getInt("IdContact");

        // Récupérer Localisation (peut être null)
        Integer idLocation = curseur.getInt("Localisation");
        if (curseur.wasNull()) {
            idLocation = null;
        }

        return new Report(idSignalement, titre, contenu, dateCreation, statut, idContact, idLocation);
    }
}
