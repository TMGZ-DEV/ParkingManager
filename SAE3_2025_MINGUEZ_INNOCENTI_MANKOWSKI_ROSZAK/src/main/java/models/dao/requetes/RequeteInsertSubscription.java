package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Subscription;

public class RequeteInsertSubscription extends Requete<Subscription> {

    @Override
    public String requete() {
        return "INSERT INTO abonnement (DateDebut, DateFin, IdTypeA, IdContact, Statut) VALUES (?, ?, ?, ?, ?)";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        // Non utilisé pour l'insertion
    }

    @Override
    public void parametres(PreparedStatement prSt, Subscription donne) {
        try {
            prSt.setDate(1, donne.getStartDate());
            prSt.setDate(2, donne.getEndDate());
            prSt.setInt(3, donne.getSubscriptionType().getIdSType());
            prSt.setInt(4, donne.getIdContact());
            String status = donne.getStatus();
            prSt.setString(5, (status != null && !status.isEmpty()) ? status : "Actif");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
