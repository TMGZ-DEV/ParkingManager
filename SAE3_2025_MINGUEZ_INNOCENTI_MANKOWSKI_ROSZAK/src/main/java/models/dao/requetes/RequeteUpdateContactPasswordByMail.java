package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Contact;

public class RequeteUpdateContactPasswordByMail extends Requete<Contact>{

	@Override
	public String requete() {
		return "UPDATE contact SET MDPHash = ? WHERE Mail = ?";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[1]);
			prSt.setString(2, id[0]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Contact donne) {
		// TODO Auto-generated method stub
		
	}

}
