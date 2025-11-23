package views.park;

import java.awt.*;
import java.util.Date;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.toedter.calendar.JDateChooser;

import models.Contact;
import models.Location;
import models.Vehicle;
import services.SQLService;
import views.ParkingManager;

public class StationnementEnCours extends JPanel {
    
    private static final long serialVersionUID = 1L;
    
    private static final double TARIF_QUART_HEURE = 0.90;
    
    private ParkingManager parent;
    private SQLService serviceSQL;
    private Contact contact;
    
    private Vehicle vehicule;
    private Location location;
    private Date dateArrivee;
    private int idStationnemment;
    private String typeStationnement;
    private int dureeEstimee;
    
    private JDateChooser dateDepartChooser;
    private JSpinner heureDepartSpinner;
    private JLabel dureeLabel;
    private JLabel prixLabel;
    private JButton btnPayer;
    
    private JScrollPane scrollPane;
    
    // Constructeur Stationnement en Cours
    public StationnementEnCours(ParkingManager parent, SQLService serviceSQL, Contact contact, String type, 
   		 int idStationnement, Vehicle vehicule, Location location, Date dateArrivee, int dureeEstimee) {
    	this.parent = parent;
    	this.serviceSQL = serviceSQL;
    	this.contact = contact;
    	this.vehicule = vehicule;
    	this.location = location;
    	this.dateArrivee = dateArrivee;
       	this.typeStationnement = type;
       	this.dureeEstimee = dureeEstimee;
       	this.idStationnemment = idStationnement;
       
       	setLayout(new BorderLayout());
       
       	this.scrollPane = new JScrollPane(loadContentPane());
       	this.scrollPane.setBorder(null);
       	this.scrollPane.getVerticalScrollBar().setUnitIncrement(16);
       	this.scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
       	add(scrollPane, BorderLayout.CENTER);
    }
    
    private JPanel loadContentPane() {
    	setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(30, 250, 30, 250));
        
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        
        // Titre
        JLabel titleLabel = new JLabel("Stationnement en cours");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(titleLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        
        JLabel subtitleLabel = new JLabel("Choisissez votre heure de départ et payez votre stationnement");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(100, 100, 100));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(subtitleLabel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Panel info stationnement
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(240, 248, 255));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(76, 175, 80), 2, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        
        addInfoLine(infoPanel, "Véhicule", vehicule.getImmat());
        addInfoLine(infoPanel, "Parking", location.getLabel());
        
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy 'à' HH:mm");
        addInfoLine(infoPanel, "Arrivée", formatter.format(dateArrivee));
        
        mainPanel.add(infoPanel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Section Date et heure de départ
        addLabel(mainPanel, "Date et heure de départ souhaitée");
        
        JPanel departPanel = new JPanel();
        departPanel.setLayout(new BoxLayout(departPanel, BoxLayout.X_AXIS));
        departPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        departPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        dateDepartChooser = new JDateChooser();
        dateDepartChooser.setDateFormatString("dd/MM/yyyy");
        dateDepartChooser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateDepartChooser.setPreferredSize(new Dimension(200, 40));
        dateDepartChooser.setDate(dateArrivee);
        dateDepartChooser.addPropertyChangeListener("date", e -> calculerPrix());
        departPanel.add(dateDepartChooser);
        
        departPanel.add(Box.createRigidArea(new Dimension(10, 0)));
        
        SpinnerDateModel heureDepartModel = new SpinnerDateModel();
        heureDepartSpinner = new JSpinner(heureDepartModel);
        JSpinner.DateEditor heureDepartEditor = new JSpinner.DateEditor(heureDepartSpinner, "HH:mm");
        heureDepartSpinner.setEditor(heureDepartEditor);
        heureDepartSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        heureDepartSpinner.setPreferredSize(new Dimension(100, 40));

        double depart = dateArrivee.getTime() + this.dureeEstimee * 60 * 1000;

        heureDepartSpinner.setValue(new Date((long) depart));
        heureDepartSpinner.addChangeListener(e -> calculerPrix());
        departPanel.add(heureDepartSpinner);

        
        mainPanel.add(departPanel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Panel récapitulatif prix
        JPanel recapPanel = new JPanel();
        recapPanel.setLayout(new BoxLayout(recapPanel, BoxLayout.Y_AXIS));
        recapPanel.setBackground(new Color(250, 250, 250));
        recapPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
        recapPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        
        JLabel recapTitle = new JLabel("Récapitulatif");
        recapTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        recapTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(recapTitle);
        
        recapPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        dureeLabel = new JLabel("Durée : Calculez...");
        dureeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dureeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(dureeLabel);
        
        recapPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        
        prixLabel = new JLabel("Prix à payer : 0,00 €");
        prixLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        prixLabel.setForeground(new Color(34, 139, 34));
        prixLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        recapPanel.add(prixLabel);
        
        mainPanel.add(recapPanel);
        
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        
        // Bouton payer
        this.btnPayer = new JButton();
        if (this.typeStationnement.equalsIgnoreCase("Stationnement en Parking")) {
        	this.btnPayer.setText("Payer et quitter le parking");
        } else if (this.typeStationnement.equalsIgnoreCase("Stationnement en Voirie")) {
        	this.btnPayer.setText("Payer");
        }
        btnPayer.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnPayer.setBackground(new Color(76, 175, 80));
        btnPayer.setForeground(Color.WHITE);
        btnPayer.setFocusPainted(false);
        btnPayer.setBorderPainted(false);
        btnPayer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnPayer.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnPayer.addActionListener(e -> payerEtQuitter());
        
        mainPanel.add(btnPayer);
        
        add(mainPanel, BorderLayout.CENTER);
        
        // Calcul initial
        calculerPrix();
        
        return mainPanel;
    }
    
    private void addLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
    }
    
    private void addInfoLine(JPanel panel, String label, String value) {
        JPanel linePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 5));
        linePanel.setBackground(new Color(240, 248, 255));
        linePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel labelComp = new JLabel(label + " : ");
        labelComp.setFont(new Font("Segoe UI", Font.BOLD, 14));
        linePanel.add(labelComp);
        
        JLabel valueComp = new JLabel(value);
        valueComp.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        linePanel.add(valueComp);
        
        panel.add(linePanel);
    }
    
    private void calculerPrix() {
        try {
            Date dateDepart = (Date) dateDepartChooser.getDate();
            Date heureDepart = (Date) heureDepartSpinner.getValue();
            
            if (dateDepart == null) return;
            
            Date depart = getDateTimeFromComponents(dateDepart, heureDepart);
            
            // Vérifier que le départ est après l'arrivée
            if (!depart.after(dateArrivee)) {
                dureeLabel.setText("Durée : L'heure de départ doit être après l'arrivée");
                dureeLabel.setForeground(Color.RED);
                prixLabel.setText("Prix à payer : --");
                btnPayer.setEnabled(false);
                return;
            }
            
            // Calcul de la durée en minutes
            long diffMillis = depart.getTime() - dateArrivee.getTime();
            long minutes = diffMillis / (60L * 1000L);

            // Arrondir au quart d'heure supérieur
            long quartsHeure = (minutes + 14) / 15;
            
            // Calcul du prix
            double prix = quartsHeure * TARIF_QUART_HEURE;
            
            // Affichage
            long heures = minutes / 60;
            long minutesRestantes = minutes % 60;
            
            dureeLabel.setText(String.format("Durée : %d h %02d min (%d quarts d'heure)", 
                heures, minutesRestantes, quartsHeure));
            dureeLabel.setForeground(Color.BLACK);
            
            prixLabel.setText(String.format("Prix à payer : %.2f €", prix));
            btnPayer.setEnabled(true);
            
        } catch (Exception ex) {
            dureeLabel.setText("Durée : Erreur de calcul");
            prixLabel.setText("Prix à payer : --");
            btnPayer.setEnabled(false);
        }
    }
    
    private Date getDateTimeFromComponents(Date date, Date time) {
        Calendar calDate = Calendar.getInstance();
        calDate.setTime(date);

        Calendar calTime = Calendar.getInstance();
        calTime.setTime(time);

        calDate.set(Calendar.HOUR_OF_DAY, calTime.get(Calendar.HOUR_OF_DAY));
        calDate.set(Calendar.MINUTE, calTime.get(Calendar.MINUTE));
        calDate.set(Calendar.SECOND, 0);
        calDate.set(Calendar.MILLISECOND, 0);

        return (Date) calDate.getTime();
    }
    
    private void payerEtQuitter() {
    	Date dateDepart = (Date) dateDepartChooser.getDate();
        Date heureDepart = (Date) heureDepartSpinner.getValue();

        if (dateDepart == null || heureDepart == null) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner une date de départ.",
                    "Date manquante",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Date depart = getDateTimeFromComponents(dateDepart, heureDepart);
        
        if (!depart.after(dateArrivee)) {
            JOptionPane.showMessageDialog(this,
                    "L'heure de départ doit être après l'heure d'arrivée.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Calcul final
        long diff = depart.getTime() - dateArrivee.getTime();
        long minutes = diff / (60L * 1000L);
        long quartsHeure = (minutes + 14) / 15;
        
        double prix = quartsHeure * TARIF_QUART_HEURE;
        
        double duree = (quartsHeure * 15) / 60;
        
        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("Procéder au paiement ?"),
            "Confirmation",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
            	this.parent.getContentPane().add(
                        new PaiementPanel(this.parent, this.serviceSQL, this.contact, 
                        		"Paiement", vehicule, location, this.dateArrivee, depart, duree, prix, this.idStationnemment), "Paiement"
                    );
                // Retour à l'accueil
                parent.showView("Paiement");
                
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "Erreur : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}