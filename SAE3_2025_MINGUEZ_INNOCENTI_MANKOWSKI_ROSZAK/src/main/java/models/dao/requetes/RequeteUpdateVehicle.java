package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Vehicle;

public class RequeteUpdateVehicle extends Requete<Vehicle>{

	@Override
	public String requete() {
		return "UPDATE Vehicule SET Defaut = ? WHERE Immat = ?";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[0]);
			prSt.setString(2, id[1]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Vehicle donne) {
		try {
			prSt.setString(1, Integer.toString(donne.getDefault()));
			prSt.setString(2, donne.getImmat());
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

}
