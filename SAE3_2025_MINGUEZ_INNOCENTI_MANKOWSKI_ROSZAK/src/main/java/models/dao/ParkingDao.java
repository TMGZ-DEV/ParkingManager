package models.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.Parking;
import models.ParkingArea;
import models.enums.VehicleType;

public class ParkingDao {

	
	public List<Parking> selectParkings(Connection con) throws SQLException{
		
		String sqlQuery = "SELECT IdLieu, Label, Adresse, Ville, CodePostal, Hauteur FROM Lieu WHERE TypeStationnement = 1";
		List<Parking> parkings = new ArrayList<>();
		Statement statement = con.createStatement();
		ResultSet resQuery = statement.executeQuery(sqlQuery);
		
		
		while (resQuery.next()) {
			List<ParkingArea> zonesParking = getZonesParking(con, resQuery.getInt(1));
			
			Parking parking = new Parking(
					resQuery.getInt(1),
					resQuery.getString(2),
					resQuery.getString(3),
					resQuery.getString(4),
					resQuery.getString(5),
					resQuery.getDouble(6),
					zonesParking);
			parkings.add(parking);
		}
		return parkings;
	}
	
	public List<ParkingArea> getZonesParking(Connection con, int idParking) throws SQLException{
		
		String sqlQuery = "SELECT IdZoneParking, TypeZone, NbPlace FROM ZoneParking WHERE IdLieu = " + idParking;
		Statement statement = con.createStatement();
		ResultSet resQuery = statement.executeQuery(sqlQuery);
		
		List<ParkingArea> zonesParking = new ArrayList<>();
		
		while (resQuery.next()) {
			ParkingArea zoneP = new ParkingArea(
					resQuery.getInt(1),
					this.getVTbyName(resQuery.getString(2)),
					resQuery.getInt(3),
					idParking);
			zonesParking.add(zoneP);
		}
		return zonesParking;
		
	}
	
	public VehicleType getVTbyName(String des) {
		if (VehicleType.ELECTRIQUE.getDesignation().equals(des)) {
			return VehicleType.ELECTRIQUE;
		}
		if (VehicleType.MOTO.getDesignation().equals(des)) {
			return VehicleType.ELECTRIQUE;
		}
		if (VehicleType.VELO.getDesignation().equals(des)) {
			return VehicleType.ELECTRIQUE;
		}
		return VehicleType.VOITURE;
	}
}
