package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JOptionPane;

import services.SQLService;
import views.profile.PaymentMethodEditDialog;

public class PaymentMethodEditController implements ActionListener {

	private PaymentMethodEditDialog view;
    private SQLService serviceSQL;
    private int idPaymentMethod;
    
    public PaymentMethodEditController(PaymentMethodEditDialog view,
            SQLService serviceSQL, int idPaymentMethod) {
    	this.view = view;
    	this.serviceSQL = serviceSQL;
    	this.idPaymentMethod = idPaymentMethod;
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("Enregistrer".equals(cmd)) {
            Save();
        }
    }
    
    private void Save() {
        try {
            String mmStr = view.getTxtExpMonth().getText().trim();
            String yyStr = view.getTxtExpYear().getText().trim();

            int mm;
            int yy;

            try {
                mm = Integer.parseInt(mmStr);
                yy = Integer.parseInt(yyStr);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Le mois et l'année doivent être numériques.");
            }

            if (mm < 1 || mm > 12) {
                throw new IllegalArgumentException("Le mois doit être compris entre 01 et 12.");
            }

            if (yy < 2000 || yy > 2100) {
                throw new IllegalArgumentException("L'année doit être comprise entre 2000 et 2100.");
            }

            String status = String.valueOf(view.getCmbStatus().getSelectedItem());

            serviceSQL.updatePaymentCard(idPaymentMethod, mm, yy, status);

            view.setSaved(true);
            view.showMessage(
                    "Carte mise à jour avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE
            );
            view.closeDialog();

        } catch (IllegalArgumentException ex) {
            view.showMessage(
                    ex.getMessage(),
                    "Erreur de validation",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (Exception ex) {
            view.showMessage(
                    "Erreur inattendue : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
