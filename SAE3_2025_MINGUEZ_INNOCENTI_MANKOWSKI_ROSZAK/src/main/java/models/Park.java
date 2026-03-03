package models;

import java.util.Date;

public class Park {

	private int _idPark;
	private Date _startPark;
	private Date _endPark;
	private int _parkType;
	private Location _location;
	private Vehicle _vehicle;
	private String _statut;
	private int _estimatedTime;

    // Constructeur Stationnement
    public Park(int idPark, Date startPark, String statut, int parkType,
                int estimatedTime, Location idLocation, Vehicle immat) {
        this._idPark = idPark;
        this._startPark = startPark;
        this._statut = statut;
        this._parkType = parkType;
        this._estimatedTime = estimatedTime;
        this._location = idLocation;
        this._vehicle = immat;
    }
	
	
	public int getIdPark() {
		return _idPark;
	}

	public Date getStartPark() {
		return _startPark;
	}

	public Date getEndPark() {
		return _endPark;
	}


	public Location getLocation() {
		return _location;
	}

	public Vehicle getVehicle() {
		return _vehicle;
	}
	
	public int getType() {
		return _parkType;
	}
	
	public String getStatut() {
		return _statut;
	}
	
	public int getEstimatedTime() {
		return _estimatedTime;
	}
	
	
	
}
