package models.dao.requetes;

import java.sql.PreparedStatement;

import models.Contact;

public class RequeteSelectContact extends Requete<Contact>{

	@Override
	public String requete() {
		return "SELECT IdContact, Prénom, Nom, Téléphone, Mail, MDPHash, Adresse, CodePostal, Ville, Pays, Role FROM contact";
	}
	
	@Override
	public void parametres(PreparedStatement prSt, String... id) {

	}
	
	@Override
	public void parametres(PreparedStatement prSt, Contact donne) {
		
	}

}
