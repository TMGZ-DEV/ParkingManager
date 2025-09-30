package models;

public class ParkingType {

	
	private int _idParkingType;
	private String _label;
	
	public ParkingType(int parkingType, String label) {
		this._idParkingType = parkingType;
		this._label = label;
	}

	public int getIdParkingType() {
		return this._idParkingType;
	}

	public String getLabel() {
		return this._label;
	}
	
	
}
