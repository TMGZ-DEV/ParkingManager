package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Location;

public class RequeteSelectLocationByName extends Requete<Location>{

	@Override
	public String requete() {
		return "SELECT IdLieu, Label, Adresse, Ville, CodePostal, Hauteur, TypeStationnement, Longitude, Latitude, NbPlace, TypeParking "
				+ "FROM LIEU WHERE Label = ?";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[0]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Location donne) {
		// TODO Auto-generated method stub
		
	}

}
