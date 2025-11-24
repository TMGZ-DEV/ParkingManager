package models;

import models.enums.VehicleType;

public class Vehicle {

	
	private String _immat;
	private double _height;
	private VehicleType _vehicleTYpe;
	private Contact _idContact;
	private int _default;
	
	
	public Vehicle(String immat, double height, VehicleType vType, Contact contact, int _default) {
		this._immat = immat;
		this._height = height;
		this._vehicleTYpe = vType;
		this._idContact = contact;
		this._default = _default;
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
	

	public Contact getIdContact() {
		return this._idContact;
	}
	
	public int getDefault() {
		return this._default;
	}
	
	public boolean isDefault() {
		return this._default == 1;
	}
	
	public void setDefault(boolean isDefault) {
	    this._default = isDefault? 1 : 0;
	}
}
