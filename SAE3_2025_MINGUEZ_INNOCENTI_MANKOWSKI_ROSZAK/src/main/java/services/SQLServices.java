package services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.Contact;
import models.dao.ContactDao;

public class SQLServices {

	private String _serverName = "sae-parking.database.windows.net:1433;";
	private String _database = "SAE-Parking;";
	private String _user = "tmzDev;";
	private String _pwd = "n.8LeJygbjaZNBZQhVtr;";
	
	
	private String _connectionURL = "jdbc:sqlserver://" + _serverName + 
			"database=" + _database +
			"user=" + _user + 
			"password=" + _pwd + 
			"encrypt=true;" +
			"trustServerCertificate=false;"+
			"loginTimeout=30;";
	
	public String getConnection() {
		return this._connectionURL;
	}
	
	
	public List<Contact> getContacts(){
		List<Contact> contacts = new ArrayList<>();
		ResultSet resQuery = null;
		
        try (Connection connection = DriverManager.getConnection(this.getConnection());
        		Statement statement = connection.createStatement();) {
        	String sqlQuery = "SELECT FirstName, LastName, Tel, Mail, PasswordHash FROM CONTACT";
        	
        	resQuery = statement.executeQuery(sqlQuery);
        	
        	while (resQuery.next()) {
        		Contact contact = new Contact(resQuery.getString(1),
        				resQuery.getString(2),
        				resQuery.getString(3),
        				resQuery.getString(4),
        				resQuery.getString(5));
        		contacts.add(contact);
        	}
        	connection.close();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        
        return contacts;
        
	}
	
	
	public void insertContact(Contact contact) {
		try (Connection con = DriverManager.getConnection(this.getConnection())) {
			
            ContactDao dao = new ContactDao();
            dao.createContact(con, contact);
            
            con.close();
            System.out.println("Contact créé avec succès !");
        } catch (Exception e) {
            e.printStackTrace();
        }
	}
	
	public boolean loginIsOk(String user, String pwd) {
		
		for (Contact c : this.getContacts()) {
			if (user == c.getFirstName() && PasswordService.verify(pwd, c.getPasswordHash())) {
				return true;
			}
		}
		return false;
	}
	
}
