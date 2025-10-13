package views.admin;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import models.ColumnMetaData;
import services.SQLService;
import views.refactor.HintTextField;

@SuppressWarnings("serial")
public class AdminAddRowDialog extends JDialog {

	private SQLService serviceSQL;
	
    private final String _schema;
    private final String _tableName;
    private List<ColumnMetaData> _columns;

    private final Map<String, JComponent> _inputs = new LinkedHashMap<>();
    
    private static final Map<String, Class<? extends Enum<?>>> _enumByColumn = new HashMap<>();
    static {
        _enumByColumn.put("dbo.parking.color", models.enums.Color.class);
        _enumByColumn.put("dbo.vehicle.vehicletype", models.enums.VehicleType.class);
        _enumByColumn.put("dbo.parkingarea.labeltype", models.enums.VehicleType.class);
    }
    private static String enumKey(String schema, String table, String column) {
        return (schema + "." + table + "." + column).toLowerCase();
    }
    private static DefaultComboBoxModel<String> enumModel(Class<? extends Enum<?>> ec) {
        String[] items = Arrays.stream(ec.getEnumConstants())
                .map(e -> ((Enum<?>) e).name())
                .toArray(String[]::new);
        return new DefaultComboBoxModel<>(items);
    }
    private boolean _saved = false;

    public AdminAddRowDialog(Window owner, SQLService serviceSQL, String schema, String tableName) throws Exception {
        super(owner, "Ajouter une ligne – " + tableName, ModalityType.APPLICATION_MODAL);
        this.serviceSQL = serviceSQL;
        this._schema = schema;
        this._tableName = tableName;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(620, 560);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        try {
            this._columns = serviceSQL.getColumns(_schema, _tableName);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur schéma : " + ex.getMessage());
            dispose();
            return;
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.gridy = 0;

        for (ColumnMetaData c : this._columns) {
            if (c.isAutoIncrement()) {
            	continue;
            }

            gc.gridx = 0;
            gc.anchor = GridBagConstraints.LINE_START;
            JLabel lab = new JLabel(c.getName() + (c.isNullable() ? "" : " *"));

            lab.setFont(lab.getFont().deriveFont(lab.getFont().getSize2D() + 2f));
            form.add(lab, gc);

            gc.gridx = 1;
            gc.weightx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;

            JComponent editor = createEditorFor(c);
            editor.setName(c.getName());
            editor.setToolTipText(c.placeholder());
            form.add(editor, gc);

            _inputs.put(c.getName(), editor);

            gc.gridy++;
        }

        add(new JScrollPane(form), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Annuler");
        JButton btnSave = new JButton("Enregistrer");
        actions.add(btnCancel);
        actions.add(btnSave);
        add(actions, BorderLayout.SOUTH);

        btnCancel.addActionListener(e -> dispose());
        btnSave.addActionListener(e -> onSave());
    }

    public boolean isSaved() { 
    	return _saved; 
    }

    /* ------------------------------------------------------------------ */
    /*                             UI helpers                              */
    /* ------------------------------------------------------------------ */

    private static final int MIN_HEIGHT = 28;

    private static void ensureMinHeight(JComponent c) {
        Dimension d = c.getPreferredSize();
        if (d.height < MIN_HEIGHT) { 
        	d.height = MIN_HEIGHT; 
        	c.setPreferredSize(d); 
        }
    }

    

    /* ------------------------------------------------------------------ */
    /*                       Création des éditeurs                          */
    /* ------------------------------------------------------------------ */

    private JComponent createEditorFor(ColumnMetaData c) throws Exception {
        // 0) Enum override -> JComboBox<String>
        Class<? extends Enum<?>> ec = _enumByColumn.get(enumKey(_schema, _tableName, c.getName()));
        if (ec != null) {
            JComboBox<String> cb = new JComboBox<>(enumModel(ec));
            cb.setSelectedItem(null);
            ensureMinHeight(cb);
            return cb;
        }

        // 1) Masque Immat
        String key = (_schema + "." + _tableName + "." + c.getName()).toLowerCase();
        if (key.equals("dbo.vehicle.immat")) {
            try {
                javax.swing.text.MaskFormatter mf = new javax.swing.text.MaskFormatter("UU-###-UU");
                mf.setPlaceholderCharacter('_');
                JFormattedTextField ftf = new JFormattedTextField(mf);
                ftf.setColumns(10);
                ensureMinHeight(ftf);
                return ftf;
            } catch (java.text.ParseException ignored) {}
        }

        // 2) FK -> JComboBox<RefItem>
        if (c.isForeignKey()) {
            JComboBox<SQLService.RefItem> cb =
                new JComboBox<>(serviceSQL.getRefItemsForFk(_schema, c.getFkTable()));
            cb.setEditable(false);
            cb.setSelectedItem(null);
            if (c.isNullable()) cb.insertItemAt(new SQLService.RefItem(null, "(None)"), 0);
            ensureMinHeight(cb);
            return cb;
        }

        // 3) Booléen
        if (c.getJdbcType() == java.sql.Types.BOOLEAN || c.getJdbcType() == java.sql.Types.BIT) {
            JCheckBox chk = new JCheckBox(); ensureMinHeight(chk); return chk;
        }

        // 4) Par défaut -> texte
        HintTextField tf = new HintTextField(20, c.placeholder()); ensureMinHeight(tf); return tf;
    }

    /* ------------------------------------------------------------------ */
    /*                              Save                                   */
    /* ------------------------------------------------------------------ */

    private void onSave() {
        Map<String, Object> values = new LinkedHashMap<>();

        for (ColumnMetaData c : _columns) {
            if (c.isAutoIncrement()) {
            	continue;
            }

            JComponent comp = _inputs.get(c.getName());
            Object v = null;

            if (comp instanceof JComboBox) {
                JComboBox<?> cb = (JComboBox<?>) comp;
                if (cb.getItemCount() > 0) {
                    Object first = cb.getItemAt(0);
                    // ENUM: items = String (name())
                    if (first instanceof String) {
                        Object sel = cb.getSelectedItem();
                        v = (sel == null ? null : sel.toString()); // on stocke le texte
                    }
                    // FK: items = RefItem (id + label)
                    else if (first instanceof SQLService.RefItem) {
                        SQLService.RefItem it = (SQLService.RefItem) cb.getSelectedItem();
                        v = (it == null ? null : it._id); // on stocke l'ID
                    }
                }
            }
            else if (comp instanceof JCheckBox) {
                v = ((JCheckBox) comp).isSelected();
            }
            else if (comp instanceof JTextField) {
                String t = ((JTextField) comp).getText();
                v = (t == null || t.trim().isEmpty()) ? null : t.trim();
            }

            if (!c.isNullable() && (v == null || (v instanceof String && ((String) v).isBlank()))) {
                JOptionPane.showMessageDialog(this,
                        "Le champ '" + c.getName() + "' est obligatoire.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            values.put(c.getName(), v);
        }

        try {
            serviceSQL.insertRow(_schema, _tableName, _columns, values);
            _saved = true;
            dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Insertion échouée : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    
	    

    
}
