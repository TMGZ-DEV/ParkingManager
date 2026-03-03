package views;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

import controllers.ParkingManagerController;
import models.Contact;
import models.Park;

import models.dao.DaoPark;

import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JMenu;
import javax.swing.Box;
import javax.swing.BoxLayout;
import java.sql.SQLException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class ParkingManager extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private CardLayout cardLayout;
	private ParkingManagerController controller;

	private Contact contact;

	private JMenuItem menuOuvrirCarte;
	private JMenuItem menuParking;
	private JMenuItem menuVoirie;
	private JMenuItem menuProfile;
	private JMenuItem menuLogout;
	private JMenu menuSignaler;
	private JMenuItem menuContactManager;
	private JMenuItem menuReportManager;

	private JMenu menuStationnementEnCours;
	private JMenu menuMenu;

	// Panel pour le stationnement en cours sur le dashboard
	private JPanel activeParkingCard;
	private JPanel mainParkingPanel;

	// Composant pour la carte Abonnement
	private JPanel subscriptionCard;
	private JLabel subscriptionStatusLabel;
	private Color subscriptionAccentColor = new Color(220, 220, 220); // Default
	private Color subscriptionBgColor = Color.WHITE; // Default

	public ParkingManager(Contact contact) throws SQLException {
		this.contact = contact;

		setTitle("Gestionnaire des Stationnements");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		setSize(1080, 720);

		cardLayout = new CardLayout();
		contentPane = new JPanel(cardLayout);
		setContentPane(contentPane);

		mainParkingPanel = new JPanel(new BorderLayout());
		contentPane.add(mainParkingPanel, "ParkingManager");
		showView("ParkingManager");

		// --- Panel Dashboard ---
		JPanel dashboardPanel = buildDashboardPanel();
		mainParkingPanel.add(dashboardPanel, BorderLayout.CENTER);

		JTabbedPane tabbedPane = new JTabbedPane();
		getContentPane().add(tabbedPane);

		// --- BARRE DE MENU ---
		JMenuBar menuBar = new JMenuBar();
		menuBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		menuBar.setLayout(new BoxLayout(menuBar, BoxLayout.X_AXIS));
		setJMenuBar(menuBar);

		// Menu Principal
		menuMenu = new JMenu("🏠");
		menuMenu.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
		menuMenu.setVerticalAlignment(SwingConstants.BOTTOM);
		menuMenu.setVerticalTextPosition(SwingConstants.CENTER);
		menuMenu.setToolTipText("Accueil");
		menuBar.add(menuMenu);

		// Bar Vertical
		JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
		sep.setPreferredSize(new Dimension(2, 22));
		sep.setMaximumSize(new Dimension(2, Integer.MAX_VALUE));
		sep.setOpaque(true);

		menuBar.add(sep);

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

		// Bouton Signaler
		menuSignaler = new JMenu("Signaler");
		menuSignaler.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		menuSignaler.setForeground(new Color(180, 0, 0));
		menuSignaler.setToolTipText("Faire un signalement");
		menuBar.add(menuSignaler);

		// === MENU ADMINISTRATION (visible uniquement pour admin) ===
		JMenu menuAdmin = new JMenu("Administration");
		menuAdmin.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		menuAdmin.setForeground(new Color(180, 0, 0)); // Rouge pour différencier
		menuBar.add(menuAdmin);

		// Item Menu Gestion des Contacts
		menuContactManager = new JMenuItem("Gestion des Contacts");
		menuContactManager.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuAdmin.add(menuContactManager);

		// Item Menu Gestion des Signalements
		menuReportManager = new JMenuItem("Gestion des Signalements");
		menuReportManager.setFont(new Font("Segoe UI", Font.PLAIN, 15));
		menuAdmin.add(menuReportManager);

		// Masquer le menu Administration si l'utilisateur n'est pas admin
		configureMenuVisibilityByRole(menuAdmin);

		// Espace avant le menu Compte
		menuBar.add(Box.createHorizontalGlue());

		// Menu Compte
		JMenu accountMenu = new JMenu("👤");
		accountMenu.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
		accountMenu.setVerticalAlignment(SwingConstants.BOTTOM);
		accountMenu.setVerticalTextPosition(SwingConstants.CENTER);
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
		this.controller = new ParkingManagerController(this, contact);

		menuMenu.addMouseListener(controller);
		menuOuvrirCarte.addActionListener(controller);
		menuParking.addActionListener(controller);
		menuVoirie.addActionListener(controller);
		menuProfile.addActionListener(controller);
		menuLogout.addActionListener(controller);
		menuSignaler.addMouseListener(controller);
		menuStationnementEnCours.addMouseListener(controller);
		menuContactManager.addActionListener(controller);
		menuReportManager.addActionListener(controller);

		setVisible(true);
	}

	private void configureMenuVisibilityByRole(JMenu menuAdmin) {
		String role = this.contact.getRole();

		// Par défaut, masquer le menu admin et ses items
		menuAdmin.setVisible(false);
		menuContactManager.setVisible(false);
		menuReportManager.setVisible(false);

		if (role != null) {
			if (role.equalsIgnoreCase("admin")) {
				// L'admin a accès à tout le menu Administration
				menuAdmin.setVisible(true);
				menuContactManager.setVisible(true);
				menuReportManager.setVisible(true);
			} else if (role.equalsIgnoreCase("manager")) {
				// Le manager a accès uniquement à "Gestion des Signalements"
				menuAdmin.setVisible(true);
				menuContactManager.setVisible(false);
				menuReportManager.setVisible(true);
			}
		}
	}

	/**
	 * Construit le panel dashboard avec les cartes d'actions cliquables.
	 */
	private JPanel buildDashboardPanel() {
		JPanel dashboard = new JPanel();
		dashboard.setBackground(Color.WHITE);
		dashboard.setLayout(new BorderLayout());

		// Panel principal avec BoxLayout vertical
		JPanel mainContent = new JPanel();
		mainContent.setBackground(Color.WHITE);
		mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
		mainContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(40, 80, 40, 80));

		// Titre de bienvenue personnalisé
		String prenom = contact.getFirstName() != null ? contact.getFirstName() : "";
		JLabel welcomeTitle = new JLabel("Bienvenue" + (prenom.isEmpty() ? " !" : ", " + prenom + " !"));
		welcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
		welcomeTitle.setAlignmentX(CENTER_ALIGNMENT);
		mainContent.add(welcomeTitle);

		mainContent.add(Box.createVerticalStrut(10));

		// Sous-titre
		JLabel subtitle = new JLabel("Que souhaitez-vous faire aujourd'hui ?");
		subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 18));
		subtitle.setForeground(new Color(100, 100, 100));
		subtitle.setAlignmentX(CENTER_ALIGNMENT);
		mainContent.add(subtitle);

		mainContent.add(Box.createVerticalStrut(30));

		// Vérifier s'il y a un stationnement en cours
		try {
			DaoPark daoPark = new DaoPark();
			Park activePark = daoPark.findInProgress(Integer.toString(contact.getIdContact()));
			if (activePark != null) {
				// Créer la carte de stationnement en cours
				String parkingType = activePark.getType() == 1 ? "en Parking" : "en Voirie";
				activeParkingCard = createActiveParkingCard(parkingType);
				mainContent.add(activeParkingCard);
				mainContent.add(Box.createVerticalStrut(25));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		// Conteneur pour les cartes d'actions (grille 3x2 pour 5 cartes)
		JPanel cardsContainer = new JPanel(new java.awt.GridLayout(2, 3, 25, 25));
		cardsContainer.setBackground(Color.WHITE);
		cardsContainer.setMaximumSize(new Dimension(900, 400));
		cardsContainer.setAlignmentX(CENTER_ALIGNMENT);

		// Carte 1: Stationnement en Parking
		cardsContainer.add(createActionCard(
				"🏢",
				"Stationner en Parking",
				"Réserver une place dans un parking couvert",
				new Color(52, 152, 219),
				() -> menuParking.doClick()));

		// Carte 2: Stationnement en Voirie
		cardsContainer.add(createActionCard(
				"🛣️",
				"Stationner en Voirie",
				"Stationnement en rue avec horodateur",
				new Color(46, 204, 113),
				() -> menuVoirie.doClick()));

		// Carte 3: Carte interactive
		cardsContainer.add(createActionCard(
				"🗺️",
				"Voir la Carte",
				"Explorer les parkings sur la carte",
				new Color(155, 89, 182),
				() -> menuOuvrirCarte.doClick()));

		// Carte 4: Signaler
		cardsContainer.add(createActionCard(
				"     ⚠️",
				"Signaler un problème",
				"Faire un signalement concernant un lieu",
				new Color(231, 76, 60),
				() -> {
					java.awt.event.MouseEvent mockEvent = new java.awt.event.MouseEvent(
							menuSignaler, java.awt.event.MouseEvent.MOUSE_CLICKED,
							System.currentTimeMillis(), 0, 0, 0, 1, false);
					for (java.awt.event.MouseListener ml : menuSignaler.getMouseListeners()) {
						ml.mouseClicked(mockEvent);
					}
				}));

		// Carte 5: Mon Abonnement
		cardsContainer.add(createSubscriptionCard());

		mainContent.add(cardsContainer);

		dashboard.add(mainContent, BorderLayout.CENTER);

		return dashboard;
	}

	/**
	 * Crée une carte spéciale pour le stationnement en cours.
	 */
	private JPanel createActiveParkingCard(String parkingType) {
		JPanel card = new JPanel();
		card.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 20, 15));

		// Couleur verte pour le stationnement actif
		Color activeColor = new Color(76, 175, 80);
		Color lightGreen = new Color(232, 245, 233);

		card.setBackground(lightGreen);
		card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
				javax.swing.BorderFactory.createLineBorder(activeColor, 2, true),
				javax.swing.BorderFactory.createEmptyBorder(10, 20, 10, 20)));
		card.setMaximumSize(new Dimension(700, 80));
		card.setAlignmentX(CENTER_ALIGNMENT);
		card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

		// Icône
		JLabel iconLabel = new JLabel("🚗");
		iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
		card.add(iconLabel);

		// Texte
		JPanel textPanel = new JPanel();
		textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
		textPanel.setBackground(lightGreen);

		JLabel titleLabel = new JLabel("Stationnement en cours " + parkingType);
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
		titleLabel.setForeground(new Color(46, 125, 50));
		textPanel.add(titleLabel);

		JLabel subtitleLabel = new JLabel("Cliquez pour voir les détails");
		subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		subtitleLabel.setForeground(new Color(100, 100, 100));
		textPanel.add(subtitleLabel);

		card.add(textPanel);

		// Bouton flèche
		JLabel arrowLabel = new JLabel("→");
		arrowLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
		arrowLabel.setForeground(activeColor);
		card.add(arrowLabel);

		// Action au clic
		card.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				showView("StationnementEnCours");
			}

			@Override
			public void mouseEntered(java.awt.event.MouseEvent e) {
				Color hoverColor = new Color(200, 230, 201);
				card.setBackground(hoverColor);
				textPanel.setBackground(hoverColor);
			}

			@Override
			public void mouseExited(java.awt.event.MouseEvent e) {
				card.setBackground(lightGreen);
				textPanel.setBackground(lightGreen);
			}
		});

		return card;
	}

	/**
	 * Crée une carte d'action cliquable avec effet hover.
	 */
	private JPanel createActionCard(String icon, String title, String description, Color accentColor, Runnable action) {
		JPanel card = new JPanel();
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(Color.WHITE);
		card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
				javax.swing.BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
				javax.swing.BorderFactory.createEmptyBorder(25, 25, 25, 25)));
		card.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

		// Icône
		JLabel iconLabel = new JLabel(icon);
		iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
		iconLabel.setAlignmentX(CENTER_ALIGNMENT);
		iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
		card.add(iconLabel);

		card.add(Box.createVerticalStrut(15));

		// Titre
		JLabel titleLabel = new JLabel(title);
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
		titleLabel.setForeground(new Color(50, 50, 50));
		titleLabel.setAlignmentX(CENTER_ALIGNMENT);
		card.add(titleLabel);

		card.add(Box.createVerticalStrut(8));

		// Description
		JLabel descLabel = new JLabel("<html><center>" + description + "</center></html>");
		descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
		descLabel.setForeground(new Color(120, 120, 120));
		descLabel.setAlignmentX(CENTER_ALIGNMENT);
		descLabel.setHorizontalAlignment(SwingConstants.CENTER);
		card.add(descLabel);

		// Effet hover
		card.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseEntered(java.awt.event.MouseEvent e) {
				// Créer une version très claire de la couleur d'accent (mélange avec blanc)
				int lightR = 255 - (int) ((255 - accentColor.getRed()) * 0.1);
				int lightG = 255 - (int) ((255 - accentColor.getGreen()) * 0.1);
				int lightB = 255 - (int) ((255 - accentColor.getBlue()) * 0.1);
				card.setBackground(new Color(lightR, lightG, lightB));
				card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
						javax.swing.BorderFactory.createLineBorder(accentColor, 2, true),
						javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24)));
			}

			@Override
			public void mouseExited(java.awt.event.MouseEvent e) {
				card.setBackground(Color.WHITE);
				card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
						javax.swing.BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
						javax.swing.BorderFactory.createEmptyBorder(25, 25, 25, 25)));
			}

			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				action.run();
			}
		});

		return card;
	}

	/**
	 * Crée une carte spéciale pour l'abonnement résidentiel avec statut dynamique.
	 */
	private JPanel createSubscriptionCard() {
		subscriptionCard = new JPanel();
		subscriptionCard.setLayout(new BoxLayout(subscriptionCard, BoxLayout.Y_AXIS));
		subscriptionCard.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

		// Default values
		String statusText = "Chargement...";
		subscriptionAccentColor = new Color(241, 196, 15); // Jaune par défaut
		subscriptionBgColor = Color.WHITE;

		subscriptionCard.setBackground(subscriptionBgColor);
		subscriptionCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
				javax.swing.BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
				javax.swing.BorderFactory.createEmptyBorder(25, 25, 25, 25)));

		// Icône
		JLabel iconLabel = new JLabel("🎫");
		iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
		iconLabel.setAlignmentX(CENTER_ALIGNMENT);
		iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
		subscriptionCard.add(iconLabel);

		subscriptionCard.add(Box.createVerticalStrut(15));

		// Titre
		JLabel titleLabel = new JLabel("Mon Abonnement");
		titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
		titleLabel.setForeground(new Color(50, 50, 50));
		titleLabel.setAlignmentX(CENTER_ALIGNMENT);
		subscriptionCard.add(titleLabel);

		subscriptionCard.add(Box.createVerticalStrut(8));

		// Statut
		subscriptionStatusLabel = new JLabel(statusText);
		subscriptionStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
		subscriptionStatusLabel.setForeground(subscriptionAccentColor);
		subscriptionStatusLabel.setAlignmentX(CENTER_ALIGNMENT);
		subscriptionCard.add(subscriptionStatusLabel);

		// Effet hover
		subscriptionCard.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override
			public void mouseEntered(java.awt.event.MouseEvent e) {
				if (subscriptionAccentColor != null) {
					int lightR = 255 - (int) ((255 - subscriptionAccentColor.getRed()) * 0.1);
					int lightG = 255 - (int) ((255 - subscriptionAccentColor.getGreen()) * 0.1);
					int lightB = 255 - (int) ((255 - subscriptionAccentColor.getBlue()) * 0.1);
					subscriptionCard.setBackground(new Color(lightR, lightG, lightB));
					subscriptionCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
							javax.swing.BorderFactory.createLineBorder(subscriptionAccentColor, 2, true),
							javax.swing.BorderFactory.createEmptyBorder(24, 24, 24, 24)));
				}
			}

			@Override
			public void mouseExited(java.awt.event.MouseEvent e) {
				subscriptionCard.setBackground(subscriptionBgColor);
				subscriptionCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
						javax.swing.BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
						javax.swing.BorderFactory.createEmptyBorder(25, 25, 25, 25)));
			}

			@Override
			public void mouseClicked(java.awt.event.MouseEvent e) {
				if (controller != null) {
					controller.openSubscriptionPanel();
				}
			}
		});

		return subscriptionCard;
	}

	public void updateSubscriptionUI(String statusText, Color accentColor, Color bgColor) {
		this.subscriptionStatusLabel.setText(statusText);
		this.subscriptionStatusLabel.setForeground(accentColor);
		this.subscriptionAccentColor = accentColor;
		this.subscriptionBgColor = bgColor;

		this.subscriptionCard.setBackground(bgColor);
		this.subscriptionCard.setBorder(javax.swing.BorderFactory.createCompoundBorder(
				javax.swing.BorderFactory.createLineBorder(new Color(220, 220, 220), 1, true),
				javax.swing.BorderFactory.createEmptyBorder(25, 25, 25, 25)));
		this.subscriptionCard.repaint();
	}

	// --- Méthode pour contrôleur ---

	public void addView(String name, JPanel panel) {
		contentPane.add(panel, name);
	}

	public void replaceView(String name, JPanel panel) {
		contentPane.add(panel, name);
		contentPane.revalidate();
		contentPane.repaint();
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

	public JMenu getMenuSignaler() {
		return menuSignaler;
	}

	public Contact getContact() {
		return this.contact;
	}

	/**
	 * Rafraîchit le dashboard (vérifie les stationnements en cours etc.)
	 */
	public void refreshDashboard() {
		// Reconstruire le dashboard avec la nouvelle information
		mainParkingPanel.removeAll();
		JPanel dashboardPanel = buildDashboardPanel();
		mainParkingPanel.add(dashboardPanel, BorderLayout.CENTER);
		mainParkingPanel.revalidate();
		mainParkingPanel.repaint();
	}

}
