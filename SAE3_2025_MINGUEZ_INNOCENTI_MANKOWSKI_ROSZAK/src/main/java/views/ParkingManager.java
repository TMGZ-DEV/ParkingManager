package views;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import models.Contact;
import models.Park;
import services.SQLService;
import views.admin.AdminManager;
import views.map.MapView;
import views.park.StationnementEnCours;
import views.park.StationnementParking;
import views.park.StationnementVoirie;
import views.profile.Profile;

import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JMenu;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.Objects;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;

public class ParkingManager extends JFrame {

	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private CardLayout cardLayout;
	private SQLService serviceSQL;
	private Contact contact;
	
	private MapView mapView;
	
	private JMenu menuStationnementEnCours;
	
	
	@SuppressWarnings("deprecation")
	public ParkingManager(SQLService serviceSQL, Contact contact) throws SQLException {
		this.serviceSQL = serviceSQL;
		this.contact = contact;
		
		setTitle("Gestionnaire de Parking");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		
		cardLayout = new CardLayout();
		contentPane = new JPanel(cardLayout);
		setContentPane(contentPane);
		
		JPanel parkingManager = new JPanel(new BorderLayout());
		contentPane.add(parkingManager, "ParkingManager");
		showView("ParkingManager");
		
		JTabbedPane tabbedPane = new JTabbedPane();


        getContentPane().add(tabbedPane);
        setVisible(true);
		
		JMenuBar menuBar = new JMenuBar();
		menuBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		menuBar.setLayout(new BoxLayout(menuBar, BoxLayout.X_AXIS));
		setJMenuBar(menuBar);
		
		JMenu menuFile = new JMenu("Fichier");
		menuFile.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		
		
		JMenuItem menuAdmin = new JMenuItem("Admin");
		menuAdmin.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuAdmin.addActionListener(e -> {
			try {
				showView("Admin");
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});
		
		JMenuItem menuExit = new JMenuItem("Quitter");
		menuExit.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuExit.addActionListener(e -> System.exit(0));
		
		menuBar.add(menuFile);
		menuFile.add(menuAdmin);
		menuFile.add(menuExit);
		
		if (!this.contact.getMail().equals("admin")) {
			menuAdmin.hide();
		}
		
		JMenu menuCarte = new JMenu("Carte");
		menuCarte.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		
		JMenuItem menuOuvrirCarte = new JMenuItem("Ouvrir la Carte");
		menuOuvrirCarte.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuOuvrirCarte.addActionListener(e -> {
			try {
				showView("MapView");
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});
		
		JMenu menuPark = new JMenu("Se garer");
		menuPark.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		
		JMenuItem menuParking = new JMenuItem("Stationnement en Parking");
		menuParking.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuParking.addActionListener(e -> {
			try {
				showView("StationnementParking");
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});
		
		menuStationnementEnCours = new JMenu("Stationnement en cours");
		menuStationnementEnCours.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		menuStationnementEnCours.setForeground(new Color(76, 175, 80)); 
		menuStationnementEnCours.setVisible(false); 
		menuStationnementEnCours.addMouseListener(new MouseAdapter() {
		    public void mouseClicked(MouseEvent evt) {
		        try {
		            showView("StationnementEnCours");
		        } catch (SQLException e) {
		            e.printStackTrace();
		        }
		    }
		});
		menuBar.add(menuStationnementEnCours);
		
		Park park = this.serviceSQL.selectParkEnCours(this.contact);
		
		if (park != null) {
			
			this.showStationnementEnCoursButton();
			
			String nameStationnement = null;
			if (park.getType() == 1) {
				nameStationnement = "Stationnement en Parking";
			} else if (park.getType() == 0) {
				nameStationnement = "Stationnement en Voirie";
			}
            
			this.getContentPane().add(
	                new StationnementEnCours(this, this.serviceSQL, this.contact,
	                    nameStationnement, park.getIdPark(),this.serviceSQL.selectVehicleByImmat(park.getVehicle().getImmat(), this.contact),
	                    this.serviceSQL.selectLocationById(park.getLocation().getIdLocation()), 
	                    park.getStartPark(), park.getEstimatedTime()), 
	                "StationnementEnCours"
	            );
            
            this.showView("StationnementEnCours");
		}
		
		
		
		JMenuItem menuVoirie = new JMenuItem("Sationnement en Voirie");
		menuVoirie.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuVoirie.addActionListener(e -> {
			try {
				showView("StationnementVoirie");
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});
		
		menuBar.add(menuCarte);
		menuCarte.add(menuOuvrirCarte);
		menuBar.add(menuPark);
		menuPark.add(menuParking);
		menuPark.add(menuVoirie);
		
		
		menuBar.add(Box.createHorizontalGlue());
		
		ImageIcon accountIconSource = new ImageIcon(Objects.requireNonNull(
				getClass().getResource("/Icon/accountIcon.png")));
		Image accIconScaled = accountIconSource.getImage().getScaledInstance(22, 22, Image.SCALE_SMOOTH);
		ImageIcon accountIcon = new ImageIcon(accIconScaled);
		
		JMenu accountMenu = new JMenu();
		accountMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        accountMenu.setIcon(accountIcon);
        accountMenu.setToolTipText("Account");
		
        JMenuItem menuProfile = new JMenuItem("Profil");
        menuProfile.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        menuProfile.addActionListener(e -> {
        	try {
				showView("Profile");
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
        });

        JMenuItem menuSettings = new JMenuItem("Paramètres");
        menuSettings.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        menuSettings.addActionListener(e -> {
        	// Paramètre si nécessaire
        });

        JMenuItem menuLogout = new JMenuItem("Se déconnecter");
        menuLogout.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        menuLogout.addActionListener(e -> {
			NavigationMenu.initialize(serviceSQL);
		
			this.dispose();
        });
        
        accountMenu.add(menuProfile);
        accountMenu.add(menuSettings);
        accountMenu.addSeparator();
        accountMenu.add(menuLogout);
        
        menuBar.add(accountMenu);

		
	}
	
	public void showStationnementEnCoursButton() {
	    if (menuStationnementEnCours != null) {
	        menuStationnementEnCours.setVisible(true);
	    }
	}
	
	public void hideStationnementEnCoursButton() {
	    if (menuStationnementEnCours != null) {
	        menuStationnementEnCours.setVisible(false);
	    }
	}
	
	public void showView(String viewName) throws SQLException {
		
		switch(viewName) {
			case "ParkingManager" : {
				cardLayout.show(contentPane, "ParkingManager");
                break;
			}
			case "Admin" : {                               
		        contentPane.add(new AdminManager(serviceSQL), "Admin"); 
		        cardLayout.show(contentPane, "Admin");
		        break;
			}
			case "MapView" : {
				if (this.mapView == null) {
					this.mapView = new MapView(this, this.serviceSQL);
					contentPane.add(this.mapView, "MapView");
				}
	            cardLayout.show(contentPane, "MapView");
	            break;
			}
			case "Profile" : {
	            contentPane.add(new Profile(this, serviceSQL, serviceSQL.selectContactByMail(this.contact.getMail())), "Profile");
	            cardLayout.show(contentPane, "Profile");
	            break;
			}
			case "StationnementParking" : {
	            contentPane.add(new StationnementParking(this, serviceSQL, contact), "StationnementParking");
	            cardLayout.show(contentPane, "StationnementParking");
	            break;
			}
			case "StationnementVoirie" : {
	            contentPane.add(new StationnementVoirie(this, serviceSQL, contact), "StationnementVoirie");
	            cardLayout.show(contentPane, "StationnementVoirie");
	            break;
			}
			
			case "StationnementEnCours" : {
			    cardLayout.show(contentPane, "StationnementEnCours");
			    break;
			}
			
			case "Paiement" : {
			    cardLayout.show(contentPane, "Paiement");
			    break;
			}
		}
	}
	
	

}
