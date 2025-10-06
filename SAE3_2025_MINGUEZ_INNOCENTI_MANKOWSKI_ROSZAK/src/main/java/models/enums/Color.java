package models.enums;

public enum Color {

	JAUNE("Jaune"), 
	ORANGE("Orange"), 
	ROUGE("Rouge"), 
	VERT("Vert"), 
	BLEU("Bleu");
	
	private String _description;
	
	private Color(String description) {
		this._description = description;
	}
	
	public String getDesignation() {
		return this._description;
	}
}
