package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Contact;

public class RequeteSelectContactById extends Requete<Contact>{

	@Override
	public String requete() {
		return "SELECT IdContact, Prénom, Nom, Téléphone, Mail, MDPHash, Adresse, CodePostal, Ville, Pays, Role FROM CONTACT WHERE IdContact = ?;";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		try {
			prSt.setString(1, id[0]);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Contact donne) {
		try {
			prSt.setString(1, Integer.toString(donne.getIdContact()));
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

}
