package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JOptionPane;

import models.Contact;
import models.Vehicle;
import models.enums.VehicleType;
import services.SQLService;
import views.profile.VehicleAddDialog;

public class VehicleAddController implements ActionListener {

	private VehicleAddDialog view;
    private SQLService serviceSQL;
    private Contact contact;
    
    public VehicleAddController(VehicleAddDialog view, SQLService serviceSQL, Contact contact) {
        this.view = view;
        this.serviceSQL = serviceSQL;
        this.contact = contact;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("Ajouter".equals(cmd)) {
            AddVehicle();
        }
    }
    
    private void AddVehicle() {
        String immatriculation = view.getTxtImmatriculation().getText().trim();
        String hauteurStr = view.getTxtHauteur().getText().trim();
        VehicleType type = (VehicleType) view.getComboType().getSelectedItem();

        if (immatriculation.contains("_") || immatriculation.isEmpty() || hauteurStr.isEmpty()) {
            view.showMessage(
                    "Veuillez remplir tous les champs correctement.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        double hauteur;
        try {
            hauteurStr = hauteurStr.replace(',', '.');
            hauteur = Double.parseDouble(hauteurStr);
        } catch (NumberFormatException ex) {
            view.showMessage(
                    "La hauteur doit être un nombre valide.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        try {
            List<Vehicle> vehicules = serviceSQL.selectVehiclesByContact(contact);
            int defaut = vehicules.isEmpty() ? 1 : 0;

            Vehicle vehicle = new Vehicle(
                    immatriculation.toUpperCase(),
                    hauteur,
                    type,
                    contact,
                    defaut
            );

            serviceSQL.insertVehicle(vehicle);

            view.showMessage(
                    "Véhicule ajouté avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE
            );

            view.closeDialog();

        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage(
                    "Erreur lors de l'ajout du véhicule : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            view.showMessage(
                    "Erreur inattendue lors de l'ajout du véhicule.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // Optionnel : si tu veux garder la logique de "hasVehicle" côté contrôleur
    public boolean hasVehicle() throws SQLException {
        List<Vehicle> vehicules = serviceSQL.selectVehiclesByContact(contact);
        return !vehicules.isEmpty();
    }
}
