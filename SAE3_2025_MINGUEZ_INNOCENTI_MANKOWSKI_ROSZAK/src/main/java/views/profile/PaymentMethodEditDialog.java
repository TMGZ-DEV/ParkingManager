package views.profile;

import services.SQLService;

import javax.swing.*;
import java.awt.*;

@SuppressWarnings("serial")
public class PaymentMethodEditDialog extends JDialog {
    private final SQLService serviceSQL;
    private final int idPaymentMethod;
    private Profile profile;

    private JTextField txtBrand, txtMasked, txtExpMonth, txtExpYear;
    private JComboBox<String> cmbStatus;
    private boolean saved = false;

    public PaymentMethodEditDialog(Profile profile, SQLService serviceSQL,
                                   int idPaymentMethod, String brand, String masked,
                                   int expMonth, int expYear, String status) {
        this.serviceSQL = serviceSQL;
        this.idPaymentMethod = idPaymentMethod;
        this.profile = profile;

        setLayout(new BorderLayout(10,10));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,6,6,6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        txtBrand = new JTextField(brand);
        txtBrand.setEditable(false);
        txtMasked = new JTextField(masked);
        txtMasked.setEditable(false);
        txtExpMonth = new JTextField(String.format("%02d", expMonth));
        txtExpYear  = new JTextField(String.valueOf(expYear));
        cmbStatus = new JComboBox<>(new String[] { "ACTIVE", "DISABLED" });
        cmbStatus.setSelectedItem(status);

        int y=0;
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Brand:"), gbc);
        gbc.gridx=1; form.add(txtBrand, gbc);
        gbc.gridy=++y; gbc.gridx=0; form.add(new JLabel("Masked:"), gbc);
        gbc.gridx=1; form.add(txtMasked, gbc);
        gbc.gridy=++y; gbc.gridx=0; form.add(new JLabel("Exp. month (MM):"), gbc);
        gbc.gridx=1; form.add(txtExpMonth, gbc);
        gbc.gridy=++y; gbc.gridx=0; form.add(new JLabel("Exp. year (YYYY):"), gbc);
        gbc.gridx=1; form.add(txtExpYear, gbc);
        gbc.gridy=++y; gbc.gridx=0; form.add(new JLabel("Status:"), gbc);
        gbc.gridx=1; form.add(cmbStatus, gbc);

        add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Cancel");
        JButton btnSave   = new JButton("Save");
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
            int mm = Integer.parseInt(txtExpMonth.getText().trim());
            int yy = Integer.parseInt(txtExpYear.getText().trim());
            if (mm < 1 || mm > 12) throw new IllegalArgumentException("Month must be 01..12");
            if (yy < 2000 || yy > 2100) throw new IllegalArgumentException("Year out of range");

            String status = String.valueOf(cmbStatus.getSelectedItem());
            this.serviceSQL.updatePaymentCard(idPaymentMethod, mm, yy, status);

            saved = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation/DB error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
}
