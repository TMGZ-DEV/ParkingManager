package models;

public class SubscriptionType {

	private int _idSubscriptionType;
	private String _label;
	private double _price;
	
	
	public SubscriptionType(int idSType, String label, double price) {
		this._idSubscriptionType = idSType;
		this._label = label;
		this._price = price;
	}


	public int getIdSType() {
		return this._idSubscriptionType;
	}


	public String getLabel() {
		return this._label;
	}


	public double getPrice() {
		return this._price;
	}
	
	
	
}
