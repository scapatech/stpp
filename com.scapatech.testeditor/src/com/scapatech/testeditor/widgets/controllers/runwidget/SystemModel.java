package com.scapatech.testeditor.widgets.controllers.runwidget;

import java.text.DecimalFormat;
import java.util.Hashtable;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbSystemMetrics;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IFilters;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeComponent;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSample;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSection;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSegment;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales.Scales;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.utils.logger.LogStack;

public class SystemModel extends IdsCheckTreeElement
{
	RunWidget runWidget;
	CtmRun run;
	IFilters filters;
	
	boolean showSegments;
		
	StppdbResultSet systemData;
	int rowCount;
	
	double indicatedPeriod;	// A value corresponding to the currently 'indicated' (or selected) time period.
	
	Hashtable<Integer,Integer> metricScales;
	
	long minTime = Long.MAX_VALUE;
	long maxTime = 0;
	
	long minDataTime = Long.MAX_VALUE;
	long maxDataTime = 0;
	
	double scaleMax[] = new double[Scales.SYSTEM_SCALES_COUNT];
	double scaleMin[] = new double[Scales.SYSTEM_SCALES_COUNT];
	
	double minIterations = Double.MAX_VALUE;
	double maxIterations = 0;

	double minAgents = Double.MAX_VALUE;
	double maxAgents = 0;
	
	Hashtable<Long, Hashtable<String, Double>> indicatedSampleValues = new Hashtable<Long, Hashtable<String, Double>> ();
	
	int valAvgColumn = -1;
	int itrnsCntColumn = -1;
	int agntsCntColumn = -1;
	
	public SystemModel(LogStack logStack, CtmRun run, RunWidget runWidget, IFilters filters, StppdbResultSet resultSet, boolean showSegments) throws SCException, ScapaJapiException
	{
		super(null, 0);
		
		this.run = run;
		this.runWidget = runWidget;
		this.filters = filters;
		this.showSegments = showSegments;
		
		for (int i=0; i<Scales.SYSTEM_SCALES_COUNT; i++)
		{
			scaleMax[i] = 0;
			scaleMin[i] = Double.MAX_VALUE;
		}
		
		rowCount = 0;
		
		if (filters.getFilterShowSystem() && filters.getFilterSystemMetricIds().length > 0)
		{
			setStppdbResultSet(resultSet);
			metricScales = runWidget.getMetricScaleIds();
			
			logStack.startMethod(this, "open()");
			open(logStack, 0);
			logStack.finishMethod();
		}
		else
			systemData = new StppdbResultSet("");
	}
	
	public void setStppdbResultSet(StppdbResultSet resultSet) throws SCException
	{
		systemData = resultSet;
		rowCount = resultSet.getRowCount();
		int colCount = resultSet.getColumnCount();
		String [] metAgg;
		
		valAvgColumn = -1;
		itrnsCntColumn = -1;
		agntsCntColumn = -1;
		
		for (int i=showSegments?4:3; i<colCount; i++)
		{
			try
			{
				metAgg = resultSet.getColumnName(i).split(" ");
				
				if (metAgg.length == 2)
				{
					if (metAgg[0].equalsIgnoreCase(StppdbSystemMetrics.MET_SYSTEM_ID) && metAgg[1].equalsIgnoreCase(StppdbMetrics.AGG_AVG_ID))
						valAvgColumn = i;
					else if (metAgg[1].equalsIgnoreCase(StppdbMetrics.AGG_CNT_ID))
					{
						if (metAgg[0].equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID))
							itrnsCntColumn = i;
						else if (metAgg[0].equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID))
							agntsCntColumn = i;
					}
				}
			}
			catch (Exception ignore)
			{
				ignore.printStackTrace();
			}
		}
	}

	public StppdbResultSet getResultSet()
	{
		return systemData;
	}
	
	public int open(LogStack logStack, int row) throws SCException
	{
		//systemData.debug("System Data");
		
		Component component;
		while (row < rowCount)
		{
			children.add(component = new Component(this));
			row = component.open(logStack, row);
		}
		
		return row;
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

	public double getMinValue(int scale)
	{
		return scaleMin[scale];
	}
	
	public double getMaxValue(int scale)
	{
		return scaleMax[scale];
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
	
	/**
	 * Creates and returns a hashtable of hashtables that collectively provide a data-model consisting of a values for a collection of metrics/aggregations for a collection
	 * of System-Metrics, pertaining to a specified time-period.
	 * 
	 * Note: the indicatedPeriod must match the identifying period timestamp of one of the Periods in this SystemModel.
	 * 
	 * @param indicatedPeriod the identifying timestamp of the period whose values are to be retrieved.
	 * @return a hashtable (keyed on System-Metric id as a Long) of hashtables each of which is keyed on a String representing a metric and aggregation and maps to a Double value.
	 */
	public Hashtable<Long, Hashtable<String, Double>> indicate(double indicatedPeriod)
	{
		this.indicatedPeriod = indicatedPeriod;
		refreshIndicatedMetrics();
		return indicatedSampleValues;
	}

	void refreshIndicatedMetrics()
	{
		indicatedSampleValues.clear();
		for (int i=0; i<children.size(); i++)
			((Component)children.get(i)).updateIndicatedMetrics();
	}

	class Component extends IdsCheckTreeComponent
	{
		public Component(IdsCheckTreeElement parent)
		{
			super(parent, 0);
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			id = systemData.getCellAsInt(row, idColumn);
			IdsCheckTreeElement child;
			boolean periodic = filters.getFilterSegmentsMode().equalsIgnoreCase(IFilters.PERIODIC_MODE);
			
			while (row < rowCount && systemData.getCellAsInt(row, idColumn) == id)
			{
				if (periodic)
				{
					children.add(child = new Period(this));
					row = ((Period)child).open(logStack, row);
				}
				else if (showSegments)
				{
					children.add(child = new Segment(this));
					row = ((Segment)child).open(logStack, row);
				}
				else
				{
					children.add(child = new Section(this));
					row = ((Section)child).open(logStack, row);
				}
			}
			
			return row;
		}
		
		public void updateIndicatedMetrics()
		{
			boolean found = false;
			IUITreeElement child;
			
			for (int i=0; i<children.size() && !found; i++)
				if (found = (child = children.get(i)) instanceof Period && (double)((Period)child).getTimestamp() == indicatedPeriod)
					((Period)child).indicateMetrics();
		}
	}
	
	class Segment extends IdsCheckTreeSegment
	{
		public Segment(IdsCheckTreeElement parent)
		{
			super(parent, 1);
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			id = systemData.getCellAsInt(row, idColumn);
			Section section;
			
			while (row < rowCount && systemData.getCellAsInt(row, idColumn) == id && systemData.getCellAsInt(row, idColumn-1) == ((IdsCheckTreeElement)getParent()).getId())
			{
				children.add(section = new Section(this));
				row = section.open(logStack, row);
			}
			
			return row;
		}
	}
	
	class Period extends Segment
	{
		boolean containsData;
		
		public Period(IdsCheckTreeElement parent)
		{
			super(parent);
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			id = systemData.getCellAsLong(row, idColumn);	// The id of a Period is its timestamp
			Section section;
			
			if (id > maxTime)
				maxTime = id;
			
			if (id < minTime)
				minTime = id;
			
			while (row < rowCount && systemData.getCellAsLong(row, idColumn) == id && systemData.getCellAsInt(row, idColumn-1) == ((IdsCheckTreeElement)getParent()).getId())
			{
				children.add(section = new Section(this));
				row = section.open(logStack, row);
				
				if (section.containsData)
					containsData = true;
			}
			
			if (containsData)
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
			return id; 	// The id of a Period is its timestamp
		}

		public String present(LogStack logStack, int column)
		{
			return column == 0 ? ("" + id/1000 + " - " + (id + filters.getFilterPeriodSize())/1000 + " seconds") : "";
		}
		
		public Image getImage()
		{
			return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MARK);
		}
		
		public void indicateMetrics()
		{
			for (int i=0; i<children.size(); i++)
				((Section)children.get(i)).indicateSamples();
		}
	}

	class Section extends IdsCheckTreeSection
	{
		boolean containsData;
		
		public Section(IdsCheckTreeElement parent)
		{
			super(parent, showSegments ? 2 : 1);
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			id = systemData.getCellAsInt(row, idColumn);
			Sample sample;
			
			while (row < rowCount && systemData.getCellAsInt(row, idColumn) == id && (!showSegments || systemData.getCellAsLong(row, idColumn - 1) == ((IdsCheckTreeElement)getParent()).getId()))
			{
				children.add(sample = new Sample(this));
				row = sample.open(logStack, row);
				
				if (sample.containsData)
					containsData = true;
			}
			
			return row;
		}
		
		public void indicateSamples()
		{
			for (int i=0; i<children.size(); i++)
				((Sample)children.get(i)).indicate();
		}
	}
	
	class Sample extends IdsCheckTreeSample
	{
		int row;
		double value;
		int itrns = -1, agnts = -1;
		boolean containsData;
		
		public Sample(IdsCheckTreeElement parent)
		{
			super(parent, showSegments?3:2);
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			this.row = row;
			id = systemData.getCellAsInt(row, idColumn);
			
			if (valAvgColumn > -1)
			{
				String valStr = systemData.getCellAsStringWithDefault(row, valAvgColumn, "<error>");
				
				if (!valStr.equals("<error>"))
					try
					{
						value = Double.parseDouble(valStr);
						
						containsData = true;
						
						Integer scale = metricScales.get(new Integer((int)id));
						
						if (scale != null)
						{
							if (value > scaleMax[scale.intValue()])
								scaleMax[scale.intValue()] = value;
		
							if (value < scaleMin[scale.intValue()])
								scaleMin[scale.intValue()] = value;
						}
					}
					catch (NumberFormatException ignore){}
			}
			
			if (itrnsCntColumn > -1)
			{
				itrns = systemData.getCellAsIntWithDefault(row, itrnsCntColumn, -1);
				
				if (itrns > -1)
				{
					if (itrns > maxIterations)
						maxIterations = itrns;
					
					if (itrns < minIterations)
						minIterations = itrns;
				}
			}
			
			if (agntsCntColumn > -1)
			{
				agnts = systemData.getCellAsIntWithDefault(row, agntsCntColumn, -1);
				
				if (agnts > -1)
				{
					if (agnts > maxAgents)
						maxAgents = agnts;
					
					if (agnts < minAgents)
						minAgents = agnts;
				}
			}

			return row + 1;
		}
		
		public String present(LogStack logStack, int column)
		{
			if (column == 0)
				return super.present(logStack, 0);
			
			try
			{
				return getMetricPresentation(row, column);
			}
			catch (SCException e)
			{
				return "<internal_error>";
			}
		}
		
		public void indicate()
		{
			Hashtable<String, Double> metrics = new Hashtable<String, Double>();
			
			indicatedSampleValues.put(new Long(id), metrics);
			
			if (valAvgColumn > -1)
				metrics.put(StppdbSystemMetrics.MET_SYSTEM_ID, new Double(value));
			
			if (itrnsCntColumn > -1 && itrns > -1)
				metrics.put(StppdbMetrics.MET_ITRNS_ID, new Double(itrns));

			if (agntsCntColumn > -1 && agnts > -1)
				metrics.put(StppdbMetrics.MET_AGNTS_ID, new Double(agnts));
		}
	}
	
	private String getMetricPresentation(int row, int column) throws SCException
	{
		String cellValue = systemData.getCellAsString(row, column + (showSegments?3:2));
		
		try
		{
			cellValue = new DecimalFormat("#.##").format(cellValue == null ? 0 : Double.parseDouble(cellValue));
		}
		catch (NumberFormatException nfe)
		{
			nfe.printStackTrace();
			cellValue = "<error>";
		}
		
		return cellValue;
	}
}
