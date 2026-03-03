package controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JOptionPane;

import models.Contact;
import models.PaymentCard;
import models.Subscription;
import models.SubscriptionType;
import models.dao.DaoPaymentCard;
import models.dao.DaoSubscription;
import models.dao.DaoSubscriptionType;
import views.subscription.SubscriptionCreateDialog;

/**
 * Contrôleur pour le dialogue de création d'abonnement.
 * Gère le chargement des données et la validation.
 */
public class SubscriptionCreateDialogController implements ActionListener {

    private SubscriptionCreateDialog view;
    private Contact contact;
    private DaoSubscription daoSubscription;
    private DaoSubscriptionType daoSubscriptionType;
    private DaoPaymentCard daoPaymentCard;

    // Données chargées
    private List<SubscriptionType> subscriptionTypes;
    private List<PaymentCard> paymentCards;
    private List<Subscription> activeSubscriptions;

    public SubscriptionCreateDialogController(SubscriptionCreateDialog view, Contact contact) {
        this.view = view;
        this.contact = contact;
        this.daoSubscription = new DaoSubscription();
        this.daoSubscriptionType = new DaoSubscriptionType();
        this.daoPaymentCard = new DaoPaymentCard();

        this.view.getBtnConfirm().addActionListener(this);
        this.view.getBtnCancel().addActionListener(this);
        this.view.getCmbSubscriptionType().addActionListener(this);
        // Nouveaux boutons
        this.view.getBtnUploadDomicile().addActionListener(this);
        this.view.getBtnUploadReduction().addActionListener(this);

        loadData();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == view.getBtnConfirm()) {
            confirmSubscription();
        } else if (source == view.getBtnCancel()) {
            // Fermer les popups des combos avant de fermer le dialog
            view.dispose();
        } else if (source == view.getCmbSubscriptionType()) {
            updateRecap();
        } else if (source == view.getBtnUploadDomicile()) {
            handleUpload(true);
        } else if (source == view.getBtnUploadReduction()) {
            handleUpload(false);
        }
    }

    /**
     * Charge les données depuis la base de données.
     */
    private void loadData() {
        try {
            // Charger les types d'abonnement
            subscriptionTypes = daoSubscriptionType.findAll();
            view.populateSubscriptionTypes(subscriptionTypes);

            // Charger les cartes de paiement actives
            List<PaymentCard> allCards = daoPaymentCard.findByIdContact(
                    String.valueOf(contact.getIdContact()));
            paymentCards = allCards.stream()
                    .filter(card -> "active".equalsIgnoreCase(card.getStatus()))
                    .toList();
            view.populatePaymentCards(paymentCards);

            // Charger l'historique pour vérifier les doublons
            activeSubscriptions = daoSubscription.findByIdContact(String.valueOf(contact.getIdContact()));

            updateRecap();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(view,
                    "Erreur lors du chargement des données : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Met à jour le récapitulatif en fonction du type sélectionné.
     */
    public void updateRecap() {
        SubscriptionType selectedType = view.getSelectedSubscriptionType();
        if (selectedType != null) {
            view.updateRecapPanel(selectedType);

            // Vérifier les doublons
            boolean isDuplicate = false;
            if (activeSubscriptions != null) {
                for (Subscription sub : activeSubscriptions) {
                    if (sub.isActive() && sub.getSubscriptionType() != null &&
                            sub.getSubscriptionType().getIdSType() == selectedType.getIdSType()) {
                        isDuplicate = true;
                        break;
                    }
                }
            }
            view.showDuplicateWarning(isDuplicate, "* Vous possédez déjà cet abonnement (actif)");

            // Gérer la visibilité du panel réduction
            String label = selectedType.getLabel().toLowerCase();
            boolean isReduced = label.contains("réduit") || label.contains("tisséo") ||
                    label.contains("sncf") || label.contains("étudiant") ||
                    label.contains("scolaire");

            view.toggleReductionPanel(isReduced);
        }
    }

    /**
     * Valide et confirme la souscription.
     */
    private void confirmSubscription() {
        // Validation
        if (view.getSelectedSubscriptionType() == null) {
            JOptionPane.showMessageDialog(view,
                    "Veuillez sélectionner un type d'abonnement.",
                    "Champ requis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (view.getSelectedPaymentCard() == null) {
            JOptionPane.showMessageDialog(view,
                    "Veuillez sélectionner un moyen de paiement.",
                    "Champ requis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SubscriptionType selectedType = view.getSelectedSubscriptionType();

        // Confirmation
        int result = JOptionPane.showConfirmDialog(view,
                "Confirmez-vous le paiement de " + String.format("%.2f €", selectedType.getPrice()) +
                        " pour l'abonnement " + selectedType.getLabel() + " ?",
                "Confirmer le paiement",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (result == JOptionPane.YES_OPTION) {
            view.setConfirmed(true);
            view.dispose();
        }
    }

    /**
     * Gère le clic sur les boutons d'upload.
     */
    private void handleUpload(boolean isDomicile) {
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        int result = fileChooser.showOpenDialog(view);

        if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
            java.io.File selectedFile = fileChooser.getSelectedFile();
            if (isDomicile) {
                view.setFilenameDomicile(selectedFile.getName());
            } else {
                view.setFilenameReduction(selectedFile.getName());
            }
        }
    }

}
