package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.UUID;

import javax.swing.JOptionPane;

import models.Contact;
import models.PaymentCard;
import models.dao.DaoPaymentCard;
import services.CardService;
import views.profile.PaymentMethodAddDialog;

public class PaymentMethodAddController implements ActionListener {

	private PaymentMethodAddDialog view;
    private Contact contact;
    private DaoPaymentCard daoPaymentCard;
    
    public PaymentMethodAddController(PaymentMethodAddDialog view, Contact contact) {
    	this.view = view;
    	this.contact = contact;
    	this.daoPaymentCard = new DaoPaymentCard();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("Ajouter".equals(cmd)) {
            Add();
        }
        if ("Annuler".equals(cmd)) {
        	this.view.closeDialog();
        }
    }
    
    private void Add() {
        try {
            String holder = view.getTxtHolder().getText().trim();
            String number = view.getTxtNumber().getText().replaceAll("\\s+", "");
            String mmStr  = view.getTxtExpMonth().getText().trim();
            String yyStr  = view.getTxtExpYear().getText().trim();
            String cvc    = view.getTxtCvc().getText().trim();

            if (holder.isEmpty()) {
                throw new IllegalArgumentException("Le nom du titulaire est requis.");
            }

            if (!CardService.isValid(number)) {
                throw new IllegalArgumentException("Numéro de carte invalide.");
            }

            int mm;
            int yy;
            try {
                mm = Integer.parseInt(mmStr);
                yy = Integer.parseInt(yyStr);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Le mois et l'année doivent être numériques.");
            }

            if (yy > 2100 || yy < 2025) {
                throw new IllegalArgumentException("L'année doit être comprise entre 2025 et 2100.");
            }

            if (mm < 1 || mm > 12) {
                throw new IllegalArgumentException("Le mois doit être compris entre 01 et 12.");
            }

            CardService.ensureNotExpired(mm, yy);

            if (cvc.length() != 3 || !cvc.matches("\\d{3}")) {
                throw new IllegalArgumentException("CVC invalide.");
            }
            
            String brand = CardService.detectBrand(number);
            String last4 = CardService.last4(number);
            String token = "tok_" + UUID.randomUUID().toString().replace("-", "");

            PaymentCard card = new PaymentCard(
                    brand,
                    last4,
                    mm,
                    yy,
                    holder,
                    token,
                    "ACTIVE",
                    this.contact.getIdContact()
            );

            this.daoPaymentCard.create(card);

            view.setSaved(true);
            view.showMessage(
                    "Carte ajoutée avec succès !",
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
