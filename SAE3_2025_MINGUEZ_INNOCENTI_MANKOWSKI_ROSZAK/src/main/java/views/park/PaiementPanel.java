package views.park;

import java.util.Date;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import controllers.PaiementController;
import models.Contact;
import models.Location;
import models.PaymentCard;
import models.Vehicle;
import views.ParkingManager;

public class PaiementPanel extends JPanel {
    
    private static final long serialVersionUID = 1L;
    
    private Contact contact;
    private ParkingManager parent;
    
    private String typeStationnement;
    private Vehicle vehicle;
    private Location location;
    private Date dateArrivee;
    private Date dateDepart;
    private double duree;
    private double montant;
    private int idStationnement;
    
    private JComboBox<PaymentCard> paymentCards;
    
    private JScrollPane scrollPane = null;
    
    private JButton annulerBtn;
    private JButton confirmerBtn;
    
    // Constructeur pour stationnement
    public PaiementPanel(ParkingManager parent, Contact contact,
                        String type, Vehicle vehicle, Location location,
                        Date arrivee, Date depart, double duree, double montant, int idStationnement) {
        this.parent = parent;
        this.contact = contact;
        this.typeStationnement = type;
        this.vehicle = vehicle;
        this.location = location;
        this.dateArrivee = arrivee;
        this.dateDepart = depart;
        this.duree = duree;
        this.montant = montant;
        this.idStationnement = idStationnement;

        
        setLayout(new BorderLayout());
        loadScrollPane();
        
        PaiementController controller = new PaiementController(this, contact);


        annulerBtn.addActionListener(controller);
        confirmerBtn.addActionListener(controller);
    }
    
    private void loadScrollPane() {
        this.scrollPane = new JScrollPane(loadContentPane());
        this.scrollPane.setBorder(null);
        this.scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        this.scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel loadContentPane() {
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(30, 250, 30, 250));
        
        // Panel principal
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        // Titre
        JLabel titleLabel = new JLabel("Page de paiement");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        // Sous-titre
        JLabel subtitleLabel = new JLabel("Confirmez votre paiement pour activer votre stationnement");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(subtitleLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Panel récapitulatif
        JPanel recapPanel = new JPanel();
        recapPanel.setLayout(new BoxLayout(recapPanel, BoxLayout.Y_AXIS));
        recapPanel.setBackground(Color.WHITE);
        recapPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
        recapPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
        
        JLabel recapTitle = new JLabel("Récapitulatif de votre stationnement");
        recapTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recapTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(recapTitle);
        
        recapPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Type de stationnement
        addRecapLine(recapPanel, "Type :", typeStationnement);
        
        // Véhicule
        addRecapLine(recapPanel, "Véhicule :", vehicle.getImmat());
        
        // Zone ou Parking
        if (typeStationnement.contains("voirie")) {
            addRecapLine(recapPanel, "Zone :", location.getLabel());
        } else {
            addRecapLine(recapPanel, "Parking :", location.getLabel());
        }
        
        // Affichage Arrivée / Départ / Durée pour les 2 types
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy 'à' HH:mm");
        
        if (dateArrivee != null) {
            addRecapLine(recapPanel, "Arrivée :", formatter.format(dateArrivee));
        }
        if (dateDepart != null) {
            addRecapLine(recapPanel, "Départ :", formatter.format(dateDepart));
        }
        
        // Durée : si duree > 0 on l’utilise, sinon on la calcule à partir des dates
        double dureeHeures = this.duree;
        if (dureeHeures <= 0 && dateArrivee != null && dateDepart != null) {
            long diffMillis = dateDepart.getTime() - dateArrivee.getTime();
            dureeHeures = diffMillis / (1000.0 * 60.0 * 60.0); // en heures
        }
        if (dureeHeures > 0) {
            addRecapLine(recapPanel, "Durée :", String.format("%.2f heure(s)", dureeHeures));
        }
        
        recapPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Séparateur
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        separator.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(separator);
        
        recapPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Montant à payer
        JLabel montantLabel = new JLabel(String.format("Montant à payer : %.2f €", montant));
        montantLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        montantLabel.setForeground(new Color(34, 139, 34));
        montantLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(montantLabel);
        
        mainPanel.add(recapPanel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        JLabel carteLabel = new JLabel("Moyen de paiement");
        carteLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        carteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(carteLabel);

        mainPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        // ComboBox des cartes
        this.paymentCards = new JComboBox<>();
        this.paymentCards.setAlignmentX(Component.LEFT_ALIGNMENT);
        this.paymentCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        this.paymentCards.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        mainPanel.add(this.paymentCards);



        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Panel info paiement
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(240, 248, 255));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 220, 240), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        
        
        infoPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JLabel infoLabel1 = new JLabel("Le système de paiement réel sera intégré prochainement.");
        infoLabel1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel1.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(infoLabel1);
        
        JLabel infoLabel2 = new JLabel("Pour cette démonstration, cliquez sur \"Confirmer le paiement\" pour");
        infoLabel2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel2.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(infoLabel2);
        
        JLabel infoLabel3 = new JLabel("simuler un paiement réussi.");
        infoLabel3.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        infoLabel3.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoPanel.add(infoLabel3);
        
        mainPanel.add(infoPanel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Panel boutons
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Bouton Annuler
        annulerBtn = new JButton("Annuler");
        annulerBtn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        annulerBtn.setBackground(Color.WHITE);
        annulerBtn.setForeground(Color.BLACK);
        annulerBtn.setFocusPainted(false);
        annulerBtn.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        buttonPanel.add(annulerBtn);
        
        // Bouton Confirmer
        confirmerBtn = new JButton("Confirmer le paiement");
        confirmerBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        confirmerBtn.setBackground(new Color(45, 45, 48));
        confirmerBtn.setForeground(Color.WHITE);
        confirmerBtn.setFocusPainted(false);
        confirmerBtn.setBorderPainted(false);
        buttonPanel.add(confirmerBtn);
        
        mainPanel.add(buttonPanel);
        
        add(mainPanel, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private void addRecapLine(JPanel panel, String label, String value) {
        JPanel linePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        linePanel.setBackground(Color.WHITE);
        linePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        linePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        
        JLabel labelComp = new JLabel(label);
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        linePanel.add(labelComp);
        
        linePanel.add(Box.createRigidArea(new Dimension(10, 0)));
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        linePanel.add(valueComp);
        
        panel.add(linePanel);
    }
    
    
    // Méthode pour controleur
    public JComboBox<PaymentCard> getPaymentCards() {
        return paymentCards;
    }

    public Contact getContact() {
        return contact;
    }

    public String getTypeStationnement() {
        return typeStationnement;
    }

    public Location getLoc() {
        return this.location;
    }

    public Date getDateArrivee() {
        return dateArrivee;
    }

    public Date getDateDepart() {
        return dateDepart;
    }

    public double getMontant() {
        return montant;
    }

    public int getIdStationnement() {
        return idStationnement;
    }

    public ParkingManager getParentFrame() {
        return parent;
    }


    public void showMessage(String msg, String title, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }

}