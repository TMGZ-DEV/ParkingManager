package views.subscription;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import models.Contact;

import models.PaymentCard;
import models.SubscriptionType;
import controllers.SubscriptionCreateDialogController;

/**
 * Dialogue de souscription à un abonnement résidentiel.
 */
public class SubscriptionCreateDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private boolean confirmed = false;

    private JComboBox<SubscriptionType> cmbSubscriptionType;
    private JLabel lblWarning;
    private JComboBox<PaymentCard> cmbPaymentCard;

    private JLabel lblPrice;
    private JLabel lblDuration;
    private JLabel lblStartDate;
    private JLabel lblEndDate;

    private JButton btnConfirm;
    private JButton btnCancel;

    // Composants Upload Domicile
    private JButton btnUploadDomicile;
    private JLabel lblFilenameDomicile;

    // Composants Upload Réduction
    private JPanel panelReduction;
    private JButton btnUploadReduction;
    private JLabel lblFilenameReduction;

    public SubscriptionCreateDialog(Frame parent, Contact contact) {
        super(parent, "Souscrire à un abonnement", true);
        initComponents();

        // Créer le contrôleur
        SubscriptionCreateDialogController controller = new SubscriptionCreateDialogController(this, contact);

        // Attacher les listeners
        btnConfirm.addActionListener(controller);
        btnCancel.addActionListener(controller);
        cmbSubscriptionType.addActionListener(controller);

        // Listeners pour les boutons upload (seront initialisés lors de la création des
        // composants)

        setSize(550, 650);
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(Color.WHITE);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel titleLabel = new JLabel("Nouvel Abonnement");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Choisissez votre formule d'abonnement résidentiel");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        headerPanel.add(subtitleLabel);

        add(headerPanel, BorderLayout.NORTH);

        // Contenu principal
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Formulaire
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 10);

        int row = 0;

        // Type d'abonnement
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        formPanel.add(createLabel("Type d'abonnement *"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        cmbSubscriptionType = new JComboBox<>();
        cmbSubscriptionType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbSubscriptionType.setPreferredSize(new Dimension(300, 40));
        cmbSubscriptionType.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SubscriptionType) {
                    SubscriptionType type = (SubscriptionType) value;
                    setText(type.getFormattedDescription());
                }
                return this;
            }
        });
        formPanel.add(cmbSubscriptionType, gbc);

        // Label d'avertissement (caché par défaut)
        gbc.gridy = ++row;
        gbc.gridx = 1;
        lblWarning = new JLabel("");
        lblWarning.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblWarning.setForeground(Color.RED);
        lblWarning.setVisible(false);
        formPanel.add(lblWarning, gbc);

        row++;

        row++;

        // Moyen de paiement
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        formPanel.add(createLabel("Moyen de paiement *"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        cmbPaymentCard = new JComboBox<>();
        cmbPaymentCard.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbPaymentCard.setPreferredSize(new Dimension(300, 40));
        cmbPaymentCard.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof PaymentCard) {
                    PaymentCard card = (PaymentCard) value;
                    setText(card.getBrandCard() + " •••• " + card.getLast4());
                }
                return this;
            }
        });
        formPanel.add(cmbPaymentCard, gbc);
        row++;

        // SECTION JUSTIFICATIFS

        // 1. Justificatif de Domicile (Toujours visible)
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        gbc.gridwidth = 2; // Prendre toute la largeur

        JPanel domicilePanel = createUploadRow("Justificatif de Domicile *", "domicile");
        formPanel.add(domicilePanel, gbc);
        row++;

        // 2. Justificatif de Réduction (Visible selon type)
        gbc.gridy = row;
        panelReduction = createUploadRow("Justificatif de Réduction", "reduction");
        panelReduction.setVisible(false); // Caché par défaut
        formPanel.add(panelReduction, gbc);
        row++;

        // Remettre gridwidth à 1 pour la suite si besoin (mais ici c'est la fin du
        // formPanel)
        gbc.gridwidth = 1;

        // Note sur les justificatifs
        gbc.gridx = 1;
        gbc.gridy = row;
        JLabel noteLabel = new JLabel("<html><i>Ex: N° carte Tisséo, type véhicule électrique...</i></html>");
        noteLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        noteLabel.setForeground(new Color(150, 150, 150));
        formPanel.add(noteLabel, gbc);

        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(formPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Récapitulatif
        JPanel recapPanel = createRecapPanel();
        recapPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(recapPanel);

        // Ajout du ScrollPane (invisible)
        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // Footer avec boutons
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        footerPanel.setBackground(new Color(248, 248, 248));
        footerPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

        btnCancel = new JButton("Annuler");
        btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnCancel.setBackground(new Color(240, 240, 240));
        btnCancel.setForeground(new Color(80, 80, 80));
        btnCancel.setFocusPainted(false);
        btnCancel.setBorderPainted(false);
        btnCancel.setPreferredSize(new Dimension(100, 40));
        btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        footerPanel.add(btnCancel);

        btnConfirm = new JButton("Confirmer le paiement");
        btnConfirm.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConfirm.setBackground(new Color(76, 175, 80));
        btnConfirm.setForeground(Color.WHITE);
        btnConfirm.setFocusPainted(false);
        btnConfirm.setBorderPainted(false);
        btnConfirm.setPreferredSize(new Dimension(180, 40));
        btnConfirm.setCursor(new Cursor(Cursor.HAND_CURSOR));
        footerPanel.add(btnConfirm);

        add(footerPanel, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(new Color(60, 60, 60));
        return label;
    }

    /**
     * Crée une ligne d'upload standardisée.
     */
    private JPanel createUploadRow(String labelText, String type) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(5, 0, 5, 0));

        // Label du titre
        JLabel lblTitle = new JLabel(labelText);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTitle.setForeground(new Color(60, 60, 60));
        panel.add(lblTitle, BorderLayout.NORTH);

        // Container pour fichier + bouton
        JPanel actionPanel = new JPanel(new BorderLayout(10, 0));
        actionPanel.setBackground(Color.WHITE);

        // Label du fichier sélectionné
        JLabel lblFilename = new JLabel("Aucun fichier sélectionné");
        lblFilename.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblFilename.setForeground(new Color(150, 150, 150));
        lblFilename.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(5, 10, 5, 10)));
        actionPanel.add(lblFilename, BorderLayout.CENTER);

        // Bouton Parcourir
        JButton btnBrowse = new JButton("Parcourir...");
        btnBrowse.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnBrowse.setBackground(new Color(240, 240, 240));
        btnBrowse.setFocusPainted(false);
        btnBrowse.setCursor(new Cursor(Cursor.HAND_CURSOR));
        actionPanel.add(btnBrowse, BorderLayout.EAST);

        panel.add(actionPanel, BorderLayout.CENTER);

        // Assigner les références globales selon le type
        if ("domicile".equals(type)) {
            btnUploadDomicile = btnBrowse;
            lblFilenameDomicile = lblFilename;
            // Attacher le contrôleur ici car on est dans init
            // Note: Le contrôleur sera attaché après l'init dans le constructeur en
            // réalité,
            // mais comme createUploadRow est appelé dans init, il faut exposer le bouton.
        } else { // "reduction"
            btnUploadReduction = btnBrowse;
            lblFilenameReduction = lblFilename;
        }

        return panel;
    }

    private JPanel createRecapPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(52, 152, 219), 1, true),
                new EmptyBorder(20, 20, 20, 20)));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel recapTitle = new JLabel("Recapitulatif");
        recapTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recapTitle.setForeground(new Color(52, 152, 219));
        panel.add(recapTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));

        JPanel detailsPanel = new JPanel(new GridBagLayout());
        detailsPanel.setBackground(new Color(240, 248, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 0, 3, 20);

        gbc.gridx = 0;
        gbc.gridy = 0;
        detailsPanel.add(new JLabel("Prix :"), gbc);
        gbc.gridx = 1;
        lblPrice = new JLabel("-");
        lblPrice.setFont(new Font("Segoe UI", Font.BOLD, 14));
        detailsPanel.add(lblPrice, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        detailsPanel.add(new JLabel("Durée :"), gbc);
        gbc.gridx = 1;
        lblDuration = new JLabel("-");
        detailsPanel.add(lblDuration, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        detailsPanel.add(new JLabel("Date de début :"), gbc);
        gbc.gridx = 1;
        lblStartDate = new JLabel("-");
        detailsPanel.add(lblStartDate, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        detailsPanel.add(new JLabel("Date de fin :"), gbc);
        gbc.gridx = 1;
        lblEndDate = new JLabel("-");
        detailsPanel.add(lblEndDate, gbc);

        detailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(detailsPanel);

        return panel;
    }

    /**
     * Remplit la liste des types d'abonnement.
     */
    public void populateSubscriptionTypes(List<SubscriptionType> types) {
        cmbSubscriptionType.removeAllItems();
        for (SubscriptionType type : types) {
            cmbSubscriptionType.addItem(type);
        }
    }

    /**
     * Remplit la liste des moyens de paiement.
     */
    public void populatePaymentCards(List<PaymentCard> cards) {
        cmbPaymentCard.removeAllItems();
        for (PaymentCard card : cards) {
            cmbPaymentCard.addItem(card);
        }
    }

    /**
     * Met à jour le panneau récapitulatif.
     */
    public void updateRecapPanel(SubscriptionType type) {
        if (type != null) {
            lblPrice.setText(String.format("%.2f €", type.getPrice()));

            int days = type.getDurationDays();
            if (days >= 365) {
                lblDuration.setText("1 an");
            } else if (days >= 30) {
                lblDuration.setText(days / 30 + " mois");
            } else if (days >= 14) {
                lblDuration.setText("2 semaines");
            } else {
                lblDuration.setText(days + " jours");
            }

            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusDays(days);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            lblStartDate.setText(sdf.format(Date.valueOf(startDate)));
            lblEndDate.setText(sdf.format(Date.valueOf(endDate)));
        }
    }

    /**
     * Définit l'état de confirmation.
     */
    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public JButton getBtnConfirm() {
        return btnConfirm;
    }

    public JButton getBtnCancel() {
        return btnCancel;
    }

    public JComboBox<SubscriptionType> getCmbSubscriptionType() {
        return cmbSubscriptionType;
    }

    public SubscriptionType getSelectedSubscriptionType() {
        return (SubscriptionType) cmbSubscriptionType.getSelectedItem();
    }

    public PaymentCard getSelectedPaymentCard() {
        return (PaymentCard) cmbPaymentCard.getSelectedItem();
    }

    // Getters pour les nouveaux boutons
    public JButton getBtnUploadDomicile() {
        return btnUploadDomicile;
    }

    public JButton getBtnUploadReduction() {
        return btnUploadReduction;
    }

    public void setFilenameDomicile(String name) {
        lblFilenameDomicile.setText(name);
        lblFilenameDomicile.setForeground(new Color(46, 204, 113)); // Vert
        lblFilenameDomicile.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    public void setFilenameReduction(String name) {
        lblFilenameReduction.setText(name);
        lblFilenameReduction.setForeground(new Color(46, 204, 113)); // Vert
        lblFilenameReduction.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    }

    public void toggleReductionPanel(boolean visible) {
        panelReduction.setVisible(visible);
        revalidate(); // Important pour GridBagLayout
        repaint();
    }

    /**
     * Construit une chaîne récapitulative des justificatifs.
     */
    public String getJustificatif() {
        String doc = lblFilenameDomicile.getText();
        if ("Aucun fichier sélectionné".equals(doc))
            doc = "";

        String red = lblFilenameReduction.getText();
        if ("Aucun fichier sélectionné".equals(red))
            red = "";

        StringBuilder sb = new StringBuilder();
        if (!doc.isEmpty())
            sb.append("Domicile: ").append(doc);

        if (panelReduction.isVisible() && !red.isEmpty()) {
            if (sb.length() > 0)
                sb.append(" | ");
            sb.append("Réduction: ").append(red);
        }

        return sb.toString();
    }

    /**
     * Affiche ou masque l'avertissement de doublon.
     */
    public void showDuplicateWarning(boolean show, String message) {
        lblWarning.setText(message);
        lblWarning.setVisible(show);
        // Désactiver le bouton de confirmation si doublon
        btnConfirm.setEnabled(!show);

        // Ajuster la taille de la fenêtre si nécessaire ou rafraîchir
        revalidate();
        repaint();
    }
}
