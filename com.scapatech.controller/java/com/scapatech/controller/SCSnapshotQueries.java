package com.scapatech.controller;

import java.io.IOException;
import java.util.Hashtable;

import com.scapatech.controller.dataservice.stppdb.StppdbQuery;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbSamplesReport;
import com.scapatech.controller.dataservice.stppdb.reports.StppdbTimingsReport;
import com.scapatech.utils.logger.Logger;

public class SCSnapshotQueries
{
	SCController controller;
	int snapshotConnectionId;
	
	Hashtable<Integer, StppdbQuery> queries;
	
	public SCSnapshotQueries(SCController controller)
	{
		this.controller = controller;
		
		queries = new Hashtable<Integer, StppdbQuery>();
	}

	public boolean processRequest(String callingMethodDesc, SCConnection conn, short request) throws IOException, SCException
	{
		boolean handled = false;
		
		if ((handled = !(request < SCProtocol.SNP_QUERY__CREATE || request > SCProtocol.SNP_PERIODIC_SAMPLES_REPORT__CREATE)))
		{
			String methodDesc = callingMethodDesc + "::" + getClass().getSimpleName();
			
			switch (request)
			{
				case SCProtocol.SNP_QUERY__CREATE:
					SCController.returnInt(conn.out, createQuery(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), true));
					break;
				
				case SCProtocol.SNP_QUERY__DESTROY:
					destroyQuery(methodDesc, conn, conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.SNP_QUERY__REFRESH:
					refreshQuery(methodDesc, conn.in.readInt());
					SCController.writeSuccess(conn.out);
					break;

				case SCProtocol.SNP_QUERY__GET_ROW_COUNT:
					SCController.returnInt(conn.out, getRowCount(methodDesc, conn.in.readInt()));
					break;
				
				case SCProtocol.SNP_QUERY__GET_COLUMN_COUNT:
					SCController.returnInt(conn.out, getColumnCount(methodDesc, conn.in.readInt()));
					break;
				
				case SCProtocol.SNP_QUERY__GET_COLUMN_NAME:
					SCController.returnString(conn.out, getColumnName(methodDesc, conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP_QUERY__GET_CELL_AS_STRING:
					SCController.returnString(conn.out, getCellAsString(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), 0, null));
					break;
				
				case SCProtocol.SNP_QUERY__GET_CELL_AS_INT:
					SCController.returnInt(conn.out, getCellAsInt(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
				
				case SCProtocol.SNP_QUERY__GET_CELL_AS_FLOAT:
					SCController.returnFloat(conn.out, getCellAsFloat(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
				
				case SCProtocol.SNP_QUERY__GET_CELL_AS_STRING_WITH_DEFAULT:
					SCController.returnString(conn.out, getCellAsString(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.SNP_QUERY__GET_CELL_AS_INT_WITH_DEFAULT:
					SCController.returnInt(conn.out, getCellAsIntWithDefault(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
				
				case SCProtocol.SNP_QUERY__GET_CELL_AS_FLOAT_WITH_DEFAULT:
					SCController.returnFloat(conn.out, getCellAsFloatWithDefault(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), SCController.receiveFloat(conn.in)));
					break;
					
				case SCProtocol.SNP_QUERY__GET_SERIALISED_RESULTSET:
					SCController.returnString(conn.out, getResultSet(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP_QUERY__GET_SERIALISED_RESULTSET_SIZE:
					SCController.returnInt(conn.out, getResultSetSize(methodDesc, conn.in.readInt()));
					break;
				
				case SCProtocol.SNP_UPDATE:
					doUpdate(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SNP_QUERY__GET_JSON_RESULTSET_SIZE:
					SCController.returnInt(conn.out, getJSONResultSetSize(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP_QUERY__GET_JSON_RESULTSET:
					SCController.returnString(conn.out, getJSONResultSet(methodDesc, conn.in.readInt()));
					break;

				case SCProtocol.SNP_QUERY__GET_JSON_GRID_RESULTSET_SIZE:
					SCController.returnInt(conn.out, getJSONGridResultSetSize(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;
					
				case SCProtocol.SNP_QUERY__GET_JSON_GRID_RESULTSET:
					SCController.returnString(conn.out, getJSONGridResultSet(methodDesc, conn.in.readInt(), conn.in.readInt(), conn.in.readInt(), conn.in.readInt()));
					break;

				case SCProtocol.SNP_QUERY__GET_SQL_SIZE:
					SCController.returnInt(conn.out, getSqlSize(methodDesc, conn.in.readInt()));
					break;
					
				case SCProtocol.SNP_QUERY__GET_SQL:
					SCController.returnString(conn.out, getSql(methodDesc, conn.in.readInt()));
					break;

				case SCProtocol.SNP_QUERY__GET_FORMATTED_RESULTSET_SIZE:
					SCController.returnInt(conn.out, getFormattedResultSetSize(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in)));
					break;

				case SCProtocol.SNP_QUERY__GET_FORMATTED_RESULTSET:
					SCController.returnString(conn.out, getFormattedResultSet(methodDesc, conn.in.readInt(), SCController.receiveString(conn.in)));
					break;
					
				case SCProtocol.SNP_QUERY__CREATE_UPDATING:
					SCController.returnInt(conn.out, createQuery(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), false));
					break;

				case SCProtocol.SNP_QUERY__GET_UPDATE_COUNT:
					SCController.returnInt(conn.out, getUpdateCount(methodDesc, conn.in.readInt()));
					break;

				case SCProtocol.SNP_SEGMENTED_TIMINGS_REPORT__CREATE:
					SCController.returnInt(conn.out, createSegmentedTimingsReportQuery(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt() != 0, conn.in.readInt() != 0));
					break;
					
				case SCProtocol.SNP_PERIODIC_TIMINGS_REPORT__CREATE:
					SCController.returnInt(conn.out, createPeriodicTimingsReportQuery(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt(), SCController.receiveLong(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt() != 0, conn.in.readInt() != 0));
					break;

				case SCProtocol.SNP_SEGMENTED_SAMPLES_REPORT__CREATE:
					SCController.returnInt(conn.out, createSegmentedSamplesReportQuery(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt() != 0, conn.in.readInt() != 0));
					break;
					
				case SCProtocol.SNP_PERIODIC_SAMPLES_REPORT__CREATE:
					SCController.returnInt(conn.out, createPeriodicSamplesReportQuery(methodDesc, conn, SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt(), conn.in.readInt(), SCController.receiveLong(conn.in), SCController.receiveString(conn.in), SCController.receiveString(conn.in), conn.in.readInt() != 0, conn.in.readInt() != 0));
					break;
					
				default:
					handled = false;
			}
		}
	
		return handled;
	}
	
	private StppdbQuery getQuery(int queryId) throws SCException
	{
		StppdbQuery query = queries.get(new Integer(queryId));
		
		if (query == null)
			throw new SCException(SCProtocol.USEAGE_ERR, "QueryId:[" + queryId + "] not found");
		
		return query;
	}
	
	private void connect(String methodDesc, SCConnection conn, String projectName, String snapshotId, boolean readOnly) throws SCException
	{
		if (projectName == null || projectName.trim().equals(""))
			snapshotConnectionId = controller.resultsDatabases.connect(methodDesc, conn, snapshotId, readOnly);	// If projectName is empty then snapshotId should be a full file path
		else
		{
			String [] projectAndTest = projectName.split("\\\\");	// If the project name can be split around a backslash then it's 2 components should be interpreted as project-name and test-id.
			
			if (projectAndTest != null && projectAndTest.length == 2 && (snapshotId == null || snapshotId.trim().equals("")))
				snapshotConnectionId = controller.resultsDatabases.connectTestStppdb(methodDesc, conn, projectAndTest[0], projectAndTest[1], readOnly);
			else
				snapshotConnectionId = controller.resultsDatabases.connect(methodDesc, conn, projectName, snapshotId, readOnly);
		}	
	}

	public synchronized int createQuery(String methodDesc, SCConnection conn, String projectName, String snapshotId, String sqlQuery, boolean readOnly) throws SCException
	{
		methodDesc += ".createQuery('" + projectName + "', '" + snapshotId + "')";
	
		connect(methodDesc, conn, projectName, snapshotId, readOnly);
		
		StppdbQuery query = controller.resultsDatabases.getResultsDatabase(snapshotConnectionId).stppdbQuery(methodDesc, sqlQuery);
		
		int queryId = query.hashCode();
		
		queries.put(new Integer(queryId), query);
		
		controller.getLogger().log(methodDesc, "Snapshot Query created - New QueryId:[" + queryId + "]");
		
		return queryId;
	}
	
	public synchronized void destroyQuery(String methodDesc, SCConnection conn, int queryId) throws SCException
	{
		methodDesc += ".destroyQuery(" + queryId + ")";
		
		getQuery(queryId).close();
		queries.remove(new Integer(queryId));
		controller.resultsDatabases.disconnect(methodDesc, conn, snapshotConnectionId);
		
		controller.getLogger().log(methodDesc, "Snapshot Query:[" + queryId + "] destroyed");
	}
	
	private void refreshQuery(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".refreshQuery(" + queryId + ")";
		
		getQuery(queryId).refresh();
		
		controller.getLogger().log(methodDesc, "Snapshot Query:[" + queryId + "] refreshed");
	}
	
	private int getRowCount(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getRowCount(" + queryId + ")";
		
		int rowCount = getQuery(queryId).getRowCount();
		
		controller.getLogger().log(methodDesc, "Row-Count:[" + rowCount + "]");
		
		return rowCount; 
	}
	
	private int getColumnCount(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getColumnCount(" + queryId + ")";
		
		int colCount = getQuery(queryId).getColumnCount();
		
		controller.getLogger().log(methodDesc, "Column-Count:[" + colCount + "]");
		
		return colCount;
	}
	
	private String getColumnName(String methodDesc, int queryId, int columnIndex) throws SCException
	{
		methodDesc += ".getColumnName(" + queryId + ", Col:" + columnIndex + ")";
		
		try
		{
			String colName = getQuery(queryId).getColumnName(columnIndex);
		
			controller.logString(methodDesc, Logger.INFO, "Column-Name", colName);
			
			return colName;
		}
		catch (IndexOutOfBoundsException e)
		{
			throw new SCException(SCProtocol.BOUNDS_ERR, "Requested column index (" + columnIndex + ") is out-of-bounds. Max column index is " + (getQuery(queryId).getColumnCount() - 1));
		}
	}
	
	private String getCellAsString(String methodDesc, int queryId, int row, int col, int tolerateIndexOutOfBounds, String defaultValue) throws SCException
    {
		methodDesc += ".getCellAsString" + (defaultValue==null?"":"WithDefault") + "(" + queryId + ", Row:" + row + ", Col:" + col + ")";
		
    	StppdbQuery query = getQuery(queryId);
    	
    	String value = null;
    	
    	try
    	{
    		value = query.getCell(row, col);
    		
    		if (value == null)
    			value = defaultValue;
    	}
		catch (IndexOutOfBoundsException ioobe)
		{
			if (tolerateIndexOutOfBounds != 0)
				value = defaultValue;
			else
				throw new SCException(SCProtocol.BOUNDS_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] is out-of-bounds. Query result size is " + query.getRowCount() + " rows, " + query.getColumnCount() + " columns (cell indexing is zero-based)");    							
		}
    	
		if (value == null)
			throw new SCException(SCProtocol.NULL_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] has NULL value");
		
		controller.logString(methodDesc, Logger.INFO, "Cell-Value", value);
		
		return value;
    }

	private int getCellAsInt(String methodDesc, int queryId, int row, int col) throws SCException
	{
		String strval = getCellAsString(methodDesc + ".getCellAsInt", queryId, row, col, 0, null);
		
		try
		{
			return Integer.parseInt(strval);
		}
		catch (NumberFormatException e)
		{
			throw new SCException(SCProtocol.TYPE_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] has non-integer Value:[" + strval + "]");
		}
	}
	
	private float getCellAsFloat(String methodDesc, int queryId, int row, int col) throws SCException
	{
		String strval = getCellAsString(methodDesc + ".getCellAsFloat", queryId, row, col, 0, null);
		
		try
		{
			return Float.parseFloat(strval);
		}
		catch (NumberFormatException e)
		{
			throw new SCException(SCProtocol.TYPE_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] has non-float Value:[" + strval + "]");
		}
	}
	
	private int getCellAsIntWithDefault(String methodDesc, int queryId, int row, int col, int defaultValue) throws SCException
	{
		String strval = getCellAsString(methodDesc + ".getCellAsIntWithDefault", queryId, row, col, 0, "" + defaultValue);
		
		try
		{
			return Integer.parseInt(strval);
		}
		catch (NumberFormatException e)
		{
			throw new SCException(SCProtocol.TYPE_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] has non-integer Value:[" + strval + "]");
		}
	}
	
	private float getCellAsFloatWithDefault(String methodDesc, int queryId, int row, int col, float defaultValue) throws SCException
	{
		String strval = getCellAsString(methodDesc + ".getCellAsFloatWithDefault", queryId, row, col, 0, "" + defaultValue);
		
		try
		{
			return Float.parseFloat(strval);
		}
		catch (NumberFormatException e)
		{
			throw new SCException(SCProtocol.TYPE_ERR, "Requested query result Cell:[row:" + row + ", col:" + col + "] has non-float Value:[" + strval + "]");
		}
	}
	
	private String getResultSet(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getResultSet(" + queryId + ")";
		
		String resultSet = getQuery(queryId).getSerialisedResultSet();
		
		controller.getLogger().log(methodDesc, "Fetched serialised ResultSet");
		
		return resultSet;
	}
	
	private int getResultSetSize(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getResultSetSize(" + queryId + ")";
		
		int size = getQuery(queryId).getSerialisedResultSetSize();
		
		controller.getLogger().log(methodDesc, "ResultSet-Size:[" + size + "]");
		
		return size; 
	}
	
	private String getJSONResultSet(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getJSONResultSet(" + queryId + ")";
		
		String resultSet = getQuery(queryId).getJSONResultSet();
		
		controller.getLogger().log(methodDesc, "Fetched JSON ResultSet");
		
		return resultSet;
	}
	
	private int getJSONResultSetSize(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getJSONResultSetSize(" + queryId + ")";
		
		int size = getQuery(queryId).getJSONResultSetSize();
		
		controller.getLogger().log(methodDesc, "JSON ResultSet-Size:[" + size + "]");
		
		return size; 
	}
	
	private String getJSONGridResultSet(String methodDesc, int queryId, int includeTitles, int includeTypes, int includeData) throws SCException
	{
		methodDesc += ".getJSONGridResultSet(" + queryId + ")";
		
		String resultSet = getQuery(queryId).getJSONGridResultSet(includeTitles != 0, includeTypes != 0, includeData != 0);
		
		controller.getLogger().log(methodDesc, "Fetched JSON Grid ResultSet");
		
		return resultSet;
	}
	
	private int getJSONGridResultSetSize(String methodDesc, int queryId, int includeTitles, int includeTypes, int includeData) throws SCException
	{
		methodDesc += ".getJSONGridResultSetSize(" + queryId + ")";
		
		int size = getQuery(queryId).getJSONGridResultSetSize(includeTitles != 0, includeTypes != 0, includeData != 0);
		
		controller.getLogger().log(methodDesc, "JSON Grid ResultSet-Size:[" + size + "]");
		
		return size; 
	}
	
	private String getFormattedResultSet(String methodDesc, int queryId, String format) throws SCException
	{
		methodDesc += ".getFormattedResultSet(" + queryId + ", '" + format + "')";
		
		String resultSet = getQuery(queryId).getFormattedResultSet(format);
		
		controller.getLogger().log(methodDesc, "Fetched formatted ResultSet");
		
		return resultSet;
	}
	
	private int getFormattedResultSetSize(String methodDesc, int queryId, String format) throws SCException
	{
		methodDesc += ".getFormattedResultSetSize(" + queryId + ", '" + format + "')";
		
		int size = getQuery(queryId).getFormattedResultSetSize(format);
		
		controller.getLogger().log(methodDesc, "Formatted-ResultSet-Size:[" + size + "]");
		
		return size; 
	}


	private String getSql(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getSQL(" + queryId + ")";
		
		String sql = getQuery(queryId).getSql();
		
		controller.getLogger().log(methodDesc, "Fetched SQL");
		
		return sql;
	}
	
	private int getSqlSize(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getSQLSize(" + queryId + ")";
		
		int size = getQuery(queryId).getSqlSize();
		
		controller.getLogger().log(methodDesc, "SQL-Size:[" + size + "]");
		
		return size; 
	}

	public synchronized int createSegmentedTimingsReportQuery(String methodDesc, SCConnection conn, String projectName, String snapshotId, String runId, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		methodDesc += ".createReportQuery('" + projectName + "', '" + snapshotId + "')";
		
		connect(methodDesc, conn, projectName, snapshotId, true);

		StppdbTimingsReport report = controller.resultsDatabases.getResultsDatabase(snapshotConnectionId).stppdbSegmentedTimingsReport(methodDesc, runId, metrics, sectionsFilter, componentsFilter, timersFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		int queryId = report.hashCode();
		
		queries.put(new Integer(queryId), report);
		
		controller.getLogger().log(methodDesc, "Snapshot Report-Query created - New QueryId:[" + queryId + "]");
		
		return queryId;
	}
	
	public synchronized int createPeriodicTimingsReportQuery(String methodDesc, SCConnection conn, String projectName, String snapshotId, String runId, String metrics, String sectionsFilter, String componentsFilter, String timersFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		methodDesc += ".createPeriodicTimingsReportQuery('" + projectName + "', '" + snapshotId + "')";
		
		connect(methodDesc, conn, projectName, snapshotId, true);
		
		StppdbTimingsReport report = controller.resultsDatabases.getResultsDatabase(snapshotConnectionId).stppdbPeriodicTimingsReport(methodDesc, runId, metrics, sectionsFilter, componentsFilter, timersFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		int queryId = report.hashCode();
		
		queries.put(new Integer(queryId), report);
		
		controller.getLogger().log(methodDesc, "Snapshot Periodic-Timings-Report-Query created - New QueryId:[" + queryId + "]");
		
		return queryId;
	}
	
	public synchronized int createPeriodicSamplesReportQuery(String methodDesc, SCConnection conn, String projectName, String snapshotId, String runId, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, int periodSize, int periodCount, long periodMaxTime, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		methodDesc += ".createPeriodicSamplesReportQuery('" + projectName + "', '" + snapshotId + "')";
		
		connect(methodDesc, conn, projectName, snapshotId, true);
		
		StppdbSamplesReport report = controller.resultsDatabases.getResultsDatabase(snapshotConnectionId).stppdbPeriodicSamplesReport(methodDesc, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, periodSize, periodCount, periodMaxTime, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		int queryId = report.hashCode();
		
		queries.put(new Integer(queryId), report);
		
		controller.getLogger().log(methodDesc, "Snapshot Periodic-Samples-Report-Query created - New QueryId:[" + queryId + "]");
		
		return queryId;
	}
	
	public synchronized int createSegmentedSamplesReportQuery(String methodDesc, SCConnection conn, String projectName, String snapshotId, String runId, String sampledMetricsFilter, String sectionsFilter, String componentsFilter, String segmentsFilter, String agentsFilter, String iterationsFilter, boolean showEmptyTimers, boolean showNames) throws SCException
	{
		methodDesc += ".createSegmentedSamplesReportQuery('" + projectName + "', '" + snapshotId + "')";
		
		connect(methodDesc, conn, projectName, snapshotId, true);
		
		StppdbSamplesReport report = controller.resultsDatabases.getResultsDatabase(snapshotConnectionId).stppdbSegmentedSamplesReport(methodDesc, runId, sampledMetricsFilter, sectionsFilter, componentsFilter, segmentsFilter, agentsFilter, iterationsFilter, showEmptyTimers, showNames);
		
		int queryId = report.hashCode();
		
		queries.put(new Integer(queryId), report);
		
		controller.getLogger().log(methodDesc, "Snapshot Segmented-Samples-Report-Query created - New QueryId:[" + queryId + "]");
		
		return queryId;
	}

	private void doUpdate(String methodDesc, SCConnection conn, String projectName, String snapshotId, String sql) throws SCException
	{
		SCException exc = null;
		
		methodDesc += ".doUpdate('" + projectName + "', '" + snapshotId + "')";
		
		connect(methodDesc, conn, projectName, snapshotId, false);
		
		try
		{
			controller.resultsDatabases.getResultsDatabase(snapshotConnectionId).stppdbUpdate(methodDesc, sql);
		}
		catch (SCException e)
		{
			exc = e;
		}
		controller.resultsDatabases.disconnect(methodDesc, conn, snapshotConnectionId);
		
		if (exc == null)
			controller.getLogger().log(methodDesc, "Update complete");
		else
			throw exc;
	}
	
	private int getUpdateCount(String methodDesc, int queryId) throws SCException
	{
		methodDesc += ".getUpateCount(" + queryId + ")";
		
		int updateCount = getQuery(queryId).getUpdateCount();
		
		controller.getLogger().log(methodDesc, "Update-Count:[" + updateCount + "]");
		
		return updateCount; 
	}
}
