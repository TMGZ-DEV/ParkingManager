package services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.util.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.DefaultComboBoxModel;

import com.mysql.cj.jdbc.MysqlDataSource;

import models.ColumnMetaData;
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
	
	
	
	// -------------------------------------------------------//
	// 						  ADMIN							  //
	// -------------------------------------------------------//
	
	
	public List<String> getTablesNames() throws SQLException{
		List<String> tables = new ArrayList<>();	
		Statement statement = this.getConnectionDB().createStatement();
		String sqlQuery = "SELECT name FROM sys.tables ORDER BY name";
		ResultSet resQuery = statement.executeQuery(sqlQuery);
		while (resQuery.next()) {
			tables.add(resQuery.getString(1));
		}
		return tables;
	}
	
    public static class TableRef {
        private final String _schema;
        private final String _name;
        
        public TableRef(String schema, String name) { 
        	this._schema = schema; 
        	this._name = name; 
        }
        
        public String getSchema() { 
        	return this._schema; 
        }
        public String getName() {
        	return this._name; 
        }
        @Override 
        public String toString() { 
        	return this._name; 
        } 
    }
    
    public static class RefItem {
        public final Object _id;
        public final String _label; 
        
        public RefItem(Object id, String label) { 
        	this._id = id; 
        	this._label = label; 
        }
        @Override 
        public String toString() { 
        	return this._label; 
        }
    }
    
    private static final Map<String, String> _fkLabelCol = new HashMap<>();
    static {
    	_fkLabelCol.put("contact", "Mail");
    	_fkLabelCol.put("vehicule", "Immat"); 
    	_fkLabelCol.put("zoneparking", "TypeZone");
    	_fkLabelCol.put("typeabonnement", "Label");
    }
    private static String fkKey(String schema, String table) {
        return (schema + "." + table).toLowerCase();
    }

    
	
    public List<TableRef> getTables() {
        List<TableRef> list = new ArrayList<>();
        String sql = "SELECT s.name AS schema_name, t.name AS table_name " +
            "FROM sys.tables t JOIN sys.schemas s ON t.schema_id = s.schema_id " +
            "ORDER BY s.name, t.name";
		try {
	        Statement statement = getConnectionDB().createStatement();
	        ResultSet rs = statement.executeQuery(sql);
	        while (rs.next()) list.add(new TableRef(rs.getString(1), rs.getString(2)));
		} catch (SQLException e) {
			e.printStackTrace();
		}
        return list;
    }

    public List<ColumnMetaData> getColumns(String schema, String table) throws Exception {
        List<ColumnMetaData> cols = new ArrayList<>();
        DatabaseMetaData md = this.getConnectionDB().getMetaData();

        try (ResultSet rs = md.getColumns(null, schema, table, null)) {
            while (rs.next()) {
                ColumnMetaData c = new ColumnMetaData(
                    rs.getString("COLUMN_NAME"),
                    rs.getInt("DATA_TYPE"),
                    rs.getString("TYPE_NAME"),
                    rs.getInt("COLUMN_SIZE"),
                    rs.getInt("DECIMAL_DIGITS"),
                    "YES".equalsIgnoreCase(rs.getString("IS_NULLABLE")),
                    "YES".equalsIgnoreCase(rs.getString("IS_AUTOINCREMENT"))
                );
                cols.add(c);
            }
        }

        Map<String, String[]> fk = new HashMap<>();
        try (ResultSet rs = md.getImportedKeys(null, schema, table)) {
            while (rs.next()) {
                fk.put(rs.getString("FKCOLUMN_NAME"),
                       new String[]{rs.getString("PKTABLE_NAME"), rs.getString("PKCOLUMN_NAME")});
            }
        }
        for (ColumnMetaData c : cols) {
            String[] ref = fk.get(c.getName());
            if (ref != null) { c.setFkTable(ref[0]); c.setFkColumn(ref[1]); }
        }
        return cols;
    }

    private static String getPrimaryKeyColumn(Connection cn, String schema, String table) throws Exception {
        DatabaseMetaData md = cn.getMetaData();
        String pk = null; 
        int Seq = Integer.MAX_VALUE;
        
        try (ResultSet rs = md.getPrimaryKeys(null, schema, table)) {
            while (rs.next()) {
                int seq = rs.getShort("KEY_SEQ");
                String col = rs.getString("COLUMN_NAME");
                if (seq < Seq) { 
                	Seq = seq; 
                	pk = col; 
                }
            }
        }
        return pk;
    }
    
    public List<String> getPrimaryKeyColumns(String schema, String table) throws Exception {
        List<String> cols = new ArrayList<>();
        DatabaseMetaData md = this.getConnectionDB().getMetaData();
        
        class PK { 
        	short seq; 
        	String col; 
        	
        	PK(short s, String c){
        		seq=s;
        		col=c;
        	} 
        }
        
        List<PK> list = new ArrayList<>();
        try (ResultSet rs = md.getPrimaryKeys(null, schema, table)) {
            while (rs.next()) {
            	list.add(new PK(rs.getShort("KEY_SEQ"), rs.getString("COLUMN_NAME")));
            }
        }
        list.sort(Comparator.comparingInt(p -> p.seq));
        for (PK p : list) {
        	cols.add(p.col);
        }
        return cols;
    }

    private static String getColumnForComboBox(Connection cn, String schema, String table, String pkCol) throws Exception {
        class Col { 
        	int pos; 
        	String name; 
        	
        	Col(int p,String n){
        		pos=p;
        		name=n;
        	} 
        }
        
        List<Col> cols = new ArrayList<>();
        try (ResultSet rs = cn.getMetaData().getColumns(null, schema, table, null)) {
            while (rs.next()) {
            	cols.add(new Col(rs.getInt("ORDINAL_POSITION"), rs.getString("COLUMN_NAME")));
            }
        }
        cols.sort(Comparator.comparingInt(c -> c.pos));
        if (cols.isEmpty()) {
        	throw new IllegalStateException("Aucune colonne pour " + schema + "." + table);
        }
        if (pkCol != null) {
            for (Col c : cols) {
            	if (!c.name.equalsIgnoreCase(pkCol)) {
            		return c.name;
            	}
            }
            return cols.get(0).name;
        } else {
            return (cols.size() >= 2) ? cols.get(1).name : cols.get(0).name;
        }
    }

    public DefaultComboBoxModel<RefItem> getRefItemsForFk(String schema, String fkTable) throws Exception {
        Connection cn = this.getConnectionDB();
        String pk = getPrimaryKeyColumn(cn, schema, fkTable);
        String override = _fkLabelCol.get(fkKey(schema, fkTable));
        String labelCol = (override != null) ? override : getColumnForComboBox(cn, schema, fkTable, pk);
        String idCol = (pk != null ? pk : labelCol);

        DefaultComboBoxModel<RefItem> model = new DefaultComboBoxModel<>();
        String sql = "SELECT [" + idCol + "], [" + labelCol + "] FROM [" + schema + "].[" + fkTable + "] ORDER BY 2";
        try (Statement st = cn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
            	model.addElement(new RefItem(rs.getObject(1), rs.getString(2)));
            }
        }
        return model;
    }


    public void insertRow(String schema, String table, List<ColumnMetaData> cols, Map<String, Object> values) throws Exception {
        List<ColumnMetaData> insertable = new ArrayList<>();
        for (ColumnMetaData c : cols) {
        	if (!c.isAutoIncrement()) {
        		insertable.add(c);
        	}
        }

        StringBuilder sbCols = new StringBuilder();
        StringBuilder sbVals = new StringBuilder();
        for (int i = 0; i < insertable.size(); i++) {
            if (i > 0) { 
            	sbCols.append(", "); 
            	sbVals.append(", "); 
            }
            sbCols.append("[").append(insertable.get(i).getName()).append("]");
            sbVals.append("?");
        }
        String sql = "INSERT INTO [" + schema + "].[" + table + "] (" + sbCols + ") VALUES (" + sbVals + ")";

        PreparedStatement ps = this.getConnectionDB().prepareStatement(sql);

       for (int i = 0; i < insertable.size(); i++) {
           ColumnMetaData c = insertable.get(i);
           Object v = values.get(c.getName());
           setParam(ps, i + 1, c, v);
       }
       ps.executeUpdate();
    }
    
    public void deleteByPk(String schema, String table, List<String> pkCols, Object[] pkVals) throws Exception {
        if (pkCols == null || pkVals == null || pkCols.size() != pkVals.length) {
            throw new IllegalArgumentException("PK cols/vals mismatch");
        }

        Map<String, ColumnMetaData> meta = new HashMap<>();
        for (ColumnMetaData c : getColumns(schema, table)) meta.put(c.getName(), c);

        StringBuilder where = new StringBuilder();
        for (int i = 0; i < pkCols.size(); i++) {
            if (i > 0) {
            	where.append(" AND ");
            }
            where.append("[").append(pkCols.get(i)).append("]=?");
        }
        String sql = "DELETE FROM [" + schema + "].[" + table + "] WHERE " + where;
        try (PreparedStatement ps = this.getConnectionDB().prepareStatement(sql)) {
            for (int i = 0; i < pkCols.size(); i++) {
                ColumnMetaData c = meta.get(pkCols.get(i));
                setParam(ps, i + 1, c, pkVals[i]);
            }
            ps.executeUpdate();
        }
    }
    
    public void updateRow(String schema, String table, List<ColumnMetaData> cols,
            Map<String,Object> values, List<String> pkCols, Object[] pkVals) throws Exception {

    		Map<String, ColumnMetaData> byName = new HashMap<>();
    		for (ColumnMetaData c : cols) byName.put(c.getName(), c);

    		List<String> setCols = new ArrayList<>();
    		for (ColumnMetaData c : cols) {
    			if (c.isAutoIncrement()) continue;
    			if (pkCols.stream().anyMatch(pk -> pk.equalsIgnoreCase(c.getName()))) continue;
    			if (values.containsKey(c.getName())) setCols.add(c.getName());
    		}
    		if (setCols.isEmpty()) {
    			return;
    		}

    		StringBuilder sbSet = new StringBuilder();
    		for (int i = 0; i < setCols.size(); i++) {
    			if (i > 0) sbSet.append(", ");
    			sbSet.append("[").append(setCols.get(i)).append("]=?");
    		}
    		StringBuilder sbWhere = new StringBuilder();
    		for (int i = 0; i < pkCols.size(); i++) {
    			if (i > 0) sbWhere.append(" AND ");
    			sbWhere.append("[").append(pkCols.get(i)).append("]=?");
    		}

    		String sql = "UPDATE [" + schema + "].[" + table + "] SET " + sbSet + " WHERE " + sbWhere;
    		try (PreparedStatement ps = this.getConnectionDB().prepareStatement(sql)) {
    			int idx = 1;
    			for (String col : setCols) {
    				setParam(ps, idx++, byName.get(col), values.get(col));
    			}
    			for (int i = 0; i < pkCols.size(); i++) {
    				setParam(ps, idx++, byName.get(pkCols.get(i)), pkVals[i]);
    			}
    			ps.executeUpdate();
    		}
    }

    private void setParam(PreparedStatement ps, int idx, ColumnMetaData c, Object v) throws Exception {
        if (v == null || (v instanceof String && ((String) v).trim().isEmpty())) {
            ps.setNull(idx, c.getJdbcType());
            return;
        }

        switch (c.getJdbcType()) {
            // ---------- Numériques ----------
            case Types.DECIMAL:
            case Types.NUMERIC: {
                BigDecimal bd = toBigDecimalStrict(v.toString(), c.getSize(), c.getScale());
                ps.setBigDecimal(idx, bd);
                break;
            }
            case Types.TINYINT:    { 
            	long n = parseLongStrict(v.toString()); if (n<0||n>255) throw new IllegalArgumentException("TINYINT 0..255 attendu"); ps.setInt(idx,(int)n); break; }
            case Types.SMALLINT:   { long n = parseLongStrict(v.toString()); if (n<Short.MIN_VALUE||n>Short.MAX_VALUE) throw new IllegalArgumentException("SMALLINT hors borne"); ps.setShort(idx,(short)n); break; }
            case Types.INTEGER:    { long n = parseLongStrict(v.toString()); if (n<Integer.MIN_VALUE||n>Integer.MAX_VALUE) throw new IllegalArgumentException("INT hors borne"); ps.setInt(idx,(int)n); break; }
            case Types.BIGINT:     { long n = parseLongStrict(v.toString()); ps.setLong(idx,n); break; }

            // ---------- Booléen ----------
            case Types.BOOLEAN:
            case Types.BIT: {
                boolean b = parseBooleanFlexible(v.toString());
                ps.setBoolean(idx, b);
                break;
            }

            // ---------- Temps / Date / Datetime ----------
            case Types.TIME: {
                if (v instanceof Time) { ps.setTime(idx, (Time) v); break; }
                ps.setTime(idx, toSqlTime(v.toString()));
                break;
            }
            case Types.DATE: {
                if (v instanceof Date) { ps.setDate(idx, (java.sql.Date) v); break; }
                if (v instanceof Date) { ps.setDate(idx, (java.sql.Date) v); break; }
                if (v instanceof LocalDate) { ps.setDate(idx, (java.sql.Date) v); break; }
                ps.setDate(idx, toSqlDate(v.toString()));
                break;
            }
            case Types.TIMESTAMP:
            case Types.TIMESTAMP_WITH_TIMEZONE: {
                if (v instanceof Timestamp) {
                    ps.setTimestamp(idx, (Timestamp) v);
                    break;
                }
                if (v instanceof Date) {
                    ps.setTimestamp(idx, new Timestamp(((Date) v).getTime()));
                    break;
                }
                if (v instanceof LocalDateTime) {
                    ps.setTimestamp(idx, Timestamp.valueOf((LocalDateTime) v));
                    break;
                }
                ps.setTimestamp(idx, toSqlTimestamp(v.toString()));
                break;
            }

            // ---------- Par défaut ----------
            default:
                ps.setObject(idx, v); // varchar/nvarchar, etc.
        }
    }

    // ---------- Helpers ----------

    
    private static final String[] DATE_PATTERNS = {
    		"yyyy-MM-dd", "dd/MM/yyyy", "yyyy/MM/dd"
    	};
    private static final String[] DATETIME_PATTERNS = {
    	   "yyyy-MM-dd HH:mm", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm", "yyyy-MM-dd'T'HH:mm:ss",
    	    "dd/MM/yyyy HH:mm", "dd/MM/yyyy HH:mm:ss"
    	};

    private static java.sql.Date toSqlDate(String s) {
    	String in = s.trim();
    	for (String p : DATE_PATTERNS) {
    		try { 
    			return (java.sql.Date) new Date(new SimpleDateFormat(p).parse(in).getTime()); 
    		} catch (ParseException ignored) {}
    	}
    	throw new IllegalArgumentException("Date invalide: " + s + " (formats acceptés: yyyy-MM-dd, dd/MM/yyyy)");
    }

    private static Timestamp toSqlTimestamp(String s) {
        String in = s.trim();
        for (String p : DATETIME_PATTERNS) {
            try {
                Date d = (Date) new SimpleDateFormat(p).parse(in);
                return new Timestamp(d.getTime());
            } catch (ParseException ignore) {}
        }
        try {
            Date d = (Date) new SimpleDateFormat("yyyy-MM-dd").parse(in);
            return new Timestamp(d.getTime());
        } catch (ParseException ignore) {}
        throw new IllegalArgumentException("Datetime invalide: " + s + " (ex: 2025-06-10 14:30)");
    }
    
    private static BigDecimal toBigDecimalStrict(String s, int precision, int scale) {
        String norm = s.trim().replace(',', '.');
        BigDecimal bd;
        try {
            bd = new BigDecimal(norm);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Nombre décimal invalide: " + s);
        }
        try {
            bd = bd.setScale(Math.max(0, scale), RoundingMode.UNNECESSARY);
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException("Trop de décimales (attendu " + scale + ").");
        }
        int intDigits = bd.precision() - bd.scale();
        int maxInt = Math.max(0, precision - scale);
        if (intDigits > maxInt) {
            throw new IllegalArgumentException(
                "Valeur trop grande pour DECIMAL(" + precision + "," + scale + "). Max " +
                (maxInt == 0 ? "0." + "9".repeat(Math.max(0, scale))
                             : "9".repeat(maxInt) + (scale > 0 ? "." + "9".repeat(scale) : ""))
            );
        }
        return bd;
    }
    
    private static long parseLongStrict(String s) {
        try { return Long.parseLong(s.trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Entier invalide: " + s); }
    }

    private static boolean parseBooleanFlexible(String s) {
        String t = s.trim().toLowerCase();
        return t.equals("1") || t.equals("true") || t.equals("vrai") || t.equals("yes") || t.equals("oui");
    }

    private static Time toSqlTime(String s) {
        String[] pats = {"HH:mm", "HH:mm:ss", "HH:mm:ss.SSS", "HH:mm:ss.SSSSSS", "HH:mm:ss.SSSSSSS"};
        for (String p : pats) {
            try {
                return Time.valueOf(LocalTime.parse(s.trim(), DateTimeFormatter.ofPattern(p)));
            } catch (Exception ignore) {}
        }
        return Time.valueOf(LocalTime.parse(s.trim()));
    }
    


	
	
}
