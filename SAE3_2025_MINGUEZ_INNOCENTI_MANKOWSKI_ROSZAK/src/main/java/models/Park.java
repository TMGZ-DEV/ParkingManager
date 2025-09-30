package models;

import java.sql.Date;

public class Park {

	private int _idPark;
	private Date _startPark;
	private Date _endPark;
	private Date _paidOn;
	private Parking _idParking;
	private Vehicle _immat;
	
	public Park(int idPark, Date startPark, Date endPark, Date paidOn, Parking idParking, Vehicle immat) {
		this._idPark = idPark;
		this._startPark = startPark;
		this._endPark = endPark;
		this._paidOn = paidOn;
		this._idParking = idParking;
		this._immat = immat;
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

	public Date getPaidOn() {
		return _paidOn;
	}

	public Parking getIdParking() {
		return _idParking;
	}

	public Vehicle getImmat() {
		return _immat;
	}
	
	
	
}
