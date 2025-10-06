package services;

import java.sql.SQLException;

import models.Contact;

public class ConnectionService {

	public ConnectionService() {}
	
	public static boolean loginIsOk(SQLService serviceSQL, String user, String pwd) throws SQLException {
		
		for (Contact c : serviceSQL.getContacts()) {
			if (user.equals(c.getMail())){
				if (PasswordService.verify(pwd, c.getPasswordHash())) {
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean registerNotExist(SQLService serviceSQL, String user) throws SQLException {
		for (Contact c : serviceSQL.getContacts()) {
			if (user.equals(c.getMail())) {
				return false;
			}
		}
		return true;
	}
}
