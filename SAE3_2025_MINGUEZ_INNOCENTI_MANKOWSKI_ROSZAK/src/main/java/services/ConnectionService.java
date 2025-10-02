package services;

import models.Contact;

public class ConnectionService {

	public ConnectionService() {}
	
	public static boolean loginIsOk(String user, String pwd) {
		
		for (Contact c : SQLService.getContacts()) {
			if (user.equals(c.getMail())){
				if (PasswordService.verify(pwd, c.getPasswordHash())) {
					return true;
				}
			}
		}
		return false;
	}
	
	public static boolean registerNotExist(String user) {
		for (Contact c : SQLService.getContacts()) {
			if (user.equals(c.getMail())) {
				return false;
			}
		}
		return true;
	}
}
