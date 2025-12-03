package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.ParkingArea;

public class RequeteSelectParkingAreasByIdLocation extends Requete<ParkingArea>{

	@Override
	public String requete() {
		return "SELECT IdZoneParking, TypeZone, NbPlace FROM ZoneParking WHERE IdLieu = ?";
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
	public void parametres(PreparedStatement prSt, ParkingArea donne) {
		// TODO Auto-generated method stub
		
	}

}
