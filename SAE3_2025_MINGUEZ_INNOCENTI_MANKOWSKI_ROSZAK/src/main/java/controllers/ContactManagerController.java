package controllers;

import java.awt.event.ActionEvent;
import java. awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java. util.List;

import javax.swing.JOptionPane;
import javax.swing. table.DefaultTableModel;

import models. Contact;
import models.dao.DaoContact;
import views.contact.ContactManager;

public class ContactManagerController implements ActionListener {

    private ContactManager view;
    private DaoContact daoContact;

    public ContactManagerController(ContactManager view) {
        this. view = view;
        this.daoContact = new DaoContact();
    }
    
    /**
     * Initialise les données de la vue
     */
    public void init() {
        loadContacts();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        try {
            switch (cmd) {
                case "Rafraîchir": 
                    refreshContacts();
                    break;
                    
                case "Retour":
                    goBack();
                    break;
                    
                case "Enregistrer":
                    saveChanges();
                    break;
                    
                default:
                    System.err.println("Commande inconnue ContactManagerController :  " + cmd);
                    break;
            }
        } catch (Exception ex) {
            ex. printStackTrace();
        }
    }
    
    // ===================================================================
    // === MÉTHODES MÉTIER ===
    // ===================================================================
    
    /**
     * Charge tous les contacts depuis la base de données
     */
    private void loadContacts() {
        DefaultTableModel model = view. getTableModel();
        model.setRowCount(0);

        try {
            List<Contact> contacts = daoContact. findAll();

            for (Contact contact :  contacts) {
                Object[] row = {
                    contact. getIdContact(),
                    contact.getFirstName(),
                    contact.getLastName(),
                    contact.getMail(),
                    contact. getPhone(),
                    contact.getRole() != null ? contact.getRole() : "user"
                };
                model. addRow(row);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Erreur lors du chargement des contacts : " + ex. getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Rafraîchit la liste des contacts
     */
    private void refreshContacts() {
        loadContacts();
        view.showMessage("Liste des contacts actualisée.",
                "Rafraîchissement", JOptionPane. INFORMATION_MESSAGE);
    }
    
    /**
     * Sauvegarde les modifications de rôles
     * Vérifie qu'il reste au moins un administrateur
     */
    private void saveChanges() {
        DefaultTableModel model = view.getTableModel();
        
        try {
            // Récupérer les rôles actuels depuis la base de données
            List<Contact> currentContacts = daoContact.findAll();
            
            // Créer une liste des modifications à effectuer
            List<RoleChange> changes = new ArrayList<>();
            
            for (int row = 0; row < model.getRowCount(); row++) {
                int idContact = (int) model.getValueAt(row, 0);
                String newRole = (String) model.getValueAt(row, 5);
                
                if (newRole != null && !newRole.isEmpty()) {
                    // Trouver le rôle actuel de ce contact
                    String currentRole = findCurrentRole(currentContacts, idContact);
                    
                    if (currentRole != null && ! currentRole.equals(newRole)) {
                        changes. add(new RoleChange(idContact, currentRole, newRole));
                    }
                }
            }
            
            // Vérifier si les modifications laisseraient au moins un admin
            if (!canApplyChanges(currentContacts, changes)) {
                view. showMessage(
                    "Impossible d'effectuer ces modifications !\n\n" +
                    "Il doit rester au moins un administrateur dans le système.",
                    "Action interdite", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Appliquer les modifications
            int updatedCount = 0;
            for (RoleChange change : changes) {
                daoContact.updateRole(change. newRole, change.idContact);
                updatedCount++;
            }

            if (updatedCount > 0) {
                view.showMessage(updatedCount + " contact(s) mis à jour avec succès ! ",
                        "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                view.showMessage("Aucune modification à enregistrer.",
                        "Information", JOptionPane. INFORMATION_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Erreur lors de la sauvegarde : " + ex. getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Trouve le rôle actuel d'un contact dans la liste
     */
    private String findCurrentRole(List<Contact> contacts, int idContact) {
        for (Contact c : contacts) {
            if (c. getIdContact() == idContact) {
                return c.getRole();
            }
        }
        return null;
    }
    
    /**
     * Vérifie si les modifications peuvent être appliquées
     * (il doit rester au moins un admin)
     */
    private boolean canApplyChanges(List<Contact> currentContacts, List<RoleChange> changes) {
        // Compter le nombre d'admins actuels
        int adminCount = 0;
        for (Contact c : currentContacts) {
            if ("admin".equalsIgnoreCase(c.getRole())) {
                adminCount++;
            }
        }
        
        // Simuler les changements
        for (RoleChange change :  changes) {
            // Si un admin est rétrogradé
            if ("admin". equalsIgnoreCase(change.currentRole) && 
                !"admin".equalsIgnoreCase(change.newRole)) {
                adminCount--;
            }
            // Si quelqu'un devient admin
            if (!"admin".equalsIgnoreCase(change.currentRole) && 
                "admin".equalsIgnoreCase(change.newRole)) {
                adminCount++;
            }
        }
        
        // Il doit rester au moins un admin
        return adminCount >= 1;
    }
    
    /**
     * Retourne à la page principale
     */
    private void goBack() {
        view. getParentView().showView("ParkingManager");
    }
    
    // ===================================================================
    // === CLASSE INTERNE POUR GÉRER LES CHANGEMENTS DE RÔLE ===
    // ===================================================================
    
    /**
     * Représente un changement de rôle à effectuer
     */
    private static class RoleChange {
        final int idContact;
        final String currentRole;
        final String newRole;
        
        RoleChange(int idContact, String currentRole, String newRole) {
            this. idContact = idContact;
            this. currentRole = currentRole;
            this. newRole = newRole;
        }
    }
}