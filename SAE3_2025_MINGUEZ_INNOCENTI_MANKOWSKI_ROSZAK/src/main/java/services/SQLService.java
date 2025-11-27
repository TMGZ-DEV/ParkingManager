package services;

import java.sql.Connection;
import java.util.Date;
import java.sql.SQLException;
import java.util.List;
import com.mysql.cj.jdbc.MysqlDataSource;

import models.Contact;
import models.Location;
import models.Park;
import models.ParkingArea;
import models.PaymentCard;
import models.Transaction;
import models.Vehicle;
import models.dao.ContactDao;
import models.dao.LocationDao;
import models.dao.ParkDao;
import models.dao.ParkingAreaDao;
import models.dao.PaymentCardDao;
import models.dao.TransactionDao;
import models.dao.VehicleDao;

public class SQLService {
	
	private static final String _serverName = "localhost";
	private static final String _port = "3306";

	
	private Connection _connection = null;
	
	public SQLService() {}
	
	public void connect() {
        closeQuietly();
        try {
        	MysqlDataSource db = new MysqlDataSource();
            db.setServerName(SQLService._serverName);
            db.setPortNumber(Integer.parseInt(SQLService._port));
            db.setDatabaseName(ConfigProperties.get("DB_NAME"));
            db.setUser(ConfigProperties.get("DB_USER"));
            db.setPassword(ConfigProperties.get("DB_PWD"));
            db.setAllowPublicKeyRetrieval(true);
            db.setUseSSL(false);
        	
            this._connection = db.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to open SQL connection", e);
        }
	}
	
	public Connection getConnectionDB() {
        if (!connectionIsOk()) {
            connect();
        }
        return this._connection;
	}
	
	
	private boolean connectionIsOk() {
		try {
			return this._connection != null
					&& !this._connection.isClosed()
	                && this._connection.isValid(2);
	    } catch (SQLException e) {
	        return false;
	    }
	}
	
    public void closeQuietly() {
        if (this._connection != null) {
            try { 
            	this._connection.close(); 
            } catch (SQLException ignored) {}
            this._connection = null;
        }
    }
	
	
    // CONTACT 
	
	public List<Contact> selectContacts() throws SQLException {
		ContactDao dao = new ContactDao();
		return dao.selectContacts(this.getConnectionDB());
	}
	
	public Contact selectContactByMail(String mail) throws SQLException{
		ContactDao dao = new ContactDao();
		return dao.selectContactByMail(this.getConnectionDB(), mail);
	}
	
	public Contact selectContactById(int idContact) throws SQLException {
		ContactDao dao = new ContactDao();
		return dao.selectContactById(this.getConnectionDB(), idContact);
	}
	
	
	public void insertContact(Contact contact) throws SQLException {
        ContactDao dao = new ContactDao();
        dao.createContact(this.getConnectionDB(), contact); 
	}
	
	public void updateContact(Contact contact) throws SQLException {
		ContactDao dao = new ContactDao();
		dao.updateContact(this.getConnectionDB(), contact);
	}
	
	public void updatePasswordHashByMail(String mail, String newHash) throws SQLException {
	    ContactDao dao = new ContactDao();
	    dao.updatePasswordByMail(this.getConnectionDB(), mail, newHash);
	}
	
	// PAYMENT CARD
	
	public List<PaymentCard> selectPaymentCardsByContactId(int idContact) throws SQLException {
		PaymentCardDao dao = new PaymentCardDao();
		return dao.selectPaymentCardsByContactId(this.getConnectionDB(), this,idContact);
	}
	
	public PaymentCard selectPaymentCardById(int idPaymentCard) throws SQLException{
		PaymentCardDao dao = new PaymentCardDao();
		return dao.selectPaymentCardById(this.getConnectionDB(), this, idPaymentCard);
	}
	
	public void insertPaymentCard(int idContact, PaymentCard card) throws SQLException {
		PaymentCardDao dao = new PaymentCardDao();
		dao.createPaymentCard(this.getConnectionDB(), card, idContact);
	}
	
	public void updatePaymentCard(int idPaymentCard, int mm, int yy, String status) throws SQLException {
        PaymentCardDao dao = new PaymentCardDao();
        dao.updatePaymentCard(this.getConnectionDB(), idPaymentCard, mm, yy, status);
    }

    public void deletePaymentMethod(int idPaymentMethod) throws SQLException {
        PaymentCardDao dao = new PaymentCardDao();
        dao.deletePaymentCard(this.getConnectionDB(), idPaymentMethod);
    }
    
	
    // VEHICLE
    
	public List<Vehicle> selectVehiclesByContact(Contact contact) throws SQLException {
		VehicleDao dao = new VehicleDao();
		return dao.selectVehiclesByContact(this.getConnectionDB(), contact, contact.getIdContact());
	}
	
	public Vehicle selectVehicleByImmat(String immat, Contact contact) throws SQLException {
		VehicleDao dao = new VehicleDao();
		return dao.selectVehicleByImmat(this.getConnectionDB(), immat, contact);
	}	

	public void deleteVehicle(Vehicle vehicle) throws SQLException {
		VehicleDao dao = new VehicleDao();
		dao.deleteVehicle(this.getConnectionDB(), vehicle.getImmat());
	}
	
	public void insertVehicle(Vehicle vehicle) throws SQLException{
		VehicleDao dao = new VehicleDao();
		dao.insertVehicle(this.getConnectionDB(), vehicle);
	}

	public void updateVehicle(Vehicle vehicle) throws SQLException {
	    VehicleDao dao = new VehicleDao();
	    dao.updateVehicle(this.getConnectionDB(), vehicle);
	}
	
	public void setVehicleAsDefault(Vehicle vehicle) throws SQLException {
	    VehicleDao dao = new VehicleDao();
	    Connection con = this.getConnectionDB();	    
	    try {
	        dao.resetDefaultsForContact(con, vehicle.getIdContact().getIdContact());
	        
	        vehicle.setDefault(true);
	        dao.updateVehicle(con, vehicle);
	        
	    } catch (SQLException e) {
	        e.printStackTrace();
	        throw e; 
	    }
	    
	}
	// LOCATION
	
	public int insertStationnementLocation(String immat, Date arrivee, int dureeEstimee, int typeLocation, int idLieu) throws SQLException {
		ParkDao dao = new ParkDao();
		 return dao.insertStationnementLocation(this.getConnectionDB(), immat, arrivee, dureeEstimee, typeLocation, idLieu);
	}
	
	public Location selectLocationByName(String name) throws SQLException {
		LocationDao dao = new LocationDao();
		return dao.selectLocationByName(this.getConnectionDB(), this, name);
	}
	
	public Location selectLocationById(int idLocation) throws SQLException {
		LocationDao dao = new LocationDao();
		return dao.selectLocationById(this.getConnectionDB(), this, idLocation);
	}
	
	public List<Location> selectParkings() throws SQLException {
		LocationDao dao = new LocationDao();
		return dao.selectParkings(this.getConnectionDB(), this);
	}
	
	// PARK
	
	public Park selectParkEnCours(Contact contact) throws SQLException {
		ParkDao dao = new ParkDao();
		return dao.selectParkEnCours(this.getConnectionDB(), this, contact);
	}
	
	public void updateStationnementEnCours(int idStationnement, Date depart, String statut) throws SQLException {
		ParkDao dao = new ParkDao();
		dao.updateStationnementEnCours(this.getConnectionDB(), idStationnement, depart, statut);
	}
	
	// PARKING AREA
	
	public List<ParkingArea> selectParkingAreas(int idParking) throws SQLException {
		ParkingAreaDao dao = new ParkingAreaDao();
		return dao.selectParkingAreas(this.getConnectionDB(), idParking);
	}

	// TRANSACTION
	public void insertTransaction(Transaction transaction) throws SQLException {
		TransactionDao dao = new TransactionDao();
		dao.insertTransaction(this.getConnectionDB(), transaction);
	}
	


	
	
}
