package views.park;

import java.awt.*;
import java.util.Date;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.toedter.calendar.JDateChooser;

import controllers.StationnementEnCoursController;
import models.Contact;
import models.Location;
import models.Vehicle;
import services.SQLService;
import views.ParkingManager;

public class StationnementEnCours extends JPanel {
    
    private static final long serialVersionUID = 1L;
    
    private ParkingManager parent;
    private SQLService serviceSQL;
    private Contact contact;
    
    private Vehicle vehicule;
    private Location location;
    private Date dateArrivee;
    private int idStationnement;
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
       	this.idStationnement = idStationnement;
       
       	setLayout(new BorderLayout());
       
       	this.scrollPane = new JScrollPane(buildContentPanel());
       	this.scrollPane.setBorder(null);
       	this.scrollPane.getVerticalScrollBar().setUnitIncrement(16);
       	this.scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
       	add(scrollPane, BorderLayout.CENTER);
       	
       	StationnementEnCoursController controller =
                new StationnementEnCoursController(
                        this, parent, serviceSQL, contact,
                        typeStationnement, idStationnement,
                        vehicule, location, dateArrivee, dureeEstimee
                );

        dateDepartChooser.addPropertyChangeListener("date", controller);
        heureDepartSpinner.addChangeListener(controller);
        btnPayer.addActionListener(controller);
    }
    
    private JPanel buildContentPanel() {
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
        } else {
            btnPayer.setText("Payer");
        }
        
        btnPayer.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnPayer.setBackground(new Color(76, 175, 80));
        btnPayer.setForeground(Color.WHITE);
        btnPayer.setFocusPainted(false);
        btnPayer.setBorderPainted(false);
        btnPayer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnPayer.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        mainPanel.add(btnPayer);
        
        add(mainPanel, BorderLayout.CENTER);
        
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
    
    public JDateChooser getDateDepartChooser() {
        return dateDepartChooser;
    }

    public JSpinner getHeureDepartSpinner() {
        return heureDepartSpinner;
    }

    public JLabel getDureeLabel() {
        return dureeLabel;
    }

    public JLabel getPrixLabel() {
        return prixLabel;
    }

    public JButton getBtnPayer() {
        return btnPayer;
    }

    public ParkingManager getParentFrame() {
        return parent;
    }

    public SQLService getServiceSQL() {
        return serviceSQL;
    }

    public Contact getContact() {
        return contact;
    }

    public Vehicle getVehicule() {
        return vehicule;
    }

    public Date getDateArrivee() {
        return dateArrivee;
    }

    public String getTypeStationnement() {
        return typeStationnement;
    }

    public int getDureeEstimee() {
        return dureeEstimee;
    }

    public int getIdStationnement() {
        return idStationnement;
    }

    public void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }
}