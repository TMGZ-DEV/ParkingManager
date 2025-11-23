package models.enums;

public enum VehicleType {

	VOITURE("Voiture"),
	MOTO("Moto"),
	VELO("Velo"),
	ELECTRIQUE("Vehicule Electrique");
	
	
	
	private String _description;
	
	private VehicleType(String description) {
		this._description = description;
	}
	
	public String getDesignation() {
		return this._description;
	}
	
	
}
