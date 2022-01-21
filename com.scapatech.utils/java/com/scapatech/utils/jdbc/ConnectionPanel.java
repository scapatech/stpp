package com.scapatech.utils.jdbc;


import java.io.IOException;
import java.sql.Connection;

public interface ConnectionPanel {
	public Connection getConnection() throws IOException;
	public void setName(String s);
	public String getName();
	public void setDefault(boolean b);
	public String getURL();
	public String getDefaultTable();
	public void setDefaultTable(String tablename);
	public void saveToRegistryKey(String main_key);
	public void loadFromRegistryKey(String main_key);
}
