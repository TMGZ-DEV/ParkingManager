package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.SubscriptionType;

public class RequeteSelectSubscriptionTypeById extends Requete<SubscriptionType> {

    @Override
    public String requete() {
        return "SELECT IdTypeA, Label, Prix FROM typeabonnement WHERE IdTypeA = ?";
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
    public void parametres(PreparedStatement prSt, SubscriptionType donne) {
        // Non utilisé
    }
}
