package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.PaymentCard;

public class PaymentCardDao {

	
	public void createPaymentCard(Connection con, PaymentCard card, int idContact) throws SQLException {
		String sqlQuery =
		        "INSERT INTO dbo.PaymentCardMethod " +
		        "(IdContact, Brand, Last4, ExpMonth, ExpYear, HolderName, Token, Status) " +
		        "VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE')";
		
        try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
        	ps.setInt(1, idContact);
            ps.setString(3, card.getBrandCard());
            ps.setString(4, card.getLast4());
            ps.setInt(5, card.getExpMonth());
            ps.setInt(6, card.getExpYear());
            ps.setString(7, card.getHolderName());
            ps.setString(8, card.getToken());
            ps.setString(9, card.getStatus());
            ps.executeUpdate();
        }
	}
}
