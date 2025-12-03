package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Park;

public class RequeteInsertPark extends Requete<Park>{

	@Override
	public String requete() {
		return "INSERT INTO Stationnement (DebutStationnement, Statut, DuréeEstimée, TypeStationnement, Immat, IdLieu) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[0]);
			prSt.setString(2, id[1]);
			prSt.setString(3, id[2]);
			prSt.setString(4, id[3]);
			prSt.setString(5, id[4]);
			prSt.setString(6, id[5]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Park donne) {
		// TODO Auto-generated method stub
		
	}

}
