package models;

public class Location {

	private int _idLocation;
	private String _label;
	private double _height;
	private String _address;
	private String _city;
	private String _postalCode;
	private int _parkType;
	private double _longitude;
	private double _latitude;
	private int _nbplace;
	private String _parkingType;
	
	public Location(int _idLocation, String _label, String _address, String _city, String postalCode, double height,
			 int parkType, int nbPlace, String parkingType, double longitude, double latitude) {
		this._idLocation = _idLocation;
		this._label = _label;
		this._address = _address;
		this._city = _city;
		this._postalCode = postalCode;
		this._parkType = parkType;
		this._height = height;
		this._longitude = longitude;
		this._latitude = latitude;
		this._nbplace = nbPlace;
		this._parkingType = parkingType;
	}
	

	public int getIdLocation() {
		return this._idLocation;
	}

	public String getLabel() {
		return this._label;
	}

	public double getHeight() {
		return this._height;
	}

	public String getAddress() {
		return this._address;
	}

	public String getCity() {
		return this._city;
	}

	public String getPostalCode() {
		return this._postalCode;
	}
	
	public int getParkType() {
		return this._parkType;
	}
	
	public double getLongitude() {
		return this._longitude;
	}
	
	public double getLatitude() {
		return this._latitude;
	}
	
	public int getNbPlace() {
		return this._nbplace;
	}
	
	public String getTypeParking() {
		return this._parkingType;
	}

}
