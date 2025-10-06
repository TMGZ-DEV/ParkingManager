package views.refactor;

import java.awt.LayoutManager2;

import javax.swing.JLabel;

@SuppressWarnings("serial")
public class JPanel extends javax.swing.JPanel{

	public JPanel(LayoutManager2 layout, JLabel jLabel, String location, JTextField jTextField, String location2) {
		setLayout(layout);
		add(jLabel, location);
		add(jTextField, location2);
	}
}
