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
	
	public static VehicleType fromDescription(String desc) {
	    for (VehicleType v : VehicleType.values()) {
	        if (v._description.equalsIgnoreCase(desc)) {
	            return v;
	        }
	    }
	    throw new IllegalArgumentException("Aucun VehicleType avec la description : " + desc);
	}
	
	
}
