package controllers;

import java.awt.Dimension;
import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JPanel;

import views.log.RegisterView;

public class MainController {
	
	private static JFrame frame;
	
	public MainController() {
	}
	
	// ==============================================================
    // === INITIALISATION DE LA FENÊTRE PRINCIPALE ===
    // ==============================================================
    public static void initialize() {
        frame = new JFrame("Gestionnaire des Stationnements");
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(new RegisterView());
        frame.setSize(640, 780);
        center(frame);
        frame.setVisible(true);
    }

    // ==============================================================
    // === CHANGEMENT DE PANNEAU (ex: LoginView <-> RegisterView) ===
    // ==============================================================
    public static void switchTo(JPanel panel, boolean resizable) {
        frame.getContentPane().removeAll();
        frame.getContentPane().revalidate();
        frame.getContentPane().repaint();
        frame.setResizable(resizable);
        frame.getContentPane().add(panel);
        frame.pack();
        center(frame);
        frame.setVisible(true);
    }


    // ==============================================================
    // === CENTRAGE DE LA FENÊTRE ===
    // ==============================================================
    public static void center(JFrame frame) {
        Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
        int w = frame.getSize().width;
        int h = frame.getSize().height;
        int x = (dim.width - w) / 2;
        int y = (dim.height - h) / 2;
        frame.setLocation(x, y);
    }
	
}
