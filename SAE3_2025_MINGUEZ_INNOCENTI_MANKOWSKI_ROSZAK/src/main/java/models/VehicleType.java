package models;

public class VehicleType {

	private int _idVehicleType;
	private String _label;
	
	public VehicleType(int idVType, String label) {
		this._idVehicleType = idVType;
		this._label = label;
	}

	public int getIdVType() {
		return this._idVehicleType;
	}

	public String getLabel() {
		return this._label;
	}

}
