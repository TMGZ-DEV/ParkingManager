package models;

/**
 * Modèle représentant un signalement fait par un utilisateur.
 * Correspond à la table SIGNALEMENT dans la base de données.
 */
public class Report {

    private int idSignalement;
    private String titre;
    private String contenu;
    private String dateCreation;
    private String statut;
    private int idContact;
    private Integer idLocation; // FK vers Lieu (nullable)

    public Report() {
    }

    public Report(String titre, String contenu, int idContact) {
        this.titre = titre;
        this.contenu = contenu;
        this.idContact = idContact;
        this.statut = "En attente";
        this.idLocation = null;
    }

    public Report(String titre, String contenu, int idContact, Integer idLocation) {
        this.titre = titre;
        this.contenu = contenu;
        this.idContact = idContact;
        this.statut = "En attente";
        this.idLocation = idLocation;
    }

    public Report(int idSignalement, String titre, String contenu,
            String dateCreation, String statut, int idContact, Integer idLocation) {
        this.idSignalement = idSignalement;
        this.titre = titre;
        this.contenu = contenu;
        this.dateCreation = dateCreation;
        this.statut = statut;
        this.idContact = idContact;
        this.idLocation = idLocation;
    }

    // Getters et Setters

    public int getIdSignalement() {
        return idSignalement;
    }

    public void setIdSignalement(int idSignalement) {
        this.idSignalement = idSignalement;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getContenu() {
        return contenu;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public String getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(String dateCreation) {
        this.dateCreation = dateCreation;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdContact() {
        return idContact;
    }

    public void setIdContact(int idContact) {
        this.idContact = idContact;
    }

    public Integer getIdLocation() {
        return idLocation;
    }

    public void setIdLocation(Integer idLocation) {
        this.idLocation = idLocation;
    }

    @Override
    public String toString() {
        return "Report{" +
                "idSignalement=" + idSignalement +
                ", titre='" + titre + '\'' +
                ", contenu='" + contenu + '\'' +
                ", dateCreation='" + dateCreation + '\'' +
                ", statut='" + statut + '\'' +
                ", idContact=" + idContact +
                ", idLocation=" + idLocation +
                '}';
    }
}
