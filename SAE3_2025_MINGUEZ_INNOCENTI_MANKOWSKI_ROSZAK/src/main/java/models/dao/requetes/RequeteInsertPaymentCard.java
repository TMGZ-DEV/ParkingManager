package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.PaymentCard;

public class RequeteInsertPaymentCard extends Requete<PaymentCard>{

	@Override
	public String requete() {
		return "INSERT INTO CartePaiement " +
		        "(Marque, QuatreDerniers, MoisExpiration, AnneeExpiration, NomProprietaire, Token, Statut, IdContact) " +
		        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		// vide
	}

	@Override
	public void parametres(PreparedStatement prSt, PaymentCard donne) {
		try {
			prSt.setString(1, donne.getBrandCard());
			prSt.setString(2, donne.getLast4());
			prSt.setInt(3, donne.getExpMonth());
			prSt.setInt(4, donne.getExpYear());
			prSt.setString(5, donne.getHolderName());
			prSt.setString(6, donne.getToken());
			prSt.setString(7, donne.getStatus());
			prSt.setInt(8, donne.getIdContact());
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

}
