package controllers;


import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

import models.Contact;
import models.Vehicle;
import services.SQLService;
import views.profile.ChangePasswordDialog;
import views.profile.PaymentMethodAddDialog;
import views.profile.PaymentMethodEditDialog;
import views.profile.Profile;
import views.profile.VehicleAddDialog;

public class ProfileController implements ActionListener, ListSelectionListener{

	private Profile view;
    private SQLService serviceSQL;
    private Contact contact;
    
    public ProfileController(Profile view, SQLService serviceSQL, Contact contact) {
        this.view = view;
        this.serviceSQL = serviceSQL;
        this.contact = contact;
    }
    
    public void init() {
        loadVehicles();
        loadPaymentCardsAndTransact();
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        try {
	        switch (cmd) {
	            case "Modifier":
	                EditProfile();
	                break;
	            case "Annuler":
	                CancelEdit();
	                break;
	            case "Enregistrer":
	                SaveProfile();
	                break;
	            case "Mot de Passe":
	                ChangePassword();
	                break;
	
	            case "+ Ajouter un véhicule":
	                AddVehicle();
	                break;
	
	            case "Ajouter Carte":
	                AddCard();
	                break;
	            case "Modifier Carte":
	                EditCard();
	                break;
	            case "Supprimer Carte":
	                DeleteCard();
	                break;
	            case "Switch Statut":
	                SwitchStatus();
	                break;
	
	            default:
	                System.err.println("Commande inconnue ProfileController : " + cmd);
	        }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void valueChanged(ListSelectionEvent e) {
        if (e.getSource() == view.getTblPayments().getSelectionModel() && !e.getValueIsAdjusting()) {
            boolean hasSel = view.getTblPayments().getSelectedRow() != -1;
            view.getBtnEditCard().setEnabled(hasSel);
            view.getBtnDeleteCard().setEnabled(hasSel);
            view.getBtnSwitchStatus().setEnabled(hasSel);
        }
    }
    
    // Controleur 
    
    private void EditProfile() {
        view.setFieldsEditable(true);
        view.getBtnEdit().setVisible(false);
        view.getBtnSave().setVisible(true);
        view.getBtnCancel().setVisible(true);
        view.getBtnChangePassword().setVisible(false);
    }

    private void CancelEdit() {
        view.cancelEdit();
        view.setFieldsEditable(false);
        view.getBtnEdit().setVisible(true);
        view.getBtnSave().setVisible(false);
        view.getBtnCancel().setVisible(false);
        view.getBtnChangePassword().setVisible(true);
    }

    private void SaveProfile() {
        try {
            String firstName = view.getTxtFirstName().getText().trim();
            String lastName  = view.getTxtLastName().getText().trim();
            String phone     = view.getTxtPhone().getText().trim();
            String mail      = view.getTxtMail().getText().trim();
            String adress    = view.getTxtAdress().getText().trim();
            String postalCode = view.getTxtCP().getText().trim();
            String city      = view.getTxtCity().getText().trim();
            String country   = String.valueOf(view.getCmbCountry().getSelectedItem());

            if (firstName.isEmpty()) {
                throw new IllegalArgumentException("Le prénom est requis.");
            }
            if (lastName.isEmpty()) {
                throw new IllegalArgumentException("Le nom est requis.");
            }
            if (!isValidEmail(mail)) {
                throw new IllegalArgumentException("L'email est invalide.");
            }
            if (!phone.isEmpty() && !isValidPhone(phone)) {
                throw new IllegalArgumentException("Le numéro de téléphone est invalide.");
            }
            if (!postalCode.isEmpty() && !isValidPostalCode(postalCode)) {
                throw new IllegalArgumentException("Le code postal est invalide.");
            }

            // Mise à jour du contact
            Contact updatedContact = new Contact(
                    contact.getIdContact(),
                    firstName,
                    lastName,
                    phone,
                    mail,
                    contact.getPasswordHash(),
                    adress,
                    postalCode,
                    city,
                    country
            );

            serviceSQL.updateContact(updatedContact);
            this.contact = updatedContact;
            view.setContact(updatedContact);

            view.showMessage("Profil enregistré avec succès !",
                    "Succès", JOptionPane.INFORMATION_MESSAGE);

            view.setFieldsEditable(false);
            view.getBtnEdit().setVisible(true);
            view.getBtnSave().setVisible(false);
            view.getBtnCancel().setVisible(false);
            view.getBtnChangePassword().setVisible(true);

        } catch (IllegalArgumentException ex) {
            view.showMessage(ex.getMessage(),
                    "Erreur de validation", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            view.showMessage("Erreur lors de l'enregistrement : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ChangePassword() {
        ChangePasswordDialog dialog =
                new ChangePasswordDialog(view, serviceSQL, contact);
        dialog.setVisible(true);
    }

    // =========================================================
    //  VÉHICULES
    // =========================================================

    private void AddVehicle() {
        VehicleAddDialog dialog =
                new VehicleAddDialog(view, serviceSQL, contact);
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                loadVehicles();
            }
        });
        dialog.setVisible(true);
    }

    private void loadVehicles() {
        JPanel vehiclesPanel = view.getVehiclesPanel();
        vehiclesPanel.removeAll();

        try {
            List<Vehicle> vehicles = serviceSQL.selectVehiclesByContact(contact);

            if (vehicles.isEmpty()) {
                JLabel emptyLabel = new JLabel("Aucun véhicule enregistré");
                emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                emptyLabel.setForeground(new Color(150, 150, 150));
                emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                vehiclesPanel.add(emptyLabel);
            } else {
                for (Vehicle v : vehicles) {
                    vehiclesPanel.add(createVehicleCard(v));
                    vehiclesPanel.add(Box.createRigidArea(new Dimension(0, 15)));
                }
            }

            vehiclesPanel.revalidate();
            vehiclesPanel.repaint();

        } catch (SQLException ex) {
            view.showMessage("Erreur lors du chargement des véhicules : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createVehicleCard(Vehicle vehicle) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
                new EmptyBorder(15, 20, 15, 20)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        card.setBackground(Color.WHITE);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);

        JPanel platePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        platePanel.setBackground(Color.WHITE);

        JLabel plateLabel = new JLabel(vehicle.getImmat());
        plateLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        platePanel.add(plateLabel);

        platePanel.add(Box.createRigidArea(new Dimension(15, 0)));

        if (vehicle.isDefault()) {
            JLabel defaultBadge = new JLabel("Par défaut");
            defaultBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
            defaultBadge.setForeground(new Color(33, 150, 243));
            defaultBadge.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(33, 150, 243), 1, true),
                    new EmptyBorder(2, 8, 2, 8)
            ));
            platePanel.add(defaultBadge);
        } else {
            JButton btnMakeDefault = new JButton("Définir par défaut");
            btnMakeDefault.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            btnMakeDefault.setForeground(new Color(100, 100, 100));
            btnMakeDefault.setBackground(new Color(245, 245, 245));
            btnMakeDefault.setFocusPainted(false);
            btnMakeDefault.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(200, 200, 200), 1, true),
                    new EmptyBorder(2, 8, 2, 8)
            ));
            btnMakeDefault.setCursor(new Cursor(Cursor.HAND_CURSOR));

            btnMakeDefault.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    btnMakeDefault.setForeground(new Color(33, 150, 243));
                    btnMakeDefault.setBorder(new LineBorder(new Color(33, 150, 243), 1, true));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    btnMakeDefault.setForeground(new Color(100, 100, 100));
                    btnMakeDefault.setBorder(new LineBorder(new Color(200, 200, 200), 1, true));
                }
            });

            btnMakeDefault.addActionListener(e -> changeDefaultVehicle(vehicle));

            platePanel.add(btnMakeDefault);
        }

        infoPanel.add(platePanel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JLabel detailsLabel = new JLabel(
                "Hauteur : " + vehicle.getHeight() + "m | Type : " +
                vehicle.getVehicleType().getDesignation()
        );
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsLabel.setForeground(new Color(120, 120, 120));
        infoPanel.add(detailsLabel);

        card.add(infoPanel, BorderLayout.CENTER);

        JButton btnDelete = new JButton("Supprimer");
        btnDelete.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        btnDelete.setForeground(new Color(244, 67, 54));
        btnDelete.setBackground(Color.WHITE);
        btnDelete.setFocusPainted(false);
        btnDelete.setBorderPainted(false);
        btnDelete.setContentAreaFilled(false);
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDelete.setToolTipText("Supprimer ce véhicule");

        btnDelete.addActionListener(e -> deleteVehicle(vehicle));

        card.add(btnDelete, BorderLayout.EAST);

        return card;
    }

    private void deleteVehicle(Vehicle vehicle) {
        int confirm = JOptionPane.showConfirmDialog(
                view,
                "Êtes-vous sûr de vouloir supprimer le véhicule " + vehicle.getImmat() + " ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean wasDefault = vehicle.isDefault();

                serviceSQL.deleteVehicle(vehicle);

                if (wasDefault) {
                    List<Vehicle> remainingVehicles =
                            serviceSQL.selectVehiclesByContact(contact);

                    if (!remainingVehicles.isEmpty()) {
                        Vehicle newDefault = remainingVehicles.get(0);
                        newDefault.setDefault(true);
                        serviceSQL.updateVehicle(newDefault);
                    }
                }

                loadVehicles();
                JOptionPane.showMessageDialog(view,
                        "Véhicule supprimé avec succès.");

            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(view,
                        "Erreur lors de la suppression : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void changeDefaultVehicle(Vehicle newDefault) {
        try {
            serviceSQL.setVehicleAsDefault(newDefault);
            loadVehicles();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(view,
                    "Erreur lors du changement de véhicule par défaut : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    //  PAIEMENTS & TRANSACTIONS
    // =========================================================

    private void loadPaymentCardsAndTransact() {
        loadTableCard();
        loadTableTransac();
    }

    private void loadTableCard() {
        DefaultTableModel model = view.getPaymentsModel();
        model.setRowCount(0);

        final String sqlQuery =
                "SELECT IdCartePaiement, Marque, QuatreDerniers, MoisExpiration, AnneeExpiration, Status " +
                "FROM CartePaiement WHERE IdContact = ?;";

        try (PreparedStatement ps = serviceSQL.getConnectionDB().prepareStatement(sqlQuery)) {
            ps.setInt(1, contact.getIdContact());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("IdCartePaiement");
                    String brand = rs.getString("Marque");
                    String last4 = rs.getString("QuatreDerniers");
                    int mm = rs.getInt("MoisExpiration");
                    int yy = rs.getInt("AnneeExpiration");
                    String st = rs.getString("Status");
                    String masked = "**** **** **** " + last4;
                    String exp = String.format("%02d/%d", mm, yy);

                    model.addRow(new Object[]{id, brand, masked, exp, st});
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Chargement cartes impossible : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadTableTransac() {
        DefaultTableModel model = view.getTransactionsModel();
        model.setRowCount(0);

        final String sqlQuery =
                "SELECT t.MontantCentimes, t.Reference, t.DateTransaction " +
                "FROM Transaction t " +
                "JOIN CartePaiement pm ON pm.IdCartePaiement = t.IdCartePaiement " +
                "WHERE pm.IdContact = ? " +
                "ORDER BY t.DateTransaction DESC";

        try (PreparedStatement ps = serviceSQL.getConnectionDB().prepareStatement(sqlQuery)) {
            ps.setInt(1, contact.getIdContact());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("DateTransaction");
                    int amountCents = rs.getInt("MontantCentimes");
                    String reference = rs.getString("Reference");

                    String dateStr = (ts == null) ? "" :
                            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                                    .format(ts.toLocalDateTime());
                    String amountStr = String.format("%.2f", amountCents / 100.0);

                    model.addRow(new Object[]{dateStr, amountStr, reference});
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            view.showMessage("Chargement transactions impossible : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void AddCard() {
        PaymentMethodAddDialog dlg =
                new PaymentMethodAddDialog(view, contact, serviceSQL);
        dlg.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (dlg.isSaved()) loadTableCard();
            }
        });
        dlg.setVisible(true);
    }

    private void EditCard() {
        JTable tbl = view.getTblPayments();
        DefaultTableModel model = view.getPaymentsModel();

        int row = tbl.getSelectedRow();
        if (row == -1) return;
        int modelRow = tbl.convertRowIndexToModel(row);

        int id = (int) model.getValueAt(modelRow, 0);
        String brand = String.valueOf(model.getValueAt(modelRow, 1));
        String maskedNumber = String.valueOf(model.getValueAt(modelRow, 2));
        String exp = String.valueOf(model.getValueAt(modelRow, 3));
        String status = String.valueOf(model.getValueAt(modelRow, 4));

        int mm = 1, yy = 2099;
        try {
            String[] parts = exp.split("/");
            mm = Integer.parseInt(parts[0]);
            yy = Integer.parseInt(parts[1]);
        } catch (Exception ignore) {}

        PaymentMethodEditDialog dlg =
                new PaymentMethodEditDialog(view, serviceSQL, id, brand, maskedNumber, mm, yy, status);
        dlg.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                if (dlg.isSaved()) loadTableCard();
            }
        });
        dlg.setVisible(true);
    }

    private void DeleteCard() {
        JTable tbl = view.getTblPayments();
        DefaultTableModel model = view.getPaymentsModel();
        int row = tbl.getSelectedRow();
        if (row == -1) return;
        int modelRow = tbl.convertRowIndexToModel(row);
        int id = (int) model.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                view, "Supprimer ce moyen de paiement ?", "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            serviceSQL.deletePaymentMethod(id);
            loadTableCard();
            JOptionPane.showMessageDialog(view, "Moyen de paiement supprimé.");
        } catch (SQLException ex) {
            view.showMessage("Suppression échouée : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void SwitchStatus() {
        JTable tbl = view.getTblPayments();
        DefaultTableModel model = view.getPaymentsModel();

        int row = tbl.getSelectedRow();
        if (row == -1) return;
        int modelRow = tbl.convertRowIndexToModel(row);
        int id = (int) model.getValueAt(modelRow, 0);

        String exp = String.valueOf(model.getValueAt(modelRow, 3));
        String status = String.valueOf(model.getValueAt(modelRow, 4));
        status = status.equals("ACTIVE") ? "DISABLED" : "ACTIVE";

        int mm = 1, yy = 2099;
        try {
            String[] parts = exp.split("/");
            mm = Integer.parseInt(parts[0]);
            yy = Integer.parseInt(parts[1]);
        } catch (Exception ignore) {}

        try {
            serviceSQL.updatePaymentCard(id, mm, yy, status);
            loadTableCard();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // =========================================================
    //  VALIDATION UTIL
    // =========================================================

    private boolean isValidEmail(String email) {
        return email != null &&
               email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isValidPhone(String phone) {
        return phone != null &&
               phone.matches("^[0-9+ ()-]{6,20}$");
    }

    private boolean isValidPostalCode(String postalCode) {
        return postalCode != null &&
               postalCode.matches("^\\d{5}$");
    }

}
