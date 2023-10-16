package com.scapatech.testeditor.widgets.controllers.runwidget.filters.timers;

import java.awt.Color;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Random;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTree;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeComponent;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeScript;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSection;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeTimer;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.FiltersWidget;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.properties.UIRGBProperty;
import com.scapatech.utils.json.JSONArray;
import com.scapatech.utils.json.JSONObject;
import com.scapatech.utils.logger.LogStack;

public class TimersCheckTree extends IdsCheckTree
{
	static final String TIMERS = "Timers";
	static final String TIMER = "Timer";
	static final String METRIC = "metric";
	static final String COLOUR = "colour";
	static final String COLOURS = "Colours";
	static final String NAME = "name";
	
	final Random randomColours = new Random(0);
	
	Hashtable<Integer, RGB> timerColours = new Hashtable<Integer, RGB>();
	
	TreebleColumn [] columns = new TreebleColumn[]{	new TreebleColumn("Timers", TreebleColumn.EXPAND_AUTO, false),
													new TreebleColumn("", TreebleColumn.EXPAND_USER, false, 40)};
	
	int [] filteredSectionTypeIds;
	int [] filteredComponentIds;
	int [] filteredScriptIds;
	
	public TimersCheckTree(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, true, true);
		
		getTreeViewer().getTree().setHeaderVisible(true);
		getTreeViewer().getTree().setLinesVisible(true);
	}
	
	public String getQueryName()
	{
		return "Timers";
	}
	
	public TreebleColumn[] getColumns()
	{
		return columns;
	}
	
	public int getColumnType(Object element, int column)
	{
		return column == 1 && (element instanceof IColour) ? Treeble.COLOR : super.getColumnType(columns, column);
	}
	
	public String getColumnToolTipText(int column)
	{
		switch (column)
		{
		case 0:
			return "Timers - Each Component has a Timer for each of it's 3 main API sequences (Initialisation, Main-Loop, and Finalisation), which may in-turn contain sub-sequence-timers and/or external (Script) timers.";
		case 1:
			return "Colour - Each Timer can be allocated a colour which is used as a base-colour in the graphical presentation of all its Timer-Metrics.";
		default:
			return super.getColumnToolTipText(column);
		}
	}
	
	public String getSQL(LogStack logStack) 
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n");
		sql.append("\tComponentId,\n");
		sql.append("\tSectionId,\n");
		sql.append("\tTimerId\n");
		sql.append("FROM\n");
		sql.append("\tTimers\n");
		sql.append("\tJOIN Sections USING (SectionId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRuns.RunGuid=" + getRunGuid() + "\n");
		sql.append("ORDER BY\n");
		sql.append("\tComponentId,\n\tSectionId,\n\tTimerId");

		return sql.toString();
	}

	public IdsCheckTreeElement createModel(LogStack logStack) throws SCException
	{
		/*
		if (resultSet != null)
		{
			System.out.println(getClass().getSimpleName());
			System.out.println("====================");
			System.out.println(resultSet.getFormattedResultSet("csv"));
			System.out.println("");
		}
		*/
		
		return new TimersModel(logStack);
	}
	
	protected String getResultSetStructureString() throws SCException
	{
		StringBuffer structure = new StringBuffer();
		
		int row = 0;
		int rowCount = resultSet.getRowCount();
		int colCount = resultSet.getColumnCount();
		
		while(row < rowCount)
		{
			for (int i=0; i<colCount && i<4; i++)
				structure.append(resultSet.getCellAsIntWithDefault(row, i, 0));
			
			row++;
		}
		
		return structure.toString();
	}

	public int [] getCheckedComponentTimerIds(int componentId)
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getCheckedComponentTimerIds(componentId);
		else
			return new int[0];
	}
	
	public int [] getCheckedSectionTimerIds(int sectionId)
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getCheckedSectionTimerIds(sectionId);
		else
			return new int[0];
	}
	
	public int getTotalTimerId(int sectionTypeId)
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getTotalTimerId(sectionTypeId);
		else
			return 0;
	}
	
	public int [] getCheckedTimerIds()
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getCheckedTimerIds();
		else
			return new int[0];
	}
	
	public int  getSelectedTimerId()
	{
		Object selected = getSelectedObject();
		
		if (selected != null)
			if (selected instanceof Timer)
				return (int)((Timer)selected).getId();
			else if (selected instanceof Section && ((Section)selected).isTargetIdType())
				return (int)((Section)selected).getTotalTimerId();
		
		return 0;
	}
	
	public RGB getRGBValue(Object object, int columnIndex)
	{
		return columnIndex == 1 && object instanceof IColour ? ((IColour)object).getColour() : super.getRGBValue(object, columnIndex); 
	}
	
	public void setRGBValue(Object element, int column, RGB rgb) throws InvalidTreeTableValueException
	{
		if (column == 1 && element instanceof IColour)
		{
			((IColour)element).setColour(rgb);
			
			super.setRGBValue(element, column, rgb); // Call the super method (to clear the Treeble's image cache).
			
			boolean useConch = false;
			boolean gotConch = false;
			CtmRun run = parentRunWidget.getRun();

			try
			{
				if (useConch)
				{
					run.getCtmControllers().requestConch(setRGBValueLogStack.methodDesc());
					gotConch = true;
				}
				
				parentRunWidget.updateStats(setRGBValueLogStack, false);
				//parentRunWidget.updateTable(false);
				
				getSettings().save();
			}
			catch (Throwable t)
			{
				parentRunWidget.reportUIFailure(t);
			}
			
			if (gotConch)
				run.getCtmControllers().relinquishConch(setRGBValueLogStack.methodDesc(), false);
		}
	}
	
	public String getTimersColoursJSON()
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getTimersColoursJSON();
		else
			return "[]";
	}
	
	public String getTimersColoursJSON(String [] metricIds)
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getTimersColoursJSON(metricIds);
		else
			return "[]";
	}
	
	public RGB getTimerColor(long timerId, String metricId, String aggregationId)
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getTimerColour(timerId, metricId, aggregationId);
		else
			return new RGB(255,0,0);
	}
	
	public RGB getControlColour(long componentId, String metricId)
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getControlColour(componentId, metricId);
		else
			return null;
	}
	
	public String getCheckedTimersNamesJSON(LogStack logStack)
	{
		if (element != null && element instanceof TimersModel)
			return ((TimersModel)element).getCheckedTimersNamesJSON(logStack);
		else
			return "[]";
	}

	class TimersModel extends IdsCheckTreeElement
	{
		public TimersModel(LogStack logStack) throws SCException
		{
			super(null, 0);
			
			filteredSectionTypeIds = parentRunWidget.getFilters().getFilterSectionTypeIds(true);
			filteredComponentIds = parentRunWidget.getFilters().getFilterComponentIds();
			filteredScriptIds = parentRunWidget.getFilters().getFilterScriptIds();
			
			logStack.startMethod(this, "open()");
			open(logStack, 0);
			logStack.finishMethod();
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			while (row < resultSet.getRowCount())
			{
				IdsCheckTreeElement element = resultSet.getCellAsIntWithDefault(row, 0, 0) == 0 ? new Timer(this) : new Component(this);
				
				row = element.open(logStack, row);
				
				children.add(element);
			}
			
			return row;
		}
		
		public int [] getCheckedTimerIds()
		{
			ArrayList<Integer> checkedTimerIds = new ArrayList<Integer>();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getCheckedTimerIds(checkedTimerIds);
			
			int [] result = new int[checkedTimerIds.size()];
			
			for (int i=0; i<result.length; i++)
				result[i] = checkedTimerIds.get(i).intValue();
			
			return result;
		}

		public int [] getCheckedComponentTimerIds(int componentId)
		{
			ArrayList<Integer> checkedComponentTimerIds = new ArrayList<Integer>();
			
			boolean foundBranch = false;
			for (int i=0; i<children.size() && !foundBranch; i++)
				if ((foundBranch = ((Component)children.get(i)).getId() == componentId))
					((Component)children.get(i)).getCheckedTimerIds(checkedComponentTimerIds);
			
			int [] result = new int[checkedComponentTimerIds.size()];
			
			for (int i=0; i<result.length; i++)
				result[i] = checkedComponentTimerIds.get(i).intValue();
			
			return result;
		}
		
		public int [] getCheckedSectionTimerIds(int sectionId)
		{
			ArrayList<Integer> checkedSectionTimerIds = new ArrayList<Integer>();
			
			boolean foundBranch = false;
			for (int i=0; i<children.size() && !foundBranch; i++)
				((Component)children.get(i)).getCheckedSectionTimerIds(sectionId, checkedSectionTimerIds);
			
			int [] result = new int[checkedSectionTimerIds.size()];
			
			for (int i=0; i<result.length; i++)
				result[i] = checkedSectionTimerIds.get(i).intValue();
			
			return result;
		}
		
		public int getTotalTimerId(int sectionTypeId)
		{
			int totalTimerId = -1;
			
			for (int i=0; i<children.size() && totalTimerId < 0; i++)
				totalTimerId = ((Component)children.get(i)).getTotalTimerId(sectionTypeId);
			
			return totalTimerId;
		}

		public CtmRun getRun()
		{
			return parentRunWidget.getRun();
		}
		
		public StppdbResultSet getResultSet()
		{
			return resultSet;
		}
		
		public String getCheckedTimersNamesJSON(LogStack logStack)
		{
			JSONArray data = new JSONArray();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getCheckedTimersNamesJSON(logStack, data);
			
			return data.toString();
		}
		
		public String getTimersColoursJSON()
		{
			JSONArray data = new JSONArray();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getTimersColoursJSON(data);
			
			return data.toString();
		}

		public String getTimersColoursJSON(String [] metricIds)
		{
			JSONArray data = new JSONArray();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getTimersColoursJSON(data, metricIds);
			
			return data.toString();
		}
		
		public RGB getTimerColour(long timerId, String metricId, String aggregationId)
		{
			RGB rgb = null;
			for (int i=0; i<children.size() && rgb == null; i++)
				rgb = ((Component)children.get(i)).getTimerColour(timerId, metricId, aggregationId);
			
			return rgb;
		}
		
		public RGB getControlColour(long componentId, String metricId)
		{
			RGB rgb = null;
			
			for (int i=0; i<children.size() && rgb == null; i++)
				if (((Component)children.get(i)).getId() == componentId)
				{
					rgb = ((Component)children.get(i)).getControlColour(metricId);
					break;
				}
			
			return rgb;
		}

		public void getDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getDialogSettings(settings);
		}

		public void putDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).putDialogSettings(settings);
		}
	}
	
	class Component extends IdsCheckTreeComponent
	{
		public Component(IdsCheckTreeElement parent)
		{
			super(parent, 0);
			checked = true;
		}

		public boolean isTargetIdType()
		{
			return false;
		}
		
		public boolean isFiltered()
		{
			for (int i=0; i<filteredComponentIds.length; i++)
				if ((int)id == filteredComponentIds[i])
					return true;
			return false;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			id = resultSet.getCellAsInt(row, idColumn);
			Section section;
			int sectionId;
			int parentId;
			
			while (row < resultSet.getRowCount() && resultSet.getCellAsInt(row, idColumn) == id)
			{
				sectionId = resultSet.getCellAsInt(row, 1);

				parentId = getRun().helper.getScriptParent(logStack, sectionId);
				
				if (parentId > 0)
				{
					// Must be a Script if it has a parent.
					
					int rowCache = row;
					
					for (int i=0; i<children.size() && row == rowCache; i++)
						if (((Section)children.get(i)).getId() == parentId)
						{
							Section parentSection = (Section)children.get(i); 
							Script script = new Script(parentSection);
							row = script.open(logStack, row);
							parentSection.add(script);
						}
					
					if (rowCache == row) // Means we didn't find the Script's parent Section (shouldn't really happen, but...)
					{
						TestEditorPlugin.DBG.warning(TimersCheckTree.class.getSimpleName() + "Unaccompanied Minor (could not find Script " + id + "'s parent Section (" + parentId + ") - ignoring invalid Script row)");
						row++;
					}
				}
				else
				{
					// Otherwise, must be a root Section
					
					children.add(section = new Section(this));
					row = section.open(logStack, row);
				}
			}
			
			return row;
		}
		
		public void getCheckedTimerIds(ArrayList<Integer> checkedTimerIds)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Section)children.get(i)).getCheckedTimerIds(checkedTimerIds);
		}
		
		public void getCheckedSectionTimerIds(int sectionId, ArrayList<Integer> checkedSectionTimerIds)
		{
			if (isChecked() && isFiltered())
			{
				boolean foundBranch = false;
				for (int i=0; i<children.size() && !foundBranch; i++)
					if ((foundBranch = ((Section)children.get(i)).getId() == sectionId))
						((Section)children.get(i)).getCheckedTimerIds(checkedSectionTimerIds);
			}
		}
		
		public int getTotalTimerId(int sectionTypeId)
		{
			if (isFiltered())
				for (int i=0; i<children.size(); i++)
					if (((Section)children.get(i)).getSectionTypeId() == sectionTypeId)
						return (int)((Section)children.get(i)).getTotalTimerId();
			
			return -1;
		}

		public void getCheckedTimersNamesJSON(LogStack logStack, JSONArray data)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Section)children.get(i)).getCheckedTimersNamesJSON(logStack, data);
		}

		public void getTimersColoursJSON(JSONArray data)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Section)children.get(i)).getTimersColoursJSON(data);
		}

		public void getTimersColoursJSON(JSONArray data, String [] metricIds)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Section)children.get(i)).getTimersColoursJSON(data, metricIds);
		}
		
		public RGB getTimerColour(long timerId, String metricId, String aggregationId)
		{
			RGB rgb = null;
			for (int i=0; i<children.size() && rgb == null; i++)
				rgb = ((Section)children.get(i)).getTimerColour(timerId, metricId, aggregationId);
			
			return rgb;
		}
		
		public RGB getControlColour(String metricId)
		{
			RGB rgb = null;

			LogStack logStack = new LogStack(this, "getControlColour()");
			for (int i=0; i<children.size(); i++)
				if (getRun().helper.getSectionTypeId(logStack, (int)((Section)children.get(i)).getId()) == 2)
				{
					rgb = ((Section)children.get(i)).getControlColour(metricId);
					break;
				}
			
			return rgb;
		}
		
		public void getDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Section)children.get(i)).getDialogSettings(settings);
		}
		
		public void putDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Section)children.get(i)).putDialogSettings(settings);
		}
	}
	
	class Section extends IdsCheckTreeSection implements IColour
	{
		Timer totalTimer;	// As well as the the section itself, this node is also used to represent its Total/Section Timer
		
		public Section(IdsCheckTreeElement parent)
		{
			super(parent, 1);
			checked = true;
		}

		public boolean isTargetIdType()
		{
			return totalTimer != null;
		}
		
		public boolean isFiltered()
		{
			for (int i=0; i<filteredSectionTypeIds.length; i++)
				if (getSectionTypeId() == filteredSectionTypeIds[i])
					return true;

			return false;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			id = resultSet.getCellAsInt(row, idColumn);

			while (row < resultSet.getRowCount() && resultSet.getCellAsInt(row, idColumn) == id)
			{
				Timer timer = new Timer(this);
				
				row = timer.open(logStack, row);
				
				if (!getRun().helper.isTimerSubSequence(logStack, (int)timer.getId()))
				{
					totalTimer = timer;
					isTimer = true;
				}
				else
					children.add(timer);
			}
			
			return row;
		}
		
		public void add(Script script)
		{
			children.add(script);
		}
		
		public long getTotalTimerId()
		{
			return totalTimer != null ? totalTimer.getId() : -1;
		}
		
		public void setColour(RGB rgb)
		{
			if (totalTimer != null)
			{
				timerColours.put(new Integer((int)getTotalTimerId()), rgb);
				getSettings().save();
			}
		}
		
		public RGB getColour()
		{
			if (totalTimer != null)
			{
				Integer key = new Integer((int)getTotalTimerId());
				RGB rgb = timerColours.get(key);
				
				if (rgb == null)
					timerColours.put(key, rgb = defaultColour());
				
				return rgb;
			}
			return new RGB(255,0,0);
		}
		
		public RGB getMetricColour(String metric)
		{
			return getTimerMetricColour(getColour(), metric);
		}

		public void getCheckedTimerIds(ArrayList<Integer> checkedTimerIds)
		{
			if (isFiltered())
			{
				if (totalTimer != null && isChecked())
					checkedTimerIds.add(new Integer((int)totalTimer.getId()));
				
				for (int i=0; i<children.size(); i++)
					if (children.get(i) instanceof Timer)
					{
						if (((Timer)children.get(i)).isChecked())
							checkedTimerIds.add(new Integer((int)((Timer)children.get(i)).getId()));
					}
					else if (children.get(i) instanceof Script)
						((Script)children.get(i)).getCheckedTimerIds(checkedTimerIds);
			}
		}
		
		public void getTotalTimerIds(ArrayList<Integer> timerIds)
		{
			if (isFiltered())
				if (totalTimer != null)
					timerIds.add(new Integer((int)totalTimer.getId()));
		}

		public void getCheckedTimersNamesJSON(LogStack logStack, JSONArray data)
		{
			if (isFiltered())
			{
				if (isChecked())
				{
					long id = getTotalTimerId();
					if (id > 0)
					{
						JSONObject timer = new JSONObject();
						timer.put(TIMER, id);
						timer.put(NAME, present(logStack, 0));
						data.put(timer);
					}
				}
				
				for (int i=0; i<children.size(); i++)
					if (children.get(i) instanceof Timer)
						((Timer)children.get(i)).getCheckedTimersNamesJSON(logStack, data);
					else if (children.get(i) instanceof Script)
						((Script)children.get(i)).getCheckedTimersNamesJSON(logStack, data);
			}
		}


		public void getTimersColoursJSON(JSONArray data)
		{
			if (isFiltered())
			{
				if (isChecked())
				{
					long id = getTotalTimerId();
					if (id > 0)
					{
						JSONObject timer = new JSONObject();
						timer.put(TIMER, id);
						jsonAddColour(getColour(), timer);
						data.put(timer);
					}
				}
	
				for (int i=0; i<children.size(); i++)
					if (children.get(i) instanceof Timer)
						((Timer)children.get(i)).getTimersColoursJSON(data);
					else if (children.get(i) instanceof Script)
						((Script)children.get(i)).getTimersColoursJSON(data);
			}
		}

		public void getTimersColoursJSON(JSONArray data, String [] metricIds)
		{
			if (isFiltered())
			{
				if (isChecked() && totalTimer != null)
					jsonAddTimer(totalTimer, metricIds, data);
	
				for (int i=0; i<children.size(); i++)
					if (children.get(i) instanceof Timer)
						((Timer)children.get(i)).getTimersColoursJSON(data, metricIds);
					else if (children.get(i) instanceof Script)
						((Script)children.get(i)).getTimersColoursJSON(data, metricIds);
			}
		}
		
		public RGB getTimerColour(long timerId, String metricId, String aggregationId)
		{
			RGB rgb = null;
			
			if (totalTimer != null && timerId == totalTimer.getId())
				rgb = totalTimer.getMetricColour(metricId);
			
			for (int i=0; i<children.size() && rgb == null; i++)
				if (children.get(i) instanceof Timer)
					rgb = ((Timer)children.get(i)).getTimerColour(timerId, metricId, aggregationId);
				else if (children.get(i) instanceof Script)
					rgb = ((Script)children.get(i)).getTimerColour(timerId, metricId, aggregationId);

			return rgb;
		}

		public RGB getControlColour(String metricId)
		{
			RGB rgb = null;
			
			if (totalTimer != null)
				rgb = totalTimer.getMetricColour(metricId);
			
			return rgb;
		}

		public void getDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				if (children.get(i) instanceof Timer)
					((Timer)children.get(i)).getDialogSettings(settings);
				else if (children.get(i) instanceof Script)
					((Script)children.get(i)).getDialogSettings(settings);;
		}

		public void putDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				if (children.get(i) instanceof Timer)
					((Timer)children.get(i)).putDialogSettings(settings);
				else if (children.get(i) instanceof Script)
					((Script)children.get(i)).putDialogSettings(settings);;
		}
	}

	class Script extends IdsCheckTreeScript
	{
		public Script(IdsCheckTreeElement parent)
		{
			super(parent, 1);
			checked = true;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			id = resultSet.getCellAsInt(row, idColumn);

			while (row < resultSet.getRowCount() && resultSet.getCellAsInt(row, idColumn) == id)
			{
				Timer timer = new Timer(this);
				
				row = timer.open(logStack, row);
				
				children.add(timer);
			}

			return row;
		}
		
		public boolean isFiltered()
		{
			for (int i=0; i<filteredScriptIds.length; i++)
				if (id == filteredScriptIds[i])
					return true;

			return false;
		}

		public void getCheckedTimerIds(ArrayList<Integer> checkedTimerIds)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					if (children.get(i) instanceof Timer)
						if (((Timer)children.get(i)).isChecked())
							checkedTimerIds.add(new Integer((int)((Timer)children.get(i)).getId()));
		}
		
		public void getCheckedTimersNamesJSON(LogStack logStack, JSONArray data)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Timer)children.get(i)).getCheckedTimersNamesJSON(logStack, data);
		}
		
		public void getTimersColoursJSON(JSONArray data)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Timer)children.get(i)).getTimersColoursJSON(data);
		}

		public void getTimersColoursJSON(JSONArray data, String [] metricIds)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Timer)children.get(i)).getTimersColoursJSON(data, metricIds);
		}
		
		public RGB getTimerColour(long timerId, String metricId, String aggregationId)
		{
			RGB rgb = null;
			for (int i=0; i<children.size() && rgb == null; i++)
				rgb = ((Timer)children.get(i)).getTimerColour(timerId, metricId, aggregationId);
			
			return rgb;
		}
		
		public void getDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Timer)children.get(i)).getDialogSettings(settings);
		}
		
		public void putDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Timer)children.get(i)).putDialogSettings(settings);
		}
		
		public boolean canHaveGrandchildren()
		{
			return false;
		}
	}

	class Timer extends IdsCheckTreeTimer implements IColour
	{
		public Timer(IdsCheckTreeElement parent)
		{
			super(parent, 2);
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			id = resultSet.getCellAsInt(row, idColumn);
			
			configure(getRun().helper.isTimerScriptBased(logStack, (int)id), getRun().helper.isTimerEventBased(logStack, (int)id));
			
			return row + 1;
		}
		
		public String present(LogStack logStack, int column)
		{
			return column == 1 ? "red" : super.present(logStack, column);
		}
		
		public void setColour(RGB rgb)
		{
			timerColours.put(new Integer((int)id), rgb);
			getSettings().save();
		}
		
		public RGB getColour()
		{
			Integer key = new Integer((int)id);
			RGB rgb = timerColours.get(key);
			
			if (rgb == null)
				timerColours.put(key, rgb = defaultColour());
			
			return rgb;
		}
		
		public RGB getMetricColour(String metric)
		{
			return getTimerMetricColour(getColour(), metric);
		}
		
		public void getCheckedTimersNamesJSON(LogStack logStack, JSONArray data)
		{
			if (isChecked())
			{
				JSONObject timer = new JSONObject();
				timer.put(TIMER, id);
				timer.put(NAME, present(logStack, 0));
				data.put(timer);
			}
		}
		
		public void getTimersColoursJSON(JSONArray data)
		{
			if (isChecked())
			{
				JSONObject timer = new JSONObject();
				timer.put(TIMER, id);
				jsonAddColour(getColour(), timer);
				data.put(timer);
			}
		}
		
		public void getTimersColoursJSON(JSONArray data, String [] metricIds)
		{
			if (isChecked())
				jsonAddTimer(this, metricIds, data);
		}
		
		public RGB getTimerColour(long timerId, String metricId, String aggregationId)
		{
			RGB rgb = null;
			
			if (timerId == getId())
				rgb = getMetricColour(metricId);

			return rgb;
		}

		public void getDialogSettings(IDialogSettings settings)
		{
			IDialogSettings timerSettings = settings.addNewSection("" + id);

			timerSettings.put(COLOUR, UIRGBProperty.rgb2String(getColour()));
		}
		
		public void putDialogSettings(IDialogSettings settings)
		{
			IDialogSettings timerSettings = settings.getSection("" + id);
			
			if (timerSettings != null)
				setColour(UIRGBProperty.string2RGB(timerSettings.get(COLOUR)));
		}
		
		public boolean canHaveChildren()
		{
			return false;
		}
	}
	
	void jsonAddTimer(Timer t, String [] metricIds, JSONArray parent)
	{
		JSONArray metricColours = new JSONArray();
		
		JSONObject timer = new JSONObject();
		timer.put(TIMER, t.getId());
		
		JSONObject metricColour;
		metricColour = new JSONObject();
		metricColour.put(METRIC,  "");
		jsonAddColour(t.getColour(), metricColour);
		metricColours.put(metricColour);
			
		if (metricIds.length > 0)
		{
			String metricId;
			
			for (int i=0; i<metricIds.length; i++)
			{
				metricColour = new JSONObject();
				metricColour.put(METRIC, metricId = metricIds[i]);
				jsonAddColour(t.getMetricColour(metricId), metricColour);
				metricColours.put(metricColour);
			}
		}
		
		timer.put(COLOURS, metricColours);
		parent.put(timer);
	}
	
	void jsonAddColour(RGB rgb, JSONObject jsonObj)
	{
		float [] hsl = FiltersWidget.rgbToHsl(rgb);
		
		double h = new BigDecimal(Double.toString(hsl[0] * 360)).setScale(3, BigDecimal.ROUND_HALF_DOWN).doubleValue();
		double s = new BigDecimal(Double.toString(hsl[1] * 100)).setScale(3, BigDecimal.ROUND_HALF_DOWN).doubleValue();
		double l = new BigDecimal(Double.toString(hsl[2] * 100)).setScale(3, BigDecimal.ROUND_HALF_DOWN).doubleValue();
		
		jsonObj.put("hue", h);
		jsonObj.put("sat", s);
		jsonObj.put("lum", l);
		
		//System.out.println("RGB(" + rgb.red + "," + rgb.green + "," + rgb.blue + ") > HSL(" + h + "," + s + "," + l + ")");
	}
	
	interface IColour
	{
		public void setColour(RGB rgb);
		public RGB getColour();
		public RGB getMetricColour(String metric);
	}
	
	RGB getTimerMetricColour(RGB timerColour, String metricId)
	{
		Color colour = new Color(timerColour.red, timerColour.green, timerColour.blue);
		
		//float [] hsb = Color.RGBtoHSB(timerColour.red, timerColour.green, timerColour.blue, null);
		
		if (metricId.equalsIgnoreCase(StppdbMetrics.MET_AGNTS_ID))
		{
			colour = colour.brighter();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 0.65f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_FAIL_ID))
		{
			colour = colour.darker();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 1.4f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_ITRNS_ID))
		{
			colour = colour.darker();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 1.4f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_RESP_TIME_ID))
		{
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_WAIT_TIME_ID))
		{
			//hsb[2] *= 1.2f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_APIS_FAIL_ID))
		{
			colour = colour.darker().darker();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 0.65f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_CONC_ID))
		{
			colour = colour.brighter();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 1.35f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_CONC_ID))
		{
			colour = colour.brighter();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 1.35f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_STRT_THRU_ID))
		{
			colour = colour.darker();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 0.8f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_FINI_THRU_ID))
		{
			colour = colour.darker();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 0.8f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_THROUGHPUT_ID))
		{
			colour = colour.darker();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 0.8f;
		}
		else if (metricId.equalsIgnoreCase(StppdbMetrics.MET_CONCURRENCY_ID))
		{
			colour = colour.brighter();
			//hsb[1] *= 0.9f;
			//hsb[2] *= 0.8f;
		}
		
		//Color colour = new Color(Color.HSBtoRGB(hsb[0], hsb[1], hsb[2]));

		return new RGB(colour.getRed(), colour.getGreen(), colour.getBlue());
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		super.putDialogSettings(settings);
		
		IDialogSettings [] sections = settings.getSections();
		for (int i=0; i<sections.length; i++)
		{
			IDialogSettings timersSettings = sections[i].getSection(TIMERS);
			
			if (timersSettings != null)
			{
				IDialogSettings [] timerSettings = timersSettings.getSections();
				IDialogSettings timer;
				
				for (int j=0; j<timerSettings.length; j++)
				{
					timer = timerSettings[j];
					timerColours.put(new Integer(timer.getName()), UIRGBProperty.string2RGB(timer.get(COLOUR)));
				}
			}
		}
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		super.getDialogSettings(settings);
		
		IDialogSettings [] sections = settings.getSections();
		for (int i=0; i<sections.length; i++)
		{
			IDialogSettings timersSettings = sections[i].addNewSection(TIMERS);
			
			Enumeration<Integer> timerIds = timerColours.keys();
			Integer timerId;
			while (timerIds.hasMoreElements())
			{
				IDialogSettings timerSettings = timersSettings.addNewSection("" + (timerId = timerIds.nextElement()));
	
				timerSettings.put(COLOUR, UIRGBProperty.rgb2String(timerColours.get(timerId)));
			}
		}
	}
	
	RGB defaultColour()
	{
		float hue = randomColours.nextFloat();
		float sat = 0.75f + (randomColours.nextFloat() * 0.25f);
		float bri = 0.5f;//0.4f + (randomColours.nextFloat() * 0.4f);
		
	    Color colour = Color.getHSBColor(hue, sat, bri);
	    
	    return new RGB(colour.getRed(), colour.getGreen(), colour.getBlue());
	}
}
