package models.enums;

public enum BrandCard {

	VISA("Visa"),
	MASTERCARD("Mastercard"),
	AMEX("American Express"),
	DISCORD("Discover");
	
	private String _description;

	BrandCard(String description) {
		this._description = description;
	}
	
	public String getDescription() {
		return this._description;
	}
}
