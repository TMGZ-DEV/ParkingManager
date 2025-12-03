package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Contact;

public class RequeteUpdateContact extends Requete<Contact>{

	@Override
	public String requete() {
		return "UPDATE Contact SET"
    			+ " Prénom = ?,"
    			+ " Nom = ?,"
    			+ " Téléphone = ?,"
    			+ " Mail = ?,"
    			+ " MDPHash = ?,"
    			+ " Adresse = ?,"
    			+ " CodePostal = ?,"
    			+ " Ville = ?,"
    			+ " Pays = ?"
    			+ " WHERE Mail = ?";
	}

	@Override
	public void parametres(PreparedStatement prSt, String... id) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void parametres(PreparedStatement prSt, Contact donne) {
		try {
			prSt.setString(1, donne.getFirstName());
			prSt.setString(2, donne.getLastName());
			prSt.setString(3, donne.getPhone());
			prSt.setString(4, donne.getMail());
			prSt.setString(5, donne.getPasswordHash());
			prSt.setString(6, donne.getAddress());
			prSt.setString(7, donne.getPostalCode());
			prSt.setString(8, donne.getCity());
			prSt.setString(9, donne.getCountry());
			prSt.setString(10, donne.getMail());
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
	}

}
