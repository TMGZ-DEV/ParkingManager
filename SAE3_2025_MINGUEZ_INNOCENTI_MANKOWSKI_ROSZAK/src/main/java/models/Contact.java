package models;

public class Contact {

	
	private int _idContact;
	private String _firstName;
	private String _lastName;
	private String _phone;
	private String _mail;
	private String _passwordHash;
	private String _address;
	private String _postalCode;
	private String _city;
	private String _country;
	private String _role;
	
	public Contact(int idContact, String firstName, String lastName,
			String phone, String mail, String passwordHash, String address, String postalCode, String city, String country, String role) {
		this._idContact = idContact;
		this._firstName = firstName;
		this._lastName = lastName;
		this._phone = phone;
		this._mail = mail;
		this._passwordHash = passwordHash;
		this._address = address;
		this._postalCode = postalCode;
		this._city = city;
		this._country = country;
		this._role = role;
		
	}
	
	public Contact(int idContact, String firstName, String lastName,
			String phone, String mail, String passwordHash, String address, String postalCode, String city, String country) {
		this._idContact = idContact;
		this._firstName = firstName;
		this._lastName = lastName;
		this._phone = phone;
		this._mail = mail;
		this._passwordHash = passwordHash;
		this._address = address;
		this._postalCode = postalCode;
		this._city = city;
		this._country = country;		
	}
	
	public Contact(String firstName, String lastName,
			String phone, String mail, String passwordHash, String address, String postalCode, String city, String country) {
		this._firstName = firstName;
		this._lastName = lastName;
		this._phone = phone;
		this._mail = mail;
		this._passwordHash = passwordHash;
		this._address = address;
		this._postalCode = postalCode;
		this._city = city;
		this._country = country;		
	}
	
	public Contact(String firstName, String lastName,
			String phone, String mail, String passwordHash, String role) {
		this._firstName = firstName;
		this._lastName = lastName;
		this._phone = phone;
		this._mail = mail;
		this._passwordHash = passwordHash;	
		this._role = role;
	}

	public int getIdContact() {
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
	
	public String getAddress() {
		return this._address;
	}
	
	public String getPostalCode() {
		return this._postalCode;
	}
	
	public String getCity() {
		return this._city;
	}
	
	public String getCountry() {
		return this._country;
	}
	
	public String getRole() {
		return this._role;
	}
	

	
}
