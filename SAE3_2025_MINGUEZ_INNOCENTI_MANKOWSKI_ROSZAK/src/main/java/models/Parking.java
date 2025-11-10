package models;

import java.util.List;

public class Parking {

	private int _idParking;
	private String _label;
	private double _height;
	private String _adress;
	private String _city;
	private String _postalCode;
	private List<ParkingArea> _parkingAreas;
	private double _longitude;
	private double _latitude;
	
	public Parking(int _idParking, String _label, String _adress, String _city, String postalCode,
			double _height, List<ParkingArea> parkingAreas, double longitude, double latitude) {
		this._idParking = _idParking;
		this._label = _label;
		this._height = _height;
		this._adress = _adress;
		this._city = _city;
		this._postalCode = postalCode;
		this._parkingAreas = parkingAreas;
		this._longitude = longitude;
		this._latitude = latitude;
	}

	public int getIdParking() {
		return this._idParking;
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
	
	public double getLongitude() {
		return this._longitude;
	}
	
	public double getLatitude() {
		return this._latitude;
	}

}
