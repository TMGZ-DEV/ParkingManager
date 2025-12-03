package services;

import java.sql.SQLException;

import models.Contact;
import models.dao.DaoContact;

public class ConnectionService {

	public ConnectionService() {}
	
	public static boolean loginIsOk(String user, String pwd) throws SQLException {
		DaoContact dao = new DaoContact();
		for (Contact c : dao.findAll()) {
			if (c.getMail().equals(user)){
				return PasswordService.verify(pwd, c.getPasswordHash());
			}
		}
		return false;
	}
	
	public static boolean registerNotExist(String user) throws SQLException {
		DaoContact dao = new DaoContact();
		for (Contact c : dao.findAll()) {
			if (user.equals(c.getMail())) {
				return false;
			}
		}
		return true;
	}
}
