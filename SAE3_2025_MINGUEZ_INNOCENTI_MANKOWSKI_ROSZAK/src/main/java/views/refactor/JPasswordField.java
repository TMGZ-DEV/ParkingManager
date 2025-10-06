package views.refactor;

import java.awt.Font;

@SuppressWarnings("serial")
public class JPasswordField extends javax.swing.JPasswordField {

	public JPasswordField(int style, int size) {
		super();
		setFont(new Font("Tahoma", style, size));
		setHorizontalAlignment(CENTER);
		
	}
}
