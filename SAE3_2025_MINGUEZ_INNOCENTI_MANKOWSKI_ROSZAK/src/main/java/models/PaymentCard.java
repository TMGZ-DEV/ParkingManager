package models;

public class PaymentCard {

	private int _idPaymendCard;
	private String _brandCard;
	private String _last4;
	private int _expMonth;
	private int _expYear;
	private String _holderName;
	private String _token;
	private String _status;
	private Contact _contact;
	
	public PaymentCard(int idPaymendCard, String brandCard, String last4, int expMonth, int expYear,
			String holderName, String token, String status, Contact contact) {
		this._idPaymendCard = idPaymendCard;
		this._brandCard = brandCard;
		this._last4 = last4;
		this._expMonth = expMonth;
		this._expYear = expYear;
		this._holderName = holderName;
		this._token = token;
		this._status = status;
		this._contact = contact;
	}
	
	public PaymentCard(String brandCard, String last4, int expMonth, int expYear,
			String holderName, String token, String status, Contact contact) {
		this._brandCard = brandCard;
		this._last4 = last4;
		this._expMonth = expMonth;
		this._expYear = expYear;
		this._holderName = holderName;
		this._token = token;
		this._status = status;
		this._contact = contact;
	}

	public int getIdPaymendCard() {
		return this._idPaymendCard;
	}

	public String getBrandCard() {
		return this._brandCard;
	}

	public String getLast4() {
		return this._last4;
	}

	public int getExpMonth() {
		return this._expMonth;
	}

	public int getExpYear() {
		return this._expYear;
	}

	public String getHolderName() {
		return this._holderName;
	}

	public String getToken() {
		return this._token;
	}

	public String getStatus() {
		return this._status;
	}

	public Contact getContact() {
		return _contact;
	}

	
	
	
}
