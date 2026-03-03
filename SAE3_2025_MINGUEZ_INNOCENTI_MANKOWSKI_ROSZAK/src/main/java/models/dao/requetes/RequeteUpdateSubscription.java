package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Subscription;

public class RequeteUpdateSubscription extends Requete<Subscription> {

    @Override
    public String requete() {
        return "UPDATE abonnement SET DateFin = ? WHERE IdAbonnement = ?";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        try {
            // id[0] = nouvelle date de fin, id[1] = idAbonnement
            prSt.setString(1, id[0]);
            prSt.setInt(2, Integer.parseInt(id[1]));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void parametres(PreparedStatement prSt, Subscription donne) {
        try {
            prSt.setDate(1, donne.getEndDate());
            prSt.setInt(2, donne.getIdSubscription());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
