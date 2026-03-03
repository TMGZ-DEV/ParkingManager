package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

import models.Report;

/**
 * Requête d'insertion d'un signalement dans la base de données.
 */
public class RequeteInsertReport extends Requete<Report> {

    @Override
    public String requete() {
        return "INSERT INTO signalement (Titre, Contenu, DateCréation, Statut, IdContact, Localisation)"
                + " VALUES (?, ?, NOW(), ?, ?, ?);";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        // Non utilisé pour l'insertion
    }

    @Override
    public void parametres(PreparedStatement prSt, Report donne) {
        try {
            prSt.setString(1, donne.getTitre());
            prSt.setString(2, donne.getContenu());
            prSt.setString(3, donne.getStatut());
            prSt.setInt(4, donne.getIdContact());

            // Localisation peut être null
            if (donne.getIdLocation() != null) {
                prSt.setInt(5, donne.getIdLocation());
            } else {
                prSt.setNull(5, Types.INTEGER);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
