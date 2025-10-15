package models;

public class Register {

	
	public static boolean anyFieldIsEmpty(String firstName, String lastName, String phone, String mail, String pwd, String confirmPwd) {
		if (firstName == "" || firstName.isEmpty()) { return true; }
		if (lastName == "" || lastName.isEmpty()) {	return true; }
		if (phone == "" || phone.isEmpty()) { return true;	}
		if (mail == "" || mail.isEmpty()) {	return true;}
		if (pwd == "" || pwd.isEmpty()) { return true; }
		if (confirmPwd == "" || confirmPwd.isEmpty()) { return true; }
		return false;
	}
	
	public static boolean confirmPasswordIsOk(String pwd, String confirmPwd) {
		return pwd.equals(confirmPwd);
	}
}
