package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Transaction;

public class RequeteInsertTransaction extends Requete<Transaction>{

	@Override
	public String requete() {
		return "INSERT INTO Transaction (TypeTransaction, MontantCentimes, Reference, DateTransaction, IdCartePaiement) "
	    		+ "VALUES (?, ?, ?, ?, ?);";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Transaction donne) {
		try {
			prSt.setString(1, donne.getTypeTransaction());
			prSt.setInt(2, donne.getAmountCents());
			prSt.setString(3, donne.getRef());
			prSt.setString(4, donne.getDateTransaction().toString());
			prSt.setInt(5, donne.getIdPaymentCard());
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

}
