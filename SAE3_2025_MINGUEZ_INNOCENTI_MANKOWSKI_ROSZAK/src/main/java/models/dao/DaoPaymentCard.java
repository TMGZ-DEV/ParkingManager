package models.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import models.PaymentCard;
import models.dao.requetes.RequeteInsertPaymentCard;
import models.dao.requetes.RequeteUpdatePaymentCard;
import models.dao.requetes.RequeteDeletePaymentCard;
import models.dao.requetes.RequeteSelectPaymentCardByIdContact;
import models.dao.requetes.RequeteSelectPaymentCardById;

public class DaoPaymentCard extends DaoModele<PaymentCard>{

	
	@Override
	public void create(PaymentCard donnees) throws SQLException {
        try {
            update(new RequeteInsertPaymentCard(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion d'une carte de paiement", e);
        }
	}

	@Override
	public void update(PaymentCard donnees) throws SQLException {
		// TODO Auto-generated method stub
		
	}
	
	public void update(String... id) throws SQLException {
        try {
            update(new RequeteUpdatePaymentCard(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'update d'une carte de paiement", e);
        }
	}

	@Override
	public void delete(PaymentCard donnees) throws SQLException {
		// TODO Auto-generated method stub
		
	}
	
	public void delete(String... id) throws SQLException {
        try {
        	DaoTransaction daoTransaction = new DaoTransaction();
        	daoTransaction.delete(id);
        	
            update(new RequeteDeletePaymentCard(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du véhicule", e);
        }
		
	}

	@Override
	public PaymentCard findById(String... id) throws SQLException {
		return findById(new RequeteSelectPaymentCardById(), id);
	}
	
	public List<PaymentCard> findByIdContact(String... id) throws SQLException {
		return find(new RequeteSelectPaymentCardByIdContact(), id);
	}

	@Override
	public List<PaymentCard> findAll() throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected PaymentCard creerInstance(ResultSet curseur) throws SQLException {
		
		int idPaymentCard = curseur.getInt("IdCartePaiement");
		String brandCard = curseur.getString("Marque");
		String last4 = curseur.getString("QuatreDerniers");
		int expMonth = curseur.getInt("MoisExpiration");
		int expYear = curseur.getInt("AnneeExpiration");
		String holderName = curseur.getString("NomProprietaire");
		String token = curseur.getString("token");
		String status = curseur.getString("Statut");
		int idContact = curseur.getInt("IdContact");
		
		return new PaymentCard(idPaymentCard, brandCard, last4, expMonth, expYear,
				holderName, token, status, idContact);
	}
}
