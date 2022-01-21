package com.scapatech.utils.jdbc;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.EtchedBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;

import com.scapatech.utils.Utilities;
import com.scapatech.utils.crypto.cipher.Blowfish;
import com.scapatech.utils.license.LicenseStreamHelper;

public class OdbcConnectionConfigurationPanel extends JPanel implements ActionListener, ConnectionPanel {

	LineBorder border_blackline = new LineBorder(Color.black);
	EtchedBorder border_etched = new EtchedBorder(EtchedBorder.LOWERED);

    GridBagLayout gbl = new GridBagLayout();
    GridBagConstraints gbc = new GridBagConstraints();

	String table_name = "scapa_events";
	boolean isdefault = false;
	String dsn;
	String username = "";
	String password = "";
	boolean use_login = false;

	JPanel url_panel = new JPanel();
	Border url_panel_border = new TitledBorder(border_etched,"Database Connection URL");
		JTextField url_jdbc = new JTextField("jdbc",5);
		JLabel jdbc_colon = new JLabel(":",JLabel.CENTER);
		JTextField url_subp = new JTextField("odbc",15);
		JLabel subp_colon = new JLabel(":",JLabel.CENTER);
		JTextField url_subp_url = new JTextField("",25);
	
	JPanel login_panel = new JPanel();
	Border login_panel_border = new TitledBorder(border_etched,"Database Login");	
		JCheckBox login_use = new JCheckBox("Use a Username and Password",use_login);
		JLabel login_username = new JLabel("Username:");
		JTextField login_usernamef = new JTextField("",10);
		JLabel login_password = new JLabel("Password:");
		JTextField login_passwordf = new JPasswordField("",10);

	public OdbcConnectionConfigurationPanel() {
		super();
		this.dsn = "<enter ODBC Data Source Name here>";
		use_login = false;
		genericConstruct();
	}//end method
	
	public OdbcConnectionConfigurationPanel(String dsn) {
		super();
		this.dsn = dsn;
		use_login = false;
		genericConstruct();
	}//end method
	
	public OdbcConnectionConfigurationPanel(String dsn, String username, String password) {
		super();
		this.dsn = dsn;
		this.username = username;
		this.password = password;
		use_login = true;
		genericConstruct();
	}//end method

	private void genericConstruct() {
		initGraphics();
		initEventHandling();
	}//end method

	private void initGraphics() {

		setLayout(gbl);

		Insets i1 = new Insets(0,0,0,0);
		Insets i2 = new Insets(5,5,5,5);

		url_panel.setBorder(url_panel_border);
		url_panel.setLayout(gbl);
		url_subp_url.setText(dsn);
		url_jdbc.setEnabled(false);
		url_subp.setEnabled(false);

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
		login_usernamef.setText(username);
		login_passwordf.setText(password);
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
		gbl.setConstraints(url_panel,gbc);
		gbc = new GridBagConstraints(0,1,1,1,100,100,gbc.NORTH,gbc.BOTH,i1,0,0);
		gbl.setConstraints(login_panel,gbc);
	
		add(url_panel);
		add(login_panel);

		setLoginEnabled(use_login);
	
	}//end method

	private void setLoginEnabled(boolean b) {
		login_username.setEnabled(b);
		login_usernamef.setEnabled(b);
		login_password.setEnabled(b);
		login_passwordf.setEnabled(b);

		login_passwordf.setForeground(login_usernamef.getForeground());
	}//end method
	
	private void initEventHandling() {
		login_use.addActionListener(this);
	}//end method

	public void actionPerformed(ActionEvent e) {
		if (e.getSource() == login_use) {
			use_login = login_use.isSelected();
			setLoginEnabled(use_login);
		}//end if
	}//end method

	public String getDefaultTable() {
		return table_name;	
	}

	public void setDefaultTable(String s) {
		table_name = s;
	}	

	public Connection getConnection() throws IOException {
		use_login = login_use.isSelected();
		username = login_usernamef.getText(); 
		password = login_passwordf.getText();
		dsn = url_subp_url.getText();
		
		try {
			Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
		} catch (Exception e) {
			throw new IOException("Could not load Sun JDBC-ODBC bridge (driver)");		
		}//end try catch

		try {
			if (use_login) {		
				return DriverManager.getConnection("jdbc:odbc:"+dsn);
			} else {
				return DriverManager.getConnection("jdbc:odbc:"+dsn,username,password);
			}//end if
		} catch (SQLException e) {
			throw new IOException("SQL Error:"+e.getMessage());
		}//end try catch
	}//end method		

String name = "ODBC";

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
		return "jdbc:odbc:"+dsn;
	}//end method

private long PW_SEED = 0x1559FFA45CDEF09FL;

	public void loadFromRegistryKey(String key) {

	 	try {
	 		name = Utilities.getRegistryKeyValue(key,"name");
	 		login_use.setSelected(Utilities.getRegistryKeyValue(key,"use_login").equalsIgnoreCase("true"));
	 		login_usernamef.setText(Utilities.getRegistryKeyValue(key,"username"));
	 		url_subp_url.setText(Utilities.getRegistryKeyValue(key,"dsn"));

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
	 		e.printStackTrace();
	 	}//end try catch

		setLoginEnabled(login_use.isSelected());

	}//end method
	
	public void saveToRegistryKey(String key) {

	 	try {
	 		Utilities.setRegistryKeyValue(key,"type","ODBC");
	 		Utilities.setRegistryKeyValue(key,"name",name);
	 		Utilities.setRegistryKeyValue(key,"use_login",login_use.isSelected()+"");
	 		Utilities.setRegistryKeyValue(key,"username",login_usernamef.getText());
	 		Utilities.setRegistryKeyValue(key,"dsn",url_subp_url.getText());

			try {	 		
		 		Blowfish blowfish = new Blowfish();
		 		LicenseStreamHelper lh = new LicenseStreamHelper();
	 			byte[] encrypted = lh.encryptWithCipher(blowfish,PW_SEED,login_passwordf.getText().getBytes(),4);
	 			String encstring = lh.byteArrayToHexString(encrypted);
		 		Utilities.setRegistryKeyValue(key,"password",encstring);
			} catch (Exception e) {}

	 		Utilities.setRegistryKeyValue(key,"default_table",table_name);

	 	} catch (Exception e) {
	 		e.printStackTrace();
	 	}//end try catch
		
	}//end method
	
}//end class