package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.PaymentCard;

public class RequeteSelectPaymentCardByIdContact extends Requete<PaymentCard> {

	@Override
	public String requete() {
		return "SELECT IdCartePaiement, Marque, QuatreDerniers, MoisExpiration, AnneeExpiration, NomProprietaire, Token, Statut, IdContact " +
	            "FROM CartePaiement " +
	            "WHERE IdContact = ?;";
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
	public void parametres(PreparedStatement prSt, PaymentCard donne) {
		// TODO Auto-generated method stub
		
	}

}
