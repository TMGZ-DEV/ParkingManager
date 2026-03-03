package models.dao.requetes;

import java.sql.PreparedStatement;

import models.Report;

/**
 * Requête pour récupérer tous les signalements.
 */
public class RequeteSelectReport extends Requete<Report> {

    @Override
    public String requete() {
        return "SELECT IdSignalement, Titre, Contenu, DateCréation, Statut, IdContact, Localisation FROM signalement ORDER BY DateCréation DESC";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        // Pas de paramètres
    }

    @Override
    public void parametres(PreparedStatement prSt, Report donne) {
        // Pas de paramètres
    }
}
