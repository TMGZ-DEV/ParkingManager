package views.refactor;

import java.awt.Font;

@SuppressWarnings("serial")
public class JTextField extends javax.swing.JTextField {

	public JTextField(int style, int size) {
		super();
		setFont(new Font("Tahoma", style, size));
		setHorizontalAlignment(CENTER);
		
	}
	
}
