package services;

import java.sql.SQLException;

import models.Contact;

public class ConnectionService {

	public ConnectionService() {}
	
	public static boolean loginIsOk(SQLService serviceSQL, String user, String pwd) throws SQLException {
		
		for (Contact c : serviceSQL.selectContacts()) {
			if (c.getMail().equals(user)){
				return PasswordService.verify(pwd, c.getPasswordHash());
			}
		}
		return false;
	}
	
	public static boolean registerNotExist(SQLService serviceSQL, String user) throws SQLException {
		for (Contact c : serviceSQL.selectContacts()) {
			if (user.equals(c.getMail())) {
				return false;
			}
		}
		return true;
	}
}
