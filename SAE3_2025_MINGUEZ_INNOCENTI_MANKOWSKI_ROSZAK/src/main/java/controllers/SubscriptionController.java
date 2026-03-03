package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import models.Contact;
import models.PaymentCard;
import models.Subscription;
import models.SubscriptionType;
import models.Transaction;
import models.dao.DaoSubscription;
import models.dao.DaoTransaction;
import views.ParkingManager;
import views.subscription.SubscriptionCreateDialog;
import views.subscription.SubscriptionPanel;

/**
 * Contrôleur pour la gestion des abonnements résidentiels.
 */
public class SubscriptionController implements ActionListener {

    private SubscriptionPanel view;
    private Contact contact;
    private ParkingManager parent;

    private DaoSubscription daoSubscription;

    public SubscriptionController(SubscriptionPanel view, Contact contact, ParkingManager parent) {
        this.view = view;
        this.contact = contact;
        this.parent = parent;
        this.daoSubscription = new DaoSubscription();

        // Charger les données initiales
        loadSubscriptions();
    }

    private void loadSubscriptions() {
        try {
            // Charger l'abonnement actif
            Subscription activeSubscription = daoSubscription.findActiveByIdContact(
                    String.valueOf(contact.getIdContact()));
            view.displayActiveSubscription(activeSubscription);

            // Attacher les listeners aux boutons créés dynamiquement
            view.attachDynamicListeners(this);

            // Charger l'historique
            List<Subscription> history = daoSubscription.findByIdContact(
                    String.valueOf(contact.getIdContact()));
            view.displaySubscriptionHistory(history);

        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage("Erreur lors du chargement des abonnements : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == view.getBtnBack()) {
            handleBack();
        } else if (source == view.getBtnSubscribe()) {
            handleSubscribe();
        } else if (source == view.getBtnRenew()) {
            handleRenew();
        } else if (source == view.getBtnCancel()) {
            handleCancelSubscription();
        }
    }

    private void handleBack() {
        parent.showView("ParkingManager");
    }

    private void handleSubscribe() {
        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(view);
        SubscriptionCreateDialog dialog = new SubscriptionCreateDialog(frame, contact);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            createSubscription(dialog);
        }
    }

    private void handleRenew() {
        // Renouveler = créer un nouvel abonnement avec le même type
        Subscription current = view.getActiveSubscription();
        if (current == null) {
            view.showMessage("Aucun abonnement à renouveler.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(view,
                "Voulez-vous renouveler votre abonnement " + current.getSubscriptionType().getLabel() +
                        " pour " + String.format("%.2f €", current.getSubscriptionType().getPrice()) + " ?",
                "Renouveler l'abonnement",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            renewSubscription(current);
        }
    }

    private void handleCancelSubscription() {
        Subscription current = view.getActiveSubscription();
        if (current == null) {
            view.showMessage("Aucun abonnement à résilier.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int result = JOptionPane.showConfirmDialog(view,
                "Êtes-vous sûr de vouloir résilier votre abonnement ?\n" +
                        "Cette action est irréversible.",
                "Confirmer la résiliation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            cancelSubscription(current);
        }
    }

    private void createSubscription(SubscriptionCreateDialog dialog) {
        try {
            SubscriptionType type = dialog.getSelectedSubscriptionType();
            PaymentCard card = dialog.getSelectedPaymentCard();

            // Calculer les dates
            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusDays(type.getDurationDays());

            // Créer l'abonnement
            Subscription subscription = new Subscription(
                    Date.valueOf(startDate),
                    Date.valueOf(endDate),
                    type,
                    contact.getIdContact());
            subscription.setJustificatif(dialog.getJustificatif());

            daoSubscription.create(subscription);

            // Créer la transaction de paiement
            createTransaction(type, card);

            view.showMessage("Votre abonnement a été créé avec succès !",
                    "Abonnement créé", JOptionPane.INFORMATION_MESSAGE);

            // Recharger les données
            loadSubscriptions();

        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage("Erreur lors de la création de l'abonnement : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void renewSubscription(Subscription current) {
        try {
            SubscriptionType type = current.getSubscriptionType();

            // Calculer les nouvelles dates (à partir de la fin de l'abonnement actuel)
            LocalDate newStartDate = current.getEndDate().toLocalDate();
            LocalDate newEndDate = newStartDate.plusDays(type.getDurationDays());

            // Créer le nouvel abonnement
            Subscription newSubscription = new Subscription(
                    Date.valueOf(newStartDate),
                    Date.valueOf(newEndDate),
                    type,
                    contact.getIdContact());
            newSubscription.setJustificatif(current.getJustificatif());

            daoSubscription.create(newSubscription);

            view.showMessage("Votre abonnement a été renouvelé avec succès !\n" +
                    "Nouvelle date de fin : " + newEndDate,
                    "Abonnement renouvelé", JOptionPane.INFORMATION_MESSAGE);

            // Recharger les données
            loadSubscriptions();

        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage("Erreur lors du renouvellement : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelSubscription(Subscription subscription) {
        try {
            // Mettre la date de fin à aujourd'hui pour "annuler" l'abonnement
            LocalDate today = LocalDate.now();
            daoSubscription.updateEndDate(Date.valueOf(today).toString(),
                    String.valueOf(subscription.getIdSubscription()));

            // Mettre à jour le statut explicitement
            daoSubscription.updateStatus("Résilié", String.valueOf(subscription.getIdSubscription()));

            view.showMessage("Votre abonnement a été résilié.",
                    "Abonnement résilié", JOptionPane.INFORMATION_MESSAGE);

            // Recharger les données
            loadSubscriptions();

        } catch (SQLException e) {
            e.printStackTrace();
            view.showMessage("Erreur lors de la résiliation : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createTransaction(SubscriptionType type, PaymentCard card) throws SQLException {
        // Générer une référence de transaction
        String reference = "ABO-" + System.currentTimeMillis();

        int amountCents = (int) (type.getPrice() * 100);

        Transaction transaction = new Transaction(
                0, // Auto-increment
                "ABONNEMENT",
                amountCents,
                reference,
                new java.util.Date(),
                card.getIdPaymentCard());

        DaoTransaction daoTransaction = new DaoTransaction();
        daoTransaction.create(transaction);
    }
}
