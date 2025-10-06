package views;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import services.SQLService;
import views.admin.AdminManager;

import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JMenu;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.util.Objects;

public class ParkingManager extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;



	public ParkingManager(SQLService serviceSQL) {
		
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		
		JMenuBar menuBar = new JMenuBar();
		menuBar.setLayout(new BoxLayout(menuBar, BoxLayout.X_AXIS));
		setJMenuBar(menuBar);
		
		JMenu menuFile = new JMenu("File");
		
		JMenuItem menuAdmin = new JMenuItem("Admin");
		menuAdmin.addActionListener(e -> {
			try {
				AdminManager frame = new AdminManager(serviceSQL);
				frame.setSize(1080, 720);
				frame.setVisible(true);
				this.dispose();
			} catch (Exception ex){
				ex.printStackTrace();
			}
		});
		
		JMenuItem menuExit = new JMenuItem("Exit");
		menuExit.addActionListener(e -> System.exit(0));
		
		menuBar.add(menuFile);
		menuFile.add(menuAdmin);
		menuFile.add(menuExit);
		
		menuBar.add(Box.createHorizontalGlue());
		
		ImageIcon accountIconSource = new ImageIcon(Objects.requireNonNull(
				getClass().getResource("/Icon/accountIcon.png")));
		Image accIconScaled = accountIconSource.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
		ImageIcon accountIcon = new ImageIcon(accIconScaled);
		
		JMenu accountMenu = new JMenu();
        accountMenu.setIcon(accountIcon);
        accountMenu.setToolTipText("Account");
		
        JMenuItem menuProfile = new JMenuItem("Profil");
        menuProfile.addActionListener(e -> {
        	// Prolile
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
        
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);

		
	}
	
	

}
