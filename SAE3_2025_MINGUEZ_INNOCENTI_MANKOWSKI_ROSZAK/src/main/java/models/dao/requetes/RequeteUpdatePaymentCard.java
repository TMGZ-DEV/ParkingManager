package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.PaymentCard;

public class RequeteUpdatePaymentCard extends Requete<PaymentCard>{

	@Override
	public String requete() {
		return "UPDATE cartepaiement " +
	            "SET MoisExpiration = ?, AnneeExpiration = ?, Statut = ? " +
	            "WHERE IdCartePaiement = ?";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[0]);
			prSt.setString(2, id[1]);
			prSt.setString(3, id[2]);
			prSt.setString(4, id[3]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, PaymentCard donne) {
		// TODO Auto-generated method stub
		
	}

}
