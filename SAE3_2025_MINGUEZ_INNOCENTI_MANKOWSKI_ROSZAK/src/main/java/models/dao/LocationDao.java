package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.Location;
import models.ParkingArea;
import services.SQLService;

public class LocationDao {

	
	public List<Location> selectParkings(Connection con, SQLService serviceSQL) throws SQLException{
		
		String sqlQuery = "SELECT IdLieu, Label, Adresse, Ville, CodePostal, Hauteur, TypeStationnement, Longitude, Latitude FROM Lieu WHERE TypeStationnement = 1";
		List<Location> parkings = new ArrayList<>();
		Statement statement = con.createStatement();
		ResultSet resQuery = statement.executeQuery(sqlQuery);
		
		
		while (resQuery.next()) {
			List<ParkingArea> zonesParking = serviceSQL.selectParkingAreas(resQuery.getInt(1));
			
			Location parking = new Location(
					resQuery.getInt(1),
					resQuery.getString(2),
					resQuery.getString(3),
					resQuery.getString(4),
					resQuery.getString(5),
					resQuery.getDouble(6),
					zonesParking,
					resQuery.getInt(7),
					resQuery.getDouble(8),
					resQuery.getDouble(9));
			parkings.add(parking);
		}
		return parkings;
	}
	
	
	public Location selectLocationByName(Connection con, SQLService serviceSQL, String name) throws SQLException {
		String sqlQuery = "SELECT IdLieu, Label, Adresse, Ville, CodePostal, Hauteur, TypeStationnement, Longitude, Latitude "
				+ "FROM LIEU WHERE Label = ?";
		
		Location location = null;
		
		
		
		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setString(1, name);
			
			try (ResultSet resQuery = ps.executeQuery()){
				
				while (resQuery.next()) {
					
					if (resQuery.getInt(7) == 1) {
						List<ParkingArea> zonesParking = serviceSQL.selectParkingAreas(resQuery.getInt(1));
						location = new Location(resQuery.getInt(1), 
								resQuery.getString(2),
								resQuery.getString(3),
								resQuery.getString(4),
								resQuery.getString(5),
								resQuery.getDouble(6),
								zonesParking,
								resQuery.getInt(7),
								resQuery.getDouble(8),
								resQuery.getDouble(9));
						
					} else if (resQuery.getInt(7) == 0) {
						location = new Location(resQuery.getInt(1), 
								resQuery.getString(2),
								resQuery.getString(3),
								resQuery.getString(4),
								resQuery.getString(5),
								resQuery.getInt(7),
								resQuery.getDouble(8),
								resQuery.getDouble(9));
					}
				}
			}
			
		}
		
		return location;
	}
	
	public Location selectLocationById(Connection con, SQLService serviceSQL, int id) throws SQLException {
		String sqlQuery = "SELECT IdLieu, Label, Adresse, Ville, CodePostal, Hauteur, TypeStationnement, Longitude, Latitude "
				+ "FROM LIEU WHERE IdLieu = ?";
		
		Location location = null;
		
		
		
		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setInt(1, id);
			
			try (ResultSet resQuery = ps.executeQuery()){
				
				while (resQuery.next()) {
					if (resQuery.getInt(7) == 1) {
						List<ParkingArea> zonesParking = serviceSQL.selectParkingAreas(resQuery.getInt(1));
						location = new Location(resQuery.getInt(1), 
								resQuery.getString(2),
								resQuery.getString(3),
								resQuery.getString(4),
								resQuery.getString(5),
								resQuery.getDouble(6),
								zonesParking,
								resQuery.getInt(7),
								resQuery.getDouble(8),
								resQuery.getDouble(9));
						
					} else if (resQuery.getInt(7) == 0) {
						location = new Location(resQuery.getInt(1), 
								resQuery.getString(2),
								resQuery.getString(3),
								resQuery.getString(4),
								resQuery.getString(5),
								resQuery.getInt(7),
								resQuery.getDouble(8),
								resQuery.getDouble(9));
					}
				}
			}
			
		}
		
		return location;
	}
	
}
