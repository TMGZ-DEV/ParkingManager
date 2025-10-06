package views.refactor;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

@SuppressWarnings("serial")
public class HintTextField extends JTextField{
	
	private String _hint;

    public HintTextField(int columns, String hint) {
        super(columns, 20);
        this._hint = hint;
    }
    public void setHint(String hint) { this._hint = hint; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (this._hint == null) return;
        if (getText().isEmpty() && !isFocusOwner()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setFont(getFont().deriveFont(Font.ITALIC));
            g2.setColor(Color.RED);
            Insets in = getInsets();
            int y = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(this._hint, in.left + 4, y);
            g2.dispose();
        }
    }
}
