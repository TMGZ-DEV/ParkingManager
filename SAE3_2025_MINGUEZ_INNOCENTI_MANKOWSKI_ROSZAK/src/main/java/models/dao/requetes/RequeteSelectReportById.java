package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Report;

/**
 * Requête pour récupérer un signalement par son ID.
 */
public class RequeteSelectReportById extends Requete<Report> {

    @Override
    public String requete() {
        return "SELECT IdSignalement, Titre, Contenu, DateCréation, Statut, IdContact, Localisation FROM signalement WHERE IdSignalement = ?";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        try {
            prSt.setInt(1, Integer.parseInt(id[0]));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void parametres(PreparedStatement prSt, Report donne) {
        try {
            prSt.setInt(1, donne.getIdSignalement());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
