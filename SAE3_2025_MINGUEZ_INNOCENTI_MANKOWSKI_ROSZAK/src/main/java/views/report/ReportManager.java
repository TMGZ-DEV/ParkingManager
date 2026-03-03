package views.report;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import controllers.ReportManagerController;
import views.ParkingManager;

/**
 * Panel de gestion des signalements pour les administrateurs.
 * Permet d'afficher, filtrer et modifier le statut des signalements.
 */
public class ReportManager extends JPanel {

    private static final long serialVersionUID = 1L;

    private ParkingManager parent;
    private JTable reportTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterComboBox;
    private JTextArea detailTextArea;
    private JButton btnSave;
    private JButton btnRefresh;
    private JButton btnBack;

    // Colonnes de la table
    private static final String[] COLUMN_NAMES = { "ID", "Titre", "Date", "Statut", "Contact", "Lieu" };

    // Statuts disponibles
    public static final String[] STATUTS = { "En attente", "En cours", "Résolu" };

    // Options de filtre
    private static final String[] FILTER_OPTIONS = { "Tous", "En attente", "En cours", "Résolu" };

    public ReportManager(ParkingManager parent) {
        this.parent = parent;
        initializeUI();

        // Création du contrôleur et enregistrement des listeners
        ReportManagerController controller = new ReportManagerController(this);

        btnBack.addActionListener(controller);
        btnRefresh.addActionListener(controller);
        btnSave.addActionListener(controller);
        filterComboBox.addActionListener(controller);

        // Listener pour la sélection dans la table
        reportTable.getSelectionModel().addListSelectionListener(controller);

        // Initialisation des données
        controller.init();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        // === HEADER ===
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // === CONTENU CENTRAL (Table + Détail) ===
        JPanel contentPanel = createContentPanel();
        add(contentPanel, BorderLayout.CENTER);

        // === BOUTONS ===
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Gestion des Signalements");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(180, 0, 0));
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Consultez et mettez à jour le statut des signalements des utilisateurs");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(90, 90, 90));
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Panel de filtre
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        filterPanel.setBackground(Color.WHITE);

        JLabel filterLabel = new JLabel("Filtrer par statut : ");
        filterLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        filterComboBox = new JComboBox<>(FILTER_OPTIONS);
        filterComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        filterComboBox.setPreferredSize(new Dimension(150, 30));
        filterComboBox.setActionCommand("Filtrer");

        filterPanel.add(filterLabel);
        filterPanel.add(filterComboBox);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitleLabel);
        headerPanel.add(Box.createVerticalStrut(15));
        headerPanel.add(filterPanel);

        return headerPanel;
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(Color.WHITE);

        // === TABLE ===
        JPanel tablePanel = createTablePanel();
        contentPanel.add(tablePanel, BorderLayout.CENTER);

        // === PANNEAU DE DÉTAIL ===
        JPanel detailPanel = createDetailPanel();
        contentPanel.add(detailPanel, BorderLayout.SOUTH);

        return contentPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);

        // Modèle de table personnalisé
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                // Seule la colonne "Statut" (index 3) est éditable
                return column == 3;
            }
        };

        reportTable = new JTable(tableModel);
        reportTable.setRowHeight(32);
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reportTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        reportTable.getTableHeader().setBackground(new Color(240, 240, 240));
        reportTable.setSelectionBackground(new Color(200, 220, 255));
        reportTable.setGridColor(new Color(220, 220, 220));
        reportTable.setShowGrid(true);
        reportTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Masquer la colonne ID (mais garder les données)
        reportTable.getColumnModel().getColumn(0).setMinWidth(0);
        reportTable.getColumnModel().getColumn(0).setMaxWidth(0);
        reportTable.getColumnModel().getColumn(0).setPreferredWidth(0);

        // ComboBox pour la colonne Statut
        JComboBox<String> statutComboBox = new JComboBox<>(STATUTS);
        statutComboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        reportTable.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(statutComboBox));

        // Renderer pour colorer les statuts
        reportTable.getColumnModel().getColumn(3).setCellRenderer(new StatutCellRenderer());

        // Largeurs des colonnes
        reportTable.getColumnModel().getColumn(1).setPreferredWidth(200); // Titre
        reportTable.getColumnModel().getColumn(2).setPreferredWidth(120); // Date
        reportTable.getColumnModel().getColumn(3).setPreferredWidth(100); // Statut
        reportTable.getColumnModel().getColumn(4).setPreferredWidth(150); // Contact
        reportTable.getColumnModel().getColumn(5).setPreferredWidth(150); // Lieu

        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));
        scrollPane.setPreferredSize(new Dimension(0, 300));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        return tablePanel;
    }

    private JPanel createDetailPanel() {
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBackground(getBackground());
        detailPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Détail du signalement",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14),
                new Color(90, 90, 90)));

        detailTextArea = new JTextArea(5, 50);
        detailTextArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        detailTextArea.setEditable(false);
        detailTextArea.setLineWrap(true);
        detailTextArea.setWrapStyleWord(true);
        detailTextArea.setBackground(getBackground());
        detailTextArea.setText("Sélectionnez un signalement pour voir son contenu détaillé.");

        JScrollPane detailScrollPane = new JScrollPane(detailTextArea);
        detailScrollPane.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        detailScrollPane.setBackground(getBackground());
        detailScrollPane.getViewport().setBackground(getBackground());
        detailPanel.add(detailScrollPane, BorderLayout.CENTER);

        return detailPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.setBackground(Color.WHITE);

        // Bouton Retour
        btnBack = new JButton("Retour");
        btnBack.setActionCommand("Retour");
        btnBack.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btnBack.setPreferredSize(new Dimension(120, 38));
        btnBack.setBackground(new Color(108, 117, 125));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBorderPainted(false);

        // Bouton Rafraîchir
        btnRefresh = new JButton("Rafraîchir");
        btnRefresh.setActionCommand("Rafraîchir");
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btnRefresh.setPreferredSize(new Dimension(140, 38));
        btnRefresh.setBackground(new Color(23, 162, 184));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);

        // Bouton Enregistrer
        btnSave = new JButton("Enregistrer");
        btnSave.setActionCommand("Enregistrer");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSave.setPreferredSize(new Dimension(160, 38));
        btnSave.setBackground(new Color(40, 167, 69));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setBorderPainted(false);

        buttonPanel.add(btnBack);
        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnSave);

        return buttonPanel;
    }

    // ===================================================================
    // === MÉTHODES POUR LE CONTRÔLEUR ===
    // ===================================================================

    public ParkingManager getParentView() {
        return this.parent;
    }

    public DefaultTableModel getTableModel() {
        return this.tableModel;
    }

    public JTable getReportTable() {
        return this.reportTable;
    }

    public JComboBox<String> getFilterComboBox() {
        return this.filterComboBox;
    }

    public JTextArea getDetailTextArea() {
        return this.detailTextArea;
    }

    public void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    /**
     * Renderer personnalisé pour colorer les statuts
     */
    private static class StatutCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (!isSelected && value != null) {
                String statut = value.toString();
                switch (statut) {
                    case "En attente":
                        c.setBackground(new Color(255, 230, 180)); // Orange clair
                        c.setForeground(new Color(150, 100, 0));
                        break;
                    case "En cours":
                        c.setBackground(new Color(200, 220, 255)); // Bleu clair
                        c.setForeground(new Color(0, 70, 150));
                        break;
                    case "Résolu":
                        c.setBackground(new Color(200, 255, 200)); // Vert clair
                        c.setForeground(new Color(0, 100, 0));
                        break;
                    default:
                        c.setBackground(Color.WHITE);
                        c.setForeground(Color.BLACK);
                        break;
                }
            } else {
                c.setBackground(table.getSelectionBackground());
                c.setForeground(table.getSelectionForeground());
            }

            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            return c;
        }
    }
}
