package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.Contact;
import models.Vehicle;
import models.enums.VehicleType;

public class VehicleDao {

	
	public List<Vehicle> selectVehiculesByContact(Connection con, Contact contact, int idContact) throws SQLException {
	    
		String sqlQuery = "SELECT Immat, Hauteur, TypeLabel, Defaut FROM Vehicule WHERE IdContact = ?";
	    List<Vehicle> vehicles = new ArrayList<>();
		
		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setInt(1, idContact);
			
			try (ResultSet resQuery = ps.executeQuery()){
				while (resQuery.next()) {			
		        	Vehicle vehicle = new Vehicle(
		        			resQuery.getString(1),
		        			resQuery.getDouble(2),
		        			this.getVTbyName(resQuery.getString(3)),
		        			contact,
		        			resQuery.getInt(4));
		        	vehicles.add(vehicle);
		        }
			}
		}
        return vehicles;
	}
	
	public Vehicle selectVehicleByImmat(Connection con, String immat, Contact contact) throws SQLException {
		String sqlQuery = "SELECT Immat, Hauteur, TypeLabel, Defaut FROM Vehicule WHERE Immat = ?";
	    Vehicle vehicle = null;
		
		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setString(1, immat);
			
			try (ResultSet resQuery = ps.executeQuery()){
				while (resQuery.next()) {			
		        	vehicle = new Vehicle(
		        			resQuery.getString(1),
		        			resQuery.getDouble(2),
		        			this.getVTbyName(resQuery.getString(3)),
		        			contact,
		        			resQuery.getInt(4));
		        }
			}
		}
        return vehicle;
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
	
	public int deleteVehicle(Connection con, String immatV) throws SQLException {
        final String sqlQuery = "DELETE FROM Vehicule WHERE Immat = ?";
        try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
            ps.setString(1, immatV);
            return ps.executeUpdate();
        }
	}


}
