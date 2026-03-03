package models.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import models.Location;
import models.dao.requetes.RequeteSelectLocationById;
import models.dao.requetes.RequeteSelectLocationByName;
import models.dao.requetes.RequeteSelectParking;
import models.dao.requetes.RequeteSelectArea;
import models.dao.requetes.RequeteUpdateWithdrawAPlaceParking;
import models.dao.requetes.RequeteUpdateAddAPlaceParking;
import models.dao.requetes.RequeteSelectAllLocation;

public class DaoLocation extends DaoModele<Location> {

	@Override
	public void create(Location donnees) throws SQLException {
		// TODO Auto-generated method stub

	}

	@Override
	public void update(Location donnees) throws SQLException {
		// TODO Auto-generated method stub

	}

	@Override
	public void delete(Location donnees) throws SQLException {
		// TODO Auto-generated method stub

	}

	public void withdrawAPlace(Location donnees) throws SQLException {
		update(new RequeteUpdateWithdrawAPlaceParking(), donnees);
	}

	public void addAPlace(Location donnees) throws SQLException {
		update(new RequeteUpdateAddAPlaceParking(), donnees);
	}

	@Override
	public Location findById(String... id) throws SQLException {
		return findById(new RequeteSelectLocationById(), id);
	}

	public Location findByName(String... id) throws SQLException {
		return findById(new RequeteSelectLocationByName(), id);
	}

	public List<Location> findAllParking() throws SQLException {
		return find(new RequeteSelectParking());
	}

	public List<Location> findAllArea() throws SQLException {
		return find(new RequeteSelectArea());
	}

	@Override
	public List<Location> findAll() throws SQLException {
		return find(new RequeteSelectAllLocation());
	}

	@Override
	protected Location creerInstance(ResultSet curseur) throws SQLException {
		int idLocation = curseur.getInt("IdLieu");
		String label = curseur.getString("Label");
		String address = curseur.getString("Adresse");
		String city = curseur.getString("Ville");
		String postalCode = curseur.getString("CodePostal");
		double height = curseur.getDouble("Hauteur");
		int typePark = curseur.getInt("TypeStationnement");
		double longi = curseur.getDouble("Longitude");
		double lat = curseur.getDouble("Latitude");
		int nbPlace = curseur.getInt("NbPlace");
		String typeParking = curseur.getString("TypeParking");

		return new Location(idLocation, label, address,
				city, postalCode, height, typePark, nbPlace, typeParking, longi, lat);
	}

}
