package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Contact;

public class ContactDao {

	
	public void createContact(Connection con, Contact contact) throws SQLException {
		String sqlQuery = "INSERT INTO Contact (FirstName, LastName, Tel, Mail, PasswordHash) "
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
}
