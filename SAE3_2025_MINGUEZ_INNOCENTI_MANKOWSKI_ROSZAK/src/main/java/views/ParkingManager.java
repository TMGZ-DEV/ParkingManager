package views;

import javax.swing.JFrame;
import javax.swing.JPanel;

import models.Contact;
import services.SQLService;
import views.admin.AdminManager;
import views.profile.Profile;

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

public class ParkingManager extends JFrame {

	private static final long serialVersionUID = 1L;
	
	private JPanel contentPane;
	private CardLayout cardLayout;
	private SQLService serviceSQL;
	private Contact contact;
	
	
	@SuppressWarnings("deprecation")
	public ParkingManager(SQLService serviceSQL, Contact contact) throws SQLException {
		this.serviceSQL = serviceSQL;
		this.contact = contact;
		
		setTitle("Parking Manager");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		
		cardLayout = new CardLayout();
		contentPane = new JPanel(cardLayout);
		setContentPane(contentPane);
		
		JPanel parkingManager = new JPanel(new BorderLayout());
		contentPane.add(parkingManager, "ParkingManager");
		showView("ParkingManager");
		
		JMenuBar menuBar = new JMenuBar();
		menuBar.setLayout(new BoxLayout(menuBar, BoxLayout.X_AXIS));
		setJMenuBar(menuBar);
		
		JMenu menuFile = new JMenu("File");
		
		JMenuItem menuAdmin = new JMenuItem("Admin");
		menuAdmin.addActionListener(e -> {
			try {
				showView("Admin");
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
		});
		
		JMenuItem menuExit = new JMenuItem("Exit");
		menuExit.addActionListener(e -> System.exit(0));
		
		menuBar.add(menuFile);
		menuFile.add(menuAdmin);
		menuFile.add(menuExit);
		
		if (!this.contact.getMail().equals("admin")) {
			menuAdmin.hide();
		}
		
		menuBar.add(Box.createHorizontalGlue());
		
		ImageIcon accountIconSource = new ImageIcon(Objects.requireNonNull(
				getClass().getResource("/Icon/accountIcon.png")));
		Image accIconScaled = accountIconSource.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
		ImageIcon accountIcon = new ImageIcon(accIconScaled);
		
		JMenu accountMenu = new JMenu();
        accountMenu.setIcon(accountIcon);
        accountMenu.setToolTipText("Account");
		
        JMenuItem menuProfile = new JMenuItem("Profile");
        menuProfile.addActionListener(e -> {
        	try {
				showView("Profile");
			} catch (SQLException e1) {
				e1.printStackTrace();
			}
        });

        JMenuItem menuSettings = new JMenuItem("Settings");
        menuSettings.addActionListener(e -> {
        	// Paramètre si nécessaire
        });

        JMenuItem menuLogout = new JMenuItem("Log Out");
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
			case "Profile" : {
	            contentPane.add(new Profile(this, serviceSQL, serviceSQL.getContactById(this.contact.getMail())), "Profile");
	            cardLayout.show(contentPane, "Profile");
	            break;
			}
		}
	}
	
	

}
