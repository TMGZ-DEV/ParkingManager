package models.dao.requetes;

import java.sql.PreparedStatement;

import models.Contact;

public class RequeteCountAdmins extends Requete<Contact> {

    @Override
    public String requete() {
        return "SELECT COUNT(*) FROM contact WHERE Role = 'admin'";
    }

    @Override
    public void parametres(PreparedStatement prSt, String... id) {
        // Pas de paramètres nécessaires
    }

    @Override
    public void parametres(PreparedStatement prSt, Contact donne) {
        // Pas de paramètres nécessaires
    }
}