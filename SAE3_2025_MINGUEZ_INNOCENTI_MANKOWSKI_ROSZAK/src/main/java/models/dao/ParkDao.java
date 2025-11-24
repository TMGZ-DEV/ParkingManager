package models.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Date;

import models.Contact;
import models.Park;
import services.SQLService;

public class ParkDao {
	
	public int insertStationnementLocation(Connection con, String immat, Date arrivee, int dureeEstimee ,int typeLocation, int idLieu) throws SQLException {
	    String sqlQuery = "INSERT INTO Stationnement (DebutStationnement, Statut, DuréeEstimée, TypeStationnement, Immat, IdLieu) " +
	                   "VALUES (?, ?, ?, ?, ?, ?)";
	    
	    try (PreparedStatement ps = con.prepareStatement(sqlQuery, Statement.RETURN_GENERATED_KEYS)) {
	    	Timestamp ts = new Timestamp(arrivee.getTime());
            ps.setTimestamp(1, ts);
            ps.setString(2, "EN_COURS");
            ps.setInt(3, (int) (dureeEstimee * 60));
	    	ps.setInt(4, typeLocation);
	        ps.setString(5, immat);
	        ps.setInt(6, idLieu);
	        ps.executeUpdate();
	        
	        try (ResultSet rs = ps.getGeneratedKeys()) {
	            if (rs.next()) {
	                return rs.getInt(1); 
	            } else {
	                throw new SQLException("Aucune clé générée !");
	            }
	        }
	    }
	    
	}
	
	public Park selectParkEnCours(Connection con, SQLService serviceSQL, Contact contact) throws SQLException {
		
		String sqlQuery = "SELECT s.IdStationnement , s.DebutStationnement, s.Statut, s.DuréeEstimée, s.TypeStationnement, s.IdLieu, s.Immat"
				+ " FROM Stationnement s"
				+ " JOIN Vehicule v ON s.Immat = v.Immat"
				+ " JOIN Contact c ON v.IdContact = c.IdContact"
				+ " WHERE s.Statut = ?"
				+ " AND c.IdContact = ?;";
		
		Park park = null;
		
		try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
			ps.setString(1, "En_COURS");
			ps.setInt(2, contact.getIdContact());
			
			try (ResultSet resQuery = ps.executeQuery()){
				while (resQuery.next()) {
					
					int id = resQuery.getInt(1);
	                Timestamp ts = resQuery.getTimestamp(2);
	                Date arrivee = new Date(ts.getTime());
	                String statut = resQuery.getString(3);
	                int dureeEstimee = resQuery.getInt(4);
	                int type = resQuery.getInt(5);
	                int idLieu = resQuery.getInt(6);
	                String immat = resQuery.getString(7);

	                park = new Park(id, arrivee, statut, type, dureeEstimee,
                    		serviceSQL.selectLocationById(idLieu),
                    		serviceSQL.selectVehicleByImmat(immat, contact));
				}
			}
		}
		return park;
	}
	
	public void updateStationnementEnCours(Connection con, int idStationnement, Date depart, String statut) throws SQLException {
	    String sqlQuery = "UPDATE Stationnement"
	    		+ " SET FinStationnement = ?, Statut = ?"
	    		+ " WHERE IdStationnement = ?";;
	    
	    try (PreparedStatement ps = con.prepareStatement(sqlQuery)) {
	    	Timestamp ts = new Timestamp(depart.getTime());
            ps.setTimestamp(1, ts);
	        ps.setString(2, statut);
	        ps.setInt(3, idStationnement);
	        ps.executeUpdate();

	    }
	}
	
	
}
