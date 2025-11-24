package services;

import java.time.YearMonth;

public class CardService {

	private CardService() {}
	
	public static boolean isValid(String number) {
		if (number == null || !number.matches("\\d{12,19}")) {
			return false;
		}
		
		int sum = 0;
		boolean temp = false;
		for (int i = number.length() - 1; i >= 0; i--) {
			int n = number.charAt(i) - '0';
			if (temp) {
				n *= 2;
				if (n > 9) {
					n -= 9;
				}
			sum += n;
			temp = !temp;
			}
		}
		return sum % 10 == 0;
		
	}
	
	public static String detectBrand(String number) {
		if (number == null) {
			return "UNKNOWN";
		}
		if (number.matches("^4\\d{12,18}$")) {
			return "VISA";
		}
		if (number.matches("^5[1-5]\\d{14}$") || number.matches("^2(2\\d|[3-7]\\d)\\d{12}$")) {
			return "MASTERCARD";
		}
        if (number.matches("^3[47]\\d{13}$")) {
        	return "AMEX";
        }
        if (number.matches("^6(?:011|5\\d{2})\\d{12}$")) {
        	return "DISCOVER";
        }
        return "Inconnu";
	}
	
	public static String last4(String number) {
		if (number == null || number.length() < 4) {
			return "";
		}
		return number.substring(number.length() - 4);
	}
	
	public static String maskLast4(String last4) {
		return "**** " + (last4 == null ? "" : last4);
	}
	
    public static void ensureNotExpired(int month, int year) {
        YearMonth exp = YearMonth.of(year, month);
        if (exp.isBefore(YearMonth.now())) {
        	throw new IllegalArgumentException("Card is expired.");
        }
    }
}
