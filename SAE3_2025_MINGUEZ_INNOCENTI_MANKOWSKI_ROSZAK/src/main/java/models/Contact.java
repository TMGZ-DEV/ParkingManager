package models;

public class Contact {

	
	private int _idContact;
	private String _firstName;
	private String _lastName;
	private String _phone;
	private String _mail;
	private String _passwordHash;
	
	public Contact(int idContact, String firstName, String lastName,
			String phone, String mail, String passwordHash) {
		this._idContact = idContact;
		this._firstName = firstName;
		this._lastName = lastName;
		this._phone = phone;
		this._mail = mail;
		this._passwordHash = passwordHash;
		
	}
	
	public Contact(String firstName, String lastName,
			String phone, String mail, String passwordHash) {
		this._firstName = firstName;
		this._lastName = lastName;
		this._phone = phone;
		this._mail = mail;
		this._passwordHash = passwordHash;
		
	}

	public int get_idContact() {
		return _idContact;
	}
	
	
	public String getFirstName() {
		return this._firstName;
	}
	
	public String getLastName() {
		return this._lastName;
	}
	
	public String getPhone() {
		return this._phone;
	}
	
	public String getMail() {
		return this._mail;
	}
	
	public String getPasswordHash() {
		return this._passwordHash;
	}

	
}
