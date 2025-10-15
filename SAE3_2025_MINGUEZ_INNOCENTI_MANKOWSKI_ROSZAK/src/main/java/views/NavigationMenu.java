package views;

import java.awt.Dimension;
import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JPanel;

import services.SQLService;
import views.log.RegisterView;

public class NavigationMenu {

	private static JFrame frame;
	
	public static void initialize(SQLService serviceSQL) {
		frame = new JFrame("Gestion Parking");
		frame.setResizable(false);
		frame.getContentPane().add(new RegisterView(serviceSQL));
		frame.setSize(500, 720);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
	
	public static void switchTo(JPanel panel, int x, int y, boolean resizable) {
		frame.getContentPane().removeAll();
		frame.getContentPane().revalidate();
		frame.getContentPane().repaint();
		frame.setResizable(resizable);
		frame.setSize(x, y);
		center(frame);
		frame.getContentPane().add(panel);
	}
	
	
    public static void center(JFrame frame) {
    	 
        Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
        int w = frame.getSize().width;
        int h = frame.getSize().height;
        int x = (dim.width - w) / 2;
        int y = (dim.height - h) / 2;
        frame.setLocation(x, y);
 
    }
}
