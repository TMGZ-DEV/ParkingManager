package controllers;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.sql.Timestamp;

import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.DefaultListCellRenderer;

import models.Location;
import models.Contact;
import models.PaymentCard;
import models.Transaction;
import models.dao.DaoLocation;
import models.dao.DaoPark;
import models.dao.DaoPaymentCard;
import models.dao.DaoTransaction;
import views.ParkingManager;
import views.park.PaiementPanel;

public class PaiementController implements ActionListener{

	private final PaiementPanel view;
    private final Contact contact;
    private DaoPark daoPark;
    private DaoPaymentCard daoPaymentCard;
    private DaoTransaction daoTransaction;
    private DaoLocation daoLocation;
	
    public PaiementController(PaiementPanel view, Contact contact) {
    	this.view = view;
    	this.contact = contact;
    	this.daoPark = new DaoPark();
    	this.daoPaymentCard = new DaoPaymentCard();
    	this.daoTransaction = new DaoTransaction();
    	this.daoLocation = new DaoLocation();
    	
    	try {
            loadPaymentCards();
        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage(
                    "Erreur lors du chargement des cartes de paiement : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        try {
            switch (cmd) {
                case "Annuler":
                    Annuler();
                    break;

                case "Confirmer le paiement":
                	Confirmer();
                    break;

                default:
                    System.err.println("Commande inconnue PaiementController : " + cmd);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            view.showMessage(
                    "Erreur lors du traitement du paiement : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadPaymentCards() throws SQLException {
        JComboBox<PaymentCard> combo = view.getPaymentCards();
        combo.removeAllItems();

        List<PaymentCard> cartes =
                this.daoPaymentCard.findByIdContact(Integer.toString(this.contact.getIdContact()));

        if (cartes == null || cartes.isEmpty()) {
            combo.addItem(null);
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list, Object value, int index,
                        boolean isSelected, boolean cellHasFocus) {

                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    setText("Aucune carte enregistrée");
                    return this;
                }
            });
            combo.setEnabled(false);
            return;
        }

        // Ajout des cartes
        for (PaymentCard card : cartes) {
            combo.addItem(card);
        }

        // Renderer custom
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                if (value == null) {
                    setText("Sélectionnez une carte");
                } else if (value instanceof PaymentCard) {
                    PaymentCard card = (PaymentCard) value;
                    String quatreDerniers = card.getLast4();
                    String titulaire = card.getHolderName();
                    setText("**** **** **** " + quatreDerniers + " (" + titulaire + ")");
                }
                return this;
            }
        });

        combo.setSelectedIndex(-1);
    }
    
    private void Annuler() {
        String type = view.getTypeStationnement();
        ParkingManager parent = view.getParentFrame();

        if (type != null && type.toLowerCase().contains("voirie")) {
            parent.showView("StationnementVoirie");
        } else {
            parent.showView("StationnementParking");
        }
    }

    private void Confirmer() throws SQLException {
        JComboBox<PaymentCard> combo = view.getPaymentCards();
        PaymentCard selectedCard = (PaymentCard) combo.getSelectedItem();

        if (selectedCard == null) {
            view.showMessage(
                    "Veuillez sélectionner une carte de paiement.",
                    "Carte requise",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Date dateArrivee   = view.getDateArrivee();
        Date dateDepart    = view.getDateDepart();
        double montant     = view.getMontant();
        int idStationnement = view.getIdStationnement();
        String typeStationnement = view.getTypeStationnement();
        Location location = view.getLoc();
        ParkingManager parent = view.getParentFrame();
        
        // Mise à jour du stationnement
        this.daoPark.update(new Timestamp(dateDepart.getTime()).toString(), "TERMINE", Integer.toString(idStationnement));

        // Référence transaction
        String ref = generateReference(
                typeStationnement,
                dateArrivee,
                contact.getIdContact(),
                location.getIdLocation()
        );

        Transaction transaction = new Transaction(
                "PONCTUEL",
                (int) (montant * 100),
                ref,
                new Date(),
                selectedCard.getIdPaymentCard()
        );

        this.daoTransaction.create(transaction);
        this.daoLocation.addAPlace(this.daoLocation.findById(Integer.toString(location.getIdLocation())));

        parent.hideStationnementEnCoursButton();
        parent.showView("ParkingManager");
    }

    private String generateReference(String typeStationnement,
                                     Date dateArrivee,
                                     int idContact,
                                     int idLocation) {

        char type = (typeStationnement != null &&
                     typeStationnement.equals("Stationnement en Parking")) ? 'P' : 'V';

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String date = sdf.format(dateArrivee);

        int random = (int) (Math.random() * 1000);
        String randomStr = String.format("%03d", random);

        return "TR" + type + "-" + date + "-" + idContact + idLocation + "-" + randomStr;
    }

	
}
