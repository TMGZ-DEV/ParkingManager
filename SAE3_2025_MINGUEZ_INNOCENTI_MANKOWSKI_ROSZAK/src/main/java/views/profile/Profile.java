package views.profile;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.function.BiFunction;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;

import models.Contact;
import services.SQLService;

public class Profile extends JPanel {

	private static final long serialVersionUID = 1L;

	private JTextField txtLastName, txtFirstName, txtMail, txtPhone;
	private JTextField txtAdress, txtCP, txtCity;
	private JComboBox<String> cmbCountry;
	private JButton btnSave, btnCancel;
	
	private Contact contact;
	private SQLService serviceSQL;
	
	public Profile(SQLService serviceSQL, Contact contact) {
		this.contact = contact;
		this.serviceSQL = serviceSQL;
		
		if (contact == null) {
			throw new IllegalArgumentException("Le profil nécéssite un Contact non-nul !");
		}

		setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        add(buildClientInfoPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);
		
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

	    // Panel pour les moyens de paiement
	    JPanel paymentPanel = new JPanel(new BorderLayout(10, 10));
	    
	    DefaultTableModel paymentsModel = new DefaultTableModel(
	            new Object[][] {},
	            new String[] { "Card Brand", "Masked Number", "Expiration", "Default", "Status" }
	        );
	    
	    JTable tblPayments = new JTable(paymentsModel);
	    paymentPanel.add(new JScrollPane(tblPayments), BorderLayout.CENTER);

	    JPanel paymentButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
	    JButton btnAddCard = new JButton("Add");
	    JButton btnEditCard = new JButton("Edit");
	    JButton btnDeleteCard = new JButton("Delete");
	    paymentButtons.add(btnAddCard);
	    paymentButtons.add(btnEditCard);
	    paymentButtons.add(btnDeleteCard);
	    paymentPanel.add(paymentButtons, BorderLayout.NORTH);
	    
	    btnAddCard.addActionListener( e -> {
	    	PaymentMethodAddDialog dlg = new PaymentMethodAddDialog(this, this.contact, this.serviceSQL);
	        dlg.setVisible(true);
	        
	        /*
            String masked = CardService.maskLast4(card.getLast4());
            String exp = String.format("%02d/%d", card.getExpMonth(), card.getExpYear());
            ((DefaultTableModel) paymentsModel).addRow(new Object[]{
            		card.getBrandCard(), masked, exp, "ACTIVE"
            });
            */

	    });
	    
	    

	    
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

	    panel.add(btnCancel);
	    panel.add(btnSave);

	    btnCancel.addActionListener(e -> {
	        txtFirstName.setText(this.contact.getFirstName());
	        txtLastName.setText(this.contact.getLastName());
	        txtMail.setText(this.contact.getMail());
	        txtPhone.setText(this.contact.getPhone());
	        txtAdress.setText(this.contact.getAdress());
	        txtCP.setText(this.contact.getPostalCode());
	        txtCity.setText(this.contact.getCity());
	        cmbCountry.getSelectedItem().toString();
	        JOptionPane.showMessageDialog(this, "Annulé");
	    });


	    btnSave.addActionListener(e -> {
	        Contact contact = validateAndBuildContact();
	        try {
	        	this.contact = contact;
				serviceSQL.updateContact(contact);
		        JOptionPane.showMessageDialog(this, "Profil Sauvegardé!");
			} catch (SQLException e1) {
		        JOptionPane.showMessageDialog(this, "Une erreur est survenu !");
			}
	    });

	    return panel;
	}
	
	
	private boolean isMail(String s) {
		return s != null && s.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
	}
	
	private boolean isPhone(String s) {
	    return s != null && s.matches("^[0-9+ ()-]{6,20}$");
	}
	
	private boolean isPostalCode(String s) {
	    return s != null && s.matches("^\\d{5}$");
	}
	
	private Contact validateAndBuildContact() {
	    String first = txtFirstName.getText().trim();
	    String last  = txtLastName.getText().trim();
	    String mail  = txtMail.getText().trim();
	    String phone = txtPhone.getText().trim();
	    String adr   = txtAdress.getText().trim();
	    String cp    = txtCP.getText().trim();
	    String city  = txtCity.getText().trim();
	    String country = cmbCountry.getSelectedItem().toString();
	    
	    if (first.isEmpty()) {
	    	throw new IllegalArgumentException("First Name is required.");
	    }
	    if (last.isEmpty()) {
	    	throw new IllegalArgumentException("Last Name is required.");
	    }
	    if (!isMail(mail)) {
	    	throw new IllegalArgumentException("Mail is invalid.");
	    }
	    if (!phone.isEmpty() && !isPhone(phone)) {
	    	throw new IllegalArgumentException("Phone number is invalid.");
	    }
	    if (!cp.isEmpty() && !isPostalCode(cp)) {
	    	throw new IllegalArgumentException("Postal code is invalid.");
	    }
	    
	    Contact updated = new Contact(
	            this.contact.getIdContact(), first, last,
	            phone, mail, this.contact.getPasswordHash(),
	            adr, cp, city, country
	        );
	    return updated;
	}
	
	private void buildSelectCountry() {
		if (this.contact.getCountry() != null && !this.contact.getCountry().isEmpty()) {
	        String userCountry = this.contact.getCountry().trim();
	        
	        boolean found = false;
	        for (int i = 0; i < cmbCountry.getItemCount(); i++) {
	            if (cmbCountry.getItemAt(i).equalsIgnoreCase(userCountry)) {
	                cmbCountry.setSelectedIndex(i);
	                found = true;
	                break;
	            }
	        }

	        if (!found) {
	            cmbCountry.setSelectedItem("Other");
	        }
	    } else {
	        cmbCountry.setSelectedIndex(0);
	    }
	}
	




}
