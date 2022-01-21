package com.scapatech.utils.jdbc;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.MediaTracker;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EtchedBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import com.scapatech.utils.ClassPathHacker;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.checktree.CheckRenderer;
import com.scapatech.utils.checktree.IconNode;
import com.scapatech.utils.crypto.cipher.Blowfish;
import com.scapatech.utils.license.LicenseStreamHelper;

public class GenericConnectionConfigurationPanel extends JPanel implements ActionListener, ConnectionPanel {

	private static final String TEXT_EMPTY_DRIVER = "<enter java.sql.Driver class here>";

	LineBorder border_blackline = new LineBorder(Color.black);
	EtchedBorder border_etched = new EtchedBorder(EtchedBorder.LOWERED);

    GridBagLayout gbl = new GridBagLayout();
    GridBagConstraints gbc = new GridBagConstraints();

	String table_name = "scapa_events";
	boolean isdefault = false;

	String driver_class_path;
	String subp;
	String subp_url;
	String username = "Username";
	String password = "Password";
	boolean use_login = false;

	JPanel driver_panel = new JPanel();
	Border driver_panel_border = new TitledBorder(border_etched,"Specific JDBC Driver Configuration");
		IconNode driver_root = new IconNode("JARs");
		JTree driver_tree = new JTree(driver_root);
		DefaultTreeModel driver_model = (DefaultTreeModel)driver_tree.getModel();
		JScrollPane driver_scroll = new JScrollPane(driver_tree);
		JButton driver_add = new JButton("Add JAR or ZIP");
		JButton driver_remove = new JButton("Remove JAR or ZIP");
		JLabel driver_class = new JLabel("Driver Class Name");
		JTextField driver_classf = new JTextField(TEXT_EMPTY_DRIVER,40);		
		JButton driver_classbutton = new JButton("Find / Next..");

	JPanel url_panel = new JPanel();
	Border url_panel_border = new TitledBorder(border_etched,"Database Connection URL");
		JTextField url_jdbc = new JTextField("jdbc",5);
		JLabel jdbc_colon = new JLabel(":",JLabel.CENTER);
		JTextField url_subp = new JTextField("<subprotocol>",15);
		JLabel subp_colon = new JLabel(":",JLabel.CENTER);
		JTextField url_subp_url = new JTextField("<enter subprotocol URL here>",25);
	
	JPanel login_panel = new JPanel();
	Border login_panel_border = new TitledBorder(border_etched,"Database Login");	
		JCheckBox login_use = new JCheckBox("Use a Username and Password",use_login);
		JLabel login_username = new JLabel("Username:");
		JTextField login_usernamef = new JTextField("",10);
		JLabel login_password = new JLabel("Password:");
		JTextField login_passwordf = new JPasswordField("",10);

	public GenericConnectionConfigurationPanel() {
		super();
//		this.driver_jar_path = "<enter JAR or ZIP path here>";
		this.driver_class_path = TEXT_EMPTY_DRIVER;
		this.subp = "<subprotocol>";
		this.subp_url = "<enter subprotocol URL here>";
		use_login = false;
		genericConstruct();
	}//end method
	
	public GenericConnectionConfigurationPanel(String jar, String classn, String subp, String subp_url) {
		super();
//		this.driver_jar_path = jar;
		this.driver_class_path = classn;
		this.subp = subp;
		this.subp_url = subp_url;
		use_login = false;
		genericConstruct();
	}//end method
	
	public GenericConnectionConfigurationPanel(String jar, String classn, String subp, String subp_url, String username, String password) {
		super();
//		this.driver_jar_path = jar;
		this.driver_class_path = classn;
		this.subp = subp;
		this.subp_url = subp_url;
		this.username = username;
		this.password = password;
		use_login = true;
		genericConstruct();
	}//end method

	private void genericConstruct() {
		initImages();
		initGraphics();
		initEventHandling();
	}//end method

	ImageIcon valid_icon;
	ImageIcon invalid_icon;
	Image valid_image;
	Image invalid_image;


	public void initImages() {

		valid_image = getToolkit().getImage(getClass().getResource("/images/valid.gif"));
		invalid_image = getToolkit().getImage(getClass().getResource("/images/invalid.gif"));

		MediaTracker mt = new MediaTracker(this);
		mt.addImage(valid_image,0);
		mt.addImage(invalid_image,1);
		try {
			mt.waitForID(0);
			mt.waitForID(1);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		valid_icon = new ImageIcon(valid_image);
		invalid_icon = new ImageIcon(invalid_image);
		
	}//end method


	private void initGraphics() {

		setLayout(gbl);

		Insets i1 = new Insets(0,0,0,0);
		Insets i2 = new Insets(5,5,5,5);

		driver_panel.setBorder(url_panel_border);
		driver_panel.setLayout(gbl);
		driver_classf.setText(driver_class_path);


		gbc = new GridBagConstraints(0,0,2,10,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_scroll,gbc);
		gbc = new GridBagConstraints(2,0,1,1,10,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_add,gbc);
		gbc = new GridBagConstraints(2,1,1,1,10,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_remove,gbc);

		gbc = new GridBagConstraints(0,11,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_class,gbc);
		gbc = new GridBagConstraints(1,11,1,1,300,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_classf,gbc);
		gbc = new GridBagConstraints(2,11,1,1,10,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_classbutton,gbc);

		driver_tree.setRootVisible(false);
		driver_tree.expandPath(new TreePath(driver_root));
		driver_tree.setCellRenderer(new CheckRenderer(CheckRenderer.FILLED_BOX,2));

		driver_scroll.setPreferredSize(new Dimension(10,60));

		driver_panel.add(driver_scroll);
		driver_panel.add(driver_add);
		driver_panel.add(driver_remove);
		driver_panel.add(driver_class);
		driver_panel.add(driver_classf);
		driver_panel.add(driver_classbutton);


		url_panel.setBorder(url_panel_border);
		url_panel.setLayout(gbl);
		url_subp.setText(subp);
		url_subp_url.setText(subp_url);
		url_jdbc.setEnabled(false);

		gbc = new GridBagConstraints(0,0,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(url_jdbc,gbc);
		gbc = new GridBagConstraints(1,0,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(jdbc_colon,gbc);
		gbc = new GridBagConstraints(2,0,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(url_subp,gbc);
		gbc = new GridBagConstraints(3,0,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(subp_colon,gbc);
		gbc = new GridBagConstraints(4,0,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(url_subp_url,gbc);

		url_panel.add(url_jdbc);
		url_panel.add(jdbc_colon);
		url_panel.add(url_subp);
		url_panel.add(subp_colon);
		url_panel.add(url_subp_url);

		login_panel.setBorder(login_panel_border);
		login_panel.setLayout(gbl);
		login_username.setText(username);
		login_password.setText(password);
		login_use.setSelected(use_login);

		gbc = new GridBagConstraints(0,0,2,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(login_use,gbc);
		gbc = new GridBagConstraints(0,1,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(login_username,gbc);
		gbc = new GridBagConstraints(1,1,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(login_usernamef,gbc);
		gbc = new GridBagConstraints(0,2,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(login_password,gbc);
		gbc = new GridBagConstraints(1,2,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(login_passwordf,gbc);

		login_panel.add(login_use);		
		login_panel.add(login_username);		
		login_panel.add(login_usernamef);		
		login_panel.add(login_password);		
		login_panel.add(login_passwordf);		

		gbc = new GridBagConstraints(0,0,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(driver_panel,gbc);
		gbc = new GridBagConstraints(0,1,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(url_panel,gbc);
		gbc = new GridBagConstraints(0,2,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(login_panel,gbc);
	
		add(driver_panel);
		add(url_panel);
		add(login_panel);

		setLoginEnabled(use_login);
	
	}//end method

	private void setLoginEnabled(boolean b) {
		login_username.setEnabled(b);
		login_usernamef.setEnabled(b);
		login_password.setEnabled(b);
		login_passwordf.setEnabled(b);
	}//end method
	
	private void initEventHandling() {
		login_use.addActionListener(this);
		driver_add.addActionListener(this);
		driver_remove.addActionListener(this);
		driver_classbutton.addActionListener(this);
	}//end method

String driverpath = Utilities.stdPath("projects");

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == login_use) {
			use_login = login_use.isSelected();
			setLoginEnabled(use_login);

		} else if (e.getSource() == driver_add) {

			try {

				JFileChooser jfc = new JFileChooser();
				jfc.setCurrentDirectory(new File(driverpath));
				jfc.setMultiSelectionEnabled(true);
				int n = jfc.showOpenDialog(this);
				if (n != JFileChooser.APPROVE_OPTION) return;

				File[] files = jfc.getSelectedFiles();
					
				if (files == null) return;

				driverpath = files[0].getParent();

				Enumeration enumeration = driver_root.children();
				boolean dofind = driver_root.getChildCount() == 0;
		
				ArrayList all_jars = new ArrayList();
				
				while (enumeration.hasMoreElements()) {
					IconNode node = (IconNode)enumeration.nextElement();
					String s = (String)node.getUserObject();
					
					for (int i = 0; i < files.length; i++) {
						if (!s.equalsIgnoreCase(files[i].getCanonicalPath())) {
							all_jars.add(s);
						}
					}
						
				}				

				for (int i = 0; i < files.length; i++) {
					all_jars.add(files[i].getCanonicalPath());
				}		

				Collections.sort(all_jars);

				ArrayList tmpal = new ArrayList();

				for (int i = 0; i < all_jars.size(); i++) {
					Object o = all_jars.get(i);
					if (!tmpal.contains(o)) {
						tmpal.add(o);	
					} else {
						System.out.println("omitting "+o);	
					}
				}

				all_jars = tmpal;

				driver_root.removeAllChildren();
				
				for(int i = 0; i < all_jars.size(); i++) {
					String path = (String)all_jars.get(i);
					IconNode node = new IconNode(path);
					driver_root.add(node);
				}

				driver_model.nodeStructureChanged(driver_root);
				driver_tree.expandPath(new TreePath(driver_root));
				repaint();
				addJarsToClassPath();			
//				if (dofind) {
					findDriverClass(dofind);
//				}			
//				if (dofind) {
//					findDriverClass();
//				}			

				
			} catch (Exception x) {
x.printStackTrace();
		        Object[] options = {"OK"};
		        JOptionPane.showOptionDialog(this,
                    x.getMessage(),
                    "Invalid JAR files",
                    JOptionPane.OK_OPTION,
                    JOptionPane.ERROR_MESSAGE,
                    null,
                    options,
                    options[0]);
			}//end try catch
		
		} else if (e.getSource() == driver_remove) {

			TreePath tp = driver_tree.getSelectionPath();
		
			if (tp == null) {
				//no selected driver
				return;
			}
		
			IconNode node = (IconNode) tp.getLastPathComponent();
			
			driver_root.remove(node);
			driver_model.nodeStructureChanged(driver_root);
			driver_tree.expandPath(new TreePath(driver_root));
			repaint();
		
		} else if (e.getSource() == driver_classbutton) {

			try {

				addJarsToClassPath();			
				
			} catch (Exception x) {
		        Object[] options = {"OK"};
		        JOptionPane.showOptionDialog(this,
                    x.getMessage(),
                    "Invalid JAR file",
                    JOptionPane.OK_OPTION,
                    JOptionPane.ERROR_MESSAGE,
                    null,
                    options,
                    options[0]);
                
                return;
			}//end try catch

			findDriverClass(true);
			
		}//end if
	}//end method

	private void addJarsToClassPath() throws Exception {

		Enumeration enumeration = driver_root.children();		

		while(enumeration.hasMoreElements()) {				
			IconNode node = (IconNode)enumeration.nextElement();
			String path = (String)node.getUserObject();
			try {
				ClassPathHacker.addFile(new File(path));
			} catch (Exception x) {
				throw new Exception("\""+path+"\" could not be added to the classpath");
			}//end try catch

		}
		
	}//end method

	private void findDriverClass(boolean overwrite) {

		ArrayList valid_drivers = new ArrayList();

		Enumeration enumeration = driver_root.children();		

		String curr_name = driver_classf.getText();
		boolean found_curr = false;

		String errors = "";

		while(enumeration.hasMoreElements()) {				
			IconNode node = (IconNode)enumeration.nextElement();
			String path = (String)node.getUserObject();
			//
			// Search the JAR, try to find the Driver class
			//
			try {
				
				ZipInputStream zin = new ZipInputStream(new FileInputStream(path));
				ZipEntry zent = zin.getNextEntry();
				
				if (zent == null) throw new Exception("No ZipEntries found");
				
//System.out.println("Looking at "+path);			
				while (zent != null) {
					try {
						String tmp = zent.getName();
						if (tmp.toLowerCase().endsWith(".class")) {
//System.out.println("Checking class "+tmp);			
							tmp = tmp.substring(0,tmp.length()-6);
							tmp = tmp.replace('/','.');
//System.out.println("Loading class "+tmp);			
							Class test = Class.forName(tmp);
							if (java.sql.Driver.class.isAssignableFrom(test)) {
//System.out.println("CLASS OK "+curr_name+":"+test.getName());		
								valid_drivers.add(test.getName());
							}//end if
						}//end if
					} catch (Throwable x) {
						
					}//end  try catch
					zent = zin.getNextEntry();
				}//end while				

				node.setIcon(valid_icon);
				
			} catch (Throwable x) {

				node.setIcon(invalid_icon);
	
				repaint();
				
				errors = errors.concat("Error examining JAR "+path);

			}//end try catch

		}

		if (!overwrite && !driver_classf.getText().equals(TEXT_EMPTY_DRIVER)) return;
		
		if (valid_drivers.size() == 0) {
			driver_classf.setText(TEXT_EMPTY_DRIVER);
	        Object[] options = {"OK"};
	        JOptionPane.showOptionDialog(this,
                    "The Driver class could not be found\n"+errors,
                    "Unable to find Driver class",
                    JOptionPane.OK_OPTION,
                    JOptionPane.ERROR_MESSAGE,
                    null,
                    options,
                    options[0]);
        	return;
		}

		int index = -1;
		for (int i = 0; i < valid_drivers.size(); i++) {
			String name = (String)valid_drivers.get(i);
			if (name.equals(curr_name)) {
				index = i;
				break;
			}
		}
		
		if (index == valid_drivers.size()-1) {
			index = -1;
		}

		String name = (String)valid_drivers.get(index+1);
		driver_class_path = name;
		driver_classf.setText(driver_class_path);
		
		repaint();
		
	}//end method

	public Connection getConnection() throws IOException {
		use_login = login_use.isSelected();

		try {
			addJarsToClassPath();	
		} catch (Exception e) {}
		driver_class_path = driver_classf.getText();
	
		username = login_usernamef.getText(); 
		password = login_passwordf.getText();
		subp = url_subp.getText();
		subp_url = url_subp_url.getText();

		try {
//			ClassPathHacker.addFile(new File(driver_jar_path));
			Class.forName(driver_class_path);
		} catch (Throwable e) {
System.out.println("DEBUG STACKTRACE");
e.printStackTrace();			
			throw new IOException("Could not load "+driver_class_path+" (driver)");		
		}//end try catch

		try {
			if (use_login) {		
				return DriverManager.getConnection("jdbc:"+subp+":"+subp_url,username,password);
			} else {
				return DriverManager.getConnection("jdbc:"+subp+":"+subp_url);
			}//end if
		} catch (SQLException e) {
			throw new IOException("SQL Error:"+e.getMessage());
		}//end try catch
	}//end method		
	
String name = "Generic JDBC";

	public String getDefaultTable() {
		return table_name;	
	}

	public void setDefaultTable(String s) {
		table_name = s;
	}	

	public void setDefault(boolean b) {
		isdefault = b;	
	}

	public String getName() {
		return name;
	}//end method

	public void setName(String s) {
		name = s;
	}//end method

	public String toString() {
		if (!isdefault) {
			return name;	
		} else {
			return name+" (default)";	
		}
	}//end method

	public String getURL() {
		return "jdbc:"+subp+":"+subp_url;
	}//end method

private long PW_SEED = 0x1559FFA45CDEF09FL;

	public void loadFromRegistryKey(String key) {

	 	try {
	 		name = Utilities.getRegistryKeyValue(key,"name");
	 		login_use.setSelected(Utilities.getRegistryKeyValue(key,"use_login").equalsIgnoreCase("true"));
	 		login_usernamef.setText(Utilities.getRegistryKeyValue(key,"username"));
	 		url_subp.setText(Utilities.getRegistryKeyValue(key,"subp"));
	 		url_subp_url.setText(Utilities.getRegistryKeyValue(key,"subp url"));
	
			String allfiles = Utilities.getRegistryKeyValue(key,"driver jar path");

			
			int n = allfiles.indexOf(";");
			
			while (n != -1) {
				String path = allfiles.substring(0,n);
				IconNode node = new IconNode(path);
				driver_root.add(node);

				allfiles = allfiles.substring(n+1,allfiles.length());

				n = allfiles.indexOf(";");				
			}

			if (allfiles.length() > 1) {
				String path = allfiles.substring(0,allfiles.length()-1);
				IconNode node = new IconNode(path);
				driver_root.add(node);
			} 

			driver_model.nodeStructureChanged(driver_root);
			driver_tree.expandPath(new TreePath(driver_root));

	 		driver_classf.setText(Utilities.getRegistryKeyValue(key,"driver class path"));

			try {	 		
				String encstring = Utilities.getRegistryKeyValue(key,"password");
		 		LicenseStreamHelper lh = new LicenseStreamHelper();
				byte[] encrypted = lh.hexStringToByteArray(encstring);
		 		Blowfish blowfish = new Blowfish();
		 		byte[] decrypted = lh.decryptWithCipher(blowfish,PW_SEED,encrypted,4);
		 		login_passwordf.setText(new String(decrypted));

			} catch (Exception e) {}

			table_name = Utilities.getRegistryKeyValue(key,"default_table") ;

	 	} catch (Exception e) {
	 		
	 	}//end try catch

		setLoginEnabled(login_use.isSelected());

	}//end method
	
	public void saveToRegistryKey(String key) {

	 	try {
	 		Utilities.setRegistryKeyValue(key,"type","GenericJDBC");
	 		Utilities.setRegistryKeyValue(key,"name",name);
	 		Utilities.setRegistryKeyValue(key,"use_login",login_use.isSelected()+"");
	 		Utilities.setRegistryKeyValue(key,"username",login_usernamef.getText());
	 		Utilities.setRegistryKeyValue(key,"subp",url_subp.getText());
	 		Utilities.setRegistryKeyValue(key,"subp url",url_subp_url.getText());
	 		
	 		StringBuffer allfiles = new StringBuffer();
	 		Enumeration enumeration = driver_root.children();
	 		
	 		while (enumeration.hasMoreElements()) {
	 			IconNode node = (IconNode)enumeration.nextElement();
	 			String file = (String)node.getUserObject();
	 			allfiles.append(file);
	 			allfiles.append(";");
	 		}
	 		
	 		Utilities.setRegistryKeyValue(key,"driver jar path",allfiles.toString());
	 		Utilities.setRegistryKeyValue(key,"driver class path",driver_classf.getText());

			try {
		 		Blowfish blowfish = new Blowfish();
		 		LicenseStreamHelper lh = new LicenseStreamHelper();
		 		byte[] encrypted = lh.encryptWithCipher(blowfish,PW_SEED,login_passwordf.getText().getBytes(),4);
		 		String encstring = lh.byteArrayToHexString(encrypted);
		 		Utilities.setRegistryKeyValue(key,"password",encstring);
			} catch (Exception e) {}

	 		Utilities.setRegistryKeyValue(key,"default_table",table_name);

	 	} catch (Exception e) {
	 		
	 	}//end try catch
		
	}//end method
	
}//end class