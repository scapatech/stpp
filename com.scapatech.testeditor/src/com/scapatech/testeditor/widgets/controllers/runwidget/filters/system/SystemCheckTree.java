package com.scapatech.testeditor.widgets.controllers.runwidget.filters.system;

import java.awt.Color;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.SCException;
import com.scapatech.controller.dataservice.perfmon.WindowsPerfmonHelper;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTree;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeComponent;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeHost;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSample;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeScript;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSection;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.FiltersWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.statcon.scales.Scales;
import com.scapatech.ui.widgets.treeble.InvalidTreeTableValueException;
import com.scapatech.ui.widgets.treeble.Treeble;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.iui.properties.UIRGBProperty;
import com.scapatech.utils.json.JSONArray;
import com.scapatech.utils.json.JSONObject;
import com.scapatech.utils.logger.LogStack;

public class SystemCheckTree extends IdsCheckTree
{
	// Columns in underlying model (database query result-set)
	static int COMPONENT_COL = 0;
	static int SECTION_COL = 1;
	static int HOST_COL = 2;
	static int METRIC_ID_COL = 3;
	static int METRIC_NAME_COL = 4;
	
	// Columns in presentation table
	static final int NAME_COL = 0;
	static final int COLOUR_COL = 1;
	static final int SCALE_COL = 2;

	static final int AGENT_TYPE_COL = 3;
	static final int TYPE_COL = 4;
	static final int SUFFIX_COL = 5;
	static final int SIZE_COL = 6;
	static final int DATA_TYPE_COL = 7;
	
	static final String SYSTEM = "System";
	static final String SAMPLEDMETRIC = "SampledMetric";
	static final String COLOUR = "colour";
	static final String SCALE = "scale";
	static final String NAME = "name";
	
	ArrayList<Scale> scales = new ArrayList<Scale>();	// This is list of all currently available/selectable system metric scales (the basic default ones, plus any user-created ones), in presentation order.
	
	TreebleColumn [] columns = new TreebleColumn[]{	new TreebleColumn("System-Metrics", TreebleColumn.EXPAND_AUTO, false),
													new TreebleColumn("", TreebleColumn.EXPAND_NONE, true),
													new TreebleColumn("Scale", TreebleColumn.EXPAND_NONE, true)/*,
													new TreebleColumn("Agent-Type", TreebleColumn.EXPAND_NONE, false),
													new TreebleColumn("Metric-Type", TreebleColumn.EXPAND_NONE, false),
													new TreebleColumn("Suffix", TreebleColumn.EXPAND_NONE, false),
													new TreebleColumn("Size", TreebleColumn.EXPAND_NONE, false),
													new TreebleColumn("Type", TreebleColumn.EXPAND_NONE, false)*/};
	
	final Random randomColours = new Random(23);
	
	Hashtable<Integer, RGB> metricColours = new Hashtable<Integer, RGB>();		// Maps system metrics to colours.
	
	Hashtable<Integer, Scale> metricScales = new Hashtable<Integer, Scale>();	// Maps system metrics to scales. 
	
	int [] filteredSectionTypeIds;
	int [] filteredComponentIds;
	int [] filteredScriptIds;
	
	boolean samplesTableExists;
	
	boolean applyDefaultSettings;

	public SystemCheckTree(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, false, true);
		
		getTreeViewer().getTree().setHeaderVisible(true);
		getTreeViewer().getTree().setLinesVisible(true);
		
		scales.add(new Scale(Scales.PERCENT_SCALE, 0));
		scales.add(new Scale(Scales.BYTES_SCALE, 0));
		scales.add(new Scale(Scales.KBYTES_SCALE, 0));
		scales.add(new Scale(Scales.MBYTES_SCALE, 0));
		scales.add(new Scale(Scales.GBYTES_SCALE, 0));
		scales.add(new Scale(Scales.PERSEC_SCALE, 0));
		scales.add(new Scale(Scales.SECS_SCALE, 0));
		scales.add(new Scale(Scales.QLEN_SCALE, 0));
		scales.add(new Scale(Scales.COUNT_SCALE, 0));
		scales.add(new Scale(Scales.UNTITLED_SCALE, 0));
	}
	
	public void scapaJapiRefresh(LogStack logStack, boolean force) throws ScapaJapiException
	{
		logStack.startMethod(this, ".scapaJapiRefresh(" + (force?"force":"") + ")");
		
		try
		{
			if (samplesTableExists || (force && parentRunWidget.getRun().stppdbQuery(logStack, null, "SELECT name FROM sqlite_master WHERE type='table' AND name='SampledMetrics'", "CheckSamplesTableExists").getRowCount() > 0))  // Check the table exists
				samplesTableExists = true;
		}
		catch (SCException e){}
		
		if (samplesTableExists)
			super.scapaJapiRefresh(logStack, force);
		
		logStack.finishMethod();
	}

	public String getQueryName()
	{
		return "System";
	}
	
	public TreebleColumn[] getColumns()
	{
		return columns;
	}
	
	public int getColumnType(Object element, int column)
	{
		switch (column)
		{
		case COLOUR_COL:
			return Treeble.COLOR;
		//case SCALE_COL:
		//	return Treeble.CHOICE;
		default:
			return super.getColumnType(columns, column);
		}
	}
	
	public String getColumnToolTipText(int column)
	{
		switch (column)
		{
		case 0:
			return "System-Metrics - At runtime, test-users may collect real-time, 3rd-party, system-monitoring/performance metrics.";
		case 1:
			return "Colour - Each System-Metric can be allocated a colour for use in graphical presentation.";
		case 2:
			return "Scale - Each System-Metric is auto-allocated a value-scale (based on its type and name) for use in graphical presentation.";
		default:
			return super.getColumnToolTipText(column);
		}
	}

	public String getSQL(LogStack logStack) 
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT DISTINCT\n");
		sql.append("\tComponentId,\n");
		sql.append("\tSectionId,\n");
		sql.append("\tHostId,\n");
		sql.append("\tSampledMetricId,\n");
		sql.append("\tMetricId\n");
		sql.append("FROM\n");
		sql.append("\tMetricsLookup\n");
		sql.append("\tJOIN SampledMetrics USING (MetricId)\n");
		sql.append("\tJOIN HostsLookup USING (HostId)\n");
		sql.append("\tJOIN Sections USING (SectionId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("WHERE\n");
		sql.append("\tRuns.RunGuid=" + getRunGuid() + "\n");
		sql.append("ORDER BY\n");
		sql.append("\tComponentId,\n\tSectionId,\n\tHostId");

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

		return new SampledMetricsModel(logStack);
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
	
	public int [] getCheckedComponentMetricIds(int componentId)
	{
		if (element != null && element instanceof SampledMetricsModel)
			return ((SampledMetricsModel)element).getCheckedComponentMetricIds(componentId);
		else
			return new int[0];
	}
	
	public int [] getCheckedMetricIds()
	{
		if (element != null && element instanceof SampledMetricsModel)
			return((SampledMetricsModel)element).getCheckedMetricIds();
		else
			return new int[0];
	}
	
	public int getSelectedSampledMetricId()
	{
		Object selected = getSelectedObject();
	
		if (selected != null && selected instanceof Sample && ((Sample)selected).metricId > 0)
			return (int)((Sample)selected).getId();
		
		return 0;
	}
	
	public int getSelectedMetricId()
	{
		Object selected = getSelectedObject();
	
		if (selected != null && selected instanceof Sample)
			return ((Sample)selected).metricId;
		
		return 0;
	}

	public RGB getRGBValue(Object object, int columnIndex)
	{
		return columnIndex == COLOUR_COL && object instanceof IColour ? ((IColour)object).getColour() : super.getRGBValue(object, columnIndex); 
	}
	
	public void setRGBValue(Object element, int column, RGB rgb) throws InvalidTreeTableValueException
	{
		if (column == COLOUR_COL && element instanceof IColour)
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
	
	public String[] getComboChoices(Object element, int column)
	{
		if (element != null)
		{
			if (column == SCALE_COL)
			{
				String [] choices = new String[scales.size() + 1];
				Scale scale = null;
				
				for (int i=0; i<choices.length-1; i++)
				{
					scale = scales.get(i);
					choices[i] = scale.getName() + (scale.index > 0 ? (" (" + scale.index + ")") : "");
				}
				
				choices[choices.length - 1] = "<new>";
					
				return choices;
			}
		}
		
		return super.getComboChoices(element, column);
	}
	
	public Integer getIntegerValue(Object element, int column)
	{
		if (element != null)
		{
			if (column == SCALE_COL)
			{
				if (element instanceof Sample && ((Sample)element).isTargetIdType())
				{
					return scales.indexOf(((Sample)element).getScale());
				}
			}
		}
		
		return super.getIntegerValue(element, column);
	}
	
	public void setIntegerValue(Object element, int column, Integer newValue)
	{
		if (element != null)
		{
			if (column == SCALE_COL)
			{
				if (element instanceof Sample && ((Sample)element).isTargetIdType())
				{
					if (newValue.intValue() == scales.size())
					{
						InputDialog dialog = new InputDialog(getShell(), "Create Vertical Scale", TestEditorPlugin.getString("NAME"), "", null);
						dialog.open();
						
						if (dialog.getReturnCode() == InputDialog.OK)
						{
							String name = dialog.getValue();
							
							for (int i=0; i<scales.size(); i++)
							{
								if (name.equals(scales.get(i).getName()))
								{
									MessageDialog.openError(getShell(), "Create Vertical Scale", "Name '" + name + "' already used");
								}
								else
								{
									// Create the new scale (not implemented yet).
								}
							}
						}
					}
				}
			}
		}
	}
	
	class Scale
	{
		int type;
		int index;
		
		public Scale(int type, int index)
		{
			this.type = type;
			this.index = index;
		}
		
		public boolean equals(Object obj)
		{
			return obj instanceof Scale && ((Scale)obj).type == type && ((Scale)obj).index == index;
		}
		
		public int getType()
		{
			return type;
		}
		
		public String getId()
		{
			return Scales.scaleIds[type];
		}
		
		public String getName()
		{
			return Scales.scaleNames[type];
		}
		
		public String getTitle()
		{
			return Scales.scaleTitles[type];
		}
	}

	public ArrayList<String> getRequiredSystemScalesList()
	{
		if (element != null && element instanceof SampledMetricsModel)
			return ((SampledMetricsModel)element).getRequiredSystemScalesList();
		else
			return new ArrayList<String>();
	}

	public String getMetricsPresentationJSON()
	{
		if (element != null && element instanceof SampledMetricsModel)
			return ((SampledMetricsModel)element).getMetricsPresentationJSON();
		else
			return "[]";
	}

	public Hashtable<Integer,Integer> getMetricScaleIds()
	{
		if (element != null && element instanceof SampledMetricsModel)
			return ((SampledMetricsModel)element).getMetricScaleIds();
		else
			return new Hashtable<Integer,Integer>();
	}
	
	public RGB getMetricColor(long metricId)
	{
		if (element != null && element instanceof SampledMetricsModel)
		{
			Sample s = ((SampledMetricsModel)element).getSample((int)metricId);
			
			if (s != null)
			{
				RGB rgb = s.getColour();
				
				if (rgb != null)
					return rgb;
				else
					return new RGB(255, 0 , 0);
			}
			else
				return new RGB(50,50,50);
		}
		else
			return new RGB(0,0,255);
	}
	
	class SampledMetricsModel extends IdsCheckTreeElement
	{
		public SampledMetricsModel(LogStack logStack) throws SCException
		{
			super(null, 0);
			
			filteredSectionTypeIds = parentRunWidget.getFilters().getFilterSectionTypeIds(false);
			filteredComponentIds = parentRunWidget.getFilters().getFilterComponentIds();
			filteredScriptIds = parentRunWidget.getFilters().getFilterScriptIds();
			
			logStack.startMethod(this, "open()");
			open(logStack, 0);
			logStack.finishMethod();
			
			if (applyDefaultSettings)
				defaultSettings(logStack);
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			Component component;
			while (row < resultSet.getRowCount())
			{
				children.add(component = new Component(this));
				row = component.open(logStack, row);
			}
			
			return row;
		}
		
		public int [] getCheckedMetricIds()
		{
			ArrayList<Integer> checkedMetricIds = new ArrayList<Integer>();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getCheckedMetricIds(checkedMetricIds);
			
			int [] result = new int[checkedMetricIds.size()];
			
			for (int i=0; i<result.length; i++)
				result[i] = checkedMetricIds.get(i).intValue();
			
			return result;
		}

		public int [] getCheckedComponentMetricIds(int componentId)
		{
			ArrayList<Integer> checkedComponentMetricIds = new ArrayList<Integer>();
			
			boolean foundBranch = false;
			for (int i=0; i<children.size() && !foundBranch; i++)
				if ((foundBranch = ((Component)children.get(i)).getId() == componentId))
					((Component)children.get(i)).getCheckedMetricIds(checkedComponentMetricIds);
			
			int [] result = new int[checkedComponentMetricIds.size()];
			
			for (int i=0; i<result.length; i++)
				result[i] = checkedComponentMetricIds.get(i).intValue();
			
			return result;
		}
		
		public CtmRun getRun()
		{
			return parentRunWidget.getRun();
		}
		
		public StppdbResultSet getResultSet()
		{
			return resultSet;
		}
		
		public ArrayList<String> getRequiredSystemScalesList()
		{
			ArrayList<String> list = new ArrayList<String>();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getRequiredSystemScalesList(list);
			
			return list;
		}
		public String getMetricsPresentationJSON()
		{
			JSONArray data = new JSONArray();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getMetricsPresentationJSON(data);
			
			return data.toString();
		}
		
		public Hashtable<Integer,Integer> getMetricScaleIds()
		{
			Hashtable<Integer,Integer> data = new Hashtable<Integer,Integer>();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).getMetricScaleIds(data);
			
			return data;
		}
		
		public Sample getSample(int id)
		{
			Sample sample = null;
			
			for (int i=0; i<children.size() && sample == null; i++)
				sample = ((Component)children.get(i)).getSample(id);
			
			return sample;
		}
		
		public void defaultSettings(LogStack logStack)
		{
			ArrayList<String> checkedPaths = new ArrayList<String>();
			
			for (int i=0; i<children.size(); i++)
				((Component)children.get(i)).defaultSettings(logStack, checkedPaths);
			
			setCheckedPaths(checkedPaths.toArray(new String[checkedPaths.size()]));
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
			super(parent, COMPONENT_COL);
			checked = true;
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
					
					Section parentSection = null;
					
					for (int i=0; i<children.size() && parentSection == null; i++)
						if (((Section)children.get(i)).getId() == parentId)
							parentSection = (Section)children.get(i); 	// Parent (root) section already exists in model
					
					if (parentSection == null)
					{
						// The parent (root) Section does not yet exist in the model, which (probably) means it does not exist in the resultSet, so we create it.
						parentSection = new Section(this, parentId);
						children.add(parentSection);
					}

					Script script = new Script(parentSection);
					row = script.open(logStack, row);
					parentSection.add(script);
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

		public void getCheckedMetricIds(ArrayList<Integer> checkedTimerIds)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Section)children.get(i)).getCheckedMetricIds(checkedTimerIds);
		}
		
		public void getRequiredSystemScalesList(ArrayList<String> list)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Section)children.get(i)).getRequiredSystemScalesList(list);
		}

		public void getMetricsPresentationJSON(JSONArray data)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Section)children.get(i)).getMetricsPresentationJSON(data);
		}
		
		public void getMetricScaleIds(Hashtable<Integer, Integer> data)
		{
			if (isChecked() && isFiltered())			
				for (int i=0; i<children.size(); i++)
					((Section)children.get(i)).getMetricScaleIds(data);
		}
		
		public Sample getSample(int id)
		{
			Sample sample = null;
			
			for (int i=0; i<children.size() && sample == null; i++)
				sample = ((Section)children.get(i)).getSample(id);
			
			return sample;
		}
		
		public void defaultSettings(LogStack logStack, ArrayList<String> checkedPaths)
		{
			String path = present(logStack, 0);
			
			addToExpanded(path, false);
			checkedPaths.add(path);

			for (int i=0; i<children.size(); i++)
				((Section)children.get(i)).defaultSettings(logStack, path, checkedPaths);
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
	
	class Section extends IdsCheckTreeSection
	{
		public Section(IdsCheckTreeElement parent)
		{
			super(parent, SECTION_COL);
			checked = true;
		}

		public Section(IdsCheckTreeElement parent, long id)
		{
			super(parent, -1);
			this.id = id;
			checked = true;
		}

		public boolean isTargetIdType()
		{
			return false;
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
			
			long parentComponentId = ((IdsCheckTreeElement)getParent()).getId();
			
			while (row < resultSet.getRowCount() && resultSet.getCellAsInt(row, idColumn) == id && resultSet.getCellAsInt(row, COMPONENT_COL) == parentComponentId)
			{
				Host host = new Host(this);
				
				children.add(host);
				
				row = host.open(logStack, row);
			}
			
			return row;
		}
		
		public void add(Script script)
		{
			children.add(script);
		}
		
		public void getCheckedMetricIds(ArrayList<Integer> checkedTimerIds)
		{
			if (isChecked() && isFiltered())
			{
				IdsCheckTreeElement child;
				for (int i=0; i<children.size(); i++)
					if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Host)
						((Host)child).getCheckedMetricIds(checkedTimerIds);
					else if (child instanceof Script)
						((Script)child).getCheckedMetricIds(checkedTimerIds);
			}
		}

		public void getRequiredSystemScalesList(ArrayList<String> list)
		{
			if (isChecked() && isFiltered())
			{
				IdsCheckTreeElement child;
				for (int i=0; i<children.size(); i++)
					if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Host)
						((Host)child).getRequiredSystemScalesList(list);
					else if ((child) instanceof Script)
						((Script)child).getRequiredSystemScalesList(list);
			}
		}

		public void getMetricsPresentationJSON(JSONArray data)
		{
			if (isChecked() && isFiltered())
			{
				IdsCheckTreeElement child;
				for (int i=0; i<children.size(); i++)
					if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Host)
						((Host)child).getMetricsPresentationJSON(data);
					else if ((child) instanceof Script)
						((Script)child).getMetricsPresentationJSON(data);
			}
		}
		
		public void getMetricScaleIds(Hashtable<Integer, Integer> data)
		{
			if (isChecked() && isFiltered())
			{
				IdsCheckTreeElement child;
				for (int i=0; i<children.size(); i++)
					if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Host)
						((Host)child).getMetricScaleIds(data);
					else if ((child) instanceof Script)
						((Script)child).getMetricScaleIds(data);
			}
		}
		
		public Sample getSample(int id)
		{
			Sample sample = null;
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size() && sample == null; i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Host)
					sample = ((Host)child).getSample(id);
				else if ((child) instanceof Script)
					sample = ((Script)child).getSample(id);
			
			return sample;
		}
		
		public void defaultSettings(LogStack logStack, String parent, ArrayList<String> checkedPaths)
		{
			String path = parent + ITEM_LEVEL_SEPARATOR + present(logStack, 0);
			IdsCheckTreeElement child;
			
			addToExpanded(path, false);
			checkedPaths.add(path);

			for (int i=0; i<children.size(); i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Host)
					((Host)child).defaultSettings(logStack, path, checkedPaths);
				else if ((child) instanceof Script)
					((Script)child).defaultSettings(logStack, path, checkedPaths);
		}

		public void getDialogSettings(IDialogSettings settings)
		{
			IdsCheckTreeElement child;
			for (int i=0; i<children.size(); i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Host)
					((Host)child).getDialogSettings(settings);
				else if ((child) instanceof Script)
					((Script)child).getDialogSettings(settings);
		}
		
		public void putDialogSettings(IDialogSettings settings)
		{
			IdsCheckTreeElement child;
			for (int i=0; i<children.size(); i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Host)
					((Host)child).putDialogSettings(settings);
				else if ((child) instanceof Script)
					((Script)child).putDialogSettings(settings);
		}
	}

	class Script extends IdsCheckTreeScript
	{
		public Script(IdsCheckTreeElement parent)
		{
			super(parent, SECTION_COL);
			checked = true;
		}

		public boolean isTargetIdType()
		{
			return false;
		}
		
		public boolean isFiltered()
		{
			for (int i=0; i<filteredScriptIds.length; i++)
				if (id == filteredScriptIds[i])
					return true;

			return false;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			id = resultSet.getCellAsInt(row, idColumn);
			
			//long parentComponentId = ((IdsCheckTreeElement)getParent()).getId();
			
			while (row < resultSet.getRowCount() && resultSet.getCellAsInt(row, idColumn) == id /*&& resultSet.getCellAsInt(row, COMPONENT_COL) == parentComponentId*/)
			{
				Host host = new Host(this);
				
				children.add(host);
				
				row = host.open(logStack, row);
			}
			
			return row;
		}
		
		public void getCheckedMetricIds(ArrayList<Integer> checkedTimerIds)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Host)children.get(i)).getCheckedMetricIds(checkedTimerIds);
		}

		public void getRequiredSystemScalesList(ArrayList<String> list)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Host)children.get(i)).getRequiredSystemScalesList(list);
		}

		public void getMetricsPresentationJSON(JSONArray data)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Host)children.get(i)).getMetricsPresentationJSON(data);
		}
		
		public void getMetricScaleIds(Hashtable<Integer, Integer> data)
		{
			if (isChecked() && isFiltered())	
				for (int i=0; i<children.size(); i++)
					((Host)children.get(i)).getMetricScaleIds(data);
		}
		
		public Sample getSample(int id)
		{
			Sample sample = null;
			
			for (int i=0; i<children.size() && sample == null; i++)
				sample = ((Host)children.get(i)).getSample(id);
			
			return sample;
		}
		
		public void defaultSettings(LogStack logStack, String parent, ArrayList<String> checkedPaths)
		{
			String path = parent + ITEM_LEVEL_SEPARATOR + present(logStack, 0);
			
			addToExpanded(path, false);
			checkedPaths.add(path);

			for (int i=0; i<children.size(); i++)
				((Host)children.get(i)).defaultSettings(logStack, path, checkedPaths);
		}

		public void getDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Host)children.get(i)).getDialogSettings(settings);
		}
		
		public void putDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Host)children.get(i)).putDialogSettings(settings);
		}
	}

	class Host extends IdsCheckTreeHost
	{
		public Host(IdsCheckTreeElement parent)
		{
			super(parent, HOST_COL);
			checked = true;
		}

		public boolean isTargetIdType()
		{
			return false;
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			id = resultSet.getCellAsInt(row, idColumn);
			
			long parentSectionId = ((IdsCheckTreeElement)getParent()).getId();
			//long parentComponentId = ((IdsCheckTreeElement)getParent().getParent()).getId();

			while (row < resultSet.getRowCount() && resultSet.getCellAsInt(row, idColumn) == id && /*resultSet.getCellAsInt(row, COMPONENT_COL) == parentComponentId &&*/ resultSet.getCellAsInt(row, SECTION_COL) == parentSectionId)
			{
				String path = getRun().helper.getSystemMetricName(new LogStack(this, "open(row:" + row + ")"), resultSet.getCellAsInt(row, METRIC_NAME_COL));
				Sample sample = getDeepestSample(path);
				
				if (sample != null)
				{
					Sample newSample = new Sample(sample);
					sample.addChild(newSample);
					
					String spaff = sample.getPath();
	
					row = newSample.open(logStack, row, path.substring(spaff.length()));
				}
				else
				{
					sample = new Sample(this);
					
					children.add(sample);
					
					row = sample.open(logStack, row, path);
				}
			}
			
			return row;
		}
		
		public Image getImage()
		{
			return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_WIN_HOST);
		}

		public Sample getDeepestSample(String path)
		{
			Sample sample = null;
			
			for (int i=0; i<children.size() && sample == null; i++)
				sample = ((Sample)children.get(i)).getDeepestSample(path);
			
			return sample;
		}
		
		public void getCheckedMetricIds(ArrayList<Integer> checkedTimerIds)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Sample)children.get(i)).getCheckedMetricIds(checkedTimerIds);
		}
		
		public void getRequiredSystemScalesList(ArrayList<String> list)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Sample)children.get(i)).getRequiredSystemScalesList(list);
		}

		public void getMetricsPresentationJSON(JSONArray data)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Sample)children.get(i)).getMetricsPresentationJSON(data);
		}
		
		public void getMetricScaleIds(Hashtable<Integer, Integer> data)
		{
			if (isChecked() && isFiltered())
				for (int i=0; i<children.size(); i++)
					((Sample)children.get(i)).getMetricScaleIds(data);
		}
		
		public Sample getSample(int id)
		{
			Sample sample = null;
			
			for (int i=0; i<children.size() && sample == null; i++)
				sample = ((Sample)children.get(i)).getSample(id);
			
			return sample;
		}
		
		public void defaultSettings(LogStack logStack, String parent, ArrayList<String> checkedPaths)
		{
			String path = parent + ITEM_LEVEL_SEPARATOR + present(logStack, 0);
			
			addToExpanded(path, false);
			checkedPaths.add(path);

			for (int i=0; i<children.size(); i++)
				((Sample)children.get(i)).defaultSettings(logStack, path, checkedPaths);
		}

		public void getDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Sample)children.get(i)).getDialogSettings(settings);
		}

		public void putDialogSettings(IDialogSettings settings)
		{
			for (int i=0; i<children.size(); i++)
				((Sample)children.get(i)).putDialogSettings(settings);
		}
	}

	class Sample extends IdsCheckTreeSample implements IColour
	{
		String present;
		boolean instance;
		int agentType;
		int metricId;
		int metricType;
		
		public Sample(IdsCheckTreeElement parent)
		{
			super(parent, METRIC_ID_COL);
			checked = true;
		}
		
		/**
		 * Object and Instance Nodes are not Counters and so are not the target type.
		 */
		public boolean isTargetIdType()
		{
			return !instance && parent instanceof Sample;
		}
		
		public Sample getSample(int id)
		{
			Sample sample = null;
			
			if (hasChildren())
				for (int i=0; i<children.size() && sample == null; i++)
					sample = ((Sample)children.get(i)).getSample(id);
			else if (id == getId())
				sample = this;

			return sample;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			return open(logStack, row, super.present(logStack, 0));
		}
		
		public int open(LogStack logStack, int row, String path) throws SCException
		{
			id = resultSet.getCellAsInt(row, idColumn);
			
			boolean isObject = !(parent instanceof Sample);
			int tmpMetricId = resultSet.getCellAsInt(row, METRIC_NAME_COL);
			
			//System.out.println("Sample.open(row:" + row + " id:" + id + " path:[" + path + "]");
			
			SamplePath sp = new SamplePath(path, isObject);
			
			present = sp.name;
			
			if (!isObject)
				row++;
			else
			{
				if (sp.child != null)
				{
					if (sp.instance != null)
					{
						Sample instanceSample = null;
						
						for (int i=0; i<children.size() && instanceSample == null; i++)
							if (((Sample)children.get(i)).present.equals(sp.instance))
								instanceSample = (Sample)children.get(i);
						
						if (instanceSample == null)
						{
							instanceSample = new Sample(this);
							children.add(instanceSample);
							instanceSample.instance = true;
							instanceSample.present = sp.instance;
							instanceSample.id = id;
						}
						
						Sample sample = new Sample(instanceSample);
						instanceSample.addChild(sample);
					
						row = sample.open(logStack, row, "\\" + sp.child);
					}
					else
					{
						Sample sample = new Sample(this);
						children.add(sample);
						row = sample.open(logStack, row, "\\" + sp.child);
					}
				}
			}
			
			if (sp.child == null)
			{
				metricId = tmpMetricId;
				agentType = parentRunWidget.getRun().helper.getSystemMetricAgentTypeId(logStack, metricId);
				metricType = parentRunWidget.getRun().helper.getSystemMetricType(logStack, metricId);
				
				checked = false;
			}
			
			return row;
		}
		
		public String present(LogStack logStack, int column)
		{
			if (column == NAME_COL)
				return present;
			else if (isTargetIdType())
			{
				switch (column)
				{
					case SCALE_COL:
						return getScale().getName();
					case TYPE_COL:
						return "" + metricType;
					case AGENT_TYPE_COL:
						return "" + agentType;
					case SUFFIX_COL:
						return WindowsPerfmonHelper.getSuffix(metricType);
					case SIZE_COL:
						return WindowsPerfmonHelper.getSize(metricType);
					case DATA_TYPE_COL:
						return WindowsPerfmonHelper.getType(metricType);
				}
			}
			
			return "";
		}
		
		public Image getImage()
		{
			if (isTargetIdType())
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SYSTEM);
			else if (instance)
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_WIN_INSTANCE);
			else
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_WIN_OBJECT);
		}

		public void defaultSettings(LogStack logStack, String parent, ArrayList<String> checkedPaths)
		{
			if (!isTargetIdType())	// A non-leaf node
			{
				String path = parent + ITEM_LEVEL_SEPARATOR + present(logStack, 0);
				checkedPaths.add(path);
				for (int i=0; i<children.size(); i++)
					((Sample)children.get(i)).defaultSettings(logStack, path, checkedPaths);
			}
		}
		
		public void getCheckedMetricIds(ArrayList<Integer> checkedTimerIds)
		{
			if (isChecked())
			{
				if (hasChildren())
					for (int i=0; i<children.size(); i++)
						((Sample)children.get(i)).getCheckedMetricIds(checkedTimerIds);
				else
					checkedTimerIds.add(new Integer((int)id));
			}
		}

		public void setColour(RGB rgb)
		{
			metricColours.put(new Integer((int)id), rgb);
			getSettings().save();
		}
		
		public RGB getColour()
		{
			RGB rgb = null;
			
			if (isTargetIdType())
			{
				Integer key = new Integer((int)id);
				rgb = metricColours.get(key);
			
				if (rgb == null)
					metricColours.put(key, rgb = defaultColour());
			}
			
			return rgb;
		}
		
		public Scale getScale()
		{
			Scale scale = null;
			if (isTargetIdType())
			{
				Integer key = new Integer((int)id);
				scale = metricScales.get(key);
				
				if (scale == null)
					metricScales.put(key, scale = scales.get(getDefaultScale()));
			}
			
			return scale;
		}
		
		public int getDefaultScale()
		{
			if ((WindowsPerfmonHelper.PERF_DISPLAY_NOSHOW & metricType) == WindowsPerfmonHelper.PERF_DISPLAY_NOSHOW)
				return Scales.UNTITLED_SCALE;	// We should probably not show this metric, but we dont'.
			else if ((WindowsPerfmonHelper.PERF_DISPLAY_SECONDS & metricType) == WindowsPerfmonHelper.PERF_DISPLAY_SECONDS)
				return Scales.SECS_SCALE;
			else if ((WindowsPerfmonHelper.PERF_DISPLAY_PERCENT & metricType) == WindowsPerfmonHelper.PERF_DISPLAY_PERCENT)
				return Scales.PERCENT_SCALE;
			else if ((WindowsPerfmonHelper.PERF_DISPLAY_PER_SEC & metricType) == WindowsPerfmonHelper.PERF_DISPLAY_PER_SEC)
				return Scales.PERSEC_SCALE;
			else // Must be PERF_DISPLAY_NO_SUFFIX
			{
				String typeString = WindowsPerfmonHelper.getType(metricType);
				
				if (typeString.equalsIgnoreCase("integer") || typeString.equalsIgnoreCase("counter"))
				{
					if (present.indexOf(" Gigabytes") >= 0 || present.indexOf(" GBytes") >= 0)
						return Scales.GBYTES_SCALE;
					else if (present.indexOf(" Megabytes") >= 0 || present.indexOf(" MBytes") >= 0)
						return Scales.MBYTES_SCALE;
					else if (present.indexOf(" Kilobytes") >= 0 || present.indexOf(" KBytes") >= 0)
						return Scales.KBYTES_SCALE;
					else if (present.indexOf(" Bytes") >= 0 || present.equals("Commit Limit") || present.equals("Working Set"))
						return Scales.BYTES_SCALE;
					else if (present.endsWith("Queue Length"))
						return Scales.QLEN_SCALE;
					else if (present.endsWith("Count"))
						return Scales.COUNT_SCALE;
				}
			}
			
			return Scales.UNTITLED_SCALE;
		}
	
		public void getRequiredSystemScalesList(ArrayList<String> list)
		{
			if (isChecked())
			{
				if (hasChildren())
					for (int i=0; i<children.size(); i++)
						((Sample)children.get(i)).getRequiredSystemScalesList(list);
				else
				{
					Scale scale = getScale();
					
					if (scale != null && !list.contains(scale.getId()))
						list.add(scale.getId());
				}
			}
		}

		public void getMetricsPresentationJSON(JSONArray data)
		{
			if (isChecked())
			{
				if (hasChildren())
					for (int i=0; i<children.size(); i++)
						((Sample)children.get(i)).getMetricsPresentationJSON(data);
				else
				{
					JSONObject systemMetric = new JSONObject();
					systemMetric.put(SAMPLEDMETRIC, id);
					jsonAddColour(getColour(), systemMetric);
					systemMetric.put(SCALE, getScale().getId());
					systemMetric.put(NAME, getRun().helper.getSystemMetricName(new LogStack(this, "getMetricsPresentationJSON()"), metricId));
					data.put(systemMetric);
				}
			}
		}

		public void getMetricScaleIds(Hashtable<Integer, Integer> data)
		{
			if (hasChildren())
				for (int i=0; i<children.size(); i++)
					((Sample)children.get(i)).getMetricScaleIds(data);
			else if (isChecked())
				data.put(new Integer((int)id), new Integer(getScale().getType()));
		}
		
		public void addChild(Sample sample)
		{
			children.add(sample);
		}
		
		class SamplePath
		{
			String name;
			String instance;
			String child;
			
			public SamplePath(String path, boolean isObject)
			{
				// Example Path: "\\Paging File(\\??\\C:\\pagefile.sys)\\% Usage"
				
				Matcher matcher;
				
				String REG_NAME_ONLY = "\\\\(.*)";
				
				if (isObject)
				{
					String REG_FULL = "\\\\(.*)\\((.*)\\)\\\\(.*)";
					
					matcher = Pattern.compile(REG_FULL).matcher(path);
					if (matcher.find())
					{
						name = matcher.group(1);
						instance = matcher.group(2);
						child = matcher.group(3);
					}
					else
					{
						String REG_NO_INST = "\\\\(.*)\\\\(.*)";

						matcher = Pattern.compile(REG_NO_INST).matcher(path);
						if (matcher.find())
						{
							name = matcher.group(1);
							child = matcher.group(2);
						}
						else
						{
							String REG_NO_CHILD = "\\\\(.*)\\((.*)\\)";

							matcher = Pattern.compile(REG_NO_CHILD).matcher(path);
							if (matcher.find())
							{
								name = matcher.group(1);
								instance = matcher.group(2);
							}
							else
							{
								matcher = Pattern.compile(REG_NAME_ONLY).matcher(path);
								if (matcher.find())
								{
									name = matcher.group(1);
								}							
							}
						}
					}
				}
				else
				{
					matcher = Pattern.compile(REG_NAME_ONLY).matcher(path);
					if (matcher.find())
						name = matcher.group(1);
				}
			}
		}
		
		public Sample getDeepestSample(String path)
		{
			Sample sample = null;
			
			boolean isObject = !(getParent() instanceof Sample);
			
			SamplePath sp = new SamplePath(path, isObject);
			
			if (sp.name.equals(present))
			{
				if (isObject)
				{
					if (sp.instance != null)
					{
						for (int i=0; i<children.size() && sample == null; i++)
							if (((Sample)children.get(i)).present.equals(sp.instance))
								sample = ((Sample)children.get(i));
						
						if (sample == null)
						{
							sample = new Sample(this);
							addChild(sample);
							sample.instance = true;
							sample.present = sp.instance;
							sample.id = id;
						}
					}
					else if (sp.child != null)
						for (int i=0; i<children.size() && sample == null; i++)
							sample = ((Sample)children.get(i)).getDeepestSample("\\" + sp.child);
				}
				
				if (sample == null)
					sample = this;
			}
			
			return sample;
		}
		
		public String getPath()
		{
			StringBuffer buffer = new StringBuffer();
			
			getPath(buffer);
			
			return buffer.toString();
		}

		private void getPath(StringBuffer buffer)
		{
			if (instance)
				buffer.insert(0, "(" + present + ")");
			else
				buffer.insert(0, "\\" + present);
			
			if (parent instanceof Sample)
				((Sample)parent).getPath(buffer);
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
	}
	
	public void putDialogSettings(IDialogSettings settings)
	{
		super.putDialogSettings(settings);
		
		IDialogSettings [] sections = settings.getSections();
		
		if (sections != null && sections.length > 0)
		{
			for (int i=0; i<sections.length; i++)
			{
				IDialogSettings systemSettings = sections[i].getSection(SYSTEM);
				
				if (systemSettings != null)
				{
					IDialogSettings [] metricSettings = systemSettings.getSections();
					IDialogSettings metric;
					
					for (int j=0; j<metricSettings.length; j++)
					{
						metric = metricSettings[j];
						metricColours.put(new Integer(metric.getName()), UIRGBProperty.string2RGB(metric.get(COLOUR)));
					}
				}
			}
		}
		else if (element != null && element instanceof SampledMetricsModel)
			((SampledMetricsModel)element).defaultSettings(putDialogSettingsLogStack);
		else
			applyDefaultSettings = true;
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		super.getDialogSettings(settings);
		
		IDialogSettings [] sections = settings.getSections();
		for (int i=0; i<sections.length; i++)
		{
			IDialogSettings systemSettings = sections[i].addNewSection(SYSTEM);
			
			Enumeration<Integer> metricIds = metricColours.keys();
			Integer metricId;
			while (metricIds.hasMoreElements())
			{
				IDialogSettings timerSettings = systemSettings.addNewSection("" + (metricId = metricIds.nextElement()));
	
				timerSettings.put(COLOUR, UIRGBProperty.rgb2String(metricColours.get(metricId)));
			}
		}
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
	}
	
	interface IColour
	{
		public void setColour(RGB rgb);
		public RGB getColour();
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
