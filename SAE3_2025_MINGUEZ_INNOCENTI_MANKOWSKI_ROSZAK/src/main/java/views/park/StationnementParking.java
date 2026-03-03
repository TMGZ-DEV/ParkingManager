package views.park;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import controllers.StationnementParkingController;
import models.Contact;
import views.ParkingManager;

public class StationnementParking extends JPanel {

    private static final long serialVersionUID = 1L;

    private ParkingManager parent;

    private JComboBox<String> vehiculeCmbb;
    private JComboBox<String> parkingCmbb;
    private JButton btnStationner;
    private JLabel warningLabel;

    private JScrollPane scrollPane = null;

    public StationnementParking(ParkingManager parent, Contact contact) throws SQLException {
        this(parent, contact, null);
    }

    public StationnementParking(ParkingManager parent, Contact contact, String preSelectedParking) throws SQLException {
        this.parent = parent;

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(30, 250, 30, 250));

        this.scrollPane = new JScrollPane(buildFormPanel());
        this.scrollPane.setBorder(null);
        this.scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        this.scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        StationnementParkingController controller = new StationnementParkingController(this, parent, contact,
                preSelectedParking);

        vehiculeCmbb.addActionListener(controller);
        parkingCmbb.addActionListener(controller);
        btnStationner.addActionListener(controller);
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));

        // Titre
        JLabel titleLabel = new JLabel("Stationner en parking");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(titleLabel);

        formPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Sous-titre
        JLabel subtitleLabel = new JLabel("Entrez dans un parking et commencez votre stationnement");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(subtitleLabel);

        formPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Section Véhicule
        addLabel(formPanel, "Véhicule");
        this.vehiculeCmbb = new JComboBox<>();
        styleComboBox(this.vehiculeCmbb);
        formPanel.add(this.vehiculeCmbb);

        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Section Parking
        addLabel(formPanel, "Nom du parking");
        this.parkingCmbb = new JComboBox<>();
        styleComboBox(this.parkingCmbb);
        formPanel.add(this.parkingCmbb);

        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Info tarification
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(240, 248, 255));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 220, 240), 1, true),
                new EmptyBorder(15, 15, 15, 15)));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JLabel infoTitle = new JLabel("Tarification");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoTitle);

        infoPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel infoLabel1 = new JLabel("• Tarification au quart d'heure : 0,90 € par 15 minutes");
        infoLabel1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel1.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoLabel1);

        JLabel infoLabel2 = new JLabel("• Votre stationnement commence dès maintenant");
        infoLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel2.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoLabel2);

        JLabel infoLabel3 = new JLabel("• Vous pourrez choisir votre heure de départ après");
        infoLabel3.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel3.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(infoLabel3);

        formPanel.add(infoPanel);

        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Label d'avertissement hauteur véhicule
        warningLabel = new JLabel("");
        warningLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        warningLabel.setForeground(new Color(220, 53, 69)); // Rouge
        warningLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        warningLabel.setVisible(false);
        formPanel.add(warningLabel);

        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Bouton stationner
        btnStationner = new JButton("Stationner dans le parking");
        btnStationner.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnStationner.setBackground(new Color(120, 120, 120));
        btnStationner.setForeground(Color.WHITE);
        btnStationner.setFocusPainted(false);
        btnStationner.setBorderPainted(false);
        btnStationner.setEnabled(false);
        btnStationner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnStationner.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(btnStationner);

        add(formPanel, BorderLayout.CENTER);

        return formPanel;
    }

    private void addLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
    }

    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        comboBox.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // Méthodes utiles

    public JComboBox<String> getVehiculeCmbb() {
        return vehiculeCmbb;
    }

    public JComboBox<String> getParkingCmbb() {
        return parkingCmbb;
    }

    public JButton getBtnStationner() {
        return btnStationner;
    }

    public ParkingManager getParentFrame() {
        return parent;
    }

    public void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    public JLabel getWarningLabel() {
        return warningLabel;
    }

    public void setWarningVisible(boolean visible, String message) {
        if (visible) {
            warningLabel.setText("<html>* " + message + "</html>");
            warningLabel.setVisible(true);
        } else {
            warningLabel.setText("");
            warningLabel.setVisible(false);
        }
    }
}
