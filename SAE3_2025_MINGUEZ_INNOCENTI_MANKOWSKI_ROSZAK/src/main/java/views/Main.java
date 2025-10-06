package views;

import services.SQLService;

public class Main {

	public static void main(String[] args) {
		
		SQLService serviceSQL = new SQLService();
		serviceSQL.connect();
		NavigationMenu.initialize(serviceSQL);
	}

}
