package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Subscription;

public class RequeteUpdateSubscriptionStatus extends Requete<Subscription> {

    @Override
    public String requete() {
        return "UPDATE abonnement SET Statut = ? WHERE IdAbonnement = ?";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        try {
            // id[0] = nouveau statut, id[1] = idAbonnement
            prSt.setString(1, id[0]);
            prSt.setInt(2, Integer.parseInt(id[1]));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void parametres(PreparedStatement prSt, Subscription donne) {
        // Non utilisé via l'objet directement pour cette méthode spécifique
        try {
            prSt.setString(1, donne.getStatus());
            prSt.setInt(2, donne.getIdSubscription());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
