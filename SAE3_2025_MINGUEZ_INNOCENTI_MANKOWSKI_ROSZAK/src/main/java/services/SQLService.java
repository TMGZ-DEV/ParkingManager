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

public class SQLService {
	
	private static final String _serverName = "sae-parking.database.windows.net:1433;";
	private static final String _database = "SAE-Parking;";
	private static final String _user = "tmzDev;";
	private static final String _pwd = "n.8LeJygbjaZNBZQhVtr;";
	
	
	private static String _connectionURL = "jdbc:sqlserver://" + _serverName + 
			"database=" + _database +
			"user=" + _user + 
			"password=" + _pwd + 
			"encrypt=true;" +
			"trustServerCertificate=false;"+
			"loginTimeout=30;";
	
	private SQLService() {}
	
	public static String getConnection() {
		return _connectionURL;
	}
	
	
	public static List<Contact> getContacts(){
		List<Contact> contacts = new ArrayList<>();
		ResultSet resQuery = null;
		
        try (Connection connection = DriverManager.getConnection(SQLService.getConnection());
        		Statement statement = connection.createStatement();) {
        	String sqlQuery = "SELECT IdContact, FirstName, LastName, Phone, Mail, PasswordHash FROM CONTACT";
        	
        	resQuery = statement.executeQuery(sqlQuery);
        	
        	while (resQuery.next()) {
        		Contact contact = new Contact(resQuery.getInt(1),
        				resQuery.getString(2),
        				resQuery.getString(3),
        				resQuery.getString(4),
        				resQuery.getString(5),
        				resQuery.getString(6));
        		contacts.add(contact);
        	}
        	connection.close();
        }
        catch (SQLException e) {
            e.printStackTrace();
        }
        
        return contacts;
        
	}
	
	
	public static void insertContact(Contact contact) {
		try (Connection con = DriverManager.getConnection(SQLService.getConnection())) {
			
            ContactDao dao = new ContactDao();
            dao.createContact(con, contact);
            
            con.close();
            System.out.println("Contact créé avec succès !");
        } catch (Exception e) {
            e.printStackTrace();
        }
	}
	
	public static List<String> getTablesNames(){
		List<String> tables = new ArrayList<>();
		ResultSet resQuery = null;
		
		try (Connection connection = DriverManager.getConnection(SQLService.getConnection());
        		Statement statement = connection.createStatement();) {
			
			String sqlQuery = "SELECT name FROM sys.tables ORDER BY name";
			resQuery = statement.executeQuery(sqlQuery);
			
			while (resQuery.next()) {
				tables.add(resQuery.getString(1));
			}
			
			connection.close();
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return tables;
	}
	


	
	
}
