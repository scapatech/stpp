package com.scapatech.japi;

public class ScapaJapiControllerSnapshotQuery
{
	int id;
	
	ScapaJapiController controller;
	
	String project = "";
	String snapshot = "";
	String query = "";
	
	protected ScapaJapiControllerSnapshotQuery(ScapaJapiController controller, String projectName, String snapshotId) throws ScapaJapiException
	{
		this.controller = controller;
		this.project = projectName;
		this.snapshot = snapshotId;
	}
	
	protected ScapaJapiControllerSnapshotQuery(ScapaJapiController controller, String projectName, String snapshotId, String query) throws ScapaJapiException
	{
		this(controller, projectName, snapshotId);
		this.query = query;
	}

	protected int create() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryCreate();
	}
	private native int jniControllerSnapshotQueryCreate() throws ScapaJapiException;
	
	public int destroy() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryDestroy();
	}
	private native int jniControllerSnapshotQueryDestroy() throws ScapaJapiException;
	
	private int getControllerID()
	{
		return controller.getID();
	}
	
	private void setID(int id)
	{
		this.id = id;
	}
	
	public int getID()
	{
		return id;
	}

	public String getProjectName()
	{
		return project != null ? project : "";
	}

	public String getSnapshotId()
	{
		return snapshot != null ? snapshot : "";
	}

	public String getQuery()
	{
		return query != null ? query : "";
	}
	
	public synchronized int getRowCount() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetRowCount();
	}
	private native int jniControllerSnapshotQueryGetRowCount() throws ScapaJapiException;
	
	public synchronized int getColumnCount() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetColumnCount();
	}
	private native int jniControllerSnapshotQueryGetColumnCount() throws ScapaJapiException;

	public synchronized String getColumnName(int col) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetColumnName(col);
	}
	private native String jniControllerSnapshotQueryGetColumnName(int col) throws ScapaJapiException;

	public synchronized int getCellAsInt(int row, int col) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetCellAsInt(row, col);
	}
	private native int jniControllerSnapshotQueryGetCellAsInt(int row, int col) throws ScapaJapiException;
	
	public synchronized String getCellAsString(int row, int col) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetCellAsString(row, col);
	}
	private native String jniControllerSnapshotQueryGetCellAsString(int row, int col) throws ScapaJapiException;

	public synchronized float getCellAsFloat(int row, int col) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetCellAsFloat(row, col);
	}
	private native float jniControllerSnapshotQueryGetCellAsFloat(int row, int col) throws ScapaJapiException;

	public synchronized int getCellAsIntWithDefault(int row, int col, int defaultValue) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetCellAsIntWithDefault(row, col, defaultValue);
	}
	private native int jniControllerSnapshotQueryGetCellAsIntWithDefault(int row, int col, int defaultValue) throws ScapaJapiException;
	
	public synchronized String getCellAsStringWithDefault(int row, int col, String defaultValue) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetCellAsStringWithDefault(row, col, defaultValue);
	}
	private native String jniControllerSnapshotQueryGetCellAsStringWithDefault(int row, int col, String defaultValue) throws ScapaJapiException;

	public synchronized float getCellAsFloatWithDefault(int row, int col, float defaultValue) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetCellAsFloatWithDefault(row, col, defaultValue);
	}
	private native float jniControllerSnapshotQueryGetCellAsFloatWithDefault(int row, int col, float defaultValue) throws ScapaJapiException;
	
	public synchronized int getSerialisedResultSetSize() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetSerialisedResultSetSize();
	}
	private native int jniControllerSnapshotQueryGetSerialisedResultSetSize() throws ScapaJapiException;

	public synchronized String getSerialisedResultSet() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetSerialisedResultSet();
	}
	private native String jniControllerSnapshotQueryGetSerialisedResultSet() throws ScapaJapiException;
	
	public synchronized int getJSONResultSetSize() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetJSONResultSetSize();
	}
	private native int jniControllerSnapshotQueryGetJSONResultSetSize() throws ScapaJapiException;

	public synchronized String getJSONResultSet() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetJSONResultSet();
	}
	private native String jniControllerSnapshotQueryGetJSONResultSet() throws ScapaJapiException;

	public synchronized int getJSONGridResultSetSize(boolean includeTitles, boolean includeTypes, boolean includeData) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetJSONGridResultSetSize(includeTitles, includeTypes, includeData);
	}
	private native int jniControllerSnapshotQueryGetJSONGridResultSetSize(boolean includeTitles, boolean includeTypes, boolean includeData) throws ScapaJapiException;

	public synchronized String getJSONGridResultSet(boolean includeTitles, boolean includeTypes, boolean includeData) throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetJSONGridResultSet(includeTitles, includeTypes, includeData);
	}
	private native String jniControllerSnapshotQueryGetJSONGridResultSet(boolean includeTitles, boolean includeTypes, boolean includeData) throws ScapaJapiException;

	public synchronized int getSQLSize() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetSQLSize();
	}
	private native int jniControllerSnapshotQueryGetSQLSize() throws ScapaJapiException;

	public synchronized String getSQL() throws ScapaJapiException
	{
		return jniControllerSnapshotQueryGetSQL();
	}
	private native String jniControllerSnapshotQueryGetSQL() throws ScapaJapiException;
}
