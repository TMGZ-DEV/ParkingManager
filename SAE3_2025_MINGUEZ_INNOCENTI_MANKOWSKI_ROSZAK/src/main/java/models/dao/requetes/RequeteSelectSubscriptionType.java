package models.dao.requetes;

import java.sql.PreparedStatement;

import models.SubscriptionType;

public class RequeteSelectSubscriptionType extends Requete<SubscriptionType> {

    @Override
    public String requete() {
        return "SELECT IdTypeA, Label, Prix FROM typeabonnement";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        // Pas de paramètres pour sélectionner tous les types
    }

    @Override
    public void parametres(PreparedStatement prSt, SubscriptionType donne) {
        // Non utilisé
    }
}
