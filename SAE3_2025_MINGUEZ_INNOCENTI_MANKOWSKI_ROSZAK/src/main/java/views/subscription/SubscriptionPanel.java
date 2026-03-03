package views.subscription;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import controllers.SubscriptionController;
import models.Contact;
import models.Subscription;
import views.ParkingManager;

/**
 * Panel principal de gestion des abonnements résidentiels.
 * Affiche les abonnements actifs et l'historique.
 */
public class SubscriptionPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private JPanel subscribePanel; // Gauche : zone grisée pour souscrire
    private JPanel detailsPanel; // Droite haut : détails de l'abonnement sélectionné
    private JPanel activeListPanel; // Droite bas : liste des abonnements actifs
    private JPanel historyPanel; // Bas : historique

    private JButton btnSubscribe;
    private JButton btnCancel;
    private JButton btnBack;

    private Subscription selectedSubscription;
    private List<Subscription> activeSubscriptions = new ArrayList<>();
    private SubscriptionController controller;

    public SubscriptionPanel(Contact contact, ParkingManager parent) {
        initComponents();

        // Créer le contrôleur
        controller = new SubscriptionController(this, contact, parent);

        // Attacher les listeners aux boutons fixes
        btnBack.addActionListener(controller);
        if (btnSubscribe != null) {
            btnSubscribe.addActionListener(controller);
        }
    }

    /**
     * Attache les listeners du contrôleur aux boutons dynamiques.
     */
    public void attachDynamicListeners(SubscriptionController ctrl) {
        if (btnCancel != null) {
            for (java.awt.event.ActionListener al : btnCancel.getActionListeners()) {
                btnCancel.removeActionListener(al);
            }
            btnCancel.addActionListener(ctrl);
        }
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(30, 80, 30, 80));
        setBackground(Color.WHITE);

        // Panel principal avec scroll
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);

        // Header avec titre et bouton retour
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Panel horizontal pour les deux colonnes du haut
        JPanel topColumnsPanel = new JPanel(new java.awt.GridLayout(1, 2, 30, 0));
        topColumnsPanel.setBackground(Color.WHITE);
        topColumnsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topColumnsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));

        // ===== COLONNE GAUCHE : Zone grisée "Souscrire" =====
        subscribePanel = createSubscribePanel();
        topColumnsPanel.add(subscribePanel);

        // ===== COLONNE DROITE : Détails (haut) + Liste (bas) =====
        JPanel rightColumn = new JPanel();
        rightColumn.setLayout(new BoxLayout(rightColumn, BoxLayout.Y_AXIS));
        rightColumn.setBackground(Color.WHITE);

        // Titre de la colonne droite
        JLabel rightTitle = new JLabel("Mes abonnements actifs");
        rightTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        rightTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightColumn.add(rightTitle);
        rightColumn.add(Box.createRigidArea(new Dimension(0, 15)));

        // Panel des détails (dynamique au clic)
        detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightColumn.add(detailsPanel);
        rightColumn.add(Box.createRigidArea(new Dimension(0, 15)));

        // Panel de la liste des abonnements actifs
        activeListPanel = new JPanel();
        activeListPanel.setLayout(new BoxLayout(activeListPanel, BoxLayout.Y_AXIS));
        activeListPanel.setBackground(Color.WHITE);
        activeListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightColumn.add(activeListPanel);

        topColumnsPanel.add(rightColumn);

        mainPanel.add(topColumnsPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 40)));

        // Section Historique en bas
        historyPanel = new JPanel();
        historyPanel.setLayout(new BoxLayout(historyPanel, BoxLayout.Y_AXIS));
        historyPanel.setBackground(Color.WHITE);
        historyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(historyPanel);

        // Wrap dans un ScrollPane (scrollbars masqués mais fonctionnels)
        JScrollPane scrollPane = new JScrollPane(mainPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Crée la zone grisée "Souscrire un abonnement" à gauche
     */
    private JPanel createSubscribePanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(248, 248, 248));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(30, 30, 30, 30)));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel iconLabel = new JLabel("🅿");
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 45));
        iconLabel.setForeground(new Color(52, 152, 219));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        iconLabel.setBorder(new EmptyBorder(7, 0, 0, 0));
        panel.add(iconLabel);

        JLabel titleLabel = new JLabel("Nouveau parking ?");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(60, 60, 60));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(titleLabel);

        JLabel messageLabel = new JLabel("Souscrivez à un abonnement");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageLabel.setForeground(new Color(100, 100, 100));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(messageLabel);

        JLabel infoLabel = new JLabel("pour un autre parking");
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        infoLabel.setForeground(new Color(100, 100, 100));
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(infoLabel);

        panel.add(Box.createRigidArea(new Dimension(0, 25)));

        btnSubscribe = new JButton("+ Souscrire un abonnement");
        btnSubscribe.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSubscribe.setBackground(new Color(52, 152, 219));
        btnSubscribe.setForeground(Color.WHITE);
        btnSubscribe.setFocusPainted(false);
        btnSubscribe.setBorderPainted(false);
        btnSubscribe.setPreferredSize(new Dimension(250, 45));
        btnSubscribe.setMaximumSize(new Dimension(250, 45));
        btnSubscribe.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSubscribe.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(btnSubscribe);

        return panel;
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // Partie gauche
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Mon Abonnement Résidentiel");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(52, 152, 219));
        leftPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Gérez vos abonnements de stationnement résidentiel");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        leftPanel.add(subtitleLabel);

        headerPanel.add(leftPanel, BorderLayout.WEST);

        // Bouton retour
        btnBack = new JButton("← Retour");
        btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnBack.setBackground(new Color(240, 240, 240));
        btnBack.setForeground(new Color(80, 80, 80));
        btnBack.setFocusPainted(false);
        btnBack.setBorderPainted(true);
        btnBack.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                javax.swing.BorderFactory.createEmptyBorder(8, 15, 8, 15)));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 20));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnBack);
        headerPanel.add(btnPanel, BorderLayout.EAST);

        return headerPanel;
    }

    /**
     * Affiche les détails de l'abonnement sélectionné (au-dessus de la liste)
     */
    private void displayDetails() {
        detailsPanel.removeAll();

        if (selectedSubscription != null) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(new Color(232, 245, 233)); // Vert clair
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(76, 175, 80), 2, true),
                    new EmptyBorder(15, 20, 15, 20)));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));

            JLabel titleLabel = new JLabel("Détails de l'abonnement");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
            titleLabel.setForeground(new Color(46, 125, 50));
            card.add(titleLabel);
            card.add(Box.createRigidArea(new Dimension(0, 10)));

            JLabel typeLabel = new JLabel("Type : " + selectedSubscription.getSubscriptionType().getLabel());
            typeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            card.add(typeLabel);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            JLabel datesLabel = new JLabel("Du " + sdf.format(selectedSubscription.getStartDate()) +
                    " au " + sdf.format(selectedSubscription.getEndDate()));
            datesLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            card.add(Box.createRigidArea(new Dimension(0, 5)));
            card.add(datesLabel);

            int daysRemaining = selectedSubscription.getDaysRemaining();
            JLabel remainingLabel = new JLabel(daysRemaining + " jours restants");
            remainingLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            if (selectedSubscription.isExpiringSoon()) {
                remainingLabel.setForeground(new Color(255, 152, 0));
            } else {
                remainingLabel.setForeground(new Color(76, 175, 80));
            }
            card.add(Box.createRigidArea(new Dimension(0, 10)));
            card.add(remainingLabel);

            // Bouton Résilier
            card.add(Box.createRigidArea(new Dimension(0, 12)));
            btnCancel = new JButton("Résilier cet abonnement");
            btnCancel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            btnCancel.setBackground(new Color(244, 67, 54));
            btnCancel.setForeground(Color.WHITE);
            btnCancel.setFocusPainted(false);
            btnCancel.setBorderPainted(false);
            btnCancel.setPreferredSize(new Dimension(180, 35));
            btnCancel.setMaximumSize(new Dimension(180, 35));
            btnCancel.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnCancel.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(btnCancel);

            detailsPanel.add(card);

            // Attacher le listener au bouton
            attachDynamicListeners(controller);
        }

        detailsPanel.revalidate();
        detailsPanel.repaint();
    }

    /**
     * Crée un item cliquable pour la liste des abonnements actifs.
     */
    private JPanel createActiveListItem(Subscription subscription, boolean isSelected) {
        JPanel item = new JPanel(new BorderLayout(10, 0));

        if (isSelected) {
            item.setBackground(new Color(227, 242, 253));
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(52, 152, 219), 2, true),
                    new EmptyBorder(12, 15, 12, 15)));
        } else {
            item.setBackground(new Color(248, 248, 248));
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
                    new EmptyBorder(12, 15, 12, 15)));
        }

        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel typeLabel = new JLabel(subscription.getSubscriptionType().getLabel());
        typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoPanel.add(typeLabel);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        JLabel dateLabel = new JLabel("Jusqu'au " + sdf.format(subscription.getEndDate()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(new Color(100, 100, 100));
        infoPanel.add(dateLabel);

        item.add(infoPanel, BorderLayout.CENTER);

        if (isSelected) {
            JLabel selectedIndicator = new JLabel("◀");
            selectedIndicator.setFont(new Font("Segoe UI", Font.BOLD, 14));
            selectedIndicator.setForeground(new Color(52, 152, 219));
            item.add(selectedIndicator, BorderLayout.EAST);
        }

        // Listener pour la sélection (toggle)
        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleSubscription(subscription);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isSelected) {
                    item.setBackground(new Color(240, 240, 240));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!isSelected) {
                    item.setBackground(new Color(248, 248, 248));
                }
            }
        });

        return item;
    }

    /**
     * Toggle la sélection d'un abonnement (affiche/masque les détails).
     */
    public void toggleSubscription(Subscription subscription) {
        if (selectedSubscription != null &&
                subscription.getIdSubscription() == selectedSubscription.getIdSubscription()) {
            // Déjà sélectionné -> désélectionner (masquer les détails)
            this.selectedSubscription = null;
        } else {
            // Nouvelle sélection
            this.selectedSubscription = subscription;
        }
        displayDetails();
        refreshActiveList();
    }

    /**
     * Sélectionne un abonnement et met à jour l'affichage.
     */
    public void selectSubscription(Subscription subscription) {
        this.selectedSubscription = subscription;
        displayDetails();
        refreshActiveList();
    }

    /**
     * Rafraîchit la liste des abonnements actifs.
     */
    private void refreshActiveList() {
        activeListPanel.removeAll();

        if (activeSubscriptions.isEmpty()) {
            JLabel emptyLabel = new JLabel("Aucun abonnement en cours");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            emptyLabel.setForeground(new Color(150, 150, 150));
            activeListPanel.add(emptyLabel);
        } else {
            for (Subscription sub : activeSubscriptions) {
                boolean isSelected = selectedSubscription != null &&
                        sub.getIdSubscription() == selectedSubscription.getIdSubscription();
                JPanel item = createActiveListItem(sub, isSelected);
                activeListPanel.add(item);
                activeListPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        activeListPanel.revalidate();
        activeListPanel.repaint();
    }

    /**
     * Affiche l'historique des abonnements.
     */
    public void displaySubscriptionHistory(List<Subscription> subscriptions) {
        historyPanel.removeAll();
        activeListPanel.removeAll();
        detailsPanel.removeAll();
        activeSubscriptions.clear();
        selectedSubscription = null;

        JLabel sectionTitle = new JLabel("Historique des abonnements");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        historyPanel.add(sectionTitle);
        historyPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        if (subscriptions == null || subscriptions.isEmpty()) {
            JLabel emptyLabel = new JLabel("Aucun historique");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            emptyLabel.setForeground(new Color(150, 150, 150));
            historyPanel.add(emptyLabel);

            JLabel emptyActiveLabel = new JLabel("Aucun abonnement en cours");
            emptyActiveLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            emptyActiveLabel.setForeground(new Color(150, 150, 150));
            activeListPanel.add(emptyActiveLabel);
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            boolean hasHistory = false;

            for (Subscription sub : subscriptions) {
                String status = sub.getStatus();
                boolean isActiveStatus = status != null
                        && ("Actif".equalsIgnoreCase(status) || "ACTIVE".equalsIgnoreCase(status));

                if (isActiveStatus) {
                    activeSubscriptions.add(sub);
                } else {
                    hasHistory = true;

                    JPanel historyItem = new JPanel(new BorderLayout(10, 0));
                    historyItem.setBackground(Color.WHITE);
                    historyItem.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                            new EmptyBorder(10, 0, 10, 0)));
                    historyItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
                    historyItem.setAlignmentX(Component.LEFT_ALIGNMENT);

                    JPanel leftPanel = new JPanel();
                    leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
                    leftPanel.setBackground(Color.WHITE);

                    JLabel typeLabel = new JLabel(sub.getSubscriptionType().getLabel());
                    typeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    leftPanel.add(typeLabel);

                    JLabel statusLabel = new JLabel(status != null ? status : "Inconnu");
                    statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    if ("Résilié".equalsIgnoreCase(status)) {
                        statusLabel.setForeground(new Color(220, 53, 69));
                    } else if ("Terminé".equalsIgnoreCase(status)) {
                        statusLabel.setForeground(new Color(108, 117, 125));
                    } else {
                        statusLabel.setForeground(new Color(150, 150, 150));
                    }
                    leftPanel.add(statusLabel);

                    historyItem.add(leftPanel, BorderLayout.WEST);

                    JLabel dateLabel = new JLabel(
                            sdf.format(sub.getStartDate()) + " → " + sdf.format(sub.getEndDate()));
                    dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                    dateLabel.setForeground(new Color(120, 120, 120));
                    historyItem.add(dateLabel, BorderLayout.EAST);

                    historyPanel.add(historyItem);
                }
            }

            if (!hasHistory) {
                JLabel emptyLabel = new JLabel("Aucun abonnement passé");
                emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                emptyLabel.setForeground(new Color(150, 150, 150));
                historyPanel.add(emptyLabel);
            }

            // Afficher la liste des actifs
            refreshActiveList();
        }

        // Attacher les listeners
        attachDynamicListeners(controller);

        historyPanel.revalidate();
        historyPanel.repaint();
        activeListPanel.revalidate();
        activeListPanel.repaint();
    }

    // Méthode obsolète mais gardée pour compatibilité
    public void displayActiveSubscription(Subscription subscription) {
        // Non utilisée
    }

    // Getters pour le contrôleur
    public JButton getBtnSubscribe() {
        return btnSubscribe;
    }

    public JButton getBtnRenew() {
        return null;
    }

    public JButton getBtnCancel() {
        return btnCancel;
    }

    public JButton getBtnBack() {
        return btnBack;
    }

    public Subscription getActiveSubscription() {
        return selectedSubscription;
    }

    public void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}
