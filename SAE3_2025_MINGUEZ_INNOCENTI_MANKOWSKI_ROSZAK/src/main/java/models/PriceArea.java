package models;

import java.sql.Date;

public class PriceArea {


	private int _idPriceArea;
	private Color _color;
	private Date _maxHour;
	private Date _startHour;
	private Date _endHour;
	
	public PriceArea(int priceArea, Color color, 
			Date maxHour, Date startHour, Date endHour) {
		this._idPriceArea = priceArea;
		this._color = color;
		this._maxHour = maxHour;
		this._startHour = startHour;
		this._endHour = endHour;
	}

	public int getIdPriceArea() {
		return this._idPriceArea;
	}

	public Color getColor() {
		return this._color;
	}

	public Date getMaxHour() {
		return this._maxHour;
	}

	public Date getStartHour() {
		return this._startHour;
	}

	public Date getEndHour() {
		return this._endHour;
	}
	
}
