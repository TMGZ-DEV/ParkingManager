package views;

import java.awt.Dimension;
import java.awt.Toolkit;
import javax.swing.JFrame;
import javax.swing.JPanel;

import services.SQLService;
import views.log.RegisterView;

public class NavigationMenu {

    private static JFrame frame;

    // ==============================================================
    // === INITIALISATION DE LA FENÊTRE PRINCIPALE ===
    // ==============================================================
    public static void initialize(SQLService serviceSQL) {
        frame = new JFrame("Gestion Parking");
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(new RegisterView(serviceSQL));
        // Dimensions pareil avec RegisterView et LoginView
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
        frame.pack();  // ajuste automatiquement selon le setpreferredSize du panel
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
