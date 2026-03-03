package models.dao.requetes;

import java.sql.PreparedStatement;

public abstract class Requete<T> {
	
	public abstract String requete();
	
	public abstract void parametres(PreparedStatement prSt, String... id);
	
	public abstract void parametres(PreparedStatement prSt, T donne);


}
