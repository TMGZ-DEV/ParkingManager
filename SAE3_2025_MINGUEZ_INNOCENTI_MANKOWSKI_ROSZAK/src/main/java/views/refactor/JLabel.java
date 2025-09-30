package views.refactor;

import java.awt.Color;
import java.awt.Font;

@SuppressWarnings("serial")
public class JLabel extends javax.swing.JLabel {

	public JLabel(String text, int size, int style, Color color) {
		super(text);
		setFont(new Font("Tahoma", 1, size));
		setHorizontalAlignment(CENTER);
		setForeground(color);
	}
}
 