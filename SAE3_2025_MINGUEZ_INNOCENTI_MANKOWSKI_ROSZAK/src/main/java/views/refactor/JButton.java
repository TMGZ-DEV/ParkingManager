package views.refactor;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;

@SuppressWarnings("serial")
public class JButton extends javax.swing.JButton {

	public JButton(String text, int size, int style, 
			ActionListener onClick,
			Color background, Color foreground) {
		super(text);
		setFont(new Font("Tahoma", style, size));
		addActionListener(onClick);
		setBackground(background);
		setForeground(foreground);
	}
	
	public JButton(String text) {
		super(text);

	}
}
