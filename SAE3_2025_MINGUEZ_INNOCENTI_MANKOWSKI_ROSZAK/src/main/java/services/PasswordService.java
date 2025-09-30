package services;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordService {

	
	private PasswordService() {}
	
	private static final int COST = 12;
	
	public static String hashPassword(String pwd) {
		String salt = BCrypt.gensalt(COST);
		return BCrypt.hashpw(pwd, salt);
	}
	
	public static boolean verify(String pwd, String storedHash) {
		if (storedHash == null || storedHash.isEmpty()) {
			return false;
		}
		return BCrypt.checkpw(pwd, storedHash);
	}
}
