package models;

import java.sql.Date;

public class Subscription {

	
	private int _idSubscription;
	private Date _startDate;
	private Date _endDate;
	private SubscriptionType _idSType;
	private Contact _idContact;
	
	
	public Subscription(int idSubscription, Date startDate, Date endDate, SubscriptionType sType, Contact contact) {
		this._idSubscription = idSubscription;
		this._startDate = startDate;
		this._endDate = endDate;
		this._idSType = sType;
		this._idContact = contact;
	}


	public int getIdSubscription() {
		return this._idSubscription;
	}


	public Date getStartDate() {
		return this._startDate;
	}


	public Date getEndDate() {
		return this._endDate;
	}


	public SubscriptionType getSType() {
		return this._idSType;
	}


	public Contact getContact() {
		return this._idContact;
	}

	
	
}
