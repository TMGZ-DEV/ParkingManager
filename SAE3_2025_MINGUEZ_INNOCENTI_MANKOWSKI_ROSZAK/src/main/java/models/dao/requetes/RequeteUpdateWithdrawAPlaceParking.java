package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Location;

public class RequeteUpdateWithdrawAPlaceParking extends Requete<Location> {

	@Override
	public String requete() {
		return "UPDATE lieu SET NbPlace = ? WHERE IdLieu = ?";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Location donne) {
		try {
			prSt.setString(1, Integer.toString(donne.getNbPlace() - 1));
			prSt.setString(2, Integer.toString(donne.getIdLocation()));
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

}
