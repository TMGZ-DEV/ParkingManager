package models.dao.requetes;

import java.sql.PreparedStatement;

import models.Location;

/**
 * Requête pour récupérer tous les lieux de la base de données.
 */
public class RequeteSelectAllLocation extends Requete<Location> {

    @Override
    public String requete() {
        return "SELECT IdLieu, Label, Adresse, Ville, CodePostal, Hauteur, TypeStationnement, Longitude, Latitude, NbPlace, TypeParking FROM lieu";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        // Pas de paramètres nécessaires
    }

    @Override
    public void parametres(PreparedStatement prSt, Location donne) {
        // Pas de paramètres nécessaires
    }
}
