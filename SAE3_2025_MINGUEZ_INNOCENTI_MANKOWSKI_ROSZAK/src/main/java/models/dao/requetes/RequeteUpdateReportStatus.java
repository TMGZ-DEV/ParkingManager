package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Report;

/**
 * Requête pour mettre à jour le statut d'un signalement.
 */
public class RequeteUpdateReportStatus extends Requete<Report> {

    @Override
    public String requete() {
        return "UPDATE signalement SET Statut = ? WHERE IdSignalement = ?";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        try {
            prSt.setString(1, id[0]); // Nouveau statut
            prSt.setInt(2, Integer.parseInt(id[1])); // ID du signalement
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void parametres(PreparedStatement prSt, Report donne) {
        try {
            prSt.setString(1, donne.getStatut());
            prSt.setInt(2, donne.getIdSignalement());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
