package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Transaction;

public class RequeteSelectTransaction extends Requete<Transaction>{

	@Override
	public String requete() {
		return "SELECT t.IdTransaction, t.TypeTransaction, t.MontantCentimes, t.Reference, t.DateTransaction, t.IdCartePaiement " +
                "FROM transaction t " +
                "JOIN cartepaiement pm ON pm.IdCartePaiement = t.IdCartePaiement " +
                "WHERE pm.IdContact = ? " +
                "ORDER BY t.DateTransaction DESC";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[0]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void parametres(PreparedStatement prSt, Transaction donne) {
		// TODO Auto-generated method stub
		
	}

}
