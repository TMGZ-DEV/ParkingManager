package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.PaymentCard;
import services.SQLService;

public class PaymentCardDao {

	
	public void createPaymentCard(Connection con, PaymentCard card, int idContact) throws SQLException {
		String sqlQuery =
		        "INSERT INTO CartePaiement " +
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
            "UPDATE CartePaiement " +
            "SET MoisExpiration = ?, AnneeExpiration = ?, Status = ? " +
            "WHERE IdCartePaiement = ?";

        try (PreparedStatement ps = cn.prepareStatement(sqlQuery)) {
            ps.setInt(1, expMonth);
            ps.setInt(2, expYear);
            ps.setString(3, status);
            ps.setInt(4, idPaymentMethod);
            return ps.executeUpdate();
        }
    }
	
	public int deletePaymentCard(Connection cn, int idPaymentMethod) throws SQLException {
        final String sqlQuery = "DELETE FROM CartePaiement WHERE IdCartePaiement = ?";
        try (PreparedStatement ps = cn.prepareStatement(sqlQuery)) {
            ps.setInt(1, idPaymentMethod);
            return ps.executeUpdate();
        }
    }

	public List<PaymentCard> selectPaymentCardsByContactId(Connection con, SQLService serviceSQL, int idContact) throws SQLException {
		String sqlQuery =
	            "SELECT IdCartePaiement, Marque, QuatreDerniers, MoisExpiration, AnneeExpiration, NomProprietaire, Token, Status, IdContact " +
	            "FROM CartePaiement " +
	            "WHERE IdContact = ?;";
		
		List<PaymentCard> cards = new ArrayList<>();

		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setInt(1, idContact);
			
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {

					PaymentCard card = new PaymentCard(rs.getInt("IdCartePaiement"),
							rs.getString("Marque"),
							rs.getString("QuatreDerniers"),
							rs.getInt("MoisExpiration"),
							rs.getInt("AnneeExpiration"),
							rs.getString("NomProprietaire"),
							rs.getString("Token"),
							rs.getString("Status"),
							serviceSQL.selectContactById(idContact));
					
					cards.add(card);
	            }
			}
	    }
		return cards;
	}

	public PaymentCard selectPaymentCardById(Connection con, SQLService serviceSQL, int idPaymentCard) throws SQLException {
		String sqlQuery =
	            "SELECT IdCartePaiement, Marque, QuatreDerniers, MoisExpiration, AnneeExpiration, NomProprietaire, Token, Status, IdContact " +
	            "FROM CartePaiement " +
	            "WHERE IdCartePaiement = ?;";
		
		PaymentCard card = null;

		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setInt(1, idPaymentCard);
			
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {

					card = new PaymentCard(rs.getInt("IdCartePaiement"),
							rs.getString("Marque"),
							rs.getString("QuatreDerniers"),
							rs.getInt("MoisExpiration"),
							rs.getInt("AnneeExpiration"),
							rs.getString("NomProprietaire"),
							rs.getString("Token"),
							rs.getString("Status"),
							serviceSQL.selectContactById(rs.getInt("IdContact")));
	            }
			}
	    }
		return card;
	}
}
