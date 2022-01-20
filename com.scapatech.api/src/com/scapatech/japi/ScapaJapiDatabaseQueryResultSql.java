package com.scapatech.japi;

public class ScapaJapiDatabaseQueryResultSql extends ScapaJapiDatabaseQueryResult
{
	String sql;
	boolean update;

	public ScapaJapiDatabaseQueryResultSql(ScapaJapiDatabaseConnection connection, String sql, boolean update)
	{
		super(connection);
		this.sql = sql;
		this.update = update;
	}
	
	protected int create() throws ScapaJapiException
	{
		return jniDatabaseQuery();
	}
	private native int jniDatabaseQuery() throws ScapaJapiException;
	
	/*
	protected final int createUpdate() throws ScapaJapiException
	{
		return jniDatabaseUpdateQuery();
	}
	private native int jniDatabaseUpdateQuery() throws ScapaJapiException;
	*/
	
	public String getQuery()
	{
		return sql;
	}
	
	public int isUpdate()
	{
		return update ? 1 : 0; 
	}
}
