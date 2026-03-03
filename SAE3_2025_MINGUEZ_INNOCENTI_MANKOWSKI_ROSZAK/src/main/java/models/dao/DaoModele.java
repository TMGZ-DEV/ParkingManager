package models.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import models.dao.requetes.Requete;
import services.SQLService;

public abstract class DaoModele<T> implements Dao<T> {

	protected abstract T creerInstance(ResultSet curseur) throws SQLException;

	protected List<T> select(PreparedStatement prSt) throws SQLException {
		List<T> elements = new ArrayList<>();
		ResultSet rs = null;

		try {
			rs = prSt.executeQuery();

			while (rs.next()) {
				T instance = creerInstance(rs);
				elements.add(instance);
			}
		} finally {
			if (rs != null) {
				rs.close();
			}
			if (prSt != null) {
				prSt.close();
			}
		}
		return elements;
	}

	public int update(Requete<T> req, T donne) throws SQLException {
		PreparedStatement prSt = null;
		int nbLignes = 0;

		try {
			String sqlQuery = req.requete();
			prSt = SQLService.getConnectionDB().prepareStatement(sqlQuery, Statement.RETURN_GENERATED_KEYS);

			req.parametres(prSt, donne);
			nbLignes = prSt.executeUpdate();

			if (sqlQuery.contains("INSERT")) {
				ResultSet keys = prSt.getGeneratedKeys();
				if (keys.next()) {
					return keys.getInt(1);
				}
			}
		} finally {
			if (prSt != null) {
				prSt.close();
			}
		}
		return nbLignes;
	}

	public int update(Requete<T> req, String... id) throws SQLException {
		PreparedStatement prSt = null;
		int nbLignes = 0;

		try {
			String sqlQuery = req.requete();
			prSt = SQLService.getConnectionDB().prepareStatement(sqlQuery, Statement.RETURN_GENERATED_KEYS);

			req.parametres(prSt, id);
			nbLignes = prSt.executeUpdate();

			if (sqlQuery.contains("INSERT")) {
				ResultSet keys = prSt.getGeneratedKeys();
				if (keys.next()) {
					return keys.getInt(1);
				}
			}
		} finally {
			if (prSt != null) {
				prSt.close();
			}
		}
		return nbLignes;
	}

	public List<T> find(Requete<T> req, String... id) throws SQLException {
		String sqlQuery = req.requete();

		PreparedStatement prSt = SQLService.getConnectionDB().prepareStatement(sqlQuery);
		req.parametres(prSt, id);

		return select(prSt);
	}

	public T findById(Requete<T> req, String... id) throws SQLException {
		List<T> results = find(req, id);

		if (results == null || results.isEmpty()) {
			return null;
		}

		return results.get(0);
	}
}
