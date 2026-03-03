package models.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import models.SubscriptionType;
import models.dao.requetes.RequeteSelectSubscriptionType;
import models.dao.requetes.RequeteSelectSubscriptionTypeById;

/**
 * DAO pour la gestion des types d'abonnement.
 */
public class DaoSubscriptionType extends DaoModele<SubscriptionType> {

    @Override
    public void create(SubscriptionType donnees) throws SQLException {
        // Non implémenté - les types sont créés en base manuellement
        throw new UnsupportedOperationException("Les types d'abonnement sont gérés en base de données directement.");
    }

    @Override
    public void update(SubscriptionType donnees) throws SQLException {
        // Non implémenté - les types sont modifiés en base manuellement
        throw new UnsupportedOperationException("Les types d'abonnement sont gérés en base de données directement.");
    }

    @Override
    public void delete(SubscriptionType donnees) throws SQLException {
        // Non implémenté - les types sont supprimés en base manuellement
        throw new UnsupportedOperationException("Les types d'abonnement sont gérés en base de données directement.");
    }

    @Override
    public SubscriptionType findById(String... id) throws SQLException {
        return findById(new RequeteSelectSubscriptionTypeById(), id);
    }

    @Override
    public List<SubscriptionType> findAll() throws SQLException {
        return find(new RequeteSelectSubscriptionType());
    }

    @Override
    protected SubscriptionType creerInstance(ResultSet curseur) throws SQLException {
        int idTypeA = curseur.getInt("IdTypeA");
        String label = curseur.getString("Label");
        double prix = curseur.getDouble("Prix");

        return new SubscriptionType(idTypeA, label, prix);
    }
}
