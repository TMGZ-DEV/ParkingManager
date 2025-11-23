package models;

import java.util.List;

public class Location {

	private int _idLocation;
	private String _label;
	private double _height;
	private String _adress;
	private String _city;
	private String _postalCode;
	//private Color _colorPark;
	private List<ParkingArea> _parkingAreas;
	private int _parkType;
	private double _longitude;
	private double _latitude;
	
	public Location(int _idLocation, String _label, String _adress, String _city, String postalCode,
			double _height, List<ParkingArea> parkingAreas, int parkType, double longitude, double latitude) {
		this._idLocation = _idLocation;
		this._label = _label;
		this._height = _height;
		this._adress = _adress;
		this._city = _city;
		this._postalCode = postalCode;
		this._parkingAreas = parkingAreas;
		this._parkType = parkType;
		this._longitude = longitude;
		this._latitude = latitude;
	}
	
	public Location(int _idLocation, String _label, String _adress, String _city, String postalCode,
			 int parkType, double longitude, double latitude) {
		this._idLocation = _idLocation;
		this._label = _label;
		this._adress = _adress;
		this._city = _city;
		this._postalCode = postalCode;
		this._parkType = parkType;
		this._longitude = longitude;
		this._latitude = latitude;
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

	public String getAdress() {
		return this._adress;
	}

	public String getCity() {
		return this._city;
	}

	public String getPostalCode() {
		return this._postalCode;
	}

	public List<ParkingArea> getParkingAreas() {
		return _parkingAreas;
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

}
