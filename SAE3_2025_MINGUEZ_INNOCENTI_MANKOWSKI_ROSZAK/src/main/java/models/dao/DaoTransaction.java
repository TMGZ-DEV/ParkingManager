package models.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import models.Transaction;
import models.dao.requetes.RequeteInsertTransaction;
import models.dao.requetes.RequeteSelectTransaction;
import models.dao.requetes.RequeteDeleteTransaction;

public class DaoTransaction extends DaoModele<Transaction>{

	
	@Override
	public void create(Transaction donnees) throws SQLException {
        try {
            update(new RequeteInsertTransaction(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion d'une transaction", e);
        }
	}

	@Override
	public void update(Transaction donnees) throws SQLException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void delete(Transaction donnees) throws SQLException {
		// vide
	}
	
	public void delete(String... id) throws SQLException {
        try {
            update(new RequeteDeleteTransaction(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion d'une transaction", e);
        }
	}

	@Override
	public Transaction findById(String... id) throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}
	
	public List<Transaction> findByIdContact(String... id) throws SQLException {
		return find(new RequeteSelectTransaction(), id);
	}

	@Override
	public List<Transaction> findAll() throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected Transaction creerInstance(ResultSet curseur) throws SQLException {

		int idTransaction = curseur.getInt("IdTransaction");
		String typeTransaction = curseur.getString("TypeTransaction");
		int amountCents = curseur.getInt("MontantCentimes");
		String ref = curseur.getString("Reference");
		Date dateTransaction = new Date(curseur.getTimestamp("DateTransaction").getTime());
		int idPaymentCard = curseur.getInt("IdCartePaiement");
		
		return new Transaction(idTransaction, typeTransaction, amountCents, ref,
				dateTransaction, idPaymentCard);
	}
}
