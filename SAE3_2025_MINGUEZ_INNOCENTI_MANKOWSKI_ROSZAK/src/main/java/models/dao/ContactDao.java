package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Contact;

public class ContactDao {

	
	public void createContact(Connection con, Contact contact) throws SQLException {
		String sqlQuery = "INSERT INTO Contact (FirstName, LastName, Phone, Mail, PasswordHash) "
				+ "	VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
            ps.setString(1, contact.getFirstName());
            ps.setString(2, contact.getLastName());
            ps.setString(3, contact.getPhone());
            ps.setString(4, contact.getMail());
            ps.setString(5, contact.getPasswordHash());
            ps.executeUpdate();
        }
        
	}
	
    public void updateContact(Connection con, Contact contact) throws SQLException {
    	if (contact == null) {
    		throw new IllegalArgumentException("Le contact est inexistant !");
    	}
    	
    	String sqlQuery = "UPDATE Contact SET"
    			+ " FirstName = ?,"
    			+ " LastName = ?,"
    			+ " Phone = ?,"
    			+ " Mail = ?,"
    			+ " PasswordHash = ?,"
    			+ " Adress = ?,"
    			+ " PostalCode = ?,"
    			+ " City = ?,"
    			+ " Country = ?"
    			+ " WHERE Mail = ?";
    	
        try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
            ps.setString(1, contact.getFirstName());
            ps.setString(2, contact.getLastName());
            ps.setString(3, contact.getPhone());
            ps.setString(4, contact.getMail());
            ps.setString(5, contact.getPasswordHash());
            ps.setString(6, contact.getAdress());
            ps.setString(7, contact.getPostalCode());
            ps.setString(8, contact.getCity());
            ps.setString(9, contact.getCountry());
            ps.setString(10, contact.getMail());
            ps.executeUpdate();
        }
    }
    
    public void updatePasswordByMail(Connection con, String mail, String newHash) throws SQLException {
        if (mail == null) {
            throw new IllegalArgumentException("Le mail ne peut pas être vide !");
        }

        String sqlQuery = "UPDATE Contact SET PasswordHash = ? WHERE Mail = ?";
        
        try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
            ps.setString(1, newHash);
            ps.setString(2, mail);
            ps.executeUpdate();
        }
    }

}
