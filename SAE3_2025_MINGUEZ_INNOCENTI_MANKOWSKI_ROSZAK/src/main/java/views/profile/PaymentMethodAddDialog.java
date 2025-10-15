package views.profile;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.YearMonth;
import java.util.UUID;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;
import models.Contact;
import models.PaymentCard;
import services.CardService;
import services.SQLService;

public class PaymentMethodAddDialog extends JDialog {

	private static final long serialVersionUID = 1L;

	private SQLService serviceSQL;
	private Contact contact;
	private PaymentCard result;
	
	private JTextField txtHolder, txtNumber, txtExpMonth, txtExpYear, txtCvc;
	private boolean saved = false;

	
	public PaymentMethodAddDialog(Profile profile, Contact contact, SQLService serviceSQL) {
		this.serviceSQL = serviceSQL;
		this.contact = contact;
		
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10,10));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
		
        
        JLabel lblHolder = new JLabel("Cardholder name:");
        JLabel lblNumber = new JLabel("Card number:");
        JLabel lblExpMonth = new JLabel("Exp. month (MM):");
        JLabel lblExpYear  = new JLabel("Exp. year (YYYY):");
        JLabel lblCvc      = new JLabel("CVC:");
        
        txtHolder   = new JTextField(24);
        txtNumber   = new JTextField(24);
        txtExpMonth = new JTextField(2);
        txtExpYear  = new JTextField(4);
        txtCvc      = new JTextField(4);
        
        int y=0;
        gbc.gridx=0; gbc.gridy=y; form.add(lblHolder, gbc);
        gbc.gridx=1; form.add(txtHolder, gbc);

        gbc.gridy=++y; gbc.gridx=0; form.add(lblNumber, gbc);
        gbc.gridx=1; form.add(txtNumber, gbc);

        gbc.gridy=++y; gbc.gridx=0; form.add(lblExpMonth, gbc);
        gbc.gridx=1; form.add(txtExpMonth, gbc);

        gbc.gridy=++y; gbc.gridx=0; form.add(lblExpYear, gbc);
        gbc.gridx=1; form.add(txtExpYear, gbc);

        gbc.gridy=++y; gbc.gridx=0; form.add(lblCvc, gbc);
        gbc.gridx=1; form.add(txtCvc, gbc);

        add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Cancel");
        JButton btnSave   = new JButton("Add");
        actions.add(btnCancel);
        actions.add(btnSave);
        add(actions, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());

        pack();
        setLocationRelativeTo(profile);
	}
	
	private void onSave() {
        try {
            String holder = txtHolder.getText().trim();
            String number = txtNumber.getText().replaceAll("\\s+", "");
            String mmStr  = txtExpMonth.getText().trim();
            String yyStr  = txtExpYear.getText().trim();
            String cvc    = txtCvc.getText().trim();

            if (holder.isEmpty()) {
            	throw new IllegalArgumentException("Cardholder required.");
            }
            if (!CardService.isValid(number)) {
            	throw new IllegalArgumentException("Card number invalid.");
            }
            
            int mm = Integer.parseInt(mmStr);
            int yy = Integer.parseInt(yyStr);
            
            if (mm < 1 || mm > 12) {
            	throw new IllegalArgumentException("Month must be 01..12.");
            }
            
            YearMonth exp = YearMonth.of(yy, mm);
            
            if (exp.isBefore(YearMonth.now())) {
            	throw new IllegalArgumentException("Card is expired.");
            }
            if (cvc.length() < 3 || cvc.length() > 4) {
            	throw new IllegalArgumentException("CVC invalid.");
            }

            String brand = CardService.detectBrand(number);
            String last4 = CardService.last4(number);
            String token = "tok_" + UUID.randomUUID().toString().replace("-", "");
            

            PaymentCard card = new PaymentCard(brand, last4, mm, yy, holder, token, "ACTIVE");
            try {
                serviceSQL.addPaymentCard(this.contact.getIdContact(), card);
                JOptionPane.showMessageDialog(this, "Card added.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Add failed: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation error", JOptionPane.WARNING_MESSAGE);
        }
    }
	
	public boolean isSaved() {
		return this.saved;
	}
	
	public PaymentCard getResult() {
		return this.result;
	}

}
