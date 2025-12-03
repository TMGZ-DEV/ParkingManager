package models;

import java.sql.Timestamp;
import java.util.Date;

public class Transaction {

	private int _idTransaction;
	private String _typeTransaction;
	private int _amountCents;
	private String _ref;
	private Date _dateTransaction;
	private int _idPaymentCard;
	
	public Transaction(int idTransaction, String typeTransaction, int amountCents, String ref,
			Date dateTransaction, int idPaymentCard) {
		this._idTransaction = idTransaction;
		this._typeTransaction = typeTransaction;
		this._amountCents = amountCents;
		this._ref = ref;
		this._dateTransaction = dateTransaction;
		this._idPaymentCard = idPaymentCard;
	}
	
	public Transaction(String typeTransaction, int amountCents, String ref,
			Date dateTransaction, int idPaymentCard) {
		this._typeTransaction = typeTransaction;
		this._amountCents = amountCents;
		this._ref = ref;
		this._dateTransaction = dateTransaction;
		this._idPaymentCard = idPaymentCard;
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
		return new Timestamp(_dateTransaction.getTime());
	}

	public int getIdPaymentCard() {
		return _idPaymentCard;
	}
	
	
}
