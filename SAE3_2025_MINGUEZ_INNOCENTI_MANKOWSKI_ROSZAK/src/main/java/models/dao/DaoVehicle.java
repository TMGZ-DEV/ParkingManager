package models.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import models.Vehicle;
import models.dao.requetes.RequeteSelectVehicleByImmat;
import models.dao.requetes.RequeteDeleteVehicleByImmat;
import models.dao.requetes.RequeteInsertVehicle;
import models.dao.requetes.RequeteUpdateVehicle;
import models.dao.requetes.RequeteSelectVehicleByIdContact;
import models.dao.requetes.RequeteUpdateVehicleResetDefaultByIdContact;
import models.enums.VehicleType;

public class DaoVehicle extends DaoModele<Vehicle>{


	@Override
	public void create(Vehicle donnees) throws SQLException {
        try {
            update(new RequeteInsertVehicle(), donnees);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) { 
                throw new RuntimeException("Ce véhicule existe déjà dans la base de données.", e);
            }
            throw new RuntimeException("Erreur lors de l'insertion du véhicule : " + e.getMessage(), e);
        }
	}

	@Override
	public void update(Vehicle donnees) throws SQLException {
		// TODO Auto-generated method stub
	}
	
	public void updateSetDefault(Vehicle donnees) throws SQLException {
        try {
            update(new RequeteUpdateVehicle(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'update du véhicule", e);
        }
	}

	public void updateResetDefault(String... id) throws SQLException {
        try {
            update(new RequeteUpdateVehicleResetDefaultByIdContact(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'update du véhicule", e);
        }
	}
	
	@Override
	public void delete(Vehicle donnees) throws SQLException {
		// TODO Auto-generated method stub
	}
	
	public void delete(String... id) throws SQLException {
        try {
            update(new RequeteDeleteVehicleByImmat(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression du véhicule", e);
        }
		
	}

	@Override
	public Vehicle findById(String... id) throws SQLException {
		return findById(new RequeteSelectVehicleByImmat(), id);
	}
	
	public List<Vehicle> findByIdContact(String... id) throws SQLException {
		return find(new RequeteSelectVehicleByIdContact(), id);
	}

	@Override
	public List<Vehicle> findAll() throws SQLException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected Vehicle creerInstance(ResultSet curseur) throws SQLException {

	    String immat = curseur.getString("Immat");
	    double hauteur = curseur.getDouble("Hauteur");
	    String typeLabel = curseur.getString("TypeLabel");
	    int idContact = curseur.getInt("IdContact");
	    int isDefault = curseur.getInt("Defaut");


	    return new Vehicle(immat, hauteur, VehicleType.fromDescription(typeLabel), idContact, isDefault);
	}


}
