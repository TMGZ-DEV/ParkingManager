package models;

import java.sql.Date;
import java.time.LocalDate;

public class Subscription {

	private int _idSubscription;
	private Date _startDate;
	private Date _endDate;
	private SubscriptionType _subscriptionType;
	private int _idContact;
	private String _status;
	private String _justificatif; // Déclaration de l'utilisateur pour réduction

	// Constructeur complet
	public Subscription(int idSubscription, Date startDate, Date endDate,
			SubscriptionType sType, int idContact, String status, String justificatif) {
		this._idSubscription = idSubscription;
		this._startDate = startDate;
		this._endDate = endDate;
		this._subscriptionType = sType;
		this._idContact = idContact;
		this._status = status;
		this._justificatif = justificatif;
	}

	// Constructeur simplifié pour création
	public Subscription(Date startDate, Date endDate, SubscriptionType sType, int idContact) {
		this._startDate = startDate;
		this._endDate = endDate;
		this._subscriptionType = sType;
		this._idContact = idContact;
		this._status = "ACTIVE";
	}

	// Getters
	public int getIdSubscription() {
		return this._idSubscription;
	}

	public Date getStartDate() {
		return this._startDate;
	}

	public Date getEndDate() {
		return this._endDate;
	}

	public SubscriptionType getSubscriptionType() {
		return this._subscriptionType;
	}

	public int getIdContact() {
		return this._idContact;
	}

	public String getStatus() {
		return this._status;
	}

	public String getJustificatif() {
		return this._justificatif;
	}

	// Setters
	public void setIdSubscription(int idSubscription) {
		this._idSubscription = idSubscription;
	}

	public void setStartDate(Date startDate) {
		this._startDate = startDate;
	}

	public void setEndDate(Date endDate) {
		this._endDate = endDate;
	}

	public void setSubscriptionType(SubscriptionType subscriptionType) {
		this._subscriptionType = subscriptionType;
	}

	public void setIdContact(int idContact) {
		this._idContact = idContact;
	}

	public void setStatus(String status) {
		this._status = status;
	}

	public void setJustificatif(String justificatif) {
		this._justificatif = justificatif;
	}

	// Méthodes utilitaires

	/**
	 * Vérifie si l'abonnement est actuellement actif
	 * 
	 * @return true si l'abonnement est valide et non expiré
	 */
	public boolean isActive() {
		// Seul le statut "Actif" est considéré comme actif
		if (!"ACTIVE".equalsIgnoreCase(this._status)) {
			return false;
		}
		LocalDate today = LocalDate.now();
		LocalDate start = this._startDate.toLocalDate();
		LocalDate end = this._endDate.toLocalDate();

		return !today.isBefore(start) && !today.isAfter(end);
	}

	/**
	 * Calcule le nombre de jours restants avant expiration
	 * 
	 * @return nombre de jours restants, 0 si expiré
	 */
	public int getDaysRemaining() {
		if (this._endDate == null)
			return 0;
		LocalDate today = LocalDate.now();
		LocalDate end = this._endDate.toLocalDate();

		if (today.isAfter(end))
			return 0;
		return (int) java.time.temporal.ChronoUnit.DAYS.between(today, end);
	}

	/**
	 * Vérifie si l'abonnement expire bientôt (dans les 30 prochains jours)
	 * 
	 * @return true si l'abonnement expire dans 30 jours ou moins
	 */
	public boolean isExpiringSoon() {
		int daysRemaining = getDaysRemaining();
		return daysRemaining > 0 && daysRemaining <= 30;
	}

	@Override
	public String toString() {
		return "Subscription{" +
				"id=" + _idSubscription +
				", type=" + (_subscriptionType != null ? _subscriptionType.getLabel() : "null") +
				", status=" + _status +
				", startDate=" + _startDate +
				", endDate=" + _endDate +
				'}';
	}
}
