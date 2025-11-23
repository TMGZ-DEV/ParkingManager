package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import models.Transaction;

public class TransactionDao {

	
	public void insertTransaction(Connection con, Transaction transaction) throws SQLException {
	    String sqlQuery = "INSERT INTO Transaction (TypeTransaction, MontantCentimes, Reference, DateTransaction, IdCartePaiement) "
	    		+ "VALUES (?, ?, ?, ?, ?);";
	    
	    try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
            ps.setString(1, transaction.getTypeTransaction());
	    	ps.setInt(2, transaction.getAmountCents());
	        ps.setString(3, transaction.getRef());
	        Timestamp ts = new Timestamp(transaction.getDateTransaction().getTime());
	        ps.setTimestamp(4, ts);
	        ps.setInt(5, transaction.getPaymentCard().getIdPaymendCard());
	        ps.executeUpdate();

	    }
	    
	}
}
