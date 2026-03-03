package views.contact;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java. awt. Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing. BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax. swing.JOptionPane;
import javax.swing.JPanel;
import javax. swing.JScrollPane;
import javax. swing.JTable;
import javax.swing.SwingConstants;
import javax. swing.border.EmptyBorder;
import javax.swing. table.DefaultTableCellRenderer;
import javax. swing.table.DefaultTableModel;

import controllers.ContactManagerController;
import views.ParkingManager;

public class ContactManager extends JPanel {

    private static final long serialVersionUID = 1L;

    private ParkingManager parent;
    private JTable contactTable;
    private DefaultTableModel tableModel;
    private JButton btnSave;
    private JButton btnRefresh;
    private JButton btnBack;

    // Colonnes de la table
    private static final String[] COLUMN_NAMES = {"ID", "Prénom", "Nom", "Mail", "Téléphone", "Rôle"};
    
    // Rôles disponibles
    private static final String[] ROLES = {"user", "manager", "admin"};

    public ContactManager(ParkingManager parent) {
        this.parent = parent;
        initializeUI();
        
        // Création du contrôleur et enregistrement des listeners
        ContactManagerController controller = new ContactManagerController(this);
        
        btnBack. addActionListener(controller);
        btnRefresh.addActionListener(controller);
        btnSave.addActionListener(controller);
        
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

        // === TABLE ===
        JPanel tablePanel = createTablePanel();
        add(tablePanel, BorderLayout.CENTER);

        // === BOUTONS ===
        JPanel buttonPanel = createButtonPanel();
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel. setBackground(Color.WHITE);
        headerPanel. setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Gestion des Contacts");
        titleLabel.setFont(new Font("Segoe UI", Font. BOLD, 28));
        titleLabel.setForeground(new Color(0, 0, 180));
        titleLabel.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Modifiez les rôles des utilisateurs (user, manager, admin)");
        subtitleLabel.setFont(new Font("Segoe UI", Font. PLAIN, 14));
        subtitleLabel.setForeground(new Color(90, 90, 90));
        subtitleLabel.setAlignmentX(CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitleLabel);

        return headerPanel;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel. setBackground(Color. WHITE);

        // Modèle de table personnalisé pour gérer l'édition
        tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                // Seule la colonne "Rôle" (index 5) est éditable
                return column == 5;
            }
        };

        contactTable = new JTable(tableModel);
        contactTable. setRowHeight(32);
        contactTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        contactTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        contactTable.getTableHeader().setBackground(new Color(240, 240, 240));
        contactTable.setSelectionBackground(new Color(200, 220, 255));
        contactTable.setGridColor(new Color(220, 220, 220));
        contactTable.setShowGrid(true);

        // Masquer la colonne ID (mais garder les données)
        contactTable.getColumnModel().getColumn(0).setMinWidth(0);
        contactTable.getColumnModel().getColumn(0).setMaxWidth(0);
        contactTable.getColumnModel().getColumn(0).setPreferredWidth(0);

        // ComboBox pour la colonne Rôle
        JComboBox<String> roleComboBox = new JComboBox<>(ROLES);
        roleComboBox.setFont(new Font("Segoe UI", Font. PLAIN, 14));
        contactTable.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(roleComboBox));

        // Renderer pour colorer les rôles
        contactTable.getColumnModel().getColumn(5).setCellRenderer(new RoleCellRenderer());

        // Largeurs des colonnes
        contactTable.getColumnModel().getColumn(1).setPreferredWidth(120); // Prénom
        contactTable. getColumnModel().getColumn(2).setPreferredWidth(120); // Nom
        contactTable.getColumnModel().getColumn(3).setPreferredWidth(220); // Mail
        contactTable.getColumnModel().getColumn(4).setPreferredWidth(130); // Téléphone
        contactTable.getColumnModel().getColumn(5).setPreferredWidth(100); // Rôle

        JScrollPane scrollPane = new JScrollPane(contactTable);
        scrollPane.setBorder(BorderFactory. createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory. createEmptyBorder(0, 0, 0, 0)
        ));
        tablePanel.add(scrollPane, BorderLayout. CENTER);

        return tablePanel;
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
        btnBack. setBorderPainted(false);

        // Bouton Rafraîchir
        btnRefresh = new JButton("Rafraîchir");
        btnRefresh.setActionCommand("Rafraîchir");
        btnRefresh.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btnRefresh.setPreferredSize(new Dimension(140, 38));
        btnRefresh. setBackground(new Color(23, 162, 184));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);

        // Bouton Enregistrer
        btnSave = new JButton("Enregistrer");
        btnSave.setActionCommand("Enregistrer");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSave. setPreferredSize(new Dimension(160, 38));
        btnSave. setBackground(new Color(40, 167, 69));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.setBorderPainted(false);

        buttonPanel.add(btnBack);
        buttonPanel.add(btnRefresh);
        buttonPanel. add(btnSave);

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
    
    public JTable getContactTable() {
        return this.contactTable;
    }
    
    public JButton getBtnSave() {
        return btnSave;
    }
    
    public JButton getBtnRefresh() {
        return btnRefresh;
    }
    
    public JButton getBtnBack() {
        return btnBack;
    }
    
    public void showMessage(String message, String title, int type) {
        JOptionPane. showMessageDialog(this, message, title, type);
    }

    /**
     * Renderer personnalisé pour colorer les rôles
     */
    private static class RoleCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (! isSelected && value != null) {
                String role = value.toString();
                switch (role) {
                    case "admin":
                        c.setBackground(new Color(255, 200, 200)); // Rouge clair
                        c.setForeground(new Color(150, 0, 0));
                        break;
                    case "manager":
                        c.setBackground(new Color(255, 230, 180)); // Orange clair
                        c.setForeground(new Color(150, 100, 0));
                        break;
                    case "user":
                    default:
                        c.setBackground(new Color(200, 255, 200)); // Vert clair
                        c.setForeground(new Color(0, 100, 0));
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