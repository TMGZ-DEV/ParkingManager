package views.admin;

import models.ColumnMetaData;
import services.SQLService;

import javax.swing.*;
import java.awt.*;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

@SuppressWarnings("serial")
public class AdminEditRowDialog extends JDialog {

    private final SQLService _serviceSQL;
    private final String _schema;
    private final String _table;
    private final List<ColumnMetaData> _columns;
    private final Map<String, Object> _initialValues;
    private final List<String> _pkCols;
    private final Object[] _pkVals;

    private final Map<String, JComponent> _inputs = new LinkedHashMap<>();
    private boolean _saved = false;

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

    public AdminEditRowDialog(AdminManager adminManager, SQLService serviceSQL, String schema,
    		String table, List<ColumnMetaData> columns, Map<String, Object> initialValues,
    		List<String> pkCols, Object[] pkVals) throws Exception {
        this._serviceSQL = serviceSQL;
        this._schema = schema;
        this._table = table;
        this._columns = columns;
        this._initialValues = initialValues;
        this._pkCols = pkCols;
        this._pkVals = pkVals;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(640, 580);
        setLocationRelativeTo(adminManager);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.gridy = 0;

        for (ColumnMetaData c : _columns) {
            if (c.isAutoIncrement()) continue;

            gc.gridx = 0; gc.anchor = GridBagConstraints.LINE_START;
            JLabel lab = new JLabel(c.getName() + (c.isNullable() ? "" : " *"));
            lab.setFont(lab.getFont().deriveFont(lab.getFont().getSize2D() + 2f));
            form.add(lab, gc);

            gc.gridx = 1; gc.weightx = 1; gc.fill = GridBagConstraints.HORIZONTAL;
            JComponent editor = createEditorFor(c);
            editor.setName(c.getName());
            editor.setToolTipText(c.placeholder());
            form.add(editor, gc);
            _inputs.put(c.getName(), editor);
            
            setEditorValue(c, editor, _initialValues.get(c.getName()));

            gc.gridy++;
        }

        add(new JScrollPane(form), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancel = new JButton("Annuler");
        JButton save = new JButton("Enregistrer");
        actions.add(cancel); actions.add(save);
        add(actions, BorderLayout.SOUTH);

        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> onSave());
    }

    public boolean isSaved() { return _saved; }

    // -------------------- Helpers UI --------------------
    private static final int MIN_HEIGHT = 28;
    private static void ensureMinHeight(JComponent c) {
        Dimension d = c.getPreferredSize();
        if (d.height < MIN_HEIGHT) { d.height = MIN_HEIGHT; c.setPreferredSize(d); }
    }

    private JComponent createEditorFor(ColumnMetaData c) throws Exception {

        Class<? extends Enum<?>> ec = _enumByColumn.get(enumKey(_schema, _table, c.getName()));
        if (ec != null) {
            JComboBox<String> cb = new JComboBox<>(enumModel(ec));
            cb.setSelectedItem(null);
            ensureMinHeight(cb);
            return cb;
        }

        String key = (_schema + "." + _table + "." + c.getName()).toLowerCase();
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

        if (c.isForeignKey()) {
            JComboBox<SQLService.RefItem> cb =
                new JComboBox<>(_serviceSQL.getRefItemsForFk(_schema, c.getFkTable()));
            cb.setEditable(false);
            cb.setSelectedItem(null);
            if (c.isNullable()) cb.insertItemAt(new SQLService.RefItem(null, "(None)"), 0);
            ensureMinHeight(cb);
            return cb;
        }

        if (c.getJdbcType() == Types.BOOLEAN || c.getJdbcType() == Types.BIT) {
            JCheckBox chk = new JCheckBox(); ensureMinHeight(chk); return chk;
        }

        views.refactor.HintTextField tf = new views.refactor.HintTextField(20, c.placeholder());
        ensureMinHeight(tf);
        return tf;
    }

    private void setEditorValue(ColumnMetaData c, JComponent editor, Object val) {
        if (editor instanceof JCheckBox) {
            ((JCheckBox) editor).setSelected(val != null && Boolean.parseBoolean(String.valueOf(val)));
            return;
        }
        if (editor instanceof JFormattedTextField) {
            ((JFormattedTextField) editor).setText(val == null ? "" : String.valueOf(val));
            return;
        }
        if (editor instanceof JComboBox) {
            JComboBox<?> cb = (JComboBox<?>) editor;
            if (cb.getItemCount() == 0) return;

            Object first = cb.getItemAt(0);
            if (first instanceof SQLService.RefItem) {
                if (val == null) {
                    SQLService.RefItem maybeNone = (SQLService.RefItem) first;
                    if (maybeNone._id == null) cb.setSelectedIndex(0);
                    else cb.setSelectedItem(null);
                    return;
                }
                for (int i = 0; i < cb.getItemCount(); i++) {
                    SQLService.RefItem it = (SQLService.RefItem) cb.getItemAt(i);
                    if (Objects.equals(String.valueOf(it._id), String.valueOf(val))) {
                        cb.setSelectedIndex(i);
                        break;
                    }
                }
                return;
            }
            if (first instanceof String) {
                cb.setSelectedItem(val == null ? null : String.valueOf(val));
                return;
            }
        }
        if (editor instanceof JTextField) {
            String text;
            if (val instanceof java.sql.Date) {
                text = new SimpleDateFormat("yyyy-MM-dd").format((java.util.Date) val);
            } else if (val instanceof java.sql.Time) {
                text = new SimpleDateFormat("HH:mm").format((java.util.Date) val);
            } else if (val instanceof java.sql.Timestamp) {
                text = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((java.util.Date) val);
            } else {
                text = (val == null ? "" : String.valueOf(val));
            }
            ((JTextField) editor).setText(text);
        }
    }

    private void onSave() {
        Map<String, Object> values = new LinkedHashMap<>();

        for (ColumnMetaData c : _columns) {
            if (c.isAutoIncrement()) continue;

            JComponent comp = _inputs.get(c.getName());
            Object v = null;

            if (comp instanceof JComboBox) {
                JComboBox<?> cb = (JComboBox<?>) comp;
                if (cb.getItemCount() > 0) {
                    Object first = cb.getItemAt(0);
                    if (first instanceof String) {
                        Object sel = cb.getSelectedItem();
                        v = (sel == null ? null : sel.toString());
                    }
                    else if (first instanceof SQLService.RefItem) {
                        SQLService.RefItem it = (SQLService.RefItem) cb.getSelectedItem();
                        v = (it == null ? null : it._id);
                    }
                }
            } else if (comp instanceof JCheckBox) {
                v = ((JCheckBox) comp).isSelected();
            } else if (comp instanceof JTextField) {
                String t = ((JTextField) comp).getText();
                v = (t == null || t.trim().isEmpty()) ? null : t.trim();
            }

            if (!c.isNullable() && (v == null || (v instanceof String && ((String) v).isBlank()))) {
                JOptionPane.showMessageDialog(this, "Le champ '" + c.getName() + "' est obligatoire.");
                return;
            }
            values.put(c.getName(), v);
        }

        try {
            _serviceSQL.updateRow(_schema, _table, _columns, values, _pkCols, _pkVals);
            _saved = true;
            dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Mise à jour échouée : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
