package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Subscription;

public class RequeteDeleteSubscription extends Requete<Subscription> {

    @Override
    public String requete() {
        return "DELETE FROM abonnement WHERE IdAbonnement = ?";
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
    public void parametres(PreparedStatement prSt, Subscription donne) {
        try {
            prSt.setInt(1, donne.getIdSubscription());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
