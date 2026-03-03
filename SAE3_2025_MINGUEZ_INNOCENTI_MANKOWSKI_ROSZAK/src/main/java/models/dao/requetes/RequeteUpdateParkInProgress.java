package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Park;

public class RequeteUpdateParkInProgress extends Requete<Park>{

	@Override
	public String requete() {
		return "UPDATE stationnement"
	    		+ " SET FinStationnement = ?, Statut = ?"
	    		+ " WHERE IdStationnement = ?";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[0]);
			prSt.setString(2, id[1]);
			prSt.setString(3, id[2]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Park donne) {
		// TODO Auto-generated method stub
		
	}

}
