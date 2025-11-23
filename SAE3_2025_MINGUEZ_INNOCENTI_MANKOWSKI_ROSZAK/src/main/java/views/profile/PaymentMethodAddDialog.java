package views.profile;

import services.CardService;
import services.SQLService;
import models.Contact;
import models.PaymentCard;

import javax.swing.*;
import java.awt.*;
import java.util.UUID;

@SuppressWarnings("serial")
public class PaymentMethodAddDialog extends JDialog {
    private final SQLService serviceSQL;
    private final Contact contact;
    private Profile profile;

    private JTextField txtHolder, txtNumber, txtExpMonth, txtExpYear, txtCvc;
    private boolean saved = false;

    public PaymentMethodAddDialog(Profile profile, Contact contact, SQLService serviceSQL) {
    	this.profile = profile;
        this.serviceSQL = serviceSQL;
        this.contact = contact;

        setLayout(new BorderLayout(10,10));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtHolder   = new JTextField(24);
        txtNumber   = new JTextField(24);
        txtExpMonth = new JTextField(2);
        txtExpYear  = new JTextField(4);
        txtCvc      = new JTextField(4);

        int y=0;
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Cardholder name:"), gbc);
        gbc.gridx=1; form.add(txtHolder, gbc);

        gbc.gridy=++y; gbc.gridx=0; form.add(new JLabel("Card number:"), gbc);
        gbc.gridx=1; form.add(txtNumber, gbc);

        gbc.gridy=++y; gbc.gridx=0; form.add(new JLabel("Exp. month (MM):"), gbc);
        gbc.gridx=1; form.add(txtExpMonth, gbc);

        gbc.gridy=++y; gbc.gridx=0; form.add(new JLabel("Exp. year (YYYY):"), gbc);
        gbc.gridx=1; form.add(txtExpYear, gbc);

        gbc.gridy=++y; gbc.gridx=0; form.add(new JLabel("CVC:"), gbc);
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
        setLocationRelativeTo(this.profile);
    }

    private void onSave() {
        try {
            String holder = txtHolder.getText().trim();
            String number = txtNumber.getText().replaceAll("\\s+", "");
            int mm = Integer.parseInt(txtExpMonth.getText().trim());
            int yy = Integer.parseInt(txtExpYear.getText().trim());
            String cvc = txtCvc.getText().trim();

            if (holder.isEmpty()) throw new IllegalArgumentException("Cardholder required.");
            if (!CardService.isValid(number)) throw new IllegalArgumentException("Card number invalid.");
            if (mm < 1 || mm > 12) throw new IllegalArgumentException("Month must be 01..12.");
            CardService.ensureNotExpired(mm, yy);
            if (cvc.length() < 3 || cvc.length() > 4) throw new IllegalArgumentException("CVC invalid.");

            String brand = CardService.detectBrand(number);
            String last4 = CardService.last4(number);
            String token = "tok_" + UUID.randomUUID().toString().replace("-", "");

            
            
            this.serviceSQL.insertPaymentCard(contact.getIdContact(), new PaymentCard(brand, last4, mm, yy, holder, token, "ACTIVE", this.contact));

            saved = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation/DB error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
}
