package views;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class NavigationMenu {

	private static JFrame frame;
	
	public static void initialize() {
		frame = new JFrame("Gestion Parking");
		frame.setResizable(false);
		frame.getContentPane().add(new Register());
		frame.setSize(520, 720);
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}
	
	public static void switchTo(JPanel panel) {
		frame.getContentPane().removeAll();
		frame.getContentPane().revalidate();
		frame.getContentPane().repaint();
		frame.getContentPane().add(panel);
	}
	
}
