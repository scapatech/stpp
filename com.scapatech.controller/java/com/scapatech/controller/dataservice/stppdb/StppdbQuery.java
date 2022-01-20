package com.scapatech.controller.dataservice.stppdb;

import java.sql.Connection;

import com.scapatech.controller.SCException;

public class StppdbQuery
{
	protected StppdbResultSet stppdbResultSet;
	
	public StppdbQuery(){}
	
	public StppdbQuery(Connection connection, String sql) throws SCException
	{
		this();
		
		stppdbResultSet = new StppdbResultSet(connection, sql);
	}
	
	public int getUpdateCount()
	{
		return stppdbResultSet.getUpdateCount();
	}
	
	public int getRowCount() throws SCException
	{
		return stppdbResultSet.getRowCount();
	}
	
	public int getColumnCount() throws SCException
	{
		return stppdbResultSet.getColumnCount();
	}
	
	public String getColumnName(int col) throws SCException, IndexOutOfBoundsException
	{
		return stppdbResultSet.getColumnName(col);
	}
	
	public String getCell(int row, int col) throws SCException, IndexOutOfBoundsException
	{
		return stppdbResultSet.getCell(row,  col);
	}
	
	public String getFormattedResultSet(String format) throws SCException
	{
		return stppdbResultSet.getFormattedResultSet(format);
	}
	
	public int getFormattedResultSetSize(String format) throws SCException
	{
		return stppdbResultSet.getFormattedResultSetSize(format);
	}
	
	public String getSerialisedResultSet() throws SCException
	{
		return stppdbResultSet.getSerialisedResultSet();
	}
	
	public int getSerialisedResultSetSize() throws SCException
	{
		return stppdbResultSet.getSerialisedResultSetSize();
	}

	public String getJSONResultSet() throws SCException
	{
		return stppdbResultSet.getJSONResultSet();
	}

	public int getJSONResultSetSize() throws SCException
	{
		return stppdbResultSet.getJSONResultSetSize();
	}

	public String getJSONGridResultSet(boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
	{
		return stppdbResultSet.getJSONGridResultSet(includeTitles, includeTypes, includeData);
	}

	public int getJSONGridResultSetSize(boolean includeTitles, boolean includeTypes, boolean includeData) throws SCException
	{
		return stppdbResultSet.getJSONGridResultSetSize(includeTitles, includeTypes, includeData);
	}

	public String getSql() throws SCException
	{
		return stppdbResultSet.getSql();
	}

	public int getSqlSize() throws SCException
	{
		return stppdbResultSet.getSqlSize();
	}

	public void refresh() throws SCException
	{
		stppdbResultSet.refresh();
	}

	public void close()
	{
		if (stppdbResultSet instanceof StppdbResultSet)
			((StppdbResultSet)stppdbResultSet).close();
	}
}
