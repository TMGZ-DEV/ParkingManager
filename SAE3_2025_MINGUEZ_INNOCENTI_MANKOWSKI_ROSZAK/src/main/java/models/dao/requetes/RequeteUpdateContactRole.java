package models.dao.requetes;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import models.Contact;

public class RequeteUpdateContactRole extends Requete<Contact> {

    @Override
    public String requete() {
        return "UPDATE contact SET Role = ? WHERE IdContact = ?";
    }

    @Override
    public void parametres(PreparedStatement prSt, String...  id) {
        try {
			prSt.setString(1, id[0]);
			prSt.setInt(2, Integer. parseInt(id[1]));
		} catch (NumberFormatException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }

    @Override
    public void parametres(PreparedStatement prSt, Contact donne) {
        try {
			prSt.setString(1, donne.getRole());
			prSt. setInt(2, donne.getIdContact());
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
    }
}