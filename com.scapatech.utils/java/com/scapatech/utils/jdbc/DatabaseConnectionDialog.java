package com.scapatech.utils.jdbc;

import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.IOException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Enumeration;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTree;
import javax.swing.border.Border;
import javax.swing.border.EtchedBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import com.scapatech.utils.Utilities;
import com.scapatech.utils.checktree.CheckRenderer;
import com.scapatech.utils.checktree.IconNode;

/**
 * Used to configure the variables for a stable state analysis
 */
public class DatabaseConnectionDialog extends JDialog implements MouseListener, ActionListener
{

	Image databaseimg;
	ImageIcon databaseicon;

	IconNode root;

	LineBorder border_blackline = new LineBorder(Color.black);
	EtchedBorder border_etched = new EtchedBorder(EtchedBorder.LOWERED);
	
    GridBagLayout gbl = new GridBagLayout();
    GridBagConstraints gbc = new GridBagConstraints();

	Frame parent;

	JPanel main_panel = new JPanel();

	JPanel driver_panel = new JPanel();
	Border driver_panel_border = new TitledBorder(border_etched,"JDBC Driver");
		
		JScrollPane driver_scroll;	
		String default_name = "";
		JTree driver_tree;
		JButton driver_add = new JButton("New Driver");
		JButton driver_configure = new JButton("Edit Driver");
		JButton driver_remove = new JButton("Remove Driver");
		JButton driver_default = new JButton("Make Default");

	JPanel table_panel = new JPanel();
	Border table_panel_border = new TitledBorder(border_etched,"Default Database Table");

		JButton table_edit = new JButton("Edit");
		JTextArea table_name = new JTextArea("scapa_events");
	

	JPanel config_panel = new JPanel();
	Border config_panel_border = new TitledBorder(border_etched,"Driver Configuration");

	JPanel okcancel_panel = new JPanel();
		JButton test = new JButton("Test");
		JButton ok = new JButton("OK");
		JButton cancel = new JButton("Cancel");

	public DatabaseConnectionDialog(Frame parent) {
		super(parent);
		this.parent = parent;
		initGraphics();
		initEventHandling();
	}//end constructor

	private void initGraphics() {

		Insets i1 = new Insets(0,0,0,0);
		Insets i2 = new Insets(5,5,5,5);

		int w = 640;
		int h = 600;
        
		setBounds(Utilities.getCenteredBounds(w,h,parent.getBounds()));
		
		setModal(true);

		setTitle("JDBC Database Connection Configuration");

		databaseicon = new ImageIcon(Utilities.stdPath("etc/images/database.gif"));
		databaseimg = databaseicon.getImage();

		driver_panel.setLayout(gbl);
		driver_panel.setBorder(driver_panel_border);

		root = new IconNode("");
			loadFromRegistry();
			
		driver_tree = new JTree(root);
		driver_tree.setRootVisible(false);
		CheckRenderer tmprend = new CheckRenderer(CheckRenderer.ALPHA_BOX,2);
		driver_tree.setCellRenderer(tmprend);
		driver_scroll = new JScrollPane(driver_tree);

		gbc = new GridBagConstraints(0,0,1,101,1000,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_scroll,gbc);
		gbc = new GridBagConstraints(1,0,1,1,10,10,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_add,gbc);
		gbc = new GridBagConstraints(1,1,1,1,10,10,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_configure,gbc);
		gbc = new GridBagConstraints(1,2,1,1,10,10,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_remove,gbc);
		gbc = new GridBagConstraints(1,3,1,1,10,10,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_default,gbc);

		JPanel padder = new JPanel();
		gbc = new GridBagConstraints(1,100,1,1,10,1000,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(padder,gbc);

		driver_panel.add(driver_scroll);
		driver_panel.add(driver_add);
//		driver_panel.add(driver_configure);
		driver_panel.add(driver_remove);
		driver_panel.add(driver_default);
		driver_panel.add(padder);

		config_panel.setBorder(config_panel_border);
		config_panel.setLayout(new GridLayout(1,1));

//		okcancel_panel.setLayout(gbl);
		okcancel_panel.setLayout(new FlowLayout(FlowLayout.CENTER));
		
		
		
//		gbc = new GridBagConstraints(0,0,1,1,100,100,gbc.EAST,gbc.VERTICAL,new Insets(7,60,7,5),0,0);
//		gbl.setConstraints(ok,gbc);
//		gbc = new GridBagConstraints(1,0,1,1,100,100,gbc.EAST,gbc.VERTICAL,new Insets(7,60,7,5),0,0);
//		gbl.setConstraints(ok,gbc);
//		gbc = new GridBagConstraints(2,0,1,1,100,100,gbc.WEST,gbc.VERTICAL,new Insets(7,5,7,60),0,0);
//		gbl.setConstraints(cancel,gbc);

		okcancel_panel.add(test);
		okcancel_panel.add(ok);
		okcancel_panel.add(cancel);

		gbc = new GridBagConstraints(0,0,1,1,100,1000,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_panel,gbc);
		gbc = new GridBagConstraints(0,1,1,1,100,1,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(table_panel,gbc);
		gbc = new GridBagConstraints(0,2,1,1,100,1,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(config_panel,gbc);
		gbc = new GridBagConstraints(0,3,1,1,100,1,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(okcancel_panel,gbc);


		table_panel.setBorder(table_panel_border);
		table_panel.setLayout(gbl);

		JScrollPane table_scroll = new JScrollPane(table_name);
		table_name.setEnabled(true);
		table_name.setEditable(false);

		table_panel.add(table_edit);
		table_panel.add(table_scroll);

		table_scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		table_scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

		gbc = new GridBagConstraints(0,0,1,1,1000,100,gbc.WEST,gbc.BOTH,new Insets(0,0,0,0),0,0);
		gbl.setConstraints(table_scroll,gbc);
		gbc = new GridBagConstraints(1,0,1,1,10,100,gbc.WEST,gbc.BOTH,new Insets(0,0,0,0),0,0);
		gbl.setConstraints(table_edit,gbc);



		main_panel.setLayout(gbl);
		main_panel.add(driver_panel);		
		main_panel.add(table_panel);		
		main_panel.add(config_panel);		
		main_panel.add(okcancel_panel);		

		getContentPane().add(main_panel);

		driver_tree.setSelectionRow(0);
		updateDriverSelection();

	}//end method

	private void initEventHandling() {
		driver_tree.addMouseListener(this);
		test.addActionListener(this);
		ok.addActionListener(this);
		cancel.addActionListener(this);

		table_edit.addActionListener(this);

		driver_add.addActionListener(this);
		driver_configure.addActionListener(this);
		driver_remove.addActionListener(this);
		driver_default.addActionListener(this);
		
	}//end method

	String url = "<none>";
	JPanel most_recent = null;
	Connection conn = null;

	public boolean connectionExists(String name) {
		Enumeration enumeration = root.children();
		while (enumeration.hasMoreElements()) {
			IconNode node = (IconNode)enumeration.nextElement();
			ConnectionPanel cp = (ConnectionPanel)node.getUserObject();	
			if (cp.getName().equalsIgnoreCase(name)) {
				return true;
			}
		}
		return false;
	}


	private void test_action() {
		TreePath tp = driver_tree.getSelectionPath();
		
		if (tp == null) {
			//no selected driver
			return;
		}
		
		IconNode node = (IconNode) tp.getLastPathComponent();
		
		if (node == null) {
			//no selected driver
			return;
		}

		try {
			ConnectionPanel cpanel = (ConnectionPanel)node.getUserObject();
			Connection c = cpanel.getConnection();
			c.close();
			
	        Object[] options = {"OK"};
	        int n = JOptionPane.showOptionDialog(
	        		parent,
                    "The test connection to \""+cpanel+"\" was successful",
                    "Test Database Connection",
                    JOptionPane.OK_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]);

		} catch (Exception e) {
			
			ConnectionPanel cpanel = (ConnectionPanel)node.getUserObject();

	        Object[] options = {"OK"};
	        int n = JOptionPane.showOptionDialog(
	        		parent,
                    "The test connection to \""+cpanel.getName()+"\" failed",
                    "Test Database Connection",
                    JOptionPane.OK_OPTION,
                    JOptionPane.ERROR_MESSAGE,
                    null,
                    options,
                    options[0]);
			
		}

	}

	private void ok_action() {
		String error = null;
//		ConnectionPanel tmp = (ConnectionPanel) most_recent;
			
		saveToRegistry();
	
//		try {
//			conn = tmp.getConnection();
//			url = tmp.getURL();
//		} catch (IOException x) {
//			error = x.getMessage();
//		}//end try catch
			
//		if (error != null) {
//			conn = null;
//			url = "<none>";
//			
//	        Object[] options = {"OK"};
//	        int n = JOptionPane.showOptionDialog(
//	        		parent,
//                    error,
//                    "Error Connecting to Database",
//                    JOptionPane.OK_OPTION,
//                    JOptionPane.ERROR_MESSAGE,
//                    null,
//                    options,
//                    options[0]);

//			return;
			
//		} else {
			
			setVisible(false);
//		}//end if
	}//end method

	private void loadFromRegistry() {

		//get default driver name
		try {
			default_name = Utilities.getRegistryKeyValue("Software\\Scapa\\DatabaseConfigs\\default","name");
		} catch (Exception e) {
			default_name = "";
		}

		root.removeAllChildren();

		int n = 0;

		while(true) {
			String name = null;
			try {
				name = Utilities.getRegistryKeyValue("Software\\Scapa\\DatabaseConfigs\\"+n,"name");
				if (name.equalsIgnoreCase("null")) break;

				if (connectionExists(name) == false) {
	
					String type = Utilities.getRegistryKeyValue("Software\\Scapa\\DatabaseConfigs\\"+n,"type");
					ConnectionPanel genericpanel = null;
					if (type.equalsIgnoreCase("ODBC")) {
						genericpanel = new OdbcConnectionConfigurationPanel();
					} else {
						genericpanel = new GenericConnectionConfigurationPanel();
					}//end if
				
					genericpanel.loadFromRegistryKey("Software\\Scapa\\DatabaseConfigs\\"+n);
	
					IconNode gen = new IconNode(genericpanel);
					gen.setIcon(databaseicon);
					root.add(gen);
	
				}

			} catch (Exception e) {
				e.printStackTrace();
				break;
			}//end try catch
			n++;
			if (name == null) break;
			if (name.equalsIgnoreCase("null")) break;
		}//end while

		redoDefault();

System.out.println("Found "+n+" database configurations");		
	}//end method

	private void saveToRegistry() {

		//put default driver name
		try {
			Utilities.setRegistryKeyValue("Software\\Scapa\\DatabaseConfigs\\default","name",default_name);
		} catch (Exception e) {
			e.printStackTrace();			
		}

		Enumeration nodes = root.children();
		
		int n = 0;
		while (nodes.hasMoreElements()) {
			IconNode tnode = (IconNode)nodes.nextElement();
			ConnectionPanel cp = (ConnectionPanel)tnode.getUserObject();
			cp.saveToRegistryKey("Software\\Scapa\\DatabaseConfigs\\"+n);
			n++;
		}//end while
		try {
			Utilities.setRegistryKeyValue("Software\\Scapa\\DatabaseConfigs\\"+n,"name","null");
		} catch (Exception e) {
			e.printStackTrace();			
		}//end try catch
		
System.out.println("Saved "+n+" database configurations");		
	}//end method

	public String getURL() {
		return url;
	}//end method

Object current_config = null;

	private void updateDriverSelection() {
		TreePath tp = driver_tree.getSelectionPath();
		
		if (tp == null) {
			table_name.setText("");
			config_panel.removeAll();
			return;
		}
		
		IconNode node = (IconNode) tp.getLastPathComponent();
		
		if (node == null) {
			table_name.setText("");
			config_panel.removeAll();
			return;
		}

		JPanel tmp;
		try {
			tmp = (JPanel)node.getUserObject();
	
			ConnectionPanel cpanel = (ConnectionPanel)tmp;
			
			table_name.setText(cpanel.getDefaultTable());

		} catch (Exception e) {
			table_name.setText("");
			config_panel.removeAll();
			return;
		}//end try catch

		
		most_recent = tmp;
		config_panel.removeAll();
		config_panel.add(tmp);
		current_config = tmp;
		invalidate();
		validate();
		doLayout();
		repaint();
	}//end method

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == cancel) {
			conn = null;
			url = "<none>";
			setVisible(false);
		} else if (e.getSource() == test) {
			
			test_action();

		} else if (e.getSource() == ok) {
			
			ok_action();
			
		} else if (e.getSource() == table_edit) {

			String def_table_name = JOptionPane.showInputDialog(this,"Please enter a new default table name:","Default Table Name",JOptionPane.PLAIN_MESSAGE);
			
			if (def_table_name == null
				|| def_table_name.length() == 0) {
				return;
			}
			ConnectionPanel cp = (ConnectionPanel)most_recent;
			if (cp != null) {
				cp.setDefaultTable(def_table_name);
				table_name.setText(def_table_name);
			}

		} else if (e.getSource() == driver_add) {

			ConnectionPickerDialog cpd = new ConnectionPickerDialog(parent);
			cpd.setVisible(true);
			JPanel jp = cpd.getChosenPanel();

			if (jp == null) return;

			//check name does not exist
			
			ConnectionPanel cpanel = (ConnectionPanel)jp;
			String name = cpanel.getName();

			if (connectionExists(name)) {
	            Object[] options = {"OK"};
		        int n = JOptionPane.showOptionDialog(parent,
                                    "The name \""+name+"\" is already used for another database connection",
    	                            "Connection Name Already Exists",
                                    JOptionPane.OK_OPTION,
                                    JOptionPane.PLAIN_MESSAGE,
                                    null,
                                    options,
                                    options[0]);

				
				return;
			}

			if (name.length() == 0) {
	            Object[] options = {"OK"};
		        int n = JOptionPane.showOptionDialog(parent,
                                    "The name \""+name+"\" is an invalid name",
    	                            "Invalid Name",
                                    JOptionPane.OK_OPTION,
                                    JOptionPane.PLAIN_MESSAGE,
                                    null,
                                    options,
                                    options[0]);

				
				return;
			}
			

			IconNode node = new IconNode(jp);
			node.setIcon(databaseicon);
			root.add(node);

			if (root.getChildCount() == 1) {
				cpanel.setDefault(true);
				default_name = cpanel.getName();
			}

			DefaultTreeModel dtm = (DefaultTreeModel)driver_tree.getModel();
			dtm.nodeStructureChanged(root);

			updateDriverSelection();
			repaint();

		} else if (e.getSource() == driver_remove) {
			
			TreePath tp = driver_tree.getSelectionPath();
			if ( tp == null) return;
			
			IconNode n = (IconNode)tp.getLastPathComponent();
			if (n == null) return;
			
	        Object[] options = {"Yes","No"};
	        int r = JOptionPane.showOptionDialog(
	        		parent,
                    "Are you sure you want to delete "+n.getUserObject(),
                    "Delete "+n.getUserObject(),
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[1]);

			if (r == 0) {
				root.remove(n);
System.out.println("Removing "+n.getUserObject());				

				if (root.getChildCount() == 0) default_name = "";

				if (n.getUserObject() == current_config) {
					ConnectionPanel cp = (ConnectionPanel)n.getUserObject();
					if (default_name.equals(cp)) {
						try {
							cp = (ConnectionPanel)root.getChildAt(0);	
							default_name = cp.getName();
							cp.setDefault(true);
						} catch (Exception x) {
							
						}
					}
					
					config_panel.removeAll();
				}//end if

				DefaultTreeModel dtm = (DefaultTreeModel)driver_tree.getModel();
				dtm.nodeStructureChanged(root);
				
				updateDriverSelection();
				repaint();
			}//end if			
			
		} else if (e.getSource() == driver_default) {
			TreePath tp = driver_tree.getSelectionPath();
			if ( tp == null) return;
			
			IconNode n = (IconNode)tp.getLastPathComponent();
			if (n == null) return;

			ConnectionPanel cpanel = (ConnectionPanel)n.getUserObject();
			if (cpanel == null) return;
			
			default_name = cpanel.getName();

			redoDefault();

			updateDriverSelection();
			repaint();

		} else if (e.getSource() == driver_configure) {
			
		}//end if
	}//end method

	public void mousePressed(MouseEvent e) {
		updateDriverSelection();
	}//end method
	public void mouseReleased(MouseEvent e) {
		
	}//end method
	public void mouseClicked(MouseEvent e) {
		
	}//end method
	public void mouseEntered(MouseEvent e) {
		
	}//end method
	public void mouseExited(MouseEvent e) {
		
	}//end method

	public Connection getDatabaseConnection(String s) throws IOException {
		if (s.length() == 0) {
			s = default_name;	
		}
		
		Enumeration enumeration = root.children();			
		while(enumeration.hasMoreElements()) {
			IconNode node = (IconNode)enumeration.nextElement();
			ConnectionPanel cp = (ConnectionPanel)node.getUserObject();
			if (s.equals(cp.getName())) {
				return cp.getConnection();
			}
		}
		throw new IOException ("database connection \""+s+"\" not found");
	}

	public String getDefaultConnectionName() {
		return default_name;	
	}

	public String getDefaultTableName(String connection) {

		Enumeration enumeration = root.children();			
		while(enumeration.hasMoreElements()) {
			IconNode node = (IconNode)enumeration.nextElement();
			ConnectionPanel cp = (ConnectionPanel)node.getUserObject();
			if (cp.getName().equals(connection)) {
				return cp.getDefaultTable();	
			}
		}
		
		return "";	
	}

	public ArrayList getListOfValidConnections() {

		ArrayList al = new ArrayList();

		Enumeration enumeration = root.children();			
		while(enumeration.hasMoreElements()) {
			IconNode node = (IconNode)enumeration.nextElement();
			ConnectionPanel cp = (ConnectionPanel)node.getUserObject();
			al.add(cp.getName());
		}

		return al;	
	}

	public void redoDefault() {
			Enumeration enumeration = root.children();			

			boolean set = false;
			
			while (enumeration.hasMoreElements()) {
				IconNode inode = (IconNode)enumeration.nextElement();
				ConnectionPanel cp = (ConnectionPanel)inode.getUserObject();
				cp.setDefault(false);
				if (cp.getName().equals(default_name)) {
					cp.setDefault(true);	
					set = true;
				}	
			}

			if (!set) {
//				try {
//					IconNode inode = (IconNode)root.getChildAt(0);
//					ConnectionPanel cp = (ConnectionPanel)inode.getUserObject();
//					cp.setDefault(true);	
//					default_name = cp.getName();
//				} catch (Exception e) {
					default_name = "";
//				}
			}

			try {
				DefaultTreeModel model = (DefaultTreeModel)driver_tree.getModel();
				model.nodeStructureChanged(root);
				driver_tree.repaint();
			} catch (Exception e) {}
	}
			
}
