package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.Contact;

public class ContactDao {

	
	public void createContact(Connection con, Contact contact) throws SQLException {
		String sqlQuery = "INSERT INTO Contact (Prénom, Nom, Téléphone, Mail, MDPHash) "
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
	
	public List<Contact> selectContacts(Connection con) throws SQLException{
		List<Contact> contacts = new ArrayList<>();
		ResultSet resQuery = null;

		Statement statement = con.createStatement();

        String sqlQuery = "SELECT IdContact, Prénom, Nom, Téléphone, Mail, MDPHash, Adresse, CodePostal, Ville, Pays FROM CONTACT";
    	
        resQuery = statement.executeQuery(sqlQuery);
        	
        while (resQuery.next()) {
        	Contact contact = new Contact(resQuery.getInt(1),
        			resQuery.getString(2),
        			resQuery.getString(3),
        			resQuery.getString(4),
        			resQuery.getString(5),
        			resQuery.getString(6),
        			resQuery.getString(7),
        			resQuery.getString(8),
        			resQuery.getString(9),
        			resQuery.getString(10));
        	contacts.add(contact);
        }
        return contacts;
        
	}
	
	public Contact selectContactByMail(Connection con, String mail) throws SQLException {
		Contact contact = null;
		String sqlQuery = "SELECT IdContact, Prénom, Nom, Téléphone, Mail, MDPHash, Adresse, CodePostal, Ville, Pays FROM CONTACT WHERE Mail = ?;"; 
		
		
		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setString(1, mail);
			
			try (ResultSet resQuery = ps.executeQuery()){
				while (resQuery.next()) {
					contact = new Contact(resQuery.getInt(1),
			    			resQuery.getString(2),
			    			resQuery.getString(3),
			    			resQuery.getString(4),
			    			resQuery.getString(5),
			    			resQuery.getString(6),
			    			resQuery.getString(7),
			    			resQuery.getString(8),
			    			resQuery.getString(9),
			    			resQuery.getString(10));
				}
			}
			
		}
			
		return contact;
	}
	
    public void updateContact(Connection con, Contact contact) throws SQLException {
    	if (contact == null) {
    		throw new IllegalArgumentException("Le contact est inexistant !");
    	}
    	
    	String sqlQuery = "UPDATE Contact SET"
    			+ " Prénom = ?,"
    			+ " Nom = ?,"
    			+ " Téléphone = ?,"
    			+ " Mail = ?,"
    			+ " MDPHash = ?,"
    			+ " Adresse = ?,"
    			+ " CodePostal = ?,"
    			+ " Ville = ?,"
    			+ " Pays = ?"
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

        String sqlQuery = "UPDATE Contact SET MDPHash = ? WHERE Mail = ?";
        
        try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
            ps.setString(1, newHash);
            ps.setString(2, mail);
            ps.executeUpdate();
        }
    }
    
    public Contact selectContactById(Connection con, int idContact) throws SQLException {
		Contact contact = null;
		String sqlQuery = "SELECT IdContact, Prénom, Nom, Téléphone, Mail, MDPHash, Adresse, CodePostal, Ville, Pays FROM CONTACT WHERE IdContact = ?;"; 
		
		
		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setInt(1, idContact);
			
			try (ResultSet resQuery = ps.executeQuery()){
				while (resQuery.next()) {
					contact = new Contact(resQuery.getInt(1),
			    			resQuery.getString(2),
			    			resQuery.getString(3),
			    			resQuery.getString(4),
			    			resQuery.getString(5),
			    			resQuery.getString(6),
			    			resQuery.getString(7),
			    			resQuery.getString(8),
			    			resQuery.getString(9),
			    			resQuery.getString(10));
				}
			}
			
		}
			
		return contact;
	}

}
