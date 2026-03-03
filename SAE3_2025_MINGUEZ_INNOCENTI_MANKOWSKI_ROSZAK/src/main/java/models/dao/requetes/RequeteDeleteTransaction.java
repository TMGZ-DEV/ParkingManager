package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Transaction;

public class RequeteDeleteTransaction extends Requete<Transaction> {

	@Override
	public String requete() {
		return "DELETE FROM transaction WHERE IdCartePaiement = ? ;";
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
