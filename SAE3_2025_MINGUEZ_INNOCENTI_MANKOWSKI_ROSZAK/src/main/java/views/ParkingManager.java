package views;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import controllers.ParkingManagerController;
import models.Contact;
import services.SQLService;

import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JMenu;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.sql.SQLException;
import java.util.Objects;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class ParkingManager extends JFrame {

	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private CardLayout cardLayout;
	
	private JMenuItem menuExit;
    private JMenuItem menuOuvrirCarte;
    private JMenuItem menuParking;
    private JMenuItem menuVoirie;
    private JMenuItem menuProfile;
    private JMenuItem menuLogout;
	private JMenu menuStationnementEnCours;
	private JMenu menuMenu;
	
	public ParkingManager(SQLService serviceSQL, Contact contact) throws SQLException {
		
		setTitle("Gestionnaire de Parking");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
        setSize(1080, 720);
		
		cardLayout = new CardLayout();
		contentPane = new JPanel(cardLayout);
		setContentPane(contentPane);
		
		JPanel parkingManager = new JPanel(new BorderLayout());
		contentPane.add(parkingManager, "ParkingManager");
		showView("ParkingManager");
		
		// --- Panel de bienvenue ---
		JPanel welcomePanel = new JPanel();
		welcomePanel.setBackground(Color.WHITE);

		welcomePanel.setLayout(new BoxLayout(welcomePanel, BoxLayout.Y_AXIS));

		JLabel title = new JLabel("Bienvenue sur l'application de stationnement");
		title.setFont(new Font("Segoe UI", Font.BOLD, 32));
		title.setAlignmentX(CENTER_ALIGNMENT);

		JLabel subtitle = new JLabel(
		        "Utilisez le menu \"Se garer\" pour commencer à réserver votre place de stationnement");
		subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 18));
		subtitle.setAlignmentX(CENTER_ALIGNMENT);
		subtitle.setForeground(new Color(90, 90, 90));

		welcomePanel.add(Box.createVerticalStrut(150));
		welcomePanel.add(title);
		welcomePanel.add(Box.createVerticalStrut(20));
		welcomePanel.add(subtitle);

		parkingManager.add(welcomePanel, BorderLayout.CENTER);
		
		JTabbedPane tabbedPane = new JTabbedPane();
        getContentPane().add(tabbedPane);
        
        // --- BARRE DE MENU ---
		JMenuBar menuBar = new JMenuBar();
		menuBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		menuBar.setLayout(new BoxLayout(menuBar, BoxLayout.X_AXIS));
		setJMenuBar(menuBar);
		
		// Menu Principal
		ImageIcon menuIconSource = new ImageIcon(Objects.requireNonNull(
		getClass().getResource("/Icon/menu.png")));
		Image menuIconScaled = menuIconSource.getImage().getScaledInstance(22, 22, Image.SCALE_SMOOTH);
		ImageIcon menuIcon = new ImageIcon(menuIconScaled);
				
		menuMenu = new JMenu();
		menuMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		menuMenu.setIcon(menuIcon);
		menuMenu.setToolTipText("Menu");
		menuBar.add(menuMenu);
		
		// Bar Vertical
		JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
		sep.setPreferredSize(new Dimension(2, 22));
		sep.setMaximumSize(new Dimension(2, Integer.MAX_VALUE));
		sep.setOpaque(true);

		menuBar.add(sep);
		
		// Menu Fichier
		JMenu menuFile = new JMenu("Fichier");
		menuFile.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		menuBar.add(menuFile);
		
		// Item Menu Quitter
		menuExit = new JMenuItem("Quitter");
		menuExit.setFont(new Font("Segoe UI", Font.PLAIN, 15));	
		menuFile.add(menuExit);

		// Menu Carte
		JMenu menuCarte = new JMenu("Carte");
		menuCarte.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		menuBar.add(menuCarte);
		
		// Item Menu Ouvrir Carte
		menuOuvrirCarte = new JMenuItem("Ouvrir la Carte");
		menuOuvrirCarte.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuCarte.add(menuOuvrirCarte);
		
		// Menu Se Garer
		JMenu menuPark = new JMenu("Se garer");
		menuPark.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		menuBar.add(menuPark);
		
		// Item Menu Stationnement Parking
		menuParking = new JMenuItem("Stationnement en Parking");
		menuParking.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuPark.add(menuParking);
		
		// Item Menu Stationnement Voirie
		menuVoirie = new JMenuItem("Stationnement en Voirie");
		menuVoirie.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuPark.add(menuVoirie);
		
		// Menu Stationnement en Cours
		menuStationnementEnCours = new JMenu("Stationnement en cours");
		menuStationnementEnCours.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		menuStationnementEnCours.setForeground(new Color(76, 175, 80)); 
		menuStationnementEnCours.setVisible(false); 
		menuBar.add(menuStationnementEnCours);
		
		// Espace avant le menu Compte
		menuBar.add(Box.createHorizontalGlue());
		
		// Menu Compte
		ImageIcon accountIconSource = new ImageIcon(Objects.requireNonNull(
				getClass().getResource("/Icon/accountIcon.png")));
		Image accIconScaled = accountIconSource.getImage().getScaledInstance(22, 22, Image.SCALE_SMOOTH);
		ImageIcon accountIcon = new ImageIcon(accIconScaled);
		
		JMenu accountMenu = new JMenu();
		accountMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        accountMenu.setIcon(accountIcon);
        accountMenu.setToolTipText("Account");
        menuBar.add(accountMenu);
        
		// Item Menu Profil
        menuProfile = new JMenuItem("Profil");
        menuProfile.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        accountMenu.add(menuProfile);

        accountMenu.addSeparator();
        
        // Item Menu Deconnexion
        menuLogout = new JMenuItem("Se déconnecter");
        menuLogout.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        accountMenu.add(menuLogout);

        // --------- Création du contrôleur et enregistrement des listeners ----------
        ParkingManagerController controller =
                new ParkingManagerController(this, serviceSQL, contact);

        menuMenu.addMouseListener(controller);
        menuExit.addActionListener(controller);
        menuOuvrirCarte.addActionListener(controller);
        menuParking.addActionListener(controller);
        menuVoirie.addActionListener(controller);
        menuProfile.addActionListener(controller);
        menuLogout.addActionListener(controller);
        menuStationnementEnCours.addMouseListener(controller);

        setVisible(true);
	}
	
	// --- Méthode pour contrôleur ---
	
	public void addView(String name, JPanel panel) {
        contentPane.add(panel, name);
    }
	
	public void showView(String viewName) {
        cardLayout.show(contentPane, viewName);
    }
	
	public void showStationnementEnCoursButton() {
	        menuStationnementEnCours.setVisible(true);
	}
	
	public void hideStationnementEnCoursButton() {
	        menuStationnementEnCours.setVisible(false);
	}
	
	public JMenu getMenuStationnementEnCours() {
        return menuStationnementEnCours;
    }
	
	public JMenu getMenuParkingManager() {
		return menuMenu;
	}
	

}
