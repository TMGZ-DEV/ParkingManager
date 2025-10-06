package models;

import models.enums.VehicleType;

public class ParkingArea {

	
	private int _idParkingArea;
	private int _nbPlace;
	private VehicleType _parkingType;
	private Parking _idParking;
	
	public ParkingArea(int parkingArea, int nbPlace, VehicleType parkingType, Parking parking) {
		this._idParkingArea = parkingArea;
		this._nbPlace = nbPlace;
		this._parkingType = parkingType;
		this._idParking = parking;
	}

	public int getIdSectionP() {
		return this._idParkingArea;
	}

	public int getNbPlace() {
		return this._nbPlace;
	}

	public VehicleType getParkingType() {
		return this._parkingType;
	}

	public Parking getParking() {
		return this._idParking;
	}
	
	
}
