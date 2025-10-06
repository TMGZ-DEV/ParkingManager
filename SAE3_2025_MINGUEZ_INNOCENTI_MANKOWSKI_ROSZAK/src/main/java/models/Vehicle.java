package models;

import models.enums.VehicleType;

public class Vehicle {

	
	private String _immat;
	private double _height;
	private VehicleType _vehicleTYpe;
	private Contact _idContact;
	
	
	public Vehicle(String immat, double height, VehicleType vType, Contact contact) {
		this._immat = immat;
		this._height = height;
		this._vehicleTYpe = vType;
		this._idContact = contact;
	}


	public String getImmat() {
		return this._immat;
	}


	public double getHeight() {
		return this._height;
	}


	public VehicleType getVehicleType() {
		return this._vehicleTYpe;
	}


	public Contact getContact() {
		return this._idContact;
	}
}
