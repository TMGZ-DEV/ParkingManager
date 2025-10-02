package views;

import javax.swing.JFrame;
import java.awt.BorderLayout;
import javax.swing.JPanel;
import java.awt.FlowLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import services.SQLService;

import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import java.awt.Color;

public class AdminManager extends JFrame {

	private static final long serialVersionUID = 1L;
	private JTable table;

	
	public AdminManager() {
		
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		getContentPane().setLayout(new BorderLayout(0, 0));
		
		JMenuBar menuBar = new JMenuBar();
		setJMenuBar(menuBar);
		
		JMenu menuFile = new JMenu("File");
		menuBar.add(menuFile);
		
		JMenuItem menuExit = new JMenuItem("Exit");
		menuFile.add(menuExit);
		
		JMenuItem menuItem = new JMenuItem("New menu item");
		menuFile.add(menuItem);
		
		JMenuItem menuBack = new JMenuItem("Back");
		menuBar.add(menuBack);
		
		JPanel topBar = new JPanel();
		topBar.setBorder(new EmptyBorder(8, 8, 8, 8));
		getContentPane().add(topBar, BorderLayout.NORTH);
		topBar.setLayout(new BorderLayout(0, 0));
		
		JPanel leftBar = new JPanel();
		FlowLayout flowLayout = (FlowLayout) leftBar.getLayout();
		flowLayout.setVgap(4);
		flowLayout.setHgap(8);
		flowLayout.setAlignment(FlowLayout.LEFT);
		topBar.add(leftBar, BorderLayout.WEST);
		
		JComboBox<String> cmbBTable = new JComboBox<>();
		cmbBTable.addItem("None");
		SQLService.getTablesNames().forEach(e -> cmbBTable.addItem(e));
		leftBar.add(cmbBTable);
		
		JPanel rightBar = new JPanel();
		topBar.add(rightBar, BorderLayout.EAST);
		rightBar.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 4));
		
		JButton btnDel = new JButton("Delete");
		btnDel.setBackground(Color.LIGHT_GRAY);
		btnDel.setEnabled(false);
		rightBar.add(btnDel);
		
		JButton btnEdit = new JButton("Edit");
		btnEdit.setEnabled(false);
		btnEdit.setBackground(Color.LIGHT_GRAY);
		rightBar.add(btnEdit);
		
		JButton btnAdd = new JButton("Add");
		rightBar.add(btnAdd);
		
		JScrollPane scrollPane = new JScrollPane();
		getContentPane().add(scrollPane, BorderLayout.CENTER);
		
		table = new JTable();
		table.setRowHeight(26);
		
		scrollPane.setViewportView(table);
		
		cmbBTable.addActionListener(e -> {
			String selectedTable = cmbBTable.getSelectedItem().toString();
			DefaultTableModel model = (DefaultTableModel) table.getModel();
			
		    if ("None".equals(selectedTable)) {
		        model.setRowCount(0);
		        model.setColumnCount(0);
		    } else {
		        model.setRowCount(0);
		        model.setColumnCount(0);
		        loadTable(selectedTable, model);
		    }
		});
		
		
		

	}

	
	private void loadTable(String selectedTable, DefaultTableModel model) {

		try (Connection connection = DriverManager.getConnection(SQLService.getConnection());
        		Statement statement = connection.createStatement();) {
			
			String sqlQuery = "SELECT * FROM " + selectedTable;
			ResultSet resQuery = statement.executeQuery(sqlQuery);
			ResultSetMetaData resData = resQuery.getMetaData();

			int countColumn = resData.getColumnCount();
			
			Object[] contactColumnName = new Object[countColumn];
			for (int i = 0; i < countColumn; i++ ) {
				contactColumnName[i] = resData.getColumnName(i+1);
			}
			
			model.setColumnIdentifiers(contactColumnName);
			
            while (resQuery.next()) {
                Object[] contactRow = new Object[countColumn];
                for (int i = 0; i < countColumn; i++) {
                	contactRow[i] = resQuery.getObject(i+1);
                }
                model.addRow(contactRow);
            }
            
            
			connection.close();
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	


}
