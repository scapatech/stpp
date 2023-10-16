package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiDatabaseConnection;
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDb;
import com.scapatech.testeditor.widgets.controllers.model.projects.resultsdbs.CtmResultsDbSnapshot;
import com.scapatech.testeditor.widgets.controllers.model.results.CtmStppdb;

public class CtmStppdbRunsModel
{
	// The entire tree-model of all the Runs within in the Snapshot, including their individual runtime statuses,
	// and all their parent-child relationships, are captured within these two Hashtables, which are both
	// refreshed (from the results of a single query) during the scan() method.
	
	Hashtable<String, CtmRunState> cachedRunStates = new Hashtable<String, CtmRunState>();
	Hashtable<String, ArrayList<String>> cachedRunChildren = new Hashtable<String, ArrayList<String>>();
	
	CtmElement element;
	
	public CtmStppdbRunsModel(CtmElement element)
	{
		this.element = element;
	}
	
	public CtmRunState getCachedRunState()
	{
		Enumeration<String> keys = cachedRunStates.keys();
		
		if (keys.hasMoreElements())
			return cachedRunStates.get(keys.nextElement());
		
		return null;
	}
	
	public CtmRunState getCachedRunState(String runGuid)
	{
		return cachedRunStates.get(runGuid);
	}
	
	public ArrayList<String> getCachedChildRuns(String runGuid)
	{
		ArrayList<String> kids = cachedRunChildren.get(runGuid);
		return kids == null ? new ArrayList<String>() : kids;
	}
	
	private ScapaJapiDatabaseConnection getDatabase(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		if (element instanceof CtmResultsDbSnapshot)
			return ((CtmResultsDbSnapshot)element).getDatabase(cntrlr);
		else if (element instanceof CtmResultsDb)
			return ((CtmResultsDb)element).getDatabase(cntrlr);
		else if (element instanceof CtmStppdb)
			return cntrlr.stppdbFileDatabaseConnect(((CtmStppdb)element).getStppdbFilePath(cntrlr));
		else
			throw new ScapaJapiException(ScapaJapiException.ERRTYPE_INTERNAL, "Unexpected Run sub-class: " + element.getClass().getName());
	}

	/*
	 * We take a snapshot of the Runs table here essentially, and cache it in our two Hashtables, for use by all the descendant CtmRun elements.
	 * 
	 * This is because, when scanning for changes, its more efficient and scalable to do one big(gish) query at the Snapshot level, rather
	 * than lots of little ones at the individual Runs levels.  
	 */
	public void cacheRunStates(String methodDesc, ScapaJapiController cntrlr) throws ScapaJapiException
	{
		methodDesc += ".cacheRunStates()";

		cachedRunStates.clear();
		cachedRunChildren.clear();
		
		ScapaJapiDatabaseQueryResult dqr = null;
		StppdbResultSet rs = null;
		
		StringBuffer buf = new StringBuffer();
		boolean perSnapshot = element instanceof CtmResultsDbSnapshot || element instanceof CtmResultsDb;
		
		if (perSnapshot)
		{
			buf.append("WITH RECURSIVE\n");
		    buf.append("\tSnapshotRuns(RunId)\n");
		    buf.append("\tAS\n");
		    buf.append("\t(\n");
		    buf.append("\t\tSELECT RunId FROM Runs WHERE ParentRunId IS NULL AND SnapshotId ");
		    if (element instanceof CtmResultsDbSnapshot)
		    	buf.append("= '" + ((CtmResultsDbSnapshot)element).getName() + "'\n");
		    else
		    	buf.append("IS NULL\n");
		    buf.append("\t\tUNION\n");
		    buf.append("\t\tSELECT Runs.RunId FROM Runs, SnapshotRuns WHERE SnapshotRuns.RunId = Runs.ParentRunId\n");
		    buf.append("\t)\n");
		}
	    buf.append("SELECT\n");
		buf.append("\tRuns.RunGuid,\n");
		buf.append("\tRuns.Name,\n");
		buf.append("\tParents.RunGuid AS Parent,\n");
		buf.append("\tRuns.StartTime,\n");
		buf.append("\tRuns.LastUpdateTime,\n");
		buf.append("\tRuns.InitialisationStartTime,\n");
		buf.append("\tRuns.InitialisationFinishTime,\n");
		buf.append("\tRuns.StopTime,\n");
		buf.append("\tRuns.AbortTime,\n");
		buf.append("\tRuns.FinalisationStartTime,\n");
		buf.append("\tRuns.FinalisationFinishTime,\n");
		buf.append("\tRuns.TestControllerPort,\n");
		buf.append("\tRuns.AbortTime IS NOT NULL OR (Segments.RunCount IS NOT NULL AND Segments.RunCount > 0) OR (Segments.FailCount IS NOT NULL AND Segments.FailCount > 0) AS DataComplete\n");	// Test data is considered complete (meaning all data has been written to the database) if the RunCount has been set for the 'Test Finalisation' segment (or if the Test run has been aborted).
	    buf.append("FROM\n");
	    buf.append("\tRuns\n");
	    buf.append("\tLEFT JOIN Runs AS Parents ON Runs.ParentRunId=Parents.RunId\n");
	    buf.append("\tLEFT JOIN Segments ON Runs.RunId=Segments.RunId AND Segments.SegmentTypeId=(SELECT SegmentTypeId FROM SegmentTypesLookup WHERE Description='Test Finalisation')\n");
	    if (perSnapshot)
	    {
	    	buf.append("WHERE\n");
	    	buf.append("\tRuns.RunId IN SnapshotRuns\n");
	    }
	    buf.append("ORDER BY\n");
	    buf.append("\tRuns.StartTime");

		try
		{
			dqr = getDatabase(cntrlr).query(buf.toString(), false);
			rs = new StppdbResultSet(dqr.getFormattedResultSet("scapa"));
		}
		catch (ScapaJapiException e)
		{
			TestEditorPlugin.logError(methodDesc, "Unexpected " + e.getClass().getSimpleName() + " while performing main Runs query.", e);
		}
		
		CtmRun.destroyQueryResult(methodDesc, dqr);
		
		if (rs != null)
		{
			try
			{
				CtmRunState newRunState;
				long startTime;
				long tmp;
				ArrayList<String> siblings;
				int rowCount = rs.getRowCount();
				
				for (int i=0; i<rowCount; i++)
				{
					newRunState = new CtmRunState();
					
					newRunState.runGuid = rs.getCellAsString(i, 0);
					newRunState.name = rs.getCellAsStringWithDefault(i, 1, "");
					newRunState.parentRunGuid = rs.getCellAsStringWithDefault(i, 2, "");
					newRunState.times[CtmRunState.START_TIME] = startTime = rs.getCellAsLongWithDefault(i, 3, 0L);
					newRunState.times[CtmRunState.LAST_UPDATE_TIME] = rs.getCellAsLongWithDefault(i, 4, 0L);
					newRunState.times[CtmRunState.INI_START_TIME] = (tmp = rs.getCellAsLongWithDefault(i, 5, 0L)) + (tmp > 0 ? startTime : 0L);
					newRunState.times[CtmRunState.INI_FINISH_TIME] = (tmp = rs.getCellAsLongWithDefault(i, 6, 0L)) + (tmp > 0 ? startTime : 0L);
					newRunState.times[CtmRunState.STOP_TIME] = (tmp = rs.getCellAsLongWithDefault(i, 7, 0L)) + (tmp > 0 ? startTime : 0L);
					newRunState.times[CtmRunState.ABORT_TIME] = (tmp = rs.getCellAsLongWithDefault(i, 8, 0L)) + (tmp > 0 ? startTime : 0L);
					newRunState.times[CtmRunState.FIN_START_TIME] = (tmp = rs.getCellAsLongWithDefault(i, 9, 0L)) + (tmp > 0 ? startTime : 0L);
					newRunState.times[CtmRunState.FIN_FINISH_TIME] = (tmp = rs.getCellAsLongWithDefault(i, 10, 0L)) + (tmp > 0 ? startTime : 0L);
					newRunState.testControllerPort = rs.getCellAsIntWithDefault(i, 11, 0);
					newRunState.dataComplete = rs.getCellAsIntWithDefault(i, 12, 0) != 0;
					
					cachedRunStates.put(newRunState.runGuid, newRunState);
					
					siblings = cachedRunChildren.get(newRunState.parentRunGuid);
					
					if (siblings == null)
						cachedRunChildren.put(newRunState.parentRunGuid, siblings = new ArrayList<String>());
					
					siblings.add(newRunState.runGuid);
				}
			}
			catch (Exception e)
			{
				TestEditorPlugin.logError(methodDesc, "Unexpected " + e.getClass().getSimpleName() + " while processing results of main Runs query.", e);
			}
		}
	}
}
