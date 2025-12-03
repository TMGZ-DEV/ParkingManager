package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Vehicle;

public class RequeteInsertVehicle extends Requete<Vehicle>{

	@Override
	public String requete() {
		return "INSERT INTO VEHICULE (Immat, Hauteur, TypeLabel, IdContact, Defaut)"
				+ " VALUES (?, ?, ?, ?, ?);";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Vehicle donne) {
		try {
			prSt.setString(1, donne.getImmat());
			prSt.setString(2, Double.toString(donne.getHeight()));
			prSt.setString(3, donne.getVehicleType().getDesignation());
			prSt.setString(4, Integer.toString(donne.getIdContact()));
			prSt.setString(5, Integer.toString(donne.getDefault()));
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

}
