package views.profile;

import views.ParkingManager;
import services.SQLService;

import models.Contact;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.function.BiFunction;

public class Profile extends JPanel {

    private static final long serialVersionUID = 1L;

    private final ParkingManager parent;
    private final SQLService serviceSQL;
    private Contact contact;

    private JTextField txtLastName, txtFirstName, txtMail, txtPhone;
    private JTextField txtAdress, txtCP, txtCity;
    private JComboBox<String> cmbCountry;

    private JButton btnSave, btnCancel, btnExit;

    private JTable tblPayments, tblTransactions;
    private DefaultTableModel paymentsModel, transactionsModel;

    public Profile(ParkingManager parent, SQLService serviceSQL, Contact contact) {
        this.parent = parent;
        this.serviceSQL = serviceSQL;
        this.contact = contact;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        add(buildClientInfoPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(),    BorderLayout.CENTER);
        add(buildBottomPanel(),    BorderLayout.SOUTH);

        loadTableCard();
        loadTableTransac();
    }

    private JPanel buildClientInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 10, 2, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        Border round = new LineBorder(new Color(0xD0,0xD5,0xDD), 1, true);
        Border pad   = new EmptyBorder(5, 5, 5, 5);
        Border fieldBorder = new CompoundBorder(round, pad);

        txtLastName = new JTextField(20);
        txtLastName.setText(this.contact.getLastName());
        txtLastName.setBorder(fieldBorder);

        txtFirstName = new JTextField(20);
        txtFirstName.setText(this.contact.getFirstName());
        txtFirstName.setBorder(fieldBorder);

        txtMail = new JTextField(25);
        txtMail.setText(this.contact.getMail());
        txtMail.setBorder(fieldBorder);

        txtPhone = new JTextField(15);
        txtPhone.setText(this.contact.getPhone());
        txtPhone.setBorder(fieldBorder);

        txtAdress = new JTextField(25);
        txtAdress.setText(this.contact.getAdress());
        txtAdress.setBorder(fieldBorder);

        txtCP = new JTextField(6);
        txtCP.setText(this.contact.getPostalCode());
        txtCP.setBorder(fieldBorder);

        txtCity = new JTextField(20);
        txtCity.setText(this.contact.getCity());
        txtCity.setBorder(fieldBorder);

        cmbCountry = new JComboBox<>(new String[] {
            "--- SELECT ---", "France", "United States", "Spain", "Germany", "United Kingdom", "Italy", "Other"
        });
        cmbCountry.setBorder(fieldBorder);
        buildSelectCountry();

        BiFunction<String, JComponent, JPanel> field = (label, component) -> {
            JPanel p = new JPanel(new BorderLayout(0, 6));
            JLabel lab = new JLabel(label);
            lab.setFont(lab.getFont().deriveFont(Font.PLAIN));
            lab.setForeground(new Color(0x33,0x33,0x33));
            p.add(lab, BorderLayout.NORTH);
            p.add(component, BorderLayout.CENTER);
            p.setOpaque(false);
            return p;
        };

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; panel.add(field.apply("First Name", txtFirstName), gbc);
        gbc.gridx = 1;               panel.add(field.apply("Last Name",  txtLastName),  gbc);

        gbc.gridy = ++y;
        gbc.gridx = 0; panel.add(field.apply("Phone Number", txtPhone), gbc);
        gbc.gridx = 1; panel.add(field.apply("Email address", txtMail), gbc);

        gbc.gridy = ++y;
        gbc.gridx = 0; panel.add(field.apply("City", txtCity), gbc);
        gbc.gridx = 1; panel.add(field.apply("Country", cmbCountry), gbc);

        gbc.gridy = ++y;
        gbc.gridx = 0; panel.add(field.apply("Postcode", txtCP), gbc);

        gbc.gridy = ++y;
        gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(field.apply("Address", txtAdress), gbc);
        gbc.gridwidth = 1;

        return panel;
    }

    private JTabbedPane buildCenterPanel() {
        JTabbedPane tabs = new JTabbedPane();

        JPanel paymentPanel = new JPanel(new BorderLayout(10, 10));
        paymentsModel = new DefaultTableModel(
            new Object[][] {},
            new String[] { "Id", "Card Brand", "Masked Number", "Expiration", "Status" }
        ) { 
        	@Override public boolean isCellEditable(int r, int c) { 
        		return false; 
        		} 
        };

        tblPayments = new JTable(paymentsModel);
        paymentPanel.add(new JScrollPane(tblPayments), BorderLayout.CENTER);

        tblPayments.getColumnModel().getColumn(0).setMinWidth(0);
        tblPayments.getColumnModel().getColumn(0).setMaxWidth(0);
        tblPayments.getColumnModel().getColumn(0).setWidth(0);

        JButton btnAddCard    = new JButton("Add");
        JButton btnEditCard   = new JButton("Edit");
        JButton btnDeleteCard = new JButton("Delete");
        JButton btnSwitchStatus = new JButton("Switch Status");
        btnEditCard.setEnabled(false);
        btnDeleteCard.setEnabled(false);
        btnSwitchStatus.setEnabled(false);

        JPanel paymentButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        paymentButtons.add(btnAddCard);
        paymentButtons.add(btnEditCard);
        paymentButtons.add(btnDeleteCard);
        paymentButtons.add(btnSwitchStatus);
        paymentPanel.add(paymentButtons, BorderLayout.NORTH);

        tblPayments.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSel = tblPayments.getSelectedRow() != -1;
            btnEditCard.setEnabled(hasSel);
            btnDeleteCard.setEnabled(hasSel);
            btnSwitchStatus.setEnabled(hasSel);
        });

        btnAddCard.addActionListener(e -> {
            PaymentMethodAddDialog dlg =
                new PaymentMethodAddDialog(this, this.contact, this.serviceSQL);
            dlg.addWindowListener(new WindowAdapter() {
                @Override public void windowClosed(WindowEvent e) {
                    if (dlg.isSaved()) loadTableCard();
                }
            });
            dlg.setVisible(true);
        });

        loadTableCard();
        
        btnEditCard.addActionListener(e -> {
            int row = tblPayments.getSelectedRow();
            if (row == -1) return;
            int modelRow = tblPayments.convertRowIndexToModel(row);

            int id     			= (int)( paymentsModel.getValueAt(modelRow, 0));
            String brand    	= String.valueOf(paymentsModel.getValueAt(modelRow, 1));
            String maskedNumber = String.valueOf(paymentsModel.getValueAt(modelRow, 2));
            String exp  		= String.valueOf(paymentsModel.getValueAt(modelRow, 3));
            String status   	= String.valueOf(paymentsModel.getValueAt(modelRow, 4));

            int mm = 1, yy = 2099;
            try {
                String[] parts = exp.split("/");
                mm = Integer.parseInt(parts[0]);
                yy = Integer.parseInt(parts[1]);
            } catch (Exception ignore) { }

            PaymentMethodEditDialog dlg =
                new PaymentMethodEditDialog(this, this.serviceSQL, id, brand, maskedNumber, mm, yy, status);
            dlg.addWindowListener(new WindowAdapter() {
                @Override public void windowClosed(WindowEvent e) {
                    if (dlg.isSaved()) loadTableCard();
                }
            });
            dlg.setVisible(true);
        });

        btnDeleteCard.addActionListener(e -> {
            int row = tblPayments.getSelectedRow();
            if (row == -1) return;
            int modelRow = tblPayments.convertRowIndexToModel(row);
            int id = (int) paymentsModel.getValueAt(modelRow, 0);

            int confirm = JOptionPane.showConfirmDialog(
                this, "Delete this payment method?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
            );
            if (confirm != JOptionPane.YES_OPTION) return;

            try {
                this.serviceSQL.deletePaymentMethod(id);
                loadTableCard();
                JOptionPane.showMessageDialog(this, "Payment method deleted.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Delete failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnSwitchStatus.addActionListener(e -> {
        	int row = tblPayments.getSelectedRow();
        	int modelRow = tblPayments.convertRowIndexToModel(row);
        	int id = (int)paymentsModel.getValueAt(modelRow, 0);

            String exp  		= String.valueOf(paymentsModel.getValueAt(modelRow, 3));
            String status   	= String.valueOf(paymentsModel.getValueAt(modelRow, 4));

            if (status.equals("ACTIVE")) {
            	status = "DISABLED";
            } else {
            	status = "ACTIVE";
            }
            
            int mm = 1, yy = 2099;
            try {
                String[] parts = exp.split("/");
                mm = Integer.parseInt(parts[0]);
                yy = Integer.parseInt(parts[1]);
            } catch (Exception ignore) { }
        	
        	try {
				this.serviceSQL.updatePaymentCard(id, mm, yy, status);
				loadTableTransac();
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
        });

        JPanel transactionsPanel = new JPanel(new BorderLayout(10, 10));
        transactionsModel = new DefaultTableModel(
            new Object[][] {},
            new String[] { "Date", "Amount (€)", "Reference" }
        ) { @Override public boolean isCellEditable(int r, int c) { return false; } };
        tblTransactions = new JTable(transactionsModel);
        transactionsPanel.add(new JScrollPane(tblTransactions), BorderLayout.CENTER);

        tabs.addTab("Payment Methods", paymentPanel);
        tabs.addTab("Transactions", transactionsPanel);

        return tabs;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

        btnSave   = new JButton("Save");
        btnCancel = new JButton("Cancel");
        btnExit   = new JButton("Exit");

        panel.add(btnExit);
        panel.add(btnCancel);
        panel.add(btnSave);

        btnCancel.addActionListener(e -> {
            txtFirstName.setText(contact.getFirstName());
            txtLastName.setText(contact.getLastName());
            txtMail.setText(contact.getMail());
            txtPhone.setText(contact.getPhone());
            txtAdress.setText(contact.getAdress());
            txtCP.setText(contact.getPostalCode());
            txtCity.setText(contact.getCity());
            buildSelectCountry();
        });

        btnExit.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(
                this, "Are you sure you want to cancel and return to the main page?",
                "Cancel", JOptionPane.YES_NO_OPTION
            );
            if (choice == JOptionPane.YES_OPTION) {
            	try {
					this.parent.showView("ParkingManager");
				} catch (SQLException e1) {
					e1.printStackTrace();
				}
            }
        });

        btnSave.addActionListener(e -> {
            try {
                Contact updated = validateAndBuildContact();
                serviceSQL.updateContact(updated);
                this.contact = updated;
                JOptionPane.showMessageDialog(this, "Profile saved!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation error", JOptionPane.WARNING_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "DB error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private void loadTableCard() {
        if (paymentsModel == null) return;
        paymentsModel.setRowCount(0);

        final String sql =
            "SELECT IdPaymentMethod, Brand, Last4, ExpMonth, ExpYear, Status " +
            "FROM dbo.PaymentCardMethod " +
            "WHERE IdContact = ?;";

        try (PreparedStatement ps = this.serviceSQL.getConnectionDB().prepareStatement(sql)) {
            ps.setInt(1, this.contact.getIdContact());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id      = rs.getInt("IdPaymentMethod");
                    String brand = rs.getString("Brand");
                    String last4 = rs.getString("Last4");
                    int mm       = rs.getInt("ExpMonth");
                    int yy       = rs.getInt("ExpYear");
                    String st    = rs.getString("Status");
                    String masked = "**** **** **** " + last4;
                    String exp    = String.format("%02d/%d", mm, yy);

                    paymentsModel.addRow(new Object[] { id, brand, masked, exp, st });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Chargement cartes impossible : " + ex.getMessage());
        }
    }

    private void loadTableTransac() {
        transactionsModel.setRowCount(0);

        final String sql =
            "SELECT t.AmountCents, t.[Reference], t.DateTransaction " +
            "FROM dbo.[Transaction] t " +
            "JOIN dbo.PaymentCardMethod pm ON pm.IdPaymentMethod = t.IdPaymentMethod " +
            "WHERE pm.IdContact = ? " +
            "ORDER BY t.DateTransaction DESC";

        try (PreparedStatement ps = serviceSQL.getConnectionDB().prepareStatement(sql)) {
            ps.setInt(1, this.contact.getIdContact());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("DateTransaction");
                    int amountCents       = rs.getInt("AmountCents");
                    String reference      = rs.getString("Reference");

                    String dateStr = (ts == null) ? "" :
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                            .format(ts.toLocalDateTime());
                    String amountStr = String.format("%.2f", amountCents / 100.0);

                    transactionsModel.addRow(new Object[] { dateStr, amountStr, reference });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Chargement transactions impossible : " + ex.getMessage());
        }
    }

    private boolean isMail(String s) { return s != null && s.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"); }
    private boolean isPhone(String s){ return s != null && s.matches("^[0-9+ ()-]{6,20}$"); }
    private boolean isPostalCode(String s){ return s != null && s.matches("^\\d{5}$"); }

    private Contact validateAndBuildContact() {
        String first   = txtFirstName.getText().trim();
        String last    = txtLastName.getText().trim();
        String mail    = txtMail.getText().trim();
        String phone   = txtPhone.getText().trim();
        String adr     = txtAdress.getText().trim();
        String cp      = txtCP.getText().trim();
        String city    = txtCity.getText().trim();
        String country = String.valueOf(cmbCountry.getSelectedItem());

        if (first.isEmpty()) throw new IllegalArgumentException("First Name is required.");
        if (last.isEmpty())  throw new IllegalArgumentException("Last Name is required.");
        if (!isMail(mail))   throw new IllegalArgumentException("Mail is invalid.");
        if (!phone.isEmpty() && !isPhone(phone)) throw new IllegalArgumentException("Phone number is invalid.");
        if (!cp.isEmpty() && !isPostalCode(cp))  throw new IllegalArgumentException("Postal code is invalid.");

        return new Contact(
            this.contact.getIdContact(),
            first, last, phone, mail, this.contact.getPasswordHash(),
            adr, cp, city, country
        );
    }

    private void buildSelectCountry() {
        if (contact.getCountry() != null && !contact.getCountry().isEmpty()) {
            String userCountry = contact.getCountry().trim();
            boolean found = false;
            for (int i = 0; i < cmbCountry.getItemCount(); i++) {
                if (cmbCountry.getItemAt(i).equalsIgnoreCase(userCountry)) {
                    cmbCountry.setSelectedIndex(i);
                    found = true; break;
                }
            }
            if (!found) cmbCountry.setSelectedItem("Other");
        } else {
            cmbCountry.setSelectedIndex(0);
        }
    }
}
