package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Subscription;

public class RequeteSelectSubscriptionByIdContact extends Requete<Subscription> {

    @Override
    public String requete() {
        return "SELECT a.IdAbonnement, a.DateDebut, a.DateFin, a.IdTypeA, a.IdContact, a.Statut, " +
                "t.Label, t.Prix " +
                "FROM abonnement a " +
                "JOIN typeabonnement t ON a.IdTypeA = t.IdTypeA " +
                "WHERE a.IdContact = ? " +
                "ORDER BY a.DateDebut DESC";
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
        // Non utilisé
    }
}
