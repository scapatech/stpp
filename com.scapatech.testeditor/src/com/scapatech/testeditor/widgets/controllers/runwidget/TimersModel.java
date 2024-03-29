package com.scapatech.testeditor.widgets.controllers.runwidget;

import java.text.DecimalFormat;
import java.util.Enumeration;
import java.util.Hashtable;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.perfmon.WindowsPerfmonHelper;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetric;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeComponent;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSample;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSection;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSegment;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeTimer;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers.MetricsTable;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.LogStack;

public class TimersModel extends IdsCheckTreeElement
{
	CtmRun run;
	RunWidget runWidget;
	
	protected StppdbMetrics reportMetrics;
	
	StppdbResultSet timingsDataResultSet, systemDataResultSet;
	int timingsDataRowCount, systemDataRowCount;
	
	int period;

	public int COLUMN_COUNT = 0;
	
	public int timingsDataComponentColumn = -1;
	public int timingsDataSegmentColumn = -1;
	public int timingsDataSectionColumn = -1;
	public int timingsDataTimerColumn = -1;
	
	public int systemDataComponentColumn = -1;
	public int systemDataSegmentColumn = -1;
	public int systemDataSectionColumn = -1;
	public int systemDataMetricColumn = -1;

	public Hashtable<Integer, StppdbMetric> column2Metric = new Hashtable<Integer, StppdbMetric>();
	public Hashtable<Integer, String> column2Aggregation = new Hashtable<Integer, String>();
	public Hashtable<String, Integer> metric2Column = new Hashtable<String, Integer>();
	
	int iterationsCntColumn = 0;
	
	long minTime = Long.MAX_VALUE;
	long maxTime = 0;
	
	long minDataTime = Long.MAX_VALUE;
	long maxDataTime = 0;

	double minResponseTime = Double.MAX_VALUE;
	double maxResponseTime = 0;
	
	double minConcurrency = Double.MAX_VALUE;
	double maxConcurrency = 0;
	
	double minThroughput = Double.MAX_VALUE;
	double maxThroughput = 0;

	double minIterations = Double.MAX_VALUE;
	double maxIterations = 0;

	double minAgents = Double.MAX_VALUE;
	double maxAgents = 0;

	double minFailedApis = Double.MAX_VALUE;
	double maxFailedApis = 0;
	
	double indicatedPeriod;	// A value corresponding to the currently 'indicated' (or selected) time period.
	
	Hashtable<Long, Integer> indicatedTimerRows = new Hashtable<Long, Integer>();	// Maps timerIds to the result-set row numbers of those Timers within the 'indicated' period
	
	public TimersModel(LogStack logStack, CtmRun run, RunWidget runWidget, StppdbMetrics reportMetrics, int period, StppdbResultSet resultSet) throws SCException
	{
		super(null, 0);
		
		this.run = run;
		this.runWidget = runWidget;
		this.reportMetrics = reportMetrics;
		
		setTimingsResultSet(resultSet);
		
		this.period = period;

		initialiseColumnsFromMetrics();
		
		open(logStack, 0);
	}
	
	public void initialiseColumnsFromMetrics()
	{
		COLUMN_COUNT = 1;
		column2Metric.clear();
		column2Aggregation.clear();
		
		if (runWidget.getFilters().getFilterShowTimers() && runWidget.getFilters().getFilterTimerIds().length > 0)
		{
			for (int i=0; i<reportMetrics.metrics.length; i++)
			{
				StppdbMetric metric = reportMetrics.metrics[i];
				
				String [] aggregationIds = metric.getCheckedAggregationIds();
				
				for (int j=0; j<aggregationIds.length; j++)
				{
					String aggregation = aggregationIds[j];
					Integer col = new Integer(COLUMN_COUNT);
					
					column2Metric.put(col, metric);
					column2Aggregation.put(col, aggregation);
					
					metric2Column.put(StppdbMetrics.serialiseAggregationMetric(metric.id, aggregation), col);
					
					if (metric.id.equals(StppdbMetrics.MET_ITRNS_ID) && aggregation.equals(StppdbMetrics.AGG_CNT_ID))
						iterationsCntColumn = col + timingsDataTimerColumn;
	
					COLUMN_COUNT++;
				}
			}
		}
	}
	
	public StppdbMetrics getMetrics()
	{
		return reportMetrics;
	}
	
	public int getMetricColumn(String metricId, String aggregationId)
	{
		Integer col = metric2Column.get(StppdbMetrics.serialiseAggregationMetric(metricId, aggregationId));
		
		return col == null ? -1 : col.intValue();
	}
	
	public StppdbResultSet getResultSet()
	{
		return timingsDataResultSet;
	}
	
	public void setTimingsResultSet(StppdbResultSet resultSet) throws SCException
	{
		String columnName;
		
		timingsDataComponentColumn = -1;
		timingsDataSegmentColumn = -1;
		timingsDataSectionColumn = -1;
		timingsDataTimerColumn = -1;
		
		timingsDataResultSet = resultSet;
		timingsDataRowCount = resultSet.getRowCount();
		
		for (int i=0; i<resultSet.getColumnCount(); i++)
		{
			columnName = resultSet.getColumnName(i);
			
			if (timingsDataComponentColumn < 0 && columnName.equalsIgnoreCase("Component"))
				timingsDataComponentColumn = i;
			else if (timingsDataSegmentColumn < 0 && (columnName.equalsIgnoreCase("Segment") || columnName.equalsIgnoreCase("Period")))
				timingsDataSegmentColumn = i;
			else if (timingsDataSectionColumn < 0 && columnName.equalsIgnoreCase("Section"))
				timingsDataSectionColumn = i;
			else if (timingsDataTimerColumn < 0 && columnName.equalsIgnoreCase("Timer"))
				timingsDataTimerColumn = i;
			else
				break;
		}
	}

	public StppdbResultSet getSystemResultSet()
	{
		return systemDataResultSet;
	}

	public void setSystemResultSet(LogStack logStack, StppdbResultSet systemMetricsData) throws SCException
	{
		String columnName;
		
		systemDataComponentColumn = -1;
		systemDataSegmentColumn = -1;
		systemDataSectionColumn = -1;
		systemDataMetricColumn = -1;
		
		systemDataResultSet = systemMetricsData;
		systemDataRowCount = systemDataResultSet.getRowCount();
		
		for (int i=0; i<systemDataResultSet.getColumnCount(); i++)
		{
			columnName = systemDataResultSet.getColumnName(i);
			
			if (systemDataComponentColumn < 0 && columnName.equalsIgnoreCase("Component"))
				systemDataComponentColumn = i;
			else if (systemDataSegmentColumn < 0 && columnName.equalsIgnoreCase("Segment"))
				systemDataSegmentColumn = i;
			else if (systemDataSectionColumn < 0 && columnName.equalsIgnoreCase("Section"))
				systemDataSectionColumn = i;
			else if (systemDataMetricColumn < 0 && columnName.equalsIgnoreCase("SampledMetric"))
				systemDataMetricColumn = i;
			else
				break;
		}
	}
	
	public void openSystemData(LogStack logStack) throws SCException
	{
		if (systemDataResultSet != null && systemDataRowCount > 0)
		{
			int row = 0;
			int componentId, segmentId, sectionId, parentSectionId, sectionTypeId;
			IdsCheckTreeElement component, segment, sectionType, script, systemMetric;
	
			logStack.startMethod(this, "openSystemData()");

			//systemDataResultSet.debug(getClass().getSimpleName() + ".openSystemData() - System Data");

			while (row < systemDataRowCount)
			{
				sectionId = systemDataResultSet.getCellAsInt(row, systemDataSectionColumn);
				parentSectionId = getRun().helper.getScriptParent(logStack, sectionId);
				sectionTypeId = getRun().helper.getSectionTypeId(logStack, parentSectionId > 0 ? parentSectionId : sectionId);
				componentId = systemDataResultSet.getCellAsInt(row, systemDataComponentColumn);
				
				sectionType = getChild(sectionTypeId);
				
				if (sectionType == null)
					addChild(sectionType = new SectionType(this, sectionTypeId));
				
				if (systemDataSegmentColumn >= 0)
				{
					segmentId = systemDataResultSet.getCellAsInt(row, systemDataSegmentColumn);
					
					segment = sectionType.getChild(segmentId);
					
					if (segment == null)
						sectionType.addChild(segment = new Segment(sectionType, segmentId));
					
					component = segment.getChild(componentId);
	
					if (component == null)
						segment.addChild(component = new Component(segment, componentId));
				}
				else
				{
					component = sectionType.getChild(componentId);
	
					if (component == null)
						sectionType.addChild(component = new Component(sectionType, componentId));
				}
				
				if (parentSectionId == 0)
				{
					component.addChild(systemMetric = new SystemMetric(component));
					row = systemMetric.open(logStack, row);
				}
				else
				{
					script = component.getChild(sectionId);
					
					if (script == null)
						component.addChild(script = new Section(component, sectionId));
					
					script.addChild(systemMetric = new SystemMetric(script));
					row = systemMetric.open(logStack, row);
				}
			}
			
			logStack.finishMethod();
		}
	}
	
	public int open(LogStack logStack, int row) throws SCException
	{
		logStack.startMethod(this, "open()");

		//getResultSet().debug(getClass().getSimpleName() + ".open() - Timings Data");
		
		if (period > 0)
		{
			// For data aggregated by Period (as used by Graphical view) we use the usual, recursive 'open()' approach to build the model.
			
			Component component;
			
			while (row < timingsDataRowCount)
			{
				children.add(component = new Component(this));
				row = component.open(logStack, row);
			}
		}
		else
		{
			// For data aggregated by Section or Segment (as used by Tabular view) we do most of the model building right here, just because it's easier.
			
			IdsCheckTreeElement sectionType, segment, component, script, timer;
			int sectionId, parentSectionId, sectionTypeId, segmentId, componentId, timerId;
			
			while (row < timingsDataRowCount)
			{
				sectionId = timingsDataResultSet.getCellAsInt(row, timingsDataSectionColumn);
				parentSectionId = getRun().helper.getScriptParent(logStack, sectionId);
				sectionTypeId = getRun().helper.getSectionTypeId(logStack, parentSectionId > 0 ? parentSectionId : sectionId);
				componentId = timingsDataResultSet.getCellAsInt(row, timingsDataComponentColumn);
				timerId = timingsDataResultSet.getCellAsInt(row, timingsDataTimerColumn);
				
				sectionType = getChild(sectionTypeId);
				
				if (sectionType == null)
				{
					// The data-set is not necessarily ordered by SectionType, so we have to add the SectionType nodes
					// to our model in chronological order (Initialisation, Main-Loop, and then Finalisation).
					
					int i=0;
					sectionType = new SectionType(this, sectionTypeId);
					
					while (i < children.size() && sectionTypeId > ((IdsCheckTreeElement)children.get(i)).getId())
						i++;
					
					children.add(i, sectionType);
				}
				
				if (timingsDataSegmentColumn >= 0)
				{
					segmentId = timingsDataResultSet.getCellAsInt(row, timingsDataSegmentColumn);
					
					segment = sectionType.getChild(segmentId);
					
					if (segment == null)
						sectionType.addChild(segment = new Segment(sectionType, segmentId));
					
					component = segment.getChild(componentId);
	
					if (component == null)
						segment.addChild(component = new Component(segment, componentId));
				}
				else
				{
					component = sectionType.getChild(componentId);
	
					if (component == null)
						sectionType.addChild(component = new Component(sectionType, componentId));
				}
				
				if (parentSectionId == 0)
				{
					if (getRun().helper.isTimerSubSequence(logStack, timerId))
					{
						component.addChild(timer = new Timer(component));
						row = timer.open(logStack, row);
					}
					else
						row = ((Component)component).setAsTimer(row, timerId);
				}
				else
				{
					script = component.getChild(sectionId);
					
					if (script == null)
						component.addChild(script = new Section(component, sectionId));
					
					script.addChild(timer = new Timer(script));
					
					row = timer.open(logStack, row);
				}
			}
		}

		logStack.finishMethod();
		
		return row;
	}
	
	class Component extends IdsCheckTreeComponent
	{
		int totalRow = -1;
		long totalTimerId = -1;

		public Component(IdsCheckTreeElement parent)
		{
			super(parent, timingsDataComponentColumn);
		}
		
		public Component(IdsCheckTreeElement parent, long id)
		{
			super(parent, timingsDataSectionColumn);
			this.id = id;
		}
		
		public int setAsTimer(int row, long timerId)
		{
			totalRow = row;
			totalTimerId = timerId;
			
			return row+1;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			Period period;
			
			id = timingsDataResultSet.getCellAsInt(row, idColumn);
			
			while (row < timingsDataRowCount && timingsDataResultSet.getCellAsInt(row, idColumn) == id)
			{
				children.add(period = new Period(this));
				row = period.open(logStack, row);
			}
			
			return row;
		}
		
		public String present(LogStack logStack, int column)
		{
			if (column > 0 && column < COLUMN_COUNT)
			{
				try
				{
					return totalRow >= 0 ? getMetricPresentation(totalRow, column, true) : "";
				}
				catch (SCException e)
				{
					return "<internal_error>";
				}
			}
			else
				return super.present(logStack, column);
		}
		
		public Image getImage()
		{
			return TestEditorImageManager.INSTANCE.getImage(totalRow >= 0 ? TestEditorImageManager.IMG_TIMER_COMPONENT : TestEditorImageManager.IMG_COMPONENT);
		}
		
		public void updateIndicatedTimers()
		{
			boolean found = false;
			IUITreeElement child;
			
			for (int i=0; i<children.size() && !found; i++)
				if (found = (child = children.get(i)) instanceof Period && (double)((Period)child).getTimestamp() == indicatedPeriod)
					((Period)child).indicateTimers();
		}
	}
	
	class Segment extends IdsCheckTreeSegment
	{
		public Segment(IdsCheckTreeElement parent)
		{
			super(parent, timingsDataSegmentColumn);
		}
		
		public Segment(IdsCheckTreeElement parent, long id)
		{
			super(parent, timingsDataSegmentColumn);
			this.id = id;
		}
		
		public String present(LogStack logStack, int column)
		{
			int componentId = getRun().helper.getSegmentComponent(logStack, (int)id);
			
			return column == 0 ? (componentId > 0 ? (getRun().helper.getComponentName(logStack, componentId) + " - ") : "") + getRun().helper.getSegmentName(logStack, (int)id) : "";
		}
		
		// Unused
		public int open(LogStack logStack, int row) throws SCException
		{
			id = timingsDataResultSet.getCellAsLong(row, idColumn);
			return row + 1;
		}
	}
	
	class Period extends Segment
	{
		boolean containsTimings;
		
		public Period(IdsCheckTreeElement parent)
		{
			super(parent);
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			Section section;
			
			id = timingsDataResultSet.getCellAsLong(row, idColumn);	// The id of a Period is its timestamp
			
			if (id > maxTime)
				maxTime = id;
			
			if (id < minTime)
				minTime = id;
			
			while (row < timingsDataRowCount && dataRowPertains(row, timingsDataResultSet))
			{
				children.add(section = new Section(this));
				row = section.open(logStack, row);
				
				if (section.containsTimings)
					containsTimings = true;
			}
			
			if (containsTimings)
			{
				if (id > maxDataTime)
					maxDataTime = id;
				
				if (id < minDataTime)
					minDataTime = id;
			}
			
			return row;
		}
		
		public long getTimestamp()
		{
			return id;
		}

		public String present(LogStack logStack, int column)
		{
			return column == 0 ? ("" + id/1000 + " - " + (id + period)/1000 + " seconds") : "";
		}
		
		public Image getImage()
		{
			return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MARK);
		}
		
		public void indicateTimers()
		{
			for (int i=0; i<children.size(); i++)
				((Section)children.get(i)).indicateTimers();
		}
	}

	class Section extends IdsCheckTreeSection
	{
		int totalRow = -1;
		long totalTimerId = -1;
		boolean containsTimings;
		
		public Section(IdsCheckTreeElement parent)
		{
			super(parent, timingsDataSectionColumn);
		}

		public Section(IdsCheckTreeElement parent, long id)
		{
			super(parent, timingsDataSectionColumn);
			this.id = id;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			id = timingsDataResultSet.getCellAsInt(row, idColumn);
			Timer timer;
			
			boolean parentIsScript = false;	
			
			long parentId = (IdsCheckTreeElement)getParent() instanceof Period ? 0 : run.helper.getScriptParent(logStack, (int)id);
			if (parentId == 0)
				parentId = timingsDataResultSet.getCellAsLongWithDefault(row, idColumn - 1, 0);
			else
				parentIsScript = true;
			
			while (row < timingsDataRowCount && timingsDataResultSet.getCellAsInt(row, idColumn) == id && parentId == ((IdsCheckTreeElement)getParent()).getId())
			{
				timer = new Timer(this);
				
				row = timer.open(logStack, row);
				
				if (!getRun().helper.isTimerSubSequence(logStack, (int)timer.getId()))
				{
					totalRow = row - 1;
					totalTimerId = timer.getId();
					
					isTimer = true;
				}
				else
					children.add(timer);
				
				if (!parentIsScript && row < timingsDataRowCount)
					parentId = timingsDataResultSet.getCellAsLongWithDefault(row, idColumn - 1, 0);
				
				if (timer.containsTimings)
					containsTimings = true;
			}
			
			return row;
		}

		public String present(LogStack logStack, int column)
		{
			if (column > 0 && column < COLUMN_COUNT)
			{
				try
				{
					return totalRow >= 0 ? getMetricPresentation(totalRow, column, true) : "";
				}
				catch (SCException e)
				{
					return "<internal_error>";
				}
			}
			else
				return super.present(logStack, column);
		}
		
		public void indicateTimers()
		{
			if (totalRow >= 0)
				try
				{
					indicatedTimerRows.put(new Long(totalTimerId), new Integer(totalRow));
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
				
			for (int i=0; i<children.size(); i++)
				((Timer)children.get(i)).indicate();
		}
	}
	
	class SectionType extends IdsCheckTreeSection
	{
		public SectionType(IdsCheckTreeElement parent)
		{
			super(parent, timingsDataSectionColumn);
		}

		public SectionType(IdsCheckTreeElement parent, long id)
		{
			super(parent, timingsDataSectionColumn);
			this.id = id;
		}

		// Unused
		public int open(LogStack logStack, int row) throws SCException
		{
			return row + 1;
		}
		
		public String present(LogStack logStack, int column)
		{
			return column == 0 ? getRun().helper.getSectionTypeName(logStack, (int)id) : "";
		}
		
		public int getSectionTypeId()
		{
			return (int)getId();
		}
	}
	
	class Timer extends IdsCheckTreeTimer
	{
		int row;
		boolean containsTimings;
		
		public Timer(IdsCheckTreeElement parent)
		{
			super(parent, timingsDataTimerColumn);
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			this.row = row;
			id = timingsDataResultSet.getCellAsInt(row, idColumn);
			
			configure(getRun().helper.isTimerScriptBased(logStack, (int)id), getRun().helper.isTimerEventBased(logStack, (int)id));
			
			checkRange(row, idColumn);
			
			containsTimings = containsTimings();
			
			return row + 1;
		}
		
		public String present(LogStack logStack, int column)
		{
			if (column > 0 && column < COLUMN_COUNT)
			{
				try
				{
					return getMetricPresentation(row, column, eventBased);
				}
				catch (SCException e)
				{
					return "<internal_error>";
				}
			}
			else
				return super.present(logStack, column);
		}
		
		public void indicate()
		{
			indicatedTimerRows.put(new Long(id), new Integer(row));
		}
		
		private boolean containsTimings()
		{
			if (iterationsCntColumn > 0)
			{
				try
				{
					return timingsDataResultSet.getCellAsIntWithDefault(row, iterationsCntColumn, 0) > 0;
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}
			
			return true;
		}
	}
	
	class SystemMetric extends IdsCheckTreeSample
	{
		int row;
		int sampledMetricId;
		int type;
		
		public SystemMetric(IdsCheckTreeElement parent)
		{
			super(parent, systemDataMetricColumn);
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			this.row = row;
			sampledMetricId = systemDataResultSet.getCellAsInt(row, idColumn);
			
			id = getRun().helper.getSampledMetricMetricId(logStack, sampledMetricId);
			
			if (id > 0 && id <= Integer.MAX_VALUE)
				type = getRun().helper.getSystemMetricType(logStack, (int)id);

			return row + 1;
		}
		
		public String present(LogStack logStack, int column)
		{
			if (column == COLUMN_COUNT)
			{
				try
				{
					String suffix = WindowsPerfmonHelper.getSuffix(type);
				
					double value = Double.parseDouble(systemDataResultSet.getCell(row, idColumn+1));
					
					return String.valueOf(value) + (Utilities.isBlank(suffix) || suffix.equalsIgnoreCase("none") ? "" : (" " + suffix));
				}
				catch (Exception e)
				{
					return "<internal_error>";
				}
			}
			else
				return super.present(logStack, column);
		}
	}
	
	private String getMetricPresentation(int row, int column, boolean eventBased) throws SCException
	{
		String metricId = column2Metric.get(new Integer(column)).id;
		String aggregationId = column2Aggregation.get(new Integer(column));
		String cellValue = timingsDataResultSet.getCellAsString(row, column + timingsDataTimerColumn /*(showSegments?3:2)*/);
		
		boolean noUnits = aggregationId.equalsIgnoreCase(StppdbMetrics.AGG_VAR_ID) || aggregationId.equalsIgnoreCase(StppdbMetrics.AGG_RSD_ID);

		if (!eventBased && (metricId.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID)))
			cellValue = "";
		else if (!eventBased && (metricId.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_CONC_ID)))
			cellValue = "";
		else if (!noUnits && (metricId.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID)))
		{
			String throughputPresentation = runWidget != null ? runWidget.getThroughputPresentation() : RunWidget.PERMIN;
			
			try
			{
				double multiplier = 1000.0;
				String units = "/sec";
				
				if (throughputPresentation.equalsIgnoreCase(RunWidget.PERMIN))
				{
					multiplier *= 60;
					units = "/min";
				}
				else if (throughputPresentation.equalsIgnoreCase(RunWidget.PERHOUR))
				{
					multiplier *= 3600;
					units = "/hour";
				}
				
				double throughput = (cellValue == null ? 0 : Double.parseDouble(cellValue)) * multiplier;
				
				cellValue = new DecimalFormat("#.##").format(throughput) + " " + units;
			}
			catch (NumberFormatException nfe)
			{
				nfe.printStackTrace();
			}
		}
		else if (!noUnits && (metricId.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID) || metricId.equalsIgnoreCase(StppdbMetrics.MET_WAIT_TIME_ID)))
		{
			if (cellValue == null)
				cellValue = "";
			else
			{
				String timingsPresentation = runWidget != null ? runWidget.getTimingsPresentation() : RunWidget.SECS;
				
				if (timingsPresentation.equalsIgnoreCase(RunWidget.MILLIS))
				{
					if (cellValue.endsWith(".0"))
						cellValue = cellValue.substring(0, cellValue.length() - 2);
				}
				else
				{
					try
					{
						double value = Double.parseDouble(cellValue);
						
						float conversionFactor = 1;
						
						if (timingsPresentation.equalsIgnoreCase(RunWidget.SECS))
							conversionFactor = 1000;
						else if (timingsPresentation.equalsIgnoreCase(RunWidget.MINS))
							conversionFactor = 1000 * 60;
						else if (timingsPresentation.equalsIgnoreCase(RunWidget.HOURS))
							conversionFactor = 1000 * 60 * 60;
						
						cellValue = new DecimalFormat("#.##").format(value/conversionFactor);
					}
					catch (NumberFormatException nfe)
					{
						nfe.printStackTrace();
					}
				}
	
				cellValue += " " + (runWidget != null ? runWidget.getTimingsPresentationUnits() : "s");
			}
		}
		else
		{
			try
			{
				cellValue = new DecimalFormat("#.##").format(cellValue == null ? 0 : Double.parseDouble(cellValue));
				
				if (aggregationId.equalsIgnoreCase(StppdbMetrics.AGG_RSD_ID))
					cellValue += " %";
			}
			catch (NumberFormatException nfe)
			{
				nfe.printStackTrace();
				cellValue = "<error>";
			}
		}
		
		return cellValue;
	}
	
	private Double getCellValueFromResultSet(int row, int column) throws SCException
	{
		String cellValue = timingsDataResultSet.getCellAsStringWithDefault(row, column + timingsDataTimerColumn, "<error>");
		
		if (!cellValue.equals("<error>"))
		{
			try
			{
				return new Double(Double.parseDouble(cellValue));
			}
			catch (NumberFormatException nfe)
			{
				nfe.printStackTrace();
			}
		}
		
		return null;
	}

	private void checkRange(int row, int idColumn) throws SCException
	{
		String cellValue;
		String metricName;
		double value;
		
		int resultSetColumn = idColumn + 1;
		
		double iterationsCount = 0;
		double responseTimeAvg = 0;
		
		//for (int metricsColumn = resultSetColumn - (showSegments?3:2); metricsColumn<COLUMN_COUNT; metricsColumn = ++resultSetColumn - (showSegments?3:2))
		for (int metricsColumn = resultSetColumn - timingsDataTimerColumn; metricsColumn<COLUMN_COUNT; metricsColumn = ++resultSetColumn - timingsDataTimerColumn)
		{
			cellValue = timingsDataResultSet.getCellAsStringWithDefault(row, resultSetColumn, "<error>");
			
			if (!cellValue.equals("<error>"))
			{
				metricName = column2Metric.get(new Integer(metricsColumn)).id;
				
				try
				{
					value = Double.parseDouble(cellValue);
					
					if (metricName.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID) || metricName.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_FAIL_ID))
					{
						if (metricName.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID))
							iterationsCount = value;
						
						if (value > maxIterations)
							maxIterations = value;
						
						if (value < minIterations)
							minIterations = value;
						
						//if (value == 0 && metricName.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID))
						//	break;	 // If there are no iterations, we might as well abandon this row of data
					}
					else if (metricName.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID))
					{
						if (value > maxAgents)
							maxAgents = value;
						
						if (value < minAgents)
							minAgents = value;
					}
					else if (metricName.equalsIgnoreCase(StppdbMetrics.MET_APIS_FAIL_ID))
					{
						if (value > maxFailedApis)
							maxFailedApis = value;
						
						if (value < minFailedApis)
							minFailedApis = value;
					}
					else if (metricName.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID) || metricName.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID) || metricName.equalsIgnoreCase(StppdbMetrics.MET_FINI_CONC_ID))
					{
						if (value > maxConcurrency)
							maxConcurrency = value;
						
						if (value < minConcurrency)
							minConcurrency = value;
					}
					else if (metricName.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID) || metricName.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID) || metricName.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
					{
						if (value > maxThroughput)
							maxThroughput = value;
						
						if (value < minThroughput)
							minThroughput = value;
					}
					else if (metricName.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID) || metricName.equalsIgnoreCase(StppdbMetrics.MET_WAIT_TIME_ID))
					{
						if (metricName.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID) && column2Aggregation.get(new Integer(metricsColumn)).equals(StppdbMetrics.AGG_AVG_ID))
							responseTimeAvg = value;

						if (value > maxResponseTime)
							maxResponseTime = value;
						
						if (value < minResponseTime)
							minResponseTime = value;
					}
				}
				catch (Exception ignore){}
			}
		}
		
		if (period > 0)
		{
			value = iterationsCount/period; // throughput (iterations per unit-time)
		
			if (value > maxThroughput)
				maxThroughput = value;
			if (value < minThroughput)
				minThroughput = value;
			
			value = value * responseTimeAvg;	// concurrency (throughput * response-time)
			
			if (value > maxConcurrency)
				maxConcurrency = value;
			if (value < minConcurrency)
				minConcurrency = value;
		}
	}
	
	/**
	 * Creates and returns a hashtable of strings (which identify metrics/aggregations) with associated Double values for those metrics/aggregations
	 * for the specified time period.
	 * 
	 * Note: the indicatedPeriod must match the identifying period timestamp of one of the Periods in the model.
	 * Note: the aggregationPeriod should perhaps not really be needed, however the TimersModel does not yet, strictly speaking, really know what the aggregation period is.
	 * 
	 * @param indicatedPeriod the identifying timestamp of the period whose values are to be indicated
	 * @param aggregationPeriod the aggregationPeriod used when calculating throughput and concurrency based on aggregationPeriod, iterations-count and response-time-avg.
	 * @return a hashtable of strings (which identify metrics/aggregations) with associated Double values for those metrics/aggregations, for the specified time period.
	 */
	public Hashtable<Long, Hashtable<String, Double>> indicate(double indicatedPeriod, int aggregationPeriod)
	{
		//System.out.println("\n" + getClass().getSimpleName() + ".indicate(" + indicatedValue + ", [" + reportMetrics.serialise() + "])");
		
		Hashtable<Long, Hashtable<String, Double>> result = new Hashtable<Long, Hashtable<String, Double>>();	// This is the hash of indicated values that we'll return
		
		// Check if the indicated value has changed and, if so, update the indicatedTimers hash.
		if (indicatedPeriod != this.indicatedPeriod)
		{
			this.indicatedPeriod = indicatedPeriod;
			refreshIndicatedTimers();
		}
		
		// Now loop through the indicatedTimers hash, adding appropriate values to the results hash as we go.
		Enumeration<Long> timerIds = indicatedTimerRows.keys();
		while (timerIds.hasMoreElements())
		{
			Long timerId = timerIds.nextElement();
			int row = indicatedTimerRows.get(timerId);
			
			//System.out.println("Timer Id = " + timerId.longValue() + " - Row = " + row );
			
			Hashtable<String, Double> metricValues = new Hashtable<String, Double>();
			result.put(timerId, metricValues);
			
			//StppdbMetric [] metrics = reportMetrics.metrics;
			StppdbMetrics selectedMetrics = runWidget != null ? runWidget.getMetrics(MetricsTable.GRAPH_MODE) : reportMetrics;	// We choose GRAPH_MODE here because we assume indicate() is only called by StatCon (never by TimersTree). 
			
			for (int i=0; i<selectedMetrics.metrics.length; i++)
			{
				StppdbMetric selectedMetric = selectedMetrics.metrics[i];
				
				if (selectedMetrics.includes(selectedMetric.id))
				{
					String useAgg = null;
					
					if (selectedMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_CNT_ID) && reportMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_CNT_ID))
					{
						// This should cover iterations, failed-iterations, agents, concurrency, and throughput (when specified in both selectedMetrics and reportMetrics).
						useAgg = StppdbMetrics.AGG_CNT_ID;
					}
					else
					{
						if (	selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID) ||
								selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_WAIT_TIME_ID) || 
								selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_APIS_FAIL_ID) ||
								selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID) ||
								selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_FINI_CONC_ID) ||
								selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID) ||
								selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
						{
							if (selectedMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_AVG_ID) && reportMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_AVG_ID))
								useAgg = StppdbMetrics.AGG_AVG_ID;
							else if (selectedMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_MAX_ID) && reportMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_MAX_ID))
								useAgg = StppdbMetrics.AGG_MAX_ID;
							else if (selectedMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_MAX_ID) && reportMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_MIN_ID))
								useAgg = StppdbMetrics.AGG_MIN_ID;
							else
							{
								//System.out.println("Cannot find indicated value for " + selectedMetric.id);
							}
						}
						else if (selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID))
						{
							if (reportMetrics.includes(StppdbMetrics.MET_ITRNS_ID) && reportMetrics.includes(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_AVG_ID))
								useAgg = StppdbMetrics.MET_CONCURRENCY_ID;	// Note: We're using concurrency here, which is normally a metric identifier, to represent an aggregation.
						}
						else if (selectedMetric.id.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID))
						{
							if (reportMetrics.includes(StppdbMetrics.MET_ITRNS_ID) && reportMetrics.includes(StppdbMetrics.MET_RESP_TIME_ID, StppdbMetrics.AGG_AVG_ID))
								useAgg = StppdbMetrics.MET_THROUGHPUT_ID; // Note: We're using throughput here, which is normally a metric identifier, to represent an aggregation.
						}
					}

					/*
					if (reportMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_CNT_ID))
						useAgg = StppdbMetrics.AGG_CNT_ID;
					else if (reportMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_AVG_ID))
						useAgg = StppdbMetrics.AGG_AVG_ID;
					else if (reportMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_MAX_ID))
						useAgg = StppdbMetrics.AGG_MAX_ID;
					else if (reportMetrics.includes(selectedMetric.id, StppdbMetrics.AGG_MIN_ID))
						useAgg = StppdbMetrics.AGG_MIN_ID;
					*/
	 
					if (useAgg != null)
					{
						//System.out.println("\tMetric: " + selectedMetric.id + " - Aggregation:" + useAgg);
						
						Enumeration<Integer> columns = column2Aggregation.keys();
						Integer column = null;
						boolean found = false;
						Double value = null;
						
						if (useAgg.equals(StppdbMetrics.MET_CONCURRENCY_ID) || useAgg.equals(StppdbMetrics.MET_THROUGHPUT_ID))
						{
							// Loop through the columns, looking for the iterations count and average response-time (from which we calculate throughput and concurrency).
							Double responseTime = null;
							Double iterations = null;
							
							while (columns.hasMoreElements() && !found)
							{
								column = columns.nextElement();
								
								try
								{
									if (column2Metric.get(column).id.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID) && column2Aggregation.get(column).equalsIgnoreCase(StppdbMetrics.AGG_AVG_ID))
									{
										responseTime = getCellValueFromResultSet(row, column.intValue());
										
										//String metricPresentation = getMetricPresentation(row, column.intValue());
										//System.out.println("\t\tResponseTime: " + (metricPresentation.equals("") ? "none" : metricPresentation));
									}
									else if (column2Metric.get(column).id.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID) && column2Aggregation.get(column).equalsIgnoreCase(StppdbMetrics.AGG_CNT_ID))
									{
										iterations = getCellValueFromResultSet(row, column.intValue());
										
										//String metricPresentation = getMetricPresentation(row, column.intValue());
										//System.out.println("\t\tIterations: " + (metricPresentation.equals("") ? "none" : metricPresentation));
									}
								}
								catch (Exception e)
								{
									e.printStackTrace();
								}
								
								if (responseTime != null && iterations != null)
								{
									if (useAgg.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID))
										value = iterations.doubleValue()/aggregationPeriod;
									else if (useAgg.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID))
										value = (iterations.doubleValue()/aggregationPeriod) * responseTime.doubleValue();
									
									//System.out.println("\t\t" + useAgg + ": " + value);
									
									found = true;
								}
							}
						}
						else
						{
							// Loop through the columns, looking for the specified aggregation.
							while (columns.hasMoreElements() && !found)
							{
								column = columns.nextElement();
								
								if (found = column2Metric.get(column).id.equalsIgnoreCase(selectedMetric.id) && column2Aggregation.get(column).equalsIgnoreCase(useAgg))
								{
									try
									{
										value = getCellValueFromResultSet(row, column.intValue());
										
										//String metricPresentation = getMetricPresentation(row, column.intValue());
										//System.out.println("\t\tValue: " + (metricPresentation.equals("") ? "none" : metricPresentation));
									}
									catch (Exception e)
									{
										e.printStackTrace();
									}
								}
							}
						}
						
						if (found)
						{
							//Double value = getCellValueFromResultSet(row, column.intValue());
							
							if (value != null)
								metricValues.put(selectedMetric.id, value);
								
							//String metricPresentation = getMetricPresentation(row, column.intValue());
							//System.out.println("\t\tValue: " + (metricPresentation.equals("") ? "none" : metricPresentation));
						}

					}
				}
			}
		}
		
		return result;
	}
	
	void refreshIndicatedTimers()
	{
		indicatedTimerRows.clear();
		
		for (int i=0; i<children.size(); i++)
			((Component)children.get(i)).updateIndicatedTimers();
	}
	
	public boolean isTimer(IdsCheckTreeElement element)
	{
		return element instanceof Timer;
	}
	
	public Image getImage()
	{
		return null;
	}
	
	public CtmRun getRun()
	{
		return run;
	}
	
	public double getMinTime()
	{
		return minTime;
	}
	
	public double getMaxTime()
	{
		return maxTime;
	}
	
	public double getMinDataTime()
	{
		return minDataTime;
	}
	
	public double getMaxDataTime()
	{
		return maxDataTime;
	}

	public int getPeriod()
	{
		return period;
	}
	
	public double getMinConcurrency()
	{
		return minConcurrency;
	}
	
	public double getMaxConcurrency()
	{
		return maxConcurrency;
	}
	
	public double getMinThroughput()
	{
		return minThroughput;
	}
	
	public double getMaxThroughput()
	{
		return maxThroughput;
	}

	public double getMinIterations()
	{
		return minIterations;
	}
	
	public double getMaxIterations()
	{
		return maxIterations;
	}

	public double getMinAgents()
	{
		return minAgents;
	}
	
	public double getMaxAgents()
	{
		return maxAgents;
	}

	public double getMinFailedApis()
	{
		return minFailedApis;
	}
	
	public double getMaxFailedApis()
	{
		return maxFailedApis;
	}

	public double getMinResponseTime()
	{
		return minResponseTime;
	}
	
	public double getMaxResponseTime()
	{
		return maxResponseTime;
	}
	
	public double getMaxMetric(String metricId, double viewMin, double viewMax)
	{
		return minConcurrency;
	}
}
