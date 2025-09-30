package models;

public class ParkingArea {

	
	private int _idParkingArea;
	private int _nbPlace;
	private ParkingType _idParkingType;
	private Parking _idParking;
	
	public ParkingArea(int parkingArea, int nbPlace, ParkingType parkingType, Parking parking) {
		this._idParkingArea = parkingArea;
		this._nbPlace = nbPlace;
		this._idParkingType = parkingType;
		this._idParking = parking;
	}

	public int getIdSectionP() {
		return this._idParkingArea;
	}

	public int getNbPlace() {
		return this._nbPlace;
	}

	public ParkingType getParkingType() {
		return this._idParkingType;
	}

	public Parking getParking() {
		return this._idParking;
	}
	
	
}
