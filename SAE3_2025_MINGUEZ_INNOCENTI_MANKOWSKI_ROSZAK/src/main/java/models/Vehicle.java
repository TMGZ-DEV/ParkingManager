package models;

public class Vehicle {

	
	private String _immat;
	private double _height;
	private VehicleType _idVType;
	private Contact _idContact;
	
	
	public Vehicle(String immat, double height, VehicleType vType, Contact contact) {
		this._immat = immat;
		this._height = height;
		this._idVType = vType;
		this._idContact = contact;
	}


	public String getImmat() {
		return this._immat;
	}


	public double getHeight() {
		return this._height;
	}


	public VehicleType getVehicleType() {
		return this._idVType;
	}


	public Contact getContact() {
		return this._idContact;
	}
}
