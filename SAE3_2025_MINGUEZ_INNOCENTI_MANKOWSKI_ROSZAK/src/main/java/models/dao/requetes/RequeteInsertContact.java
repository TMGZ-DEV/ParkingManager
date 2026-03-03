package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Contact;

public class RequeteInsertContact extends Requete<Contact>{

	@Override
	public String requete() {
		return "INSERT INTO contact (Prénom, Nom, Téléphone, Mail, MDPHash, Role) VALUES (?, ?, ?, ?, ?, ?)";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[1]);
			prSt.setString(2, id[2]);
			prSt.setString(3, id[3]);
			prSt.setString(4, id[4]);
			prSt.setString(5, id[5]);
			prSt.setString(6, id[6]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Contact donne) {
		try {
			prSt.setString(1, donne.getFirstName());
			prSt.setString(2, donne.getLastName());
			prSt.setString(3, donne.getPhone());
			prSt.setString(4, donne.getMail());
			prSt.setString(5, donne.getPasswordHash());
			prSt.setString(6, donne.getRole());
		} catch (SQLException e) {
			e.printStackTrace();
		}		
	}

}
