package views.admin;

import javax.swing.JFrame;
import javax.swing.JLabel;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import models.ColumnMetaData;
import services.SQLService;
import services.SQLService.TableRef;

import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JOptionPane;

@SuppressWarnings("serial")
public class AdminManager extends JFrame {

	private SQLService serviceSQL;
	
    private final JTable _table = new JTable();
    private final JComboBox<TableRef> _cmbTables = new JComboBox<>();
    private final JButton _btnAdd = new JButton("Add");
    private final JButton _btnEdit = new JButton("Edit");
    private final JButton _btnDel = new JButton("Delete");
    

    public AdminManager(SQLService serviceSQL) {
    	this.serviceSQL = serviceSQL;
    	
        setTitle("Admin – Gestion des tables");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(8,8,8,8));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        left.add(new JLabel("Table :"));
        left.add(_cmbTables);
        topBar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        _btnEdit.setEnabled(false);
        _btnDel.setEnabled(false);
        right.add(_btnDel);
        right.add(_btnEdit);
        right.add(_btnAdd);
        topBar.add(right, BorderLayout.EAST);

        getContentPane().add(topBar, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(_table), BorderLayout.CENTER);
        _table.setRowHeight(26);
        _table.setFillsViewportHeight(true);
        _table.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSel = _table.getSelectedRow() != -1;
            _btnEdit.setEnabled(hasSel);
            _btnDel.setEnabled(hasSel);
        });

        _cmbTables.addItem(new TableRef("", "None"));
        List<TableRef> tables = this.serviceSQL.getTables();
        for (TableRef tr : tables) {
        	_cmbTables.addItem(tr);
        }

        _cmbTables.addActionListener(e -> {
            TableRef tr = (TableRef) _cmbTables.getSelectedItem();
            if (tr == null || "None".equals(tr.getName())) {
                _table.setModel(new DefaultTableModel());
                return;
            }
            loadTable(tr.getSchema(), tr.getName());
        });


        _btnAdd.addActionListener(e -> {
            TableRef tr = (TableRef) _cmbTables.getSelectedItem();
            if (tr == null || "None".equals(tr.getName())) {
                JOptionPane.showMessageDialog(this, "Choisis d'abord une table.");
                return;
            }
            AdminAddRowDialog dlg = null;
			try {
				dlg = new AdminAddRowDialog(this, serviceSQL, tr.getSchema(), tr.getName());
			} catch (Exception e1) {
				e1.printStackTrace();
			}
            dlg.setVisible(true);
            if (dlg.isSaved()) {
                loadTable(tr.getSchema(), tr.getName()); // refresh
            }
        });
        
        _btnDel.addActionListener(e -> {
            TableRef tr = (TableRef) _cmbTables.getSelectedItem();
            int row = _table.getSelectedRow();
            if (tr == null || "None".equals(tr.getName()) || row == -1) return;

            try {
                // PK
                List<String> pkCols = serviceSQL.getPrimaryKeyColumns(tr.getSchema(), tr.getName());
                if (pkCols.isEmpty()) { JOptionPane.showMessageDialog(this, "Aucune PK détectée."); return; }

                DefaultTableModel m = (DefaultTableModel) _table.getModel();
                Object[] pkVals = new Object[pkCols.size()];
                for (int i =0 ; i < pkCols.size(); i++) {
                    int colIdx = m.findColumn(pkCols.get(i));
                    pkVals[i] = m.getValueAt(row, colIdx);
                }
                
                StringBuilder sb = new StringBuilder();
                for (int c=0;c<m.getColumnCount();c++) {
                    sb.append(m.getColumnName(c)).append(" = ").append(String.valueOf(m.getValueAt(row, c))).append("\n");
                }
                JTextArea area = new JTextArea(sb.toString(), Math.min(12, m.getColumnCount()), 50);
                area.setEditable(false);

                int confirm = JOptionPane.showConfirmDialog(this,
                    new Object[] { "Confirmer la suppression de cette ligne ?", new JScrollPane(area) },
                    "Suppression", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);

                if (confirm == JOptionPane.OK_OPTION) {
                    serviceSQL.deleteByPk(tr.getSchema(), tr.getName(), pkCols, pkVals);
                    loadTable(tr.getSchema(), tr.getName());
                }
            } catch (Exception ex1) {
                ex1.printStackTrace();
                JOptionPane.showMessageDialog(this, "Suppression impossible : " + ex1.getMessage());
            }
        });
        
        _btnEdit.addActionListener(e2 -> {
            TableRef tr = (TableRef) _cmbTables.getSelectedItem();
            int row = _table.getSelectedRow();
            if (tr == null || "None".equals(tr.getName()) || row == -1) return;

            try {
                List<ColumnMetaData> cols = serviceSQL.getColumns(tr.getSchema(), tr.getName());

                // PK
                List<String> pkCols = serviceSQL.getPrimaryKeyColumns(tr.getSchema(), tr.getName());
                DefaultTableModel m = (DefaultTableModel) _table.getModel();
                Object[] pkVals = new Object[pkCols.size()];
                for (int i = 0; i < pkCols.size(); i++) {
                    int colIdx = m.findColumn(pkCols.get(i));
                    pkVals[i] = m.getValueAt(row, colIdx);
                }


                Map<String,Object> current = new LinkedHashMap<>();
                for (int c=0;c<m.getColumnCount();c++) {
                    current.put(m.getColumnName(c), m.getValueAt(row, c));
                }

                AdminEditRowDialog dlg = new AdminEditRowDialog(this, serviceSQL,
                        tr.getSchema(), tr.getName(), cols, current, pkCols, pkVals);
                dlg.setVisible(true);
                if (dlg.isSaved()) loadTable(tr.getSchema(), tr.getName());
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Édition impossible : " + ex.getMessage());
            }
        });
    }

    
    private void loadTable(String schema, String table) {
        DefaultTableModel model = new DefaultTableModel();
        _table.setModel(model);

        final String sql = "SELECT * FROM [" + schema + "].[" + table + "]";
        try {
             Statement st = this.serviceSQL.getConnectionDB().createStatement();
             ResultSet rs = st.executeQuery(sql);

            ResultSetMetaData md = rs.getMetaData();
            int colCount = md.getColumnCount();
            Object[] headers = new Object[colCount];
            for (int i = 1; i <= colCount; i++) headers[i - 1] = md.getColumnName(i);
            model.setColumnIdentifiers(headers);

            while (rs.next()) {
                Object[] row = new Object[colCount];
                for (int i = 1; i <= colCount; i++) row[i - 1] = rs.getObject(i);
                model.addRow(row);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Chargement impossible : " + ex.getMessage());
        }
    }


	


}
