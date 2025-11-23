package models;

import java.util.Date;

public class Transaction {

	private int _idTransaction;
	private String _typeTransaction;
	private int _amountCents;
	private String _ref;
	private Date _dateTransaction;
	private PaymentCard _paymentCard;
	
	public Transaction(int idTransaction, String typeTransaction, int amountCents, String ref,
			Date dateTransaction, PaymentCard paymentCard) {
		this._idTransaction = idTransaction;
		this._typeTransaction = typeTransaction;
		this._amountCents = amountCents;
		this._ref = ref;
		this._dateTransaction = dateTransaction;
		this._paymentCard = paymentCard;
	}
	
	public Transaction(String typeTransaction, int amountCents, String ref,
			Date dateTransaction, PaymentCard paymentCard) {
		this._typeTransaction = typeTransaction;
		this._amountCents = amountCents;
		this._ref = ref;
		this._dateTransaction = dateTransaction;
		this._paymentCard = paymentCard;
	}
	

	public int getIdTransaction() {
		return _idTransaction;
	}

	public String getTypeTransaction() {
		return _typeTransaction;
	}

	public int getAmountCents() {
		return _amountCents;
	}

	public String getRef() {
		return _ref;
	}

	public Date getDateTransaction() {
		return _dateTransaction;
	}

	public PaymentCard getPaymentCard() {
		return _paymentCard;
	}
	
	
}
