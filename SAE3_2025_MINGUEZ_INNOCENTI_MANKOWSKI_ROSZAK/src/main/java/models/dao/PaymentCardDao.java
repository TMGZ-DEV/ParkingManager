package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.PaymentCard;

public class PaymentCardDao {

	
	public void createPaymentCard(Connection con, PaymentCard card, int idContact) throws SQLException {
		String sqlQuery =
		        "INSERT INTO MethodeCartePaiement " +
		        "(Marque, QuatreDerniers, MoisExpiration, AnneeExpiration, NomProprietaire, Token, Status, IdContact) " +
		        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
		
        try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
            ps.setString(1, card.getBrandCard());
            ps.setString(2, card.getLast4());
            ps.setInt(3, card.getExpMonth());
            ps.setInt(4, card.getExpYear());
            ps.setString(5, card.getHolderName());
            ps.setString(6, card.getToken());
            ps.setString(7, card.getStatus());
            ps.setInt(8, idContact);
            ps.executeUpdate();
        }
	}
	
	public int updatePaymentCard(Connection cn, int idPaymentMethod, int expMonth, int expYear, String status) throws SQLException {
        final String sqlQuery =
            "UPDATE MethodeCartePaiement " +
            "SET MoisExpiration = ?, AnneeExpiration = ?, Status = ? " +
            "WHERE IdMethodeCP = ?";

        try (PreparedStatement ps = cn.prepareStatement(sqlQuery)) {
            ps.setInt(1, expMonth);
            ps.setInt(2, expYear);
            ps.setString(3, status);
            ps.setInt(4, idPaymentMethod);
            return ps.executeUpdate();
        }
    }
	
	public int deletePaymentCard(Connection cn, int idPaymentMethod) throws SQLException {
        final String sqlQuery = "DELETE FROM MethodeCartePaiement WHERE IdMethodeCP = ?";
        try (PreparedStatement ps = cn.prepareStatement(sqlQuery)) {
            ps.setInt(1, idPaymentMethod);
            return ps.executeUpdate();
        }
    }
}
