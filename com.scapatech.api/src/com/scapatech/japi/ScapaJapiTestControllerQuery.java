package com.scapatech.japi;


public class ScapaJapiTestControllerQuery
{
	int id;
	
	ScapaJapiTestController testController;
	String query = "";
	
	protected ScapaJapiTestControllerQuery(ScapaJapiTestController controller, String query) throws ScapaJapiException
	{
		this.testController = controller;
		
		this.query = query;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniTestControllerQueryCreate();
	}
	private native int jniTestControllerQueryCreate() throws ScapaJapiException;
	
	public int destroy() throws ScapaJapiException
	{
		return jniTestControllerQueryDestroy();
	}
	private native int jniTestControllerQueryDestroy() throws ScapaJapiException;
	
	private int getTestControllerID()
	{
		return testController.getID();
	}
	
	private void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}

	public String getQuery()
	{
		return query != null ? query : "";
	}
	
	public synchronized int getRowCount() throws ScapaJapiException
	{
		return jniTestControllerQueryGetRowCount();
	}
	private native int jniTestControllerQueryGetRowCount() throws ScapaJapiException;
	
	public synchronized int getColumnCount() throws ScapaJapiException
	{
		return jniTestControllerQueryGetColumnCount();
	}
	private native int jniTestControllerQueryGetColumnCount() throws ScapaJapiException;

	public synchronized String getColumnName(int col) throws ScapaJapiException
	{
		return jniTestControllerQueryGetColumnName(col);
	}
	private native String jniTestControllerQueryGetColumnName(int col) throws ScapaJapiException;

	public synchronized int getCellAsInt(int row, int col) throws ScapaJapiException
	{
		return jniTestControllerQueryGetCellAsInt(row, col);
	}
	private native int jniTestControllerQueryGetCellAsInt(int row, int col) throws ScapaJapiException;
	
	public synchronized String getCellAsString(int row, int col) throws ScapaJapiException
	{
		return jniTestControllerQueryGetCellAsString(row, col);
	}
	private native String jniTestControllerQueryGetCellAsString(int row, int col) throws ScapaJapiException;

	public synchronized float getCellAsFloat(int row, int col) throws ScapaJapiException
	{
		return jniTestControllerQueryGetCellAsFloat(row, col);
	}
	private native float jniTestControllerQueryGetCellAsFloat(int row, int col) throws ScapaJapiException;

	public synchronized int getCellAsInt(int row, int col, int defaultValue) throws ScapaJapiException
	{
		return jniTestControllerQueryGetCellAsIntWithDefault(row, col, defaultValue);
	}
	private native int jniTestControllerQueryGetCellAsIntWithDefault(int row, int col, int defaultValue) throws ScapaJapiException;
	
	public synchronized String getCellAsStringWithDefault(int row, int col, String defaultValue) throws ScapaJapiException
	{
		return jniTestControllerQueryGetCellAsStringWithDefault(row, col, defaultValue);
	}
	private native String jniTestControllerQueryGetCellAsStringWithDefault(int row, int col, String defaultValue) throws ScapaJapiException;

	public synchronized float getCellAsFloat(int row, int col, float defaultValue) throws ScapaJapiException
	{
		return jniTestControllerQueryGetCellAsFloatWithDefault(row, col, defaultValue);
	}
	private native float jniTestControllerQueryGetCellAsFloatWithDefault(int row, int col, float defaultValue) throws ScapaJapiException;
	
	public synchronized int getSerialisedResultSetSize() throws ScapaJapiException
	{
		return jniTestControllerQueryGetSerialisedResultSetSize();
	}
	private native int jniTestControllerQueryGetSerialisedResultSetSize() throws ScapaJapiException;

	public synchronized String getSerialisedResultSet() throws ScapaJapiException
	{
		return jniTestControllerQueryGetSerialisedResultSet();
	}
	private native String jniTestControllerQueryGetSerialisedResultSet() throws ScapaJapiException;
	
	public synchronized int getJSONResultSetSize() throws ScapaJapiException
	{
		return jniTestControllerQueryGetJSONResultSetSize();
	}
	private native int jniTestControllerQueryGetJSONResultSetSize() throws ScapaJapiException;

	public synchronized String getJSONResultSet() throws ScapaJapiException
	{
		return jniTestControllerQueryGetJSONResultSet();
	}
	private native String jniTestControllerQueryGetJSONResultSet() throws ScapaJapiException;

	public synchronized int getJSONGridResultSetSize(boolean includeTitles, boolean includeTypes, boolean includeData) throws ScapaJapiException
	{
		return jniTestControllerQueryGetJSONGridResultSetSize(includeTitles, includeTypes, includeData);
	}
	private native int jniTestControllerQueryGetJSONGridResultSetSize(boolean includeTitles, boolean includeTypes, boolean includeData) throws ScapaJapiException;

	public synchronized String getJSONGridResultSet(boolean includeTitles, boolean includeTypes, boolean includeData) throws ScapaJapiException
	{
		return jniTestControllerQueryGetJSONGridResultSet(includeTitles, includeTypes, includeData);
	}
	private native String jniTestControllerQueryGetJSONGridResultSet(boolean includeTitles, boolean includeTypes, boolean includeData) throws ScapaJapiException;
}
