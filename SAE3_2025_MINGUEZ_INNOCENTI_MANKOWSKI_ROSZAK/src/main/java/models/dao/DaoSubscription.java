package models.dao;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import models.Subscription;
import models.SubscriptionType;
import models.dao.requetes.RequeteInsertSubscription;
import models.dao.requetes.RequeteSelectActiveSubscriptionByIdContact;
import models.dao.requetes.RequeteSelectSubscriptionByIdContact;
import models.dao.requetes.RequeteUpdateSubscription;
import models.dao.requetes.RequeteUpdateSubscriptionStatus;
import models.dao.requetes.RequeteDeleteSubscription;

/**
 * DAO pour la gestion des abonnements résidentiels.
 */
public class DaoSubscription extends DaoModele<Subscription> {

    @Override
    public void create(Subscription donnees) throws SQLException {
        try {
            update(new RequeteInsertSubscription(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la création de l'abonnement", e);
        }
    }

    @Override
    public void update(Subscription donnees) throws SQLException {
        try {
            update(new RequeteUpdateSubscription(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour de l'abonnement", e);
        }
    }

    /**
     * Met à jour la date de fin d'un abonnement
     * 
     * @param newEndDate     nouvelle date de fin
     * @param idSubscription ID de l'abonnement
     */
    public void updateEndDate(String... id) throws SQLException {
        try {
            update(new RequeteUpdateSubscription(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour de l'abonnement", e);
        }
    }

    /**
     * Met à jour le statut d'un abonnement
     * 
     * @param status         nouveau statut
     * @param idSubscription ID de l'abonnement
     */
    public void updateStatus(String status, String idSubscription) throws SQLException {
        try {
            update(new RequeteUpdateSubscriptionStatus(), status, idSubscription);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du statut de l'abonnement", e);
        }
    }

    @Override
    public void delete(Subscription donnees) throws SQLException {
        try {
            update(new RequeteDeleteSubscription(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de l'abonnement", e);
        }
    }

    /**
     * Supprime un abonnement par son ID
     * 
     * @param id ID de l'abonnement à supprimer
     */
    public void delete(String... id) throws SQLException {
        try {
            update(new RequeteDeleteSubscription(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de l'abonnement", e);
        }
    }

    @Override
    public Subscription findById(String... id) throws SQLException {
        // Non implémenté pour l'instant
        return null;
    }

    @Override
    public List<Subscription> findAll() throws SQLException {
        // Non implémenté - on récupère toujours par contact
        return null;
    }

    /**
     * Récupère tous les abonnements d'un contact
     * 
     * @param idContact ID du contact
     * @return Liste des abonnements du contact
     */
    public List<Subscription> findByIdContact(String... id) throws SQLException {
        return find(new RequeteSelectSubscriptionByIdContact(), id);
    }

    /**
     * Récupère l'abonnement actif (valide) d'un contact
     * 
     * @param idContact ID du contact
     * @return L'abonnement actif ou null s'il n'y en a pas
     */
    public Subscription findActiveByIdContact(String... idContact) throws SQLException {
        return findById(new RequeteSelectActiveSubscriptionByIdContact(), idContact);
    }

    @Override
    protected Subscription creerInstance(ResultSet curseur) throws SQLException {
        int idAbonnement = curseur.getInt("IdAbonnement");
        Date dateDebut = curseur.getDate("DateDebut");
        Date dateFin = curseur.getDate("DateFin");
        int idTypeA = curseur.getInt("IdTypeA");
        int idContact = curseur.getInt("IdContact");
        String status = curseur.getString("Statut");

        String label = curseur.getString("Label");
        double prix = curseur.getDouble("Prix");

        SubscriptionType subscriptionType = new SubscriptionType(idTypeA, label, prix);

        return new Subscription(idAbonnement, dateDebut, dateFin, subscriptionType, idContact, status, null);
    }
}
