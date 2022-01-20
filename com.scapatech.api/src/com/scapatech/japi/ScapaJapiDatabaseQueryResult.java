package com.scapatech.japi;

public abstract class ScapaJapiDatabaseQueryResult
{
	ScapaJapiDatabaseConnection connection;
	int id;
	
	public ScapaJapiDatabaseQueryResult(ScapaJapiDatabaseConnection connection)
	{
		this.connection = connection;
	}
	
	protected abstract int create() throws ScapaJapiException;
	
	private void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}
	
	public int getConnectionID()
	{
		return connection.getID();
	}
	
	public synchronized int getRowCount() throws ScapaJapiException
	{
		return jniDatabaseQueryResultGetRowCount();
	}
	private native int jniDatabaseQueryResultGetRowCount() throws ScapaJapiException;
	
	public synchronized int getColumnCount() throws ScapaJapiException
	{
		return jniDatabaseQueryResultGetColumnCount();
	}
	private native int jniDatabaseQueryResultGetColumnCount() throws ScapaJapiException;
	
	public synchronized String getColumnName(int columnIndex) throws ScapaJapiException
	{
		return jniDatabaseQueryResultGetColumnName(columnIndex);
	}
	private native String jniDatabaseQueryResultGetColumnName(int columnIndex) throws ScapaJapiException;

	public synchronized String getCellValue(int rowIndex, int columnIndex) throws ScapaJapiException
	{
		return jniDatabaseQueryResultGetCellValue(rowIndex, columnIndex);
	}
	private native String jniDatabaseQueryResultGetCellValue(int rowIndex, int columnIndex) throws ScapaJapiException;

	public synchronized String getCellValueWithDefault(int rowIndex, int columnIndex, boolean tolerateIndexOutOfBounds, String defaultValue) throws ScapaJapiException
	{
		return jniDatabaseQueryResultGetCellValueWithDefault(rowIndex, columnIndex, tolerateIndexOutOfBounds ? 1 : 0, defaultValue);
	}
	private native String jniDatabaseQueryResultGetCellValueWithDefault(int rowIndex, int columnIndex, int tolerateIndexOutOfBounds, String defaultValue) throws ScapaJapiException;
	
	public synchronized String getFormattedResultSet(String format) throws ScapaJapiException
	{
		return jniDatabaseQueryResultGetFormatted(format);
	}
	private native String jniDatabaseQueryResultGetFormatted(String format);

	public synchronized int getFormattedResultSetSize(String format) throws ScapaJapiException
	{
		return jniDatabaseQueryResultGetFormattedSize(format);
	}
	private native int jniDatabaseQueryResultGetFormattedSize(String format);

	public int refresh() throws ScapaJapiException
	{
		return jniDatabaseQueryResultRefresh();
	}
	private native int jniDatabaseQueryResultRefresh() throws ScapaJapiException;

	public int destroy() throws ScapaJapiException
	{
		return jniDatabaseQueryResultDestroy();
	}
	private native int jniDatabaseQueryResultDestroy() throws ScapaJapiException;
}
