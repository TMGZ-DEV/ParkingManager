package models;

public class SubscriptionType {

	private int _idSubscriptionType;
	private String _label;
	private double _price;
	private int _durationDays; // Durée en jours

	// Constructeur existant (compatible base de données actuelle)
	public SubscriptionType(int idSType, String label, double price) {
		this._idSubscriptionType = idSType;
		this._label = label;
		this._price = price;
		this._durationDays = calculateDefaultDuration(label);
	}

	// Constructeur complet
	public SubscriptionType(int idSType, String label, double price, int durationDays) {
		this._idSubscriptionType = idSType;
		this._label = label;
		this._price = price;
		this._durationDays = durationDays;
	}

	// Calcule la durée par défaut en fonction du label
	private int calculateDefaultDuration(String label) {
		if (label == null)
			return 365;
		String lowerLabel = label.toLowerCase();

		if (lowerLabel.contains("annuel")) {
			return 365;
		} else if (lowerLabel.contains("mensuel") || lowerLabel.contains("mois")) {
			return 30;
		} else if (lowerLabel.contains("quinzaine") || lowerLabel.contains("2 semaines")) {
			return 14;
		} else if (lowerLabel.contains("hebdomadaire") || lowerLabel.contains("1 semaine")) {
			return 7;
		}
		return 365; // Par défaut annuel
	}

	// Getters
	public int getIdSType() {
		return this._idSubscriptionType;
	}

	public String getLabel() {
		return this._label;
	}

	public double getPrice() {
		return this._price;
	}

	public int getDurationDays() {
		return this._durationDays;
	}

	// Setters
	public void setLabel(String label) {
		this._label = label;
	}

	public void setPrice(double price) {
		this._price = price;
	}

	public void setDurationDays(int durationDays) {
		this._durationDays = durationDays;
	}

	/**
	 * Retourne une description formatée pour l'affichage
	 */
	public String getFormattedDescription() {
		String duration;
		if (_durationDays >= 365) {
			duration = "1 an";
		} else if (_durationDays >= 30) {
			duration = _durationDays / 30 + " mois";
		} else if (_durationDays >= 14) {
			duration = "2 semaines";
		} else {
			duration = _durationDays + " jours";
		}
		return String.format("%s - %.2f€ (%s)", _label, _price, duration);
	}

	@Override
	public String toString() {
		return String.format("%s - %.2f€", _label, _price);
	}
}
