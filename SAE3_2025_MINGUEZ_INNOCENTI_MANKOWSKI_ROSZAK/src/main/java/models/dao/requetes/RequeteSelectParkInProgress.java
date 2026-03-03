package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Park;

public class RequeteSelectParkInProgress extends Requete<Park>{

	@Override
	public String requete() {
		return "SELECT s.IdStationnement , s.DebutStationnement, s.Statut, s.DuréeEstimée, s.TypeStationnement, s.IdLieu, s.Immat"
				+ " FROM stationnement s"
				+ " JOIN vehicule v ON s.Immat = v.Immat"
				+ " JOIN contact c ON v.IdContact = c.IdContact"
				+ " WHERE s.Statut = ?"
				+ " AND c.IdContact = ?;";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, "EN_COURS");
			prSt.setString(2, id[0]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Park donne) {
		// TODO Auto-generated method stub
		
	}

}
