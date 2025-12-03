package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Vehicle;

public class RequeteUpdateVehicleResetDefaultByIdContact extends Requete<Vehicle>{

	@Override
	public String requete() {
		return "UPDATE Vehicule SET Defaut = ? WHERE IdContact = ?";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, "0");
			prSt.setString(2, id[0]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Vehicle donne) {
		// TODO Auto-generated method stub
		
	}

}
