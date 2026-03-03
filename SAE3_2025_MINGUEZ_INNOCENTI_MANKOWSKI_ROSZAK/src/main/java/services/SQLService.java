package services;

import java.sql.Connection;
import java.sql.SQLException;
import com.mysql.cj.jdbc.MysqlDataSource;

public class SQLService {
	
	private static Connection _connection = null;
	
	private SQLService() {}
	
	public static void connect() {
        closeQuietly();
        try {
        	MysqlDataSource db = new MysqlDataSource();
            db.setServerName(ConfigProperties.get("DB_HOST"));
            db.setPortNumber(Integer.parseInt(ConfigProperties.get("DB_PORT")));
            db.setDatabaseName(ConfigProperties.get("DB_NAME"));
            db.setUser(ConfigProperties.get("DB_USER"));
            db.setPassword(ConfigProperties.get("DB_PWD"));
            db.setAllowPublicKeyRetrieval(true);
            db.setUseSSL(false);
        	
            SQLService._connection = db.getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to open SQL connection", e);
        }
	}
	
	public static Connection getConnectionDB() {
        if (!connectionIsOk()) {
            connect();
        }
        return SQLService._connection;
	}
	
	
	private static boolean connectionIsOk() {
		try {
			return SQLService._connection != null
					&& !SQLService._connection.isClosed()
	                && SQLService._connection.isValid(2);
	    } catch (SQLException e) {
	        return false;
	    }
	}
	
    public static void closeQuietly() {
        if (SQLService._connection != null) {
            try { 
            	SQLService._connection.close(); 
            } catch (SQLException ignored) {}
            SQLService._connection = null;
        }
    }
	
	
}
