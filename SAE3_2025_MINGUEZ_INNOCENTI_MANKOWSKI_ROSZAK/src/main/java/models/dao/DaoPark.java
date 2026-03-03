package models.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import models.Location;
import models.Park;
import models.Vehicle;
import models.dao.requetes.RequeteInsertPark;
import models.dao.requetes.RequeteSelectParkInProgress;
import models.dao.requetes.RequeteUpdateParkInProgress;

public class DaoPark extends DaoModele<Park>{
	

	@Override
	public void create(Park donnees) throws SQLException {
		// TODO Auto-generated method stub
		
	}
	
	public int create(String... id) throws SQLException {
        try {
            return update(new RequeteInsertPark(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion du stationnement", e);
        }
	}

	@Override
	public void update(Park donnees) throws SQLException {
		// TODO Auto-generated method stub
		
	}
	
	public void update(String... id) throws SQLException {
        try {
            update(new RequeteUpdateParkInProgress(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'update du stationnement", e);
        }
	}

	@Override
	public void delete(Park donnees) throws SQLException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Park findById(String... id) throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Park> findAll() throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}
	
	public Park findInProgress(String... id) throws SQLException {
		return findById(new RequeteSelectParkInProgress(), id);
	}

	@Override
	protected Park creerInstance(ResultSet curseur) throws SQLException {

	    int idPark = curseur.getInt("IdStationnement");
	    Date startPark = new Date(curseur.getTimestamp("DebutStationnement").getTime());

	    String statut = curseur.getString("Statut");
	    int estimatedTime = curseur.getInt("DuréeEstimée");
	    int parkType = curseur.getInt("TypeStationnement");

	    int idLocation = curseur.getInt("IdLieu");
	    String immat = curseur.getString("Immat");

	    DaoLocation daoLocation = new DaoLocation();
	    DaoVehicle daoVehicle = new DaoVehicle();

	    Location location = null;
	    Vehicle vehicle = null;

	    if (idLocation != 0) {
	        location = daoLocation.findById(String.valueOf(idLocation));
	    }
	    if (immat != null) {
	        vehicle = daoVehicle.findById(immat);
	    }
	    
	    return new Park(idPark, startPark, statut, parkType, estimatedTime, location, vehicle);
	}

	
	
}
