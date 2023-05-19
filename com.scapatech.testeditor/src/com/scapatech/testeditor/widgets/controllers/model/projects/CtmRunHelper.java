package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiException;

/**
 * Retrieves and caches various data (names, etc) about a CtmRun
 */
public class CtmRunHelper
{
	static final int SECTION		= 0;
	static final int SEGMENT		= 1;
	static final int TIMER			= 2;
	static final int COMPONENT		= 3;
	static final int SECTION_TYPE	= 4;
	static final int SEGMENT_TYPE	= 5;
	static final int METRIC			= 6;
	static final int HOST			= 7;
	
	static final int SEG_TYPE			= 0;
	static final int SEG_COMPONENT		= 1;
	static final int SEG_START_TIME		= 2;
	static final int SEG_FINISH_TIME	= 3;
	static final int SEG_RUN_COUNT		= 4;
	static final int SEG_FAIL_COUNT		= 5;
	static final int SEG_PRIORITY		= 6;

	CtmRun run;
	
	@SuppressWarnings("unchecked")
	Hashtable<Integer, String>[] names = (Hashtable<Integer, String>[])new Hashtable<?, ?>[8];	// An array of Hashtables, each of which holds a map of ids (Integers) to names (Strings).
	
	Hashtable<Integer, SegmentData> segments;

	int [] sectionIdsCache = null;
	int [] sectionTypeIdsCache = null;
	int [] componentIdsCache = null;
	
	Hashtable<Integer, SystemMetricData> systemMetrics;
	
	Hashtable<Integer, TimerData> timers;
	
	Hashtable<Integer, Integer> scripts;	// Maps ids of Sections of type Script to the id of their parent root Section (Initialisation, Main Loop, or Finalisation). 
	
	boolean sectionsTableNeedsChecked = true;
	boolean sectionsTableUpgraded = false; 
	
	public CtmRunHelper(CtmRun run)
	{
		this.run = run;
		
		for (int i=0; i<names.length; i++)
			names[i] = new Hashtable<Integer, String>();
		
		segments = new Hashtable<Integer, SegmentData>();
		systemMetrics = new Hashtable<Integer, SystemMetricData>();
		
		timers = new Hashtable<Integer, TimerData>();
		
		scripts = new Hashtable<Integer, Integer>();
	}
	
	public String getSectionName(int id)
	{
		return getPresentationName(SECTION, id);
	}
	
	public String getSectionTypeName(int id)
	{
		return getPresentationName(SECTION_TYPE, id);
	}
	
	public String getSegmentName(int id)
	{
		return getPresentationName(SEGMENT, id);
	}

	public String getTimerName(int id)
	{
		return getPresentationName(TIMER, id);
	}
	
	public String getMetricName(int id)
	{
		return getPresentationName(METRIC, id);
	}

	public String getComponentName(int id)
	{
		return getPresentationName(COMPONENT, id);
	}
	
	public String getHostName(int id)
	{
		return getPresentationName(HOST, id);
	}
	
	public int getSectionTypeId(int id)
	{
		int index = getSectionIndex(id);
		
		if (index == -1)
		{
			sectionIdsCache = null;
			index = getSectionIndex(id);
		}
		
		if (index >= 0)
		{
			int [] sectionTypeIds = getSectionTypeIds();
			
			if (index >= sectionTypeIds.length)
			{
				sectionTypeIdsCache = null;
				sectionTypeIds = getSectionTypeIds();
			}
			
			if (index < sectionTypeIds.length)
				return sectionTypeIds[index];
		}
			/*
			try
			{
				return getSectionTypeIds()[index];
			}
			catch (IndexOutOfBoundsException e)
			{
				sectionTypeIdsCache = null;
				e.printStackTrace();
			}
			*/
			
		/*	
		int [] sectionIds = getSectionIds();
		
		for (int i=0; i<sectionIds.length; i++)
			if (id == sectionIds[i])
				try
				{
					return getSectionTypeIds()[i];
				}
				catch (IndexOutOfBoundsException e)
				{
					e.printStackTrace();
				}
		*/
		
		return 0;
	}
	
	private int getSectionIndex(int sectionId)
	{
		int index = -1;
		int [] sectionIds = getSectionIds();
		
		for (int i=0; i<sectionIds.length; i++)
			if (sectionId == sectionIds[i])
				index = i;

		return index;
	}
	
	public boolean namedScriptsSupported()
	{
		String methodDesc = getClass().getSimpleName() + ".namedScriptsSupported";
		
		if (!sectionsTableUpgraded)
			if (sectionsTableNeedsChecked)
				try
				{
					run.stppdbQuery(methodDesc, null, "SELECT ParentSectionId, Name FROM Sections LIMIT 1").close();
					sectionsTableUpgraded = true;
				}
				catch (ScapaJapiException e){}
			
		return sectionsTableUpgraded;
	}
	
	public int getScriptParent(int scriptId)
	{
		Integer script = new Integer(scriptId);
		Integer parent = scripts.get(script);
		
		if (parent == null && namedScriptsSupported())
		{
			refreshScripts();
			parent = scripts.get(script);
		}
		
		return parent == null ? 0 : parent.intValue();
	}
	
	public int getScriptsCount()
	{
		return scripts.size();
	}
	
	private void refreshScripts()
	{
		try
		{
			String methodDesc = getClass().getSimpleName() + ".refreshScripts";
			
			StppdbResultSet rs = run.stppdbQuery(methodDesc, null, getScriptsSql());
			
			scripts.clear();
			
			int count = rs.getRowCount();
			
			for (int i=0; i<count; i++)
				scripts.put(new Integer(rs.getCellAsInt(i, 0)), new Integer(rs.getCellAsInt(i, 1)));
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	private String getScriptsSql()
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n");
		sql.append("\tSectionId,\n");
		sql.append("\tParentSectionId\n");
		sql.append("FROM\n");
		sql.append("\tSections\n");
		sql.append("\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRunGuid=" + run.getRunId() + "\n");
		sql.append("\tAND SectionTypesLookup.Name='Script'");
		
		return sql.toString();
	}

	public String getSegmentTypeName(int id)
	{
		return getPresentationName(SEGMENT_TYPE, id);
	}
	
	private String getPresentationName(int type, int id)
	{
		String name = names[type].get(new Integer(id));
		
		if (name == null)
		{
			try
			{
				refreshNames(type);
				name = names[type].get(new Integer(id));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		return name == null ? "" + id : name;
	}
	
	private void refreshNames(int type) throws ScapaJapiException
	{
		//ScapaJapiControllerSnapshotQuery q = run.getScapaJapiController().createSnapshotQuery(run.getCtmProject().getName(), run.getCtmSnapshot().getName(), getNamesSql(type));
		//StppdbResultSet rs = new StppdbResultSet(q.getSerialisedResultSet());
		//q.destroy();
		String methodDesc = getClass().getSimpleName() + ".refreshNames(" + type + ")";
		
		StppdbResultSet rs = run.stppdbQuery(methodDesc, null, getNamesSql(type));
		
		names[type].clear();

		if (type == SECTION || type == SECTION_TYPE)
			sectionsTableNeedsChecked = !sectionsTableUpgraded; 
		
		try
		{
			int count = rs.getRowCount();
			
			for (int i=0; i<count; i++)
				names[type].put(new Integer(rs.getCellAsInt(i, 0)), rs.getCell(i, 1));
		}
		catch (SCException e)
		{
			throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Unexpected error accessing " + rs.getClass().getSimpleName(), e);
		}
	}

	private String getNamesSql(int type)
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n");

		switch (type)
		{
		case SECTION:

			sql.append("\tSectionId,\n");
			if (namedScriptsSupported())
				sql.append("\tSections.Name\n");
			else
				sql.append("\tSectionTypesLookup.Name\n");
			break;
		case SEGMENT:
			sql.append("\tSegmentId,\n");
			sql.append("\tSegments.Description\n");
			break;
		case TIMER:
			sql.append("\tTimerId,\n");
			sql.append("\tTimers.Name\n");
			break;
		case COMPONENT:
			sql.append("\tComponentId,\n");
			sql.append("\tComponents.Name\n");
			break;
		case SECTION_TYPE:
			sql.append("\tSectionTypeId,\n");
			sql.append("\tSectionTypesLookup.Name\n");
			break;
		case SEGMENT_TYPE:
			sql.append("\tSegmentTypeId,\n");
			sql.append("\tSegmentTypesLookup.Description\n");
			break;
		case METRIC:
			sql.append("DISTINCT\n");
			sql.append("\tMetricId,\n");
			sql.append("\tMetricsLookup.Name\n");
			break;
		case HOST:
			sql.append("\tHostId,\n");
			sql.append("\tHostsLookup.Name\n");
			break;
		}
		
		sql.append("FROM\n");
		
		switch (type)
		{
			case SECTION:
				sql.append("\tSections\n");
				if (!namedScriptsSupported())
					sql.append("\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
				sql.append("\tJOIN Components USING (ComponentId)\n");
				break;
			case SEGMENT:
				sql.append("\tSegments\n");
				break;
			case TIMER:
				sql.append("\tTimers\n");
				sql.append("\tJOIN Sections USING (SectionId)\n");
				sql.append("\tJOIN Components USING (ComponentId)\n");
				break;
			case COMPONENT:
				sql.append("\tComponents\n");
				break;
			case SECTION_TYPE:
				sql.append("\tSectionTypesLookup\n");
				break;
			case SEGMENT_TYPE:
				sql.append("\tSegmentTypesLookup\n");
				break;
			case METRIC:
				sql.append("\tMetricsLookup\n");
				sql.append("\tJOIN Samples USING (MetricId)\n");
				sql.append("\tJOIN Sections USING (SectionId)\n");
				sql.append("\tJOIN Components USING (ComponentId)\n");
				break;
			case HOST:
				sql.append("\tHostsLookup\n");
				break;
		}
		
		if (!(type == SECTION_TYPE || type == SEGMENT_TYPE || type == HOST))
		{
			sql.append("\tJOIN Runs USING (RunId)\n");
			sql.append("WHERE\n");
			sql.append("\tRunGuid=" + run.getRunId());
		}
		
		return sql.toString();
	}
	
	public int [] getSectionIds()
	{
		return sectionIdsCache == null ? sectionIdsCache = getIds(SECTION) : sectionIdsCache;
	}
	
	public int [] getSectionTypeIds()
	{
		return sectionTypeIdsCache == null ? sectionTypeIdsCache = getIds(SECTION_TYPE) : sectionTypeIdsCache;
	}

	public int [] getSegmentIds()
	{
		return getIds(SEGMENT);
	}
	
	public int [] getTimerIds()
	{
		return getIds(TIMER);
	}
	
	public int [] getComponentIds()
	{
		return componentIdsCache == null ? componentIdsCache = getIds(COMPONENT) : componentIdsCache;
	}

	public int [] getSementTypeIds()
	{
		return getIds(SEGMENT_TYPE);
	}

	public int [] getMetricIds()
	{
		return getIds(METRIC);
	}
	
	public int [] getHostIds()
	{
		return getIds(HOST);
	}

	private int [] getIds(int type)
	{
		String methodDesc = getClass().getSimpleName() + ".getIds(" + type + ")";
		
		int [] ids = new int[0];
		
		if (type == SECTION || type == SECTION_TYPE)
			sectionsTableNeedsChecked = !sectionsTableUpgraded; 
		
		try
		{
			StppdbResultSet rs = run.stppdbQuery(methodDesc, null, getIdsSql(type));
			
			ids = new int[rs.getRowCount()];
			
			for (int i=0; i<ids.length; i++)
				ids[i] = rs.getCellAsInt(i, 0);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return ids;
	}

	private String getIdsSql(int type)
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n");

		switch (type)
		{
		case SECTION:
			sql.append("\tSectionId\n");
			break;
		case SEGMENT:
			sql.append("\tSegmentId\n");
			break;
		case TIMER:
			sql.append("\tTimerId\n");
			break;
		case COMPONENT:
			sql.append("\tComponentId\n");
			break;
		case SECTION_TYPE:
			sql.append("\tSectionTypeId\n");
			break;
		case SEGMENT_TYPE:
			sql.append("\tSegmentTypeId\n");
			break;
		case METRIC:
			sql.append("\tMetricId\n");
			break;
		case HOST:
			sql.append("\tHostId\n");
			break;

		}
		
		sql.append("FROM\n");
		
		switch (type)
		{
		case SECTION:
		case SECTION_TYPE:
			sql.append("\tSections\n");
			sql.append("\tJOIN Components USING (ComponentId)\n");
			break;
		case SEGMENT:
			sql.append("\tSegments\n");
			break;
		case TIMER:
			sql.append("\tTimers\n");
			sql.append("\tJOIN Sections USING (SectionId)\n");
			sql.append("\tJOIN Components USING (ComponentId)\n");
			break;
		case COMPONENT:
			sql.append("\tComponents\n");
			break;
		//case SECTION_TYPE:
		//	sql.append("\tSectionTypesLookup\n");
		//	break;
		case SEGMENT_TYPE:
			sql.append("\tSegmentTypesLookup\n");
			break;
		case METRIC:
			sql.append("\tMetricsLookup\n");
			break;
		case HOST:
			sql.append("\tComponents\n");
			break;
		}
		
		if (!(type == SEGMENT_TYPE || type == METRIC || type == HOST))
		{
			sql.append("\tJOIN Runs USING (RunId)\n");
			sql.append("WHERE\n");
			sql.append("\tRunGuid=" + run.getRunId());
		}
		
		return sql.toString();
	}
	
	public int getSegmentStartTime(int id)
	{
		return getSegmentData(SEG_START_TIME, id);
	}
	
	public void setSegmentStartTime(int id, int startTime)
	{
		setSegmentData(SEG_START_TIME, id, startTime);
	}
	
	public int getSegmentFinishTime(int id)
	{
		return getSegmentData(SEG_FINISH_TIME, id);
	}
	
	public void setSegmentFinishTime(int id, int finishTime)
	{
		setSegmentData(SEG_FINISH_TIME, id, finishTime);
	}

	public int getSegmentComponent(int id)
	{
		return getSegmentData(SEG_COMPONENT, id);
	}
	
	public boolean isSegmentCustom(int id)
	{
		SegmentData segmentData = segments.get(new Integer(id));
		return segmentData != null && (segmentData.typeDesc.equalsIgnoreCase("Test Custom") || segmentData.typeDesc.equalsIgnoreCase("TestComponent Custom"));
	}

	public int getSegmentData(int type, int id)
	{
		SegmentData segmentData = segments.get(new Integer(id));
		
		if (segmentData == null)
		{
			try
			{
				refreshSegmentsData();
				segmentData = segments.get(new Integer(id));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		return segmentData == null ? 0 : segmentData.data[type];
	}
	
	public void setSegmentData(int type, int id, int newValue)
	{
		SegmentData segmentData = segments.get(new Integer(id));
		
		if (segmentData == null)
		{
			try
			{
				refreshSegmentsData();
				segmentData = segments.get(new Integer(id));
				
				segmentData.data[type] = newValue;
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
	}
	
	public void refreshSegmentsData() throws ScapaJapiException
	{
		String methodDesc = getClass().getSimpleName() + ".refreshSegmentsData";
		
		StppdbResultSet rs = run.stppdbQuery(methodDesc, null, getSegmentsSql());
		
		segments.clear();
		
		try
		{
			int count = rs.getRowCount();
			
			for (int i=0; i<count; i++)
				segments.put(	new Integer(rs.getCellAsInt(i, 0)),
								new SegmentData(rs.getCell(i, 1),
												rs.getCell(i, 2),
												rs.getCellAsIntWithDefault(i, 3, 0),
												rs.getCellAsIntWithDefault(i, 4, 0),
												rs.getCellAsIntWithDefault(i, 5, 0),
												rs.getCellAsIntWithDefault(i, 6, 0),
												rs.getCellAsIntWithDefault(i, 7, 0),
												rs.getCellAsIntWithDefault(i, 8, 0),
												rs.getCellAsIntWithDefault(i, 9, 0)));
		}
		catch (SCException e)
		{
			throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Unexpected error accessing " + rs.getClass().getSimpleName(), e);
		}
	}
	
	private String getSegmentsSql()
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n");
		sql.append("\tSegments.SegmentId AS Segment,\n");
		sql.append("\tSegments.Description AS Description,\n");
		sql.append("\tSegmentTypesLookup.Description AS TypeDesc,\n");
		sql.append("\tSegments.SegmentTypeId AS Type,\n");
		sql.append("\tSegments.ComponentId AS Component,\n");
		sql.append("\tSegments.StartTime AS Start,\n");
		sql.append("\tSegments.FinishTime AS Finish,\n");
		sql.append("\tSegments.RunCount AS Runs,\n");
		sql.append("\tSegments.FailCount AS Fails,\n");
		sql.append("\tSegmentTypesLookup.Priority AS Priority\n");
		sql.append("FROM\n");
		sql.append("\tSegments\n");
		sql.append("\tJOIN SegmentTypesLookup USING (SegmentTypeId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRunGuid=" + run.getRunId() + "\n");
		sql.append("ORDER BY\n");
		sql.append("\tSegments.SegmentId");
		
		return sql.toString();
	}
	
	class SegmentData
	{
		public String description;
		public String typeDesc;
		public int[] data;
		
		public SegmentData(String description, String typeDesc, int type, int component, int startTime, int finishTime, int runCount, int failCount, int priority)
		{
			this.description = description;
			this.typeDesc = typeDesc;
			
			data = new int[7];
			
			data[SEG_TYPE] = type;
			data[SEG_COMPONENT] = component;
			data[SEG_START_TIME] = startTime;
			data[SEG_FINISH_TIME] = finishTime;
			data[SEG_RUN_COUNT] = runCount;
			data[SEG_FAIL_COUNT] = failCount;
			data[SEG_PRIORITY] = priority;
		}
	}
	
	private TimerData getTimerData(int id)
	{
		TimerData timerData = timers.get(new Integer(id));
		
		if (timerData == null)
		{
			try
			{
				refreshTimersData();
				timerData = timers.get(new Integer(id));
			}
			catch(ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		return timerData;
	}
	
	public boolean isTimerSubSequence(int id)
	{
		TimerData timerData = getTimerData(id);
		return timerData == null ? true : timerData.isSubSequence;
	}
	
	public boolean isTimerScriptBased(int id)
	{
		TimerData timerData = getTimerData(id);
		return timerData == null ? false : timerData.isScriptBased;
	}
	
	public boolean isTimerEventBased(int id)
	{
		TimerData timerData = getTimerData(id);
		return timerData == null ? true : timerData.isEventBased;
	}
	
	private void refreshTimersData() throws ScapaJapiException
	{
		String methodDesc = getClass().getSimpleName() + ".refreshTimersData";
		
		StppdbResultSet rs = run.stppdbQuery(methodDesc, null, getTimersSql());
		
		timers.clear();
		
		try
		{
			int count = rs.getRowCount();
			boolean isSubSequence;
			boolean isScriptBased;
			boolean isEventBased;
			
			for (int i=0; i<count; i++)
			{
				isSubSequence = true;
				isScriptBased = false;
				isEventBased = true;

				try
				{
					isSubSequence = rs.getCellAsInt(i, 1) != 0;
					isScriptBased = rs.getCellAsInt(i, 2) != 0;
					isEventBased = rs.getCellAsInt(i, 3) != 0;
				}
				catch (Exception e){}
				
				timers.put(new Integer(rs.getCellAsInt(i, 0)),	new TimerData(isSubSequence, isScriptBased, isEventBased));
			}
		}
		catch (SCException e)
		{
			throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Unexpected error accessing " + rs.getClass().getSimpleName(), e);
		}
	}

	private String getTimersSql()
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n");
		sql.append("\tTimers.TimerId AS Timer,\n");
		sql.append("\tTimers.IsSubSequence AS SubSequence,\n");
		sql.append("\tTimers.IsScriptBased AS ScriptBased,\n");
		sql.append("\tTimers.IsEventBased AS EventBased\n");
		sql.append("FROM\n");
		sql.append("\tTimers\n");
		sql.append("\tJOIN Sections USING (SectionId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRunGuid=" + run.getRunId());
		//sql.append("ORDER BY\n");
		//sql.append("\tSegments.SegmentId");
		
		return sql.toString();
	}
	
	class TimerData
	{
		public boolean isSubSequence;
		public boolean isScriptBased;
		public boolean isEventBased;
		
		public TimerData(boolean isSubSequence, boolean isScriptBased, boolean isEventBased)
		{
			this.isSubSequence = isSubSequence;
			this.isScriptBased = isScriptBased;
			this.isEventBased = isEventBased;
		}
	}
	
	public String getSystemMetricName(int id)
	{
		SystemMetricData smd = getSystemMetricData(id);
		return smd == null ? "Unknown" : smd.name;
	}

	public int getSystemMetricType(int id)
	{
		SystemMetricData smd = getSystemMetricData(id);
		return smd == null ? 0 : smd.type;
	}

	public int getSystemMetricAgentTypeId(int id)
	{
		SystemMetricData smd = getSystemMetricData(id);
		return smd == null ? 0 : smd.agentTypeId;
	}
	SystemMetricData getSystemMetricData(int id)
	{
		SystemMetricData metricData = systemMetrics.get(new Integer(id));
		
		if (metricData == null)
		{
			try
			{
				refreshMetricsData();
				metricData = systemMetrics.get(new Integer(id));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		return metricData;
	}
	
	public void refreshMetricsData() throws ScapaJapiException
	{
		String methodDesc = getClass().getSimpleName() + ".refreshMetricsData";
		
		StppdbResultSet rs = run.stppdbQuery(methodDesc, null, getSystemMetricsSql());
		
		systemMetrics.clear();
		
		try
		{
			int count = rs.getRowCount();
			
			for (int i=0; i<count; i++)
				systemMetrics.put(	new Integer(rs.getCellAsInt(i, 0)),
									new SystemMetricData(	rs.getCell(i, 1),
															rs.getCellAsIntWithDefault(i, 2, 0),
															rs.getCellAsIntWithDefault(i, 3, 0)));
		}
		catch (SCException e)
		{
			throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Unexpected error accessing " + rs.getClass().getSimpleName(), e);
		}
	}

	
	private String getSystemMetricsSql()
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT DISTINCT\n");
		sql.append("\tMetricId,\n");
		sql.append("\tMetricsLookup.Name,\n");
		sql.append("\tMetricsLookup.Type,\n");
		sql.append("\tMetricsLookup.DataCollectorTypeId\n");
		sql.append("FROM\n");
		sql.append("\tMetricsLookup\n");
		sql.append("\tJOIN SampledMetrics USING (MetricId)\n");
		sql.append("\tJOIN Sections USING (SectionId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRunGuid=" + run.getRunId() + "\n");

		return sql.toString();
	}
	
	class SystemMetricData
	{
		public String name;
		public int agentTypeId;
		public int type;
		
		public SystemMetricData(String name, int metricType, int agentTypeId)
		{
			this.name = name;
			this.agentTypeId = agentTypeId;
			this.type = metricType;
		}
	}
}
