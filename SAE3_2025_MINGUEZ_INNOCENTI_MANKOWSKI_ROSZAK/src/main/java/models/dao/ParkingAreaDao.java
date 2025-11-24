package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.ParkingArea;
import models.enums.VehicleType;

public class ParkingAreaDao {

	public List<ParkingArea> selectParkingAreas(Connection con, int idParking) throws SQLException{
		
		String sqlQuery = "SELECT IdZoneParking, TypeZone, NbPlace FROM ZoneParking WHERE IdLieu = ?";
		
		List<ParkingArea> zonesParking = new ArrayList<>();
		
		
		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setInt(1, idParking);
			
			try (ResultSet resQuery = ps.executeQuery()){
				while (resQuery.next()) {
					ParkingArea zoneP = new ParkingArea(
							resQuery.getInt(1),
							VehicleType.valueOf(resQuery.getString(2).toUpperCase()),
							resQuery.getInt(3),
							idParking);
					zonesParking.add(zoneP);
				}
			}
			
		}
		
		return zonesParking;
		
	}
}
