package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.STPPDB;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.utils.logger.LogStack;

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
	static final int HOST			= 6;
	
	static final String [] typeNames = new String[] {"Section", "Segment", "Timer", "Component", "SectionType", "SegmentType", "Host"};
	
	static final int SEG_TYPE			= 0;
	static final int SEG_COMPONENT		= 1;
	static final int SEG_START_TIME		= 2;
	static final int SEG_FINISH_TIME	= 3;
	static final int SEG_RUN_COUNT		= 4;
	static final int SEG_FAIL_COUNT		= 5;
	static final int SEG_PRIORITY		= 6;

	CtmRun run;
	
	@SuppressWarnings("unchecked")
	Hashtable<Integer, String>[] names = (Hashtable<Integer, String>[])new Hashtable<?, ?>[7];	// An array of Hashtables, each of which holds a map of ids (Integers) to names (Strings).
	
	Hashtable<Integer, SegmentData> segments;

	int [] sectionIdsCache = null;
	int [] sectionTypeIdsCache = null;
	int [] componentIdsCache = null;
	
	Hashtable<Integer, Integer> sampledMetrics;	// Maps SampledMetricIds to MetricIds.
	
	Hashtable<Integer, SystemMetricData> systemMetrics; // Maps MetricIds to their properties (name, type, etc).
	
	Hashtable<Integer, TimerData> timers;
	
	Hashtable<Integer, Integer> scripts;	// Maps ids of Sections of type Script to the id of their parent root Section (Initialisation, Main Loop, or Finalisation). 
	
	boolean sectionsTableNeedsChecked = true;
	boolean sectionsTableUpgraded = false; 
	
	String mainSegmentIds = null;
	
	public CtmRunHelper(CtmRun run)
	{
		this.run = run;
		
		for (int i=0; i<names.length; i++)
			names[i] = new Hashtable<Integer, String>();
		
		segments = new Hashtable<Integer, SegmentData>();

		sampledMetrics = new Hashtable<Integer, Integer>();
		systemMetrics = new Hashtable<Integer, SystemMetricData>();
		
		timers = new Hashtable<Integer, TimerData>();
		
		scripts = new Hashtable<Integer, Integer>();
	}
	
	public String getSectionName(LogStack logStack, int id)
	{
		return getPresentationName(logStack, SECTION, id);
	}
	
	public Integer getSectionId(LogStack logStack, String name)
	{
		return getIdForName(logStack, SECTION, name);
	}
	
	public String getSectionTypeName(LogStack logStack, int id)
	{
		return getPresentationName(logStack, SECTION_TYPE, id);
	}
	
	public Integer getSectionTypeId(LogStack logStack, String name)
	{
		return getIdForName(logStack, SECTION_TYPE, name);
	}

	public String getSegmentName(LogStack logStack, int id)
	{
		return getPresentationName(logStack, SEGMENT, id);
	}
	
	public Integer getSegmentId(LogStack logStack, String name)
	{
		return getIdForName(logStack, SEGMENT, name);
	}
	
	public String getSegmentTypeName(LogStack logStack, int id)
	{
		return getPresentationName(logStack, SEGMENT_TYPE, id);
	}
	
	public Integer getSegmentTypeId(LogStack logStack, String name)
	{
		return getIdForName(logStack, SEGMENT_TYPE, name);
	}

	public String getTimerName(LogStack logStack, int id)
	{
		return getPresentationName(logStack, TIMER, id);
	}
	
	public Integer getTimerId(LogStack logStack, String name)
	{
		return getIdForName(logStack, TIMER, name);
	}

	public String getComponentName(LogStack logStack, int id)
	{
		return getPresentationName(logStack, COMPONENT, id);
	}
	
	public Integer getComponentId(LogStack logStack, String name)
	{
		return getIdForName(logStack, COMPONENT, name);
	}

	public String getHostName(LogStack logStack, int id)
	{
		return getPresentationName(logStack, HOST, id);
	}
	
	public Integer getHostId(LogStack logStack, String name)
	{
		return getIdForName(logStack, HOST, name);
	}
	
	public int getSectionTypeId(LogStack logStack, int id)
	{
		int index = getSectionIndex(logStack, id);
		
		if (index == -1)
		{
			sectionIdsCache = null;
			index = getSectionIndex(logStack, id);
		}
		
		if (index >= 0)
		{
			int [] sectionTypeIds = getSectionTypeIds(logStack);
			
			if (index >= sectionTypeIds.length)
			{
				sectionTypeIdsCache = null;
				sectionTypeIds = getSectionTypeIds(logStack);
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
	
	private int getSectionIndex(LogStack logStack, int sectionId)
	{
		int index = -1;
		int [] sectionIds = getSectionIds(logStack);
		
		for (int i=0; i<sectionIds.length; i++)
			if (sectionId == sectionIds[i])
				index = i;

		return index;
	}
	
	public boolean namedScriptsSupported(LogStack logStack)
	{
		if (!sectionsTableUpgraded)
			if (sectionsTableNeedsChecked)
				try
				{
					run.stppdbQuery(logStack, null, "SELECT ParentSectionId, Name FROM Sections LIMIT 1", "AreNamedScriptsSupported").close();
					
					sectionsTableUpgraded = true;
				}
				catch (ScapaJapiException e){}
			
		return sectionsTableUpgraded;
	}
	
	public int getScriptParent(LogStack logStack, int scriptId)
	{
		logStack.startMethod(this, "getScriptParent(" + scriptId + ")");
		
		Integer script = new Integer(scriptId);
		Integer parent = scripts.get(script);
		
		if (parent == null && namedScriptsSupported(logStack))
		{
			refreshScripts(logStack);
			parent = scripts.get(script);
		}
		
		logStack.finishMethod();
		
		return parent == null || parent.intValue() < 0 ? 0 : parent.intValue();
	}
	
	public int getScriptsCount()
	{
		int count = 0;
		Enumeration<Integer> sectionIds = scripts.keys();
		while (sectionIds.hasMoreElements())
			if (scripts.get(sectionIds.nextElement()).intValue() > 0)	// The 'section' is a Script if it has a parent section.
				count++;
		
		return count;
	}
	
	public void refreshScripts(LogStack logStack)
	{
		if (namedScriptsSupported(logStack))
		{
			try
			{
				StppdbResultSet rs = run.stppdbQuery(logStack, null, getScriptsSql(), "RefreshScripts");
				
				int count = rs.getRowCount();
				Integer scriptId, parentId, currentParentId;
				
				for (int i=0; i<count; i++)
				{
					scriptId = new Integer(rs.getCellAsInt(i, 0));
					parentId = new Integer(rs.getCellAsIntWithDefault(i, 1, -1));
	
					if ((currentParentId = scripts.get(scriptId)) == null)
						scripts.put(scriptId, parentId);
					else if (!currentParentId.equals(parentId))
						scripts.replace(scriptId, parentId);
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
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
		//sql.append("\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRunGuid=" + run.getRunId() + "\n");
		//sql.append("\tAND SectionTypesLookup.Name='Script'");
		
		return sql.toString();
	}

	private String getPresentationName(LogStack logStack, int type, int id)
	{
		String name = names[type].get(new Integer(id));
		
		if (name == null)
		{
			try
			{
				refreshNames(logStack, type);
				name = names[type].get(new Integer(id));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		return name == null ? "" + id : name;
	}
	
	private Integer getIdForName(LogStack logStack, int type, String name)
	{
		Integer id = null;
		
		for (int i=0; i<2 && id == null; i++)
		{
			Enumeration<Integer> ids = names[type].keys();
			
			while(ids.hasMoreElements() && id == null)
			{
				id = ids.nextElement();
				if (!names[type].get(id).equals(name))
					id = null;
			}
			
			if (i == 0 && id == null)
			{
				try
				{
					refreshNames(logStack, type);
				}
				catch (ScapaJapiException e)
				{
					e.printStackTrace();
				}
			}
		}
					
		return id;
	}
	
	private String getCacheTypeName(int type)
	{
		return type >= 0 && type < typeNames.length ? typeNames[type] : ("Type#" + type);
	}
	
	private void refreshNames(LogStack logStack, int type) throws ScapaJapiException
	{
		logStack.startMethod(this, null);
		
		StppdbResultSet rs = run.stppdbQuery(logStack, null, getNamesSql(logStack, type), "Refresh" + getCacheTypeName(type) + "Names");
		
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
		
		logStack.finishMethod();
	}

	private String getNamesSql(LogStack logStack, int type)
	{
		logStack.startMethod(this, "getNamesSql(" + type + ")");
		
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n");

		switch (type)
		{
		case SECTION:

			sql.append("\tSectionId,\n");
			if (namedScriptsSupported(logStack))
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
				if (!namedScriptsSupported(logStack))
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
		
		logStack.finishMethod();
		
		return sql.toString();
	}
	
	public int [] getSectionIds(LogStack logStack)
	{
		return sectionIdsCache == null ? sectionIdsCache = getIds(logStack, SECTION) : sectionIdsCache;
	}
	
	public int [] getSectionTypeIds(LogStack logStack)
	{
		return sectionTypeIdsCache == null ? sectionTypeIdsCache = getIds(logStack, SECTION_TYPE) : sectionTypeIdsCache;
	}

	public int [] getSegmentIds(LogStack logStack)
	{
		return getIds(logStack, SEGMENT);
	}
	
	public int [] getTimerIds(LogStack logStack)
	{
		return getIds(logStack, TIMER);
	}
	
	public int [] getComponentIds(LogStack logStack)
	{
		return componentIdsCache == null ? componentIdsCache = getIds(logStack, COMPONENT) : componentIdsCache;
	}

	public int [] getSementTypeIds(LogStack logStack)
	{
		return getIds(logStack, SEGMENT_TYPE);
	}

	public int [] getHostIds(LogStack logStack)
	{
		return getIds(logStack, HOST);
	}

	private int [] getIds(LogStack logStack, int type)
	{
		logStack.startMethod(this, null);
		
		int [] ids = new int[0];
		
		if (type == SECTION || type == SECTION_TYPE)
			sectionsTableNeedsChecked = !sectionsTableUpgraded; 
		
		try
		{
			StppdbResultSet rs = run.stppdbQuery(logStack, null, getIdsSql(type), "Get" + getCacheTypeName(type) + "Ids");
			
			ids = new int[rs.getRowCount()];
			
			for (int i=0; i<ids.length; i++)
				ids[i] = rs.getCellAsInt(i, 0);
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		logStack.finishMethod();
		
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
		case SEGMENT_TYPE:
			sql.append("\tSegmentTypesLookup\n");
			break;
		case HOST:
			sql.append("\tComponents\n");
			break;
		}
		
		if (!(type == SEGMENT_TYPE || type == HOST))
		{
			sql.append("\tJOIN Runs USING (RunId)\n");
			sql.append("WHERE\n");
			sql.append("\tRunGuid=" + run.getRunId());
		}
		
		return sql.toString();
	}
	
	public int getSegmentStartTime(LogStack logStack, int id)
	{
		return getSegmentData(logStack, SEG_START_TIME, id);
	}
	
	public void setSegmentStartTime(LogStack logStack, int id, int startTime)
	{
		setSegmentData(logStack, SEG_START_TIME, id, startTime);
	}
	
	public int getSegmentFinishTime(LogStack logStack, int id)
	{
		return getSegmentData(logStack, SEG_FINISH_TIME, id);
	}
	
	public void setSegmentFinishTime(LogStack logStack, int id, int finishTime)
	{
		setSegmentData(logStack, SEG_FINISH_TIME, id, finishTime);
	}

	public int getSegmentComponent(LogStack logStack, int id)
	{
		return getSegmentData(logStack, SEG_COMPONENT, id);
	}
	
	public boolean isSegmentCustom(int id)
	{
		SegmentData segmentData = segments.get(new Integer(id));
		return segmentData != null && (segmentData.typeDesc.equalsIgnoreCase("Test Custom") || segmentData.typeDesc.equalsIgnoreCase("TestComponent Custom"));
	}

	public int getSegmentData(LogStack logStack, int type, int id)
	{
		logStack.startMethod(this, "getSegmentData()");
		
		SegmentData segmentData = segments.get(new Integer(id));
		
		if (segmentData == null)
		{
			try
			{
				refreshSegmentsData(logStack);
				segmentData = segments.get(new Integer(id));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		logStack.finishMethod();
		
		return segmentData == null ? 0 : segmentData.data[type];
	}
	
	public void customiseSegmentData(LogStack logStack, int id, int startTime, int finishTime, int runCount, int failCount)
	{
		logStack.startMethod(this, "customiseSegmentData()");
		
		SegmentData segmentData = segments.get(new Integer(id));
		
		if (segmentData == null)
		{
			try
			{
				refreshSegmentsData(logStack);
				segmentData = segments.get(new Integer(id));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		if (segmentData != null)
		{
			segmentData.data[SEG_START_TIME] = startTime;
			segmentData.data[SEG_FINISH_TIME] = finishTime;
			segmentData.data[SEG_RUN_COUNT] = runCount;
			segmentData.data[SEG_FAIL_COUNT] = failCount;
		}
		
		logStack.finishMethod();
	}
	
	public void setSegmentData(LogStack logStack, int type, int id, int newValue)
	{
		logStack.startMethod(this, "setSegmentData()");
		
		SegmentData segmentData = segments.get(new Integer(id));
		
		if (segmentData == null)
		{
			try
			{
				refreshSegmentsData(logStack);
				segmentData = segments.get(new Integer(id));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		if (segmentData != null)
			segmentData.data[type] = newValue;
		
		logStack.finishMethod();
	}
	
	public void refreshSegmentsData(LogStack logStack) throws ScapaJapiException
	{
		StppdbResultSet rs = run.stppdbQuery(logStack, null, getSegmentsSql(), "GetSegmentsData");
		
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
	
	public String getMainSegmentIds(LogStack logStack)
	{
		String result = "";
		
		if (mainSegmentIds != null)
			result = mainSegmentIds;
		else
		{
			StringBuffer buf = new StringBuffer();
			Integer id;
			boolean started = false;
			boolean gotThemAll = true;
			
			for (int i=0; i<STPPDB.mainSegmentTypeNames.size() && gotThemAll; i++)
				if((id = getSegmentTypeId(logStack, STPPDB.mainSegmentTypeNames.get(i))) != null)
				{
					buf.append((started?",":"") + id.intValue());
					started = true;
				}
				else	// if the segment type doesn't exist (yet) we might as well exit the loop (a data refresh will have been performed in getSegmentTypeId).
					gotThemAll = false;
			
			result = buf.toString();
			
			if (gotThemAll)
				mainSegmentIds = result;
		}
		
		return result;
	}
	
	private TimerData getTimerData(LogStack logStack, int id)
	{
		TimerData timerData = timers.get(new Integer(id));
		
		if (timerData == null)
		{
			logStack.startMethod(this, "getTimerData(" + id + ")");

			try
			{
				refreshTimersData(logStack);
				timerData = timers.get(new Integer(id));
			}
			catch(ScapaJapiException e)
			{
				e.printStackTrace();
			}
			
			logStack.finishMethod();
		}
		
		return timerData;
	}
	
	public boolean isTimerSubSequence(LogStack logStack, int id)
	{
		logStack.startMethod(this, "isTimerSubSequence(" + id + ")");
		
		TimerData timerData = getTimerData(logStack, id);
		
		logStack.finishMethod();
		
		return timerData == null ? true : timerData.isSubSequence;
	}
	
	public boolean isTimerScriptBased(LogStack logStack, int id)
	{
		logStack.startMethod(this, "isTimerScriptBased(" + id + ")");
		
		TimerData timerData = getTimerData(logStack, id);
		
		logStack.finishMethod();
		
		return timerData == null ? false : timerData.isScriptBased;
	}
	
	public boolean isTimerEventBased(LogStack logStack, int id)
	{
		logStack.startMethod(this, "isTimerEventBased(" + id + ")");
		
		TimerData timerData = getTimerData(logStack, id);
		
		logStack.finishMethod();
		
		return timerData == null ? true : timerData.isEventBased;
	}
	
	private void refreshTimersData(LogStack logStack) throws ScapaJapiException
	{
		StppdbResultSet rs = run.stppdbQuery(logStack, null, getTimersSql(), "RefreshTimersData");
		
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
	
	public int getSampledMetricMetricId(LogStack logStack, int sampledMetricId)
	{
		Integer metricId = sampledMetrics.get(new Integer(sampledMetricId));
		
		if (metricId == null)
		{
			try
			{
				refreshSampledMetrics(logStack);
				metricId = sampledMetrics.get(new Integer(sampledMetricId));
			}
			catch(ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		return metricId == null ? 0 : metricId.intValue();
	}
	
	private void refreshSampledMetrics(LogStack logStack) throws ScapaJapiException
	{
		StppdbResultSet rs = run.stppdbQuery(logStack, null, getSampledMetricsSql(), "RefreshSampledMetrics");
		
		sampledMetrics.clear();
		
		try
		{
			int count = rs.getRowCount();

			for (int i=0; i<count; i++)
				sampledMetrics.put(new Integer(rs.getCellAsInt(i, 0)), new Integer(rs.getCellAsInt(i, 1)));
		}
		catch (SCException e)
		{
			throw new ScapaJapiException(SCProtocol.INTERNAL_ERR, "Unexpected error accessing " + rs.getClass().getSimpleName(), e);
		}
	}
	
	private String getSampledMetricsSql()
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n");
		sql.append("\tSampledMetricId,\n");
		sql.append("\tMetricId\n");
		sql.append("FROM\n");
		sql.append("\tSampledMetrics\n");
		sql.append("\tJOIN Sections USING (SectionId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRunGuid=" + run.getRunId() + "\n");
		
		return sql.toString();
	}

	public String getSystemMetricName(LogStack logStack, int id)
	{
		logStack.startMethod(this, "getSystemMetricName(" + id + ")");
		SystemMetricData smd = getSystemMetricData(logStack, id);
		logStack.finishMethod();
		return smd == null ? "Unknown" : smd.name;
	}

	public int getSystemMetricType(LogStack logStack, int id)
	{
		logStack.startMethod(this, "getSystemMetricType(" + id + ")");
		SystemMetricData smd = getSystemMetricData(logStack, id);
		logStack.finishMethod();
		return smd == null ? 0 : smd.type;
	}

	public int getSystemMetricAgentTypeId(LogStack logStack, int id)
	{
		SystemMetricData smd = getSystemMetricData(logStack, id);
		return smd == null ? 0 : smd.agentTypeId;
	}
	SystemMetricData getSystemMetricData(LogStack logStack, int id)
	{
		logStack.startMethod(this, "getSystemMetricData(" + id + ")");
		
		SystemMetricData metricData = systemMetrics.get(new Integer(id));
		
		if (metricData == null)
		{
			try
			{
				refreshMetricsData(logStack);
				metricData = systemMetrics.get(new Integer(id));
			}
			catch (ScapaJapiException e)
			{
				e.printStackTrace();
			}
		}
		
		logStack.finishMethod();
		
		return metricData;
	}
	
	public void refreshMetricsData(LogStack logStack) throws ScapaJapiException
	{
		StppdbResultSet rs = run.stppdbQuery(logStack, null, getSystemMetricsSql(), "RefreshSystemData");
		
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
