package models.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import models.Contact;
import models.dao.requetes.RequeteInsertContact;
import models.dao.requetes.RequeteSelectContact;
import models.dao.requetes.RequeteSelectContactById;
import models.dao.requetes.RequeteSelectContactByMail;
import models.dao.requetes.RequeteUpdateContact;
import models.dao.requetes.RequeteUpdateContactPasswordByMail;
import models.dao.requetes.RequeteUpdateContactRole;


public class DaoContact extends DaoModele<Contact>{

	@Override
	public void create(Contact donnees) throws SQLException {
        try {
            update(new RequeteInsertContact(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion du contact", e);
        }
	}

	@Override
	public void update(Contact donnees) throws SQLException {
		if (donnees == null) {
    		throw new IllegalArgumentException("Le contact est inexistant !");
    	}
		try {
            update(new RequeteUpdateContact(), donnees);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion du contact", e);
        }
		
	}
	
	public void updatePasswordByMail(String... id) throws SQLException {
		try {
            update(new RequeteUpdateContactPasswordByMail(), id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'insertion du contact", e);
        }
	}
	
	/**
     * Met à jour le rôle d'un contact
     * @param newRole Le nouveau rôle ("user", "manager", "admin")
     * @param idContact L'identifiant du contact
     * @throws SQLException
     */
    public void updateRole(String newRole, int idContact) throws SQLException {
        try {
            update(new RequeteUpdateContactRole(), newRole, Integer.toString(idContact));
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la mise à jour du rôle", e);
        }
    }

	@Override
	public void delete(Contact donnees) throws SQLException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Contact findById(String... id) throws SQLException {
		return findById(new RequeteSelectContactById(), id);
	}
	
	public Contact findByMail(String... id) throws SQLException {
		return findById(new RequeteSelectContactByMail(), id);
	}

	@Override
	public List<Contact> findAll() throws SQLException {
		return find(new RequeteSelectContact());
	}

	@Override
	protected Contact creerInstance(ResultSet curseur) throws SQLException {
		
		int idContact = curseur.getInt("IdContact");
		String firstName = curseur.getString("Prénom");
		String lastName = curseur.getString("Nom");
		String phone = curseur.getString("Téléphone");
		String mail = curseur.getString("Mail");
		String pwdHash = curseur.getString("MDPHash");
		String address = curseur.getString("Adresse");
		String postalCode = curseur.getString("CodePostal");
		String city = curseur.getString("Ville");
		String country = curseur.getString("Pays");
		String role = curseur.getString("Role");
		
		return new Contact (idContact, firstName, lastName,
				phone, mail, pwdHash, address, postalCode,
				city, country, role);
	}

}
