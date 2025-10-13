package views.profile;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import services.SQLService;

public class Profile extends JPanel {

	private static final long serialVersionUID = 1L;

	private JTextField txtLastName, txtFirstName, txtMail, txtPhone;
	private JTextField txtAdress, txtCP, txtCity, txtCountry;
	private JButton btnSave, btnCancel, btnReset;
	
	public Profile(SQLService sqlService) {

		setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        add(buildClientInfoPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
		
	}
	
	private JPanel buildClientInfoPanel() {
	    JPanel panel = new JPanel(new GridBagLayout());
	    GridBagConstraints gbc = new GridBagConstraints();
	    gbc.insets = new Insets(5, 5, 5, 5);
	    gbc.fill = GridBagConstraints.HORIZONTAL;
	    gbc.weightx = 1.0;

	    JLabel lblLastName = new JLabel("Last Name :");
	    JLabel lblFirstName = new JLabel("First Name :");
	    JLabel lblMail = new JLabel("Mail :");
	    JLabel lblPhone = new JLabel("Phone Number :");
	    JLabel lblAdress = new JLabel("Address :");
	    JLabel lblCP = new JLabel("Postal Code :");
	    JLabel lblCity = new JLabel("City :");
	    JLabel lblCountry = new JLabel("Country :");

	    txtLastName = new JTextField(20);
	    txtFirstName = new JTextField(20);
	    txtMail = new JTextField(25);
	    txtPhone = new JTextField(15);
	    txtAdress = new JTextField(25);
	    txtCP = new JTextField(6);
	    txtCity = new JTextField(20);
	    txtCountry = new JTextField(20);

	    int y = 0;

	    gbc.gridx = 0; gbc.gridy = y; panel.add(lblLastName, gbc);
	    gbc.gridx = 1; panel.add(txtLastName, gbc);
	    gbc.gridx = 2; panel.add(lblFirstName, gbc);
	    gbc.gridx = 3; panel.add(txtFirstName, gbc);

	    gbc.gridy = ++y;
	    gbc.gridx = 0; panel.add(lblMail, gbc);
	    gbc.gridx = 1; panel.add(txtMail, gbc);
	    gbc.gridx = 2; panel.add(lblPhone, gbc);
	    gbc.gridx = 3; panel.add(txtPhone, gbc);

	    gbc.gridy = ++y;
	    gbc.gridx = 0; panel.add(lblAdress, gbc);
	    gbc.gridx = 1; gbc.gridwidth = 3;
	    panel.add(txtAdress, gbc);
	    gbc.gridwidth = 1;

	    gbc.gridy = ++y;
	    gbc.gridx = 0; panel.add(lblCP, gbc);
	    gbc.gridx = 1; panel.add(txtCP, gbc);
	    gbc.gridx = 2; panel.add(lblCity, gbc);
	    gbc.gridx = 3; panel.add(txtCity, gbc);

	    gbc.gridy = ++y;
	    gbc.gridx = 0; panel.add(lblCountry, gbc);
	    gbc.gridx = 1; gbc.gridwidth = 3;
	    panel.add(txtCountry, gbc);
	    gbc.gridwidth = 1;

	    return panel;
	}
	
	private JTabbedPane buildCenterPanel() {
	    JTabbedPane tabs = new JTabbedPane();

	    // Panel pour les moyens de paiement
	    JPanel paymentPanel = new JPanel(new BorderLayout(10, 10));
	    JTable tblPayments = new JTable(new DefaultTableModel(
	        new Object[][] {},
	        new String[] { "Card Brand", "Masked Number", "Expiration", "Default", "Status" }
	    ));
	    paymentPanel.add(new JScrollPane(tblPayments), BorderLayout.CENTER);

	    JPanel paymentButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
	    JButton btnAddCard = new JButton("Add");
	    JButton btnEditCard = new JButton("Edit");
	    JButton btnDeleteCard = new JButton("Delete");
	    JButton btnSetDefault = new JButton("Set Default");
	    paymentButtons.add(btnAddCard);
	    paymentButtons.add(btnEditCard);
	    paymentButtons.add(btnDeleteCard);
	    paymentButtons.add(btnSetDefault);
	    paymentPanel.add(paymentButtons, BorderLayout.NORTH);

	    // Panel pour l’historique des transactions
	    JPanel transactionsPanel = new JPanel(new BorderLayout(10, 10));
	    JTable tblTransactions = new JTable(new DefaultTableModel(
	        new Object[][] {},
	        new String[] { "Date", "Type", "Amount (€)", "Status", "Reference" }
	    ));
	    transactionsPanel.add(new JScrollPane(tblTransactions), BorderLayout.CENTER);

	    tabs.addTab("Payment Methods", paymentPanel);
	    tabs.addTab("Transactions", transactionsPanel);

	    return tabs;
	}
	
	private JPanel buildBottomPanel() {
	    JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));

	    btnSave = new JButton("Save");
	    btnCancel = new JButton("Cancel");
	    btnReset = new JButton("Reset");

	    // Ajout dans le bon ordre : Cancel | Reset | Save
	    panel.add(btnCancel);
	    panel.add(btnReset);
	    panel.add(btnSave);

	    // Exemple d’actions (à adapter ensuite)
	    btnCancel.addActionListener(e -> {
	        // Fermer ou revenir à la vue précédente
	        JOptionPane.showMessageDialog(this, "Cancelled");
	    });

	    btnReset.addActionListener(e -> {
	        // Nettoyer les champs de saisie
	        txtLastName.setText("");
	        txtFirstName.setText("");
	        txtMail.setText("");
	        txtPhone.setText("");
	        txtAdress.setText("");
	        txtCP.setText("");
	        txtCity.setText("");
	        txtCountry.setText("");
	    });

	    btnSave.addActionListener(e -> {
	        // À implémenter : enregistrement via serviceSQL
	        JOptionPane.showMessageDialog(this, "Profile saved!");
	    });

	    return panel;
	}





}
