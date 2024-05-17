package com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.STPPDB;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiDatabaseQueryResult;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.Reports;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.FiltersAdapter;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowTitles;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTree;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeComponent;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSegment;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentAddAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentDeleteAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentFinishAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentRecalculateAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentStartAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowTitlesAction;
import com.scapatech.testeditor.widgets.testcomponent.taskproperties.BigTextDialog;
import com.scapatech.ui.iui.element.IUITreeElement;
import com.scapatech.ui.widgets.dialogs.TextMessageDialog;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.logger.LogStack;

public class SegmentsCheckTree extends IdsCheckTree implements IShowTitles
{
	public static final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss SSS");
	
	// Columns in main result-set (used to construct SegmentsModel)
	static final int MODEL_COMPONENT_COL			= 0;
	static final int MODEL_SEGMENT_COL				= 1;
	static final int MODEL_SEGTYPE_COL				= 2;
	static final int MODEL_START_COL				= 3;
	static final int MODEL_FINISH_COL				= 4;
	static final int MODEL_ITERATIONS_COL			= 5;
	static final int MODEL_FAILED_ITERATIONS_COL	= 6;
	static final int MODEL_PRIORITY_COL 			= 7;

	// Columns in presentation table
	static final int SEGMENT_COL			= 0;
	static final int START_COL				= 1;
	static final int FINISH_COL				= 2;
	static final int ITERATIONS_COL 		= 3;
	static final int FAILED_ITERATIONS_COL	= 4;
	static final int PRIORITY_COL			= 5;
	
	static final String SHOW_TITLES = "show_titles";
	
	boolean showTitles = false;
	
	int [] filteredSectionTypeIds;
	int [] filteredComponentIds;
	
	public SegmentsCheckTree(Composite parent, RunWidget runWidget)
	{
		super(parent, runWidget, true, true);
		
		getTreeViewer().getTree().setHeaderVisible(true);
		getTreeViewer().getTree().setLinesVisible(true);
	}
	
	public String getQueryName()
	{
		return "Segments";
	}
	
	public void updateUI(LogStack logStack, boolean refreshData, boolean automatic) throws ScapaJapiException, SCException
	{
		CtmRun run = parentRunWidget.getRun();
		
		super.updateUI(logStack, refreshData, automatic);
		
		if (run != null)
			if (automatic || !run.isDataComplete())
				refreshUnfinishedSegments(logStack);
	}
	
	private boolean refreshUnfinishedSegments(LogStack logStack) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "refreshUnfinishedSegments()");
		
		boolean ok = true;
		
		if (element != null && element instanceof SegmentsModel)
		{
			int [] unfinishedSegmentIds = ((SegmentsModel)element).getUnfinishedSegmentIds(true);
			
			if (unfinishedSegmentIds.length > 0)
			{
				CtmRun run = parentRunWidget.getRun();
				
				if (run != null && !run.isDataComplete())
				{
					//StppdbResultSet unfinishedSegmentsResultSet = getCalculatedSegmentRunCounts(true, unfinishedSegmentIds);
					
					StppdbResultSet unfinishedSegmentsResultSet = run.stppdbQuery(logStack,  null, getCalculatedRunCountSQL(true, unfinishedSegmentIds), "CalcUnfinishedSegments");
					
					for (int i=0; i<unfinishedSegmentsResultSet.getRowCount() && ok; i++)
					{
						long openSegmentId = unfinishedSegmentsResultSet.getCellAsLong(i, MODEL_SEGMENT_COL);
						
						Segment segment = ((SegmentsModel)element).getSegment(openSegmentId);
						
						if (ok = segment != null)
						{
							segment.runCount = unfinishedSegmentsResultSet.getCellAsInt(i, MODEL_ITERATIONS_COL);
							segment.failCount = unfinishedSegmentsResultSet.getCellAsInt(i, MODEL_FAILED_ITERATIONS_COL);

							refresh(segment, false);
						}
					}
					
					unfinishedSegmentsResultSet.close();
				}
			}
		}
			
		logStack.finishMethod();
		
		return ok;
	}

	protected String getResultSetStructureString() throws SCException
	{
		StringBuffer structure = new StringBuffer();
		
		int row = 0;
		int rowCount = resultSet.getRowCount();
		int colCount = resultSet.getColumnCount();
		
		while(row < rowCount)
		{
			for (int i=0; i<colCount && i<MODEL_SEGTYPE_COL; i++)
				structure.append(resultSet.getCellAsIntWithDefault(row, i, 0));
			
			row++;
		}
		
		return structure.toString();
	}
	
	public String getSQLName()
	{
		return super.getSQLName() + " (Cached RunCounts)";
	}
	
	public String getSQL(LogStack logStack)
	{
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT\n"); 
		sql.append("\tSegments.ComponentId AS Component,\n");
		sql.append("\tSegments.SegmentId AS Segment,\n");
		sql.append("\tSegments.SegmentTypeId AS Type,\n");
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
		sql.append("\tRunGuid=" + getRunGuid() + "\n");
		sql.append("\tAND\n");
		sql.append("\tPriority>=200\n");
		sql.append("ORDER BY\n");
		sql.append("\tSegments.ComponentId,\n");
		sql.append("\tSegments.StartTime");
		
		return sql.toString();
	}
	
	private String getCalculatedRunCountSQL(boolean unfinishedSegmentsOnly, int [] segmentIds) throws ScapaJapiException
	{
		LogStack logStack = new LogStack(this, "getCalculatedRunCountSQL");
		
		String mainSegmentIds = parentRunWidget.getRun().helper.getMainSegmentIds(logStack);
		
		StringBuffer requestedSegmentIds = new StringBuffer();
		
		if (segmentIds != null && segmentIds.length > 0)
			for (int i=0; i<segmentIds.length; i++)
				requestedSegmentIds.append((i==0?"":",") + segmentIds[i]);

		return STPPDB.getSegmentsCalculatedRunCountSQL(unfinishedSegmentsOnly, getRunGuid(), requestedSegmentIds.toString(), mainSegmentIds);
	}
	
	public TreebleColumn[] getColumns()
	{
		return new TreebleColumn[]{	new TreebleColumn("Segments", TreebleColumn.EXPAND_AUTO, false),
									new TreebleColumn(getShowTitles() ? "Start" : "", TreebleColumn.EXPAND_USER, false, 90),
									new TreebleColumn(getShowTitles() ? "Finish": "", TreebleColumn.EXPAND_USER, false, 90),
									new TreebleColumn(getShowTitles() ? "Iterations" : "", TreebleColumn.EXPAND_USER, false, 60),
									new TreebleColumn(getShowTitles() ? "Failed Iterations" : "", TreebleColumn.EXPAND_USER, false, 60),
									new TreebleColumn(getShowTitles() ? "Priority" : "", TreebleColumn.EXPAND_USER, false, 50)};

	}
	
	public Image getColumnHeaderImage(int columnIndex)
	{
		switch (columnIndex)
		{
			case SEGMENT_COL:
				return null;
			case START_COL:
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MARK_START);
			case FINISH_COL:
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_MARK_FINISH);
			case ITERATIONS_COL:
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ITERATION);
			case FAILED_ITERATIONS_COL:
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_ITERATION_FAIL);
			case PRIORITY_COL:
				return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_PRIORITY);
			default:
				return null;
		}
	}

	public String getColumnToolTipText(int columnIndex)
	{
		switch (columnIndex)
		{
			case SEGMENT_COL:
				return "Segments - Segments are created automatically in response to test-control changes. They are flagged as either pertaining to all Test data, or as being specific to a particular Component";
			case START_COL:
				return "All Segments have a Start time";
			case FINISH_COL:
				return "During test execution some Segments may have no Finish time, i.e. they may be 'open' Segments, but for historical tests all Segments will/should have a Finish time";
			case ITERATIONS_COL:
				return "The total number of Iterations completed by all test-users between the Segment's Start time and Finish time (Component specific test-users for Component-specific Segments)";
			case FAILED_ITERATIONS_COL:
				return "The total number of failed Iterations completed by all test-users between the Segment's Start time and Finish time (Component specific test-users for Component-specific Segments)";
			case PRIORITY_COL:
				return "Segments are allocated a Priority intended to reflect their anticipated relative relevance wrt reporting test results data";
			default:
				return null;
		}
	}

	public boolean getShowTitles()
	{
		return showTitles;
	}
	
	public void setShowTitles(LogStack logStack, boolean showTitles)
	{
		this.showTitles = showTitles;
		configure();
		getSettings().save();
	}
	
	public int [] getCheckedSegmentIds()
	{
		return element != null && element instanceof SegmentsModel ? ((SegmentsModel)element).getSegmentIds(true) : new int[0];
	}
	
	public int [] getCheckedTestSegmentIds()
	{
		return element != null && element instanceof SegmentsModel ? ((SegmentsModel)element).getTestSegmentIds(true) : new int[0];
	}

	public int [] getCheckedComponentSegmentIds(int componentId)
	{
		return element != null && element instanceof SegmentsModel ? ((SegmentsModel)element).getComponentSegmentIds(true, componentId) : new int[0];
	}

	public SegmentData getSegmentData(LogStack logStack, int segmentId)
	{
		return element != null && element instanceof SegmentsModel ? ((SegmentsModel)element).getSegmentData(logStack, segmentId) : null;
	}
	
	public long getComponentId(long segmentId)
	{
		return element != null && element instanceof SegmentsModel ? ((SegmentsModel)element).getComponentId(segmentId) : 0L;
	}
	
	public void fillContributionManager(IContributionManager manager)
	{
		if (parentRunWidget.getRun().isStarted())
		{
			manager.add(new SegmentAddAction(this));
			
			boolean running = parentRunWidget.getRun().isStoppable();
			
			if (running)
				manager.add(new SegmentStartAction(this));
			
			if (isSelectedCustom())
			{
				if (running && !isSelectedFinished())
					manager.add(new SegmentFinishAction(this));

				manager.add(new SegmentDeleteAction(this));
			}
			
			if (isSelectedFinished())
				manager.add(new SegmentRecalculateAction(this, false));

			manager.add(new SegmentRecalculateAction(this, true));
			
			manager.add(new Separator());
		}
		
		manager.add(new ShowTitlesAction("Show Column Titles", this));
		
		super.fillContributionManager(manager);
		
		manager.add(new ShowCalculatedSegmentsSQLAction());
	}
	
	public class ShowCalculatedSegmentsSQLAction extends Action
	{
		public ShowCalculatedSegmentsSQLAction()
		{
			super("View SQL (Calculate RunCounts)");
		}
		
		public void run()
		{
			try
			{
				new BigTextDialog(getShell(), SegmentsCheckTree.this.getClass().getSimpleName() + " SQL Query (Calculate RunCounts)", getCalculatedRunCountSQL(false, null)).open();
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
	}
	
	public int getIterationsCount(LogStack logStack, boolean automatic, boolean visible) throws ScapaJapiException, SCException
	{
		int iterationsCount = -1;
		
		if (element != null && element instanceof SegmentsModel && visible)
		{
			Segment testMainLoopSegment = ((SegmentsModel)element).getTestMainLoopSegment();
			
			if (testMainLoopSegment != null)
				iterationsCount = testMainLoopSegment.runCount;
		}
		
		if (iterationsCount < 0)
		{
			CtmRun run = parentRunWidget.getRun();
			
			if (run != null)
			{
				String sql = "SELECT COUNT(Timings.TimingId) FROM Timings JOIN Timers USING (TimerId) JOIN Sections USING (SectionId) JOIN Components USING (ComponentId) JOIN Runs USING (RunId) WHERE RunGuid=" + run.getRunId() + " AND SectionTypeId=2 AND Timers.IsSubSequence=0";
				StppdbResultSet rs = run.stppdbQuery(logStack, null, sql, "TestMainLoopIterationsCount");
			
				iterationsCount = rs.getCellAsIntWithDefault(0, 0, 0);

				rs.close();
			}
		}
		
		return iterationsCount;
	}
	
	public IdsCheckTreeElement createModel(LogStack logStack) throws SCException
	{
		return new SegmentsModel(logStack);
	}
	
	class SegmentsModel extends IdsCheckTreeElement
	{
		public SegmentsModel(LogStack logStack) throws SCException
		{
			super(null, 0);
			
			filteredSectionTypeIds = parentRunWidget.getFilters().getFilterSectionTypeIds(true);
			filteredComponentIds = parentRunWidget.getFilters().getFilterComponentIds();

			open(logStack, 0);
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			logStack.startMethod(this, "open()");
			
			IdsCheckTreeElement element;
			
			while (row < resultSet.getRowCount())
			{
				element = resultSet.getCellAsIntWithDefault(row, MODEL_COMPONENT_COL, 0) == 0 ? new Segment(this) : new Component(this);
				children.add(element);
				row = element.open(logStack, row);
			}
			
			logStack.finishMethod();
			return row;
		}
		
		public CtmRun getRun()
		{
			return parentRunWidget.getRun();
		}
		
		public StppdbResultSet getResultSet()
		{
			return resultSet;
		}
		
		public int [] getSegmentIds(boolean checked)
		{
			ArrayList<Integer> segmentIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
			{
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Component)
					((Component)child).getSegmentIds(checked, segmentIds);
				else if (child instanceof Segment)
				{
					if ((!checked || child.isChecked()) && child.isFiltered())
						segmentIds.add(new Integer((int)child.getId()));
				}
			}
			
			int [] result = new int[segmentIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = segmentIds.get(i).intValue();
			
			return result;
		}

		public int [] getTestSegmentIds(boolean checked)
		{
			ArrayList<Integer> testSegmentIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Segment && (!checked || child.isChecked()) && child.isFiltered())
					testSegmentIds.add(new Integer((int)child.getId()));
			
			int [] result = new int[testSegmentIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = testSegmentIds.get(i).intValue();
			
			return result;
		}
		
		public int [] getComponentSegmentIds(boolean checked, int componentId)
		{
			ArrayList<Integer> componentSegmentIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			boolean foundBranch = false;
			for (int i=0; i<children.size() && !foundBranch; i++)
				if ((foundBranch = (child = (IdsCheckTreeElement)children.get(i)) instanceof Component && child.getId() == componentId))
					if ((!checked || child.isChecked()) && child.isFiltered())
						((Component)child).getSegmentIds(checked, componentSegmentIds);
			
			int [] result = new int[componentSegmentIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = componentSegmentIds.get(i).intValue();
			return result;
		}
				
		public Segment getSegment(long segmentId)
		{
			Segment segment = null;
			IdsCheckTreeElement child = null;
			
			for (int i=0; i<children.size() && segment == null; i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Component)
					segment = ((Component)child).getSegment(segmentId);
				else if (child instanceof Segment)
					segment = child.getId() == segmentId ? (Segment)child : null;

			return segment;
		}
		
		public long getComponentId(long segmentId)
		{
			Segment segment = getSegment(segmentId);
			long componentId = -1;
			
			if (segment != null)
				if (segment.getParent() != null && segment.getParent() instanceof Component)
					componentId = ((Component)segment.getParent()).getId();
					
			return componentId;
		}
		
		public SegmentData getSegmentData(LogStack logStack, long segmentId)
		{
			Segment segment = getSegment(segmentId);
			SegmentData data = null;
			
			if (segment != null)
			{
				long componentId = -1;
				
				if (segment.getParent() != null && segment.getParent() instanceof Component)
					componentId = ((Component)segment.getParent()).getId();

				data = new SegmentData(segmentId, segment.present(logStack, 0), segment.startTime, segment.finishTime, componentId, segment.isCustom()); 
			}
					
			return data;
		}
		
		public int [] getUnfinishedSegmentIds(boolean includeTestMainLoop)
		{
			ArrayList<Integer> unfinishedSegmentIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Component)
					((Component)child).getUnfinishedSegmentIds(unfinishedSegmentIds);
				else if (child instanceof Segment && ((Segment)child).finishTime <= 0 && (!((Segment)child).isTestMainLoopSegment || includeTestMainLoop))
					unfinishedSegmentIds.add(new Integer((int)child.getId()));
			
			int [] result = new int[unfinishedSegmentIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = unfinishedSegmentIds.get(i).intValue();
			return result;
		}
		
		public Segment getTestMainLoopSegment()
		{
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Segment && ((Segment)child).isTestMainLoopSegment)
					return (Segment)child;
			
			return null;
		}
	}
	
	class Component extends IdsCheckTreeComponent
	{
		public Component(IdsCheckTreeElement parent)
		{
			super(parent, MODEL_COMPONENT_COL);
			setChecked(true);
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
			Segment segment;
			
			while (row < resultSet.getRowCount() && resultSet.getCellAsInt(row, idColumn) == id)
			{
				children.add(segment = new Segment(this));
				row = segment.open(logStack, row);
			}
			
			return row;
		}
		
		public void getSegmentIds(boolean checked, ArrayList<Integer> segmentIds)
		{
			if ((!checked || isChecked()) && isFiltered())
			{
				Segment segment;
			
				for (int i=0; i<children.size(); i++)
				{
					segment = (Segment)children.get(i);
					
					if ((!checked || segment.isChecked()) && segment.isFiltered())
						segmentIds.add(new Integer((int)segment.getId()));
				}
			}
		}

		public Segment getSegment(long segmentId)
		{
			Segment segment = null;
			
			for (int i=0; i<children.size() && segment == null; i++)
				if (((Segment)children.get(i)).getId() == segmentId)
					segment = (Segment)children.get(i);
			
			return segment;
		}
		
		public boolean canHaveGrandchildren()
		{
			return false;
		}

		public void getUnfinishedSegmentIds(ArrayList<Integer> unfinishedSegmentIds)
		{
			Segment segment;
		
			for (int i=0; i<children.size(); i++)
			{
				segment = (Segment)children.get(i);
				
				if (segment.finishTime <= 0)
					unfinishedSegmentIds.add(new Integer((int)segment.getId()));
			}
		}

		/**
		 * Override superclass in order to add Segment's start-time to model-node-identifier (should guarantee uniqueness).
		 * @see com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement#getModelElement(java.lang.String)
		 */
		public IdsCheckTreeElement getModelElement(LogStack logStack, String idPath)
		{
			int idx = idPath.indexOf(TreeAdapter.ITEM_LEVEL_SEPARATOR);
			
			String childName = idx > 0 ? idPath.substring(0, idx) : idPath;
			String remainderId = idx > 0 ? idPath.substring(idx + TreeAdapter.ITEM_LEVEL_SEPARATOR.length()) : "";
			
			Segment segment = null;
			
			for (int i=0; i<children.size(); i++)
			{
				try
				{
					segment = (Segment)children.get(i);
					
					if (segment.present(logStack, 0).equals(childName))	// Compare names
					{
						if (remainderId.length() > 0)
						{
							if (remainderId.equals("" + segment.startTime))	// Compare start-times
								return segment;
						}
						else
							return segment;	// No start-time found (legacy prefs) - just return first name-match
					}
				}
				catch (Throwable t)
				{
					t.printStackTrace(); // Should only happen if child node is not a Segment (which it always should be).
				}
			}
			
			return null;
		}
	}
	
	class Segment extends IdsCheckTreeSegment
	{
		long startTime, finishTime;
		
		int runCount, failCount, priority;
		
		int type;
		int section;
		
		boolean isTestMainLoopSegment = false;
		
		public Segment(IdsCheckTreeElement parent)
		{
			super(parent, MODEL_SEGMENT_COL);
		}
		
		public boolean isFiltered()
		{
			for (int i=0; i<filteredSectionTypeIds.length; i++)
				if (section == filteredSectionTypeIds[i])
					return true;

			return false;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			id = resultSet.getCellAsInt(row, idColumn);
			
			type = resultSet.getCellAsInt(row, MODEL_SEGTYPE_COL);
			
			component = getParent() instanceof Component;
			
			startTime = resultSet.getCellAsInt(row, MODEL_START_COL);
			finishTime = resultSet.getCellAsIntWithDefault(row, MODEL_FINISH_COL, 0);
			
			runCount = resultSet.getCellAsIntWithDefault(row, MODEL_ITERATIONS_COL, 0);
			failCount = resultSet.getCellAsIntWithDefault(row, MODEL_FAILED_ITERATIONS_COL, 0);
			priority = resultSet.getCellAsIntWithDefault(row, MODEL_PRIORITY_COL, 0);
			
			CtmRun run = parentRunWidget.getRun();
			
			int [] sectionTypeIds = run.helper.getSectionTypeIds(logStack);
			
			String segmentTypeName = run.helper.getSegmentTypeName(logStack, type);
			String sectionTypeName = null;
			
			for (int j=0; j<sectionTypeIds.length; j++)
			{
				sectionTypeName = run.helper.getSectionTypeName(logStack, sectionTypeIds[j]);
				
				if (sectionTypeName.equals("Initialisation"))
				{
					if (segmentTypeName.equals((component ? "TestComponent" : "Test") + " Initialisation"))
					{
						section = sectionTypeIds[j];
						break;
					}
				}
				else if (sectionTypeName.equals("Finalisation"))
				{
					if (segmentTypeName.equals((component ? "TestComponent" : "Test") + " Finalisation"))
					{
						section = sectionTypeIds[j];
						break;
					}
				}
				else
				{
					if (!(segmentTypeName.equals((component ? "TestComponent" : "Test") + " Initialisation") || segmentTypeName.equals((component ? "TestComponent" : "Test") + " Finalisation")))
					{
						section = sectionTypeIds[j];
						
						isTestMainLoopSegment = segmentTypeName.equals("Test MainLoop");
						
						break;
					}
				}
			}
			
			return row + 1;
		}
		
		public String present(LogStack logStack, int column)
		{
			switch(column)
			{
			case SEGMENT_COL:
				return super.present(logStack, column);
			case START_COL:
				return startTime > 0 ? dateFormat.format(new Date(parentRunWidget.getRun().getStartTime() + startTime)) : "";
			case FINISH_COL:
				return finishTime > 0 ? dateFormat.format(new Date(parentRunWidget.getRun().getStartTime() + finishTime)) : "";
			case ITERATIONS_COL:
				return "" + runCount;
			case FAILED_ITERATIONS_COL:
				return "" + failCount;
			case PRIORITY_COL:
				return "" + priority;
			default:
				return "";
			}
		}
		
		public boolean isCustom()
		{
			String typeName = getRun().helper.getSegmentTypeName(new LogStack(this, "isCustom()"), type);
			
			return typeName.equals("Test Custom") || typeName.equals("TestComponent Custom");
		}
		
		public boolean canHaveChildren()
		{
			return false;
		}
		
		/**
		 * Override superclass to add Segment's start-time to model-node-identifier (should guarantee uniqueness).
		 * @see com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement#getIdPath()
		 */
		public String getIdPath(LogStack logStack)
		{
			return component ? (super.getIdPath(logStack) + TreeAdapter.ITEM_LEVEL_SEPARATOR + startTime) : super.getIdPath(logStack); 
		}
		
		public int getEarlierSiblingsCount()
		{
			int count = 0;
			IUITreeElement [] siblings = getParent().getChildren();
			
			for (int i=0; i<siblings.length; i++)
				if (siblings[i] != this)
					if (siblings[i] instanceof Segment)
						if (((Segment)siblings[i]).startTime < startTime)
							count++;
								
			return count;
		}
	}
	
	public void addSegment(LogStack logStack, boolean openSegment) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "addSegment(" + (openSegment?"open":"closed") + ")");
		
		// Get the cntrlr and RunGuid
		CtmRun run = parentRunWidget.getRun();
		ScapaJapiController cntrlr = run.getScapaJapiController();
		String runGuid = run.getRunId();
		int segmentType = 0;
		
		// Get the Component id, if any, from current selection.
		String componentId = "NULL";
		String typeDesc = "Test Custom";
		Object selected = getSelectedObject();
		if (selected != null)
		{
			if (selected instanceof Component)
				componentId = "" + ((Component)selected).getId();
			else if (selected instanceof Segment)
			{
				if (((Segment)selected).getParent() != null && ((Segment)selected).getParent() instanceof Component)
					componentId = "" + ((Component)(((Segment)selected).getParent())).getId();
			}
		}
		
		// Get the SegmentTypeId (creating one if necessary) - Segment types are based on their names essentially, which is not ideal.
		if (!componentId.equals("NULL"))
			typeDesc = "TestComponent Custom";
		String getTypeSql = "SELECT SegmentTypeId FROM SegmentTypesLookup WHERE Description='" + typeDesc + "'";

		StppdbResultSet type = run.stppdbQuery(logStack, cntrlr, getTypeSql, "CheckIfSegmentExists");
		
		if (type.getRowCount() == 0)
		{
			String createTypeSql = "INSERT INTO SegmentTypesLookup VALUES(NULL, 1000, '" + typeDesc + "')";
			run.stppdbUpdate(cntrlr, createTypeSql);
			
			type = run.stppdbQuery(logStack, cntrlr, getTypeSql, "GetSegmentTypeId");
		}
		
		if (type.getRowCount() > 0)
			segmentType = type.getCellAsInt(0, 0);

		if (segmentType > 0)
		{
			// Get a Segment description/name from the user.
			InputDialog dialog = new InputDialog(getShell(), "Create Custom Segment", TestEditorPlugin.getString("NAME"), "", null);
			dialog.open();
			
			if (dialog.getReturnCode() == InputDialog.OK)
			{
				long [] times = parentRunWidget.getNewSegmentStartFinish(logStack, openSegment);
				long startTime = times[0];
				long finishTime = times[1];
				
				int sectionTypeId = 2;
				
				StppdbResultSet sectionTypeRS = run.stppdbQuery(logStack, cntrlr, "SELECT SectionTypeId FROM SectionTypesLookup WHERE Name='Main Loop'", "GetSectionTypeId");
				
				if (sectionTypeRS.getRowCount() > 0)
					sectionTypeId = sectionTypeRS.getCellAsInt(0, 0);
				
				String createSegmentSql = "INSERT INTO Segments (SegmentId, SegmentTypeId, RunId, ComponentId, Description, StartTime, FinishTime, RunCount, FailCount, SectionTypeId, ControlChangeId, IsManual, IsStable) VALUES(NULL, " + segmentType + ", (SELECT runId FROM Runs WHERE RunGuid=" + runGuid + "), " + componentId + ", '" + dialog.getValue() + "', " + startTime + ", " + (finishTime > 0 ? finishTime : "NULL") + ", 0, 0, " + sectionTypeId + ", NULL, 1, 0)";
				run.stppdbUpdate(cntrlr, createSegmentSql);
				
				if (componentId.equals("NULL"))
					componentId = " IS " + componentId;
				else
					componentId = "=" + componentId;
				
				String getSegmentIdSql = "SELECT SegmentId FROM Segments JOIN Runs USING (RunId) WHERE RunGuid=" + runGuid + " AND SegmentTypeId=" + segmentType + " AND ComponentId" + componentId + " AND Segments.StartTime=" + startTime + " AND Segments.Description='" + dialog.getValue() + "' AND Segments.FinishTime" + (finishTime > 0 ? "=" + finishTime : " IS NULL");
				
				StppdbResultSet segmentIdRS = run.stppdbQuery(logStack, cntrlr, getSegmentIdSql, "GetSegmentId");
				
				if (segmentIdRS.getRowCount() > 0)
				{
					long segmentId = segmentIdRS.getCellAsLong(0, 0);
					
					if (finishTime > 0)
					{
						//StppdbResultSet tmp = getCalculatedSegmentRunCounts(false, new int[]{(int)segmentId});
						
						StppdbResultSet tmp = run.stppdbQuery(logStack,  null, getCalculatedRunCountSQL(false, new int[]{(int)segmentId}), "CalcNewSegment");
						
						if (tmp != null)
						{
							int runCount = tmp.getCellAsIntWithDefault(0, MODEL_ITERATIONS_COL, 0);
							int failCount = tmp.getCellAsIntWithDefault(0, MODEL_FAILED_ITERATIONS_COL, 0);

							run.stppdbUpdate(cntrlr, "UPDATE Segments Set RunCount=" + runCount + ", FailCount=" + failCount + " WHERE SegmentId=" + segmentId);
						}
						
						tmp.close();
					}
					
					// Refresh the tree
					flushDataCache();
					updateUI(logStack, true, false);

					Segment data = ((SegmentsModel)element).getSegment(segmentId);
					
					if (data != null)
					{
						data.setChecked(true);
						
						displayTreeCheckedState(getTreeViewer().getTree().getItems());
						
						parentRunWidget.updateStats(logStack, false);
						parentRunWidget.updateTable(logStack, true);
						
						getSettings().save();
					}
				}
			}
		}
		
		logStack.finishMethod();
	}
	
	public void removeSegment() throws ScapaJapiException, SCException
	{
		Object selected = getSelectedObject();
		if (selected != null)
		{
			LogStack logStack = new LogStack(this, "removeSegment()");
			
			if (isSelectedCustom())
			{
				CtmRun run = parentRunWidget.getRun();
				ScapaJapiController cntrlr = run.getScapaJapiController();
				long segmentId = ((Segment)selected).getId();
				boolean checked = ((Segment)selected).isChecked();

				if (MessageDialog.openConfirm(getShell(), "Delete Custom Segment", "Delete Custom Segment '" + ((Segment)selected).present(logStack, 0) + "'\n\nAre you sure?"))
				{
					String sql = "DELETE FROM Segments WHERE SegmentId=" + segmentId;
					run.stppdbUpdate(cntrlr, sql);
					
					removeFromCache(selected);
					flushDataCache();
					
					updateUI(logStack, true, false);
					
					if (checked)
					{
						parentRunWidget.updateStats(logStack, false);
						parentRunWidget.updateTable(logStack, true);
						
						getSettings().save();
					}
				}
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Only Custom Segments can be deleted");
		}
	}
	
	public void finishSegment() throws ScapaJapiException, SCException
	{
		Object selected = getSelectedObject();
		if (selected != null)
		{
			if (isSelectedCustom())
			{
				LogStack logStack = new LogStack(this, "finishSegment()");
				
				CtmRun run = parentRunWidget.getRun();
				ScapaJapiController cntrlr = run.getScapaJapiController();
				long segmentId = ((Segment)selected).getId();
				boolean checked = ((Segment)selected).isChecked();

				String sql = "UPDATE Segments SET FinishTime=" + (run.getMaxMainLoopTime() - run.getStartTime()) + " WHERE SegmentId=" + segmentId;
				run.stppdbUpdate(cntrlr, sql);
						
				updateUI(logStack, true, false);
				
				if (checked)
				{
					parentRunWidget.updateStats(logStack, false);
					parentRunWidget.updateTable(logStack, true);
				}
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Only Custom Segments can be finished");
		}
	}
	
	public void customiseSegment(long segmentId, int startTime, int finishTime) throws ScapaJapiException, SCException
	{
		LogStack logStack = new LogStack(this,"customiseSegment()");
		
		Segment seg = ((SegmentsModel)element).getSegment(segmentId);
	
		if (seg != null)
		{
			int oldPosition = seg.getEarlierSiblingsCount();
			int newPosition = oldPosition;
			
			CtmRun run = parentRunWidget.getRun();
			ScapaJapiController cntrlr = run.getScapaJapiController();

			seg.startTime = startTime;
			seg.finishTime = finishTime;
			
			newPosition = seg.getEarlierSiblingsCount();

			String sql = "UPDATE Segments SET StartTime=" + startTime + ", FinishTime=" + (finishTime > startTime ? finishTime : "NULL") + " WHERE SegmentId=" + segmentId;
			run.stppdbUpdate(cntrlr, sql);
			
			//StppdbResultSet tmp = getCalculatedSegmentRunCounts(false, new int[]{(int)segmentId});
			
			StppdbResultSet tmp = run.stppdbQuery(logStack,  null, getCalculatedRunCountSQL(false, new int[]{(int)segmentId}), "CalcSegment");
			
			if (tmp != null)
			{
				seg.runCount = tmp.getCellAsIntWithDefault(0, MODEL_ITERATIONS_COL, 0);
				seg.failCount = tmp.getCellAsIntWithDefault(0, MODEL_FAILED_ITERATIONS_COL, 0);

				sql = "UPDATE Segments Set RunCount=" + seg.runCount + ", FailCount=" + seg.failCount + " WHERE SegmentId=" + segmentId;
				run.stppdbUpdate(cntrlr, sql);
				
				tmp.close();
				
				run.helper.customiseSegmentData(logStack, (int)segmentId, startTime, finishTime, seg.runCount, seg.failCount);
			}
			else
			{
				run.helper.setSegmentStartTime(logStack, (int)segmentId, startTime);
				run.helper.setSegmentFinishTime(logStack, (int)segmentId, finishTime);
			}
			
			if (newPosition == oldPosition)
			{
				refreshResultSet(logStack);
				refresh(seg, false);
			}
			else
			{
				flushDataCache();
				updateUI(logStack, true, false);
			}
		}
	}
	
	public void recalculateSegments(LogStack logStack, boolean all, String title) throws ScapaJapiException, SCException
	{
		CtmRun run = parentRunWidget.getRun();
		ScapaJapiController cntrlr;
		
		if (run != null && (cntrlr = run.getScapaJapiController()) != null && element != null && element instanceof SegmentsModel)
		{
			logStack.startMethod("recalculate" + (all?"AllSegments":"SelectedSegment"));
			
			StppdbResultSet rs = null;
			
			if (all)
			{
				//rs = getCalculatedSegmentRunCounts(false, null);
				
				rs = run.stppdbQuery(logStack, cntrlr, getCalculatedRunCountSQL(false, null), "RecalculateAllSegments");
			}
			else
			{
				Object selected = getSelectedObject();
				
				if (selected != null && selected instanceof Segment)
				{
					//rs = getCalculatedSegmentRunCounts(false, new int[]{(int)((Segment)selected).getId()});
					
					rs = run.stppdbQuery(logStack, cntrlr, getCalculatedRunCountSQL(false, new int[]{(int)((Segment)selected).getId()}), "RecalculateSelectedSegments");
				}
			}
				
			if (rs != null && rs.getRowCount() > 0)
			{
				Segment segment;
				int segmentId, runCount, failCount;
				boolean runCountChanged;
				
				ArrayList<Segment> modifiedSegments = new ArrayList<Segment>(); 
				StringBuffer modifiedSegmentsDesc = new StringBuffer();

				for (int i=0; i<rs.getRowCount(); i++)
				{
					segmentId = rs.getCellAsInt(i, MODEL_SEGMENT_COL);
					runCount = rs.getCellAsIntWithDefault(i, MODEL_ITERATIONS_COL, 0);
					failCount = rs.getCellAsIntWithDefault(i, MODEL_FAILED_ITERATIONS_COL, 0);

					segment = ((SegmentsModel)element).getSegment(segmentId);

					if (segment == null || runCount != segment.runCount || failCount != segment.failCount)
					{
						run.stppdbUpdate(cntrlr, "UPDATE Segments Set RunCount=" + runCount + ", FailCount=" + failCount + " WHERE SegmentId=" + segmentId);
						
						if (segment != null)
						{
							if (modifiedSegments.size() > 0)
								modifiedSegmentsDesc.append("\n");

							modifiedSegments.add(segment);
							
							modifiedSegmentsDesc.append(segment.present(logStack, SEGMENT_COL));
							
							if (runCountChanged = segment.runCount != runCount)
							{
								modifiedSegmentsDesc.append(" - Run-Count changed from " + segment.runCount + " to " + runCount);
								
								segment.runCount = runCount;
							}

							if (segment.failCount != failCount)
							{
								if (runCountChanged)
									modifiedSegmentsDesc.append(", ");
								else
									modifiedSegmentsDesc.append(" - ");
								modifiedSegmentsDesc.append("Fail-Count changed from " + segment.failCount + " to " + failCount);

								segment.failCount = failCount;
							}
						}
					}
				}
				
				if (modifiedSegments.size() > 0)
				{
					modifiedSegmentsDesc.insert(0, "" + modifiedSegments.size() + " Segment" + (modifiedSegments.size()==1?"":"s") + " Updated.\n\n");
					
					new TextMessageDialog(getShell(), 1, title, modifiedSegmentsDesc.toString(), null, null).open();
					
					for (int i=0; i<modifiedSegments.size(); i++)
						refresh(modifiedSegments.get(i), false);
					
					flushDataCache();
					
					parentRunWidget.updateSummary(logStack, false);
				}
				else
					MessageDialog.openInformation(getShell(), title, "No changes detected");
			}
			else
				MessageDialog.openError(getShell(), title, "Recalculate Failed - No run-count" + (all?"s":"") + " returned");
			
			if (rs != null)
				rs.close();
			
			logStack.finishMethod();
		}
	}
	
	public boolean isSelectedCustom()
	{
		Object selected = getSelectedObject();
		if (selected != null && selected instanceof Segment)
			return ((Segment)selected).isCustom();
		return false;
	}
	
	public boolean isSelectedFinished()
	{
		Object selected = getSelectedObject();
		if (selected != null && selected instanceof Segment)
			return ((Segment)selected).finishTime > ((Segment)selected).startTime;
		return false;
	}
	
	public void putDialogSettings(IDialogSettings dialogSettings)
	{
		super.putDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
			
		for (int i=0; i<sections.length; i++)
			showTitles = sections[i].getBoolean(SHOW_TITLES);
	}
	
	public void getDialogSettings(IDialogSettings dialogSettings)
	{
		super.getDialogSettings(dialogSettings);
		
		IDialogSettings [] sections = dialogSettings.getSections();
		
		for (int i=0; i<sections.length; i++)
			sections[i].put(SHOW_TITLES, showTitles);
	}
	
//////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
	
	// Unused/experimental Code
	
	// Columns in calculated Run-Counts result-set (used to update SegmentsModel).
	/*
	static final int CALC_COMPONENT_COL			= 0;
	static final int CALC_SEGMENT_COL			= 1;
	static final int CALC_SECTION_COL			= 2;
	static final int CALC_TIMER_COL				= 3;
	static final int CALC_ITERATIONS_COL		= 4;
	static final int CALC_FAILED_ITERATIONS_COL	= 5;
	*/

	/*
	 * Alternative way to calculate Segment RunCounts using standard Report queries.
	 * Currently unused.
	 */
	private StppdbResultSet getCalculatedSegmentRunCount(boolean unfinishedSegmentsOnly, int [] segmentIds) throws ScapaJapiException
	{
		LogStack logStack = new LogStack(this, "getCalculatedSegmentRunCounts");
		
		ScapaJapiDatabaseQueryResult query = null;
		StppdbResultSet rs = null;
		ScapaJapiException exc = null;
		
		StppdbMetrics metrics = new StppdbMetrics();
		metrics.clear();
		metrics.include(StppdbMetrics.MET_ITRNS_ID, StppdbMetrics.AGG_CNT_ID, true);
		metrics.include(StppdbMetrics.MET_ITRNS_FAIL_ID, StppdbMetrics.AGG_CNT_ID, true);
		
		try
		{
			query = Reports.doReportQuery(logStack, parentRunWidget.getRun(), metrics, new SegmentCalculationReportFilters(segmentIds), !unfinishedSegmentsOnly, false, true);
		
			rs = new StppdbResultSet(query.getFormattedResultSet("scapa"));
		
			//rs.debug("Report");
		}
		catch (ScapaJapiException e)
		{
			exc = e;
		}

		if (rs != null)
			rs.close();
		
		if (query != null)
			try{query.destroy();}catch(Throwable ignore) {}
		
		if (exc != null)
			throw exc;
		
		return rs;
	}
	
	class SegmentCalculationReportFilters extends FiltersAdapter
	{
		int [] segmentIds = null;
		int [] sectionTypeIds = null;
		int [] timerIds = null;
		
		public SegmentCalculationReportFilters(int [] segmentIds)
		{
			super(parentRunWidget.getFilters());
			
			// We try to increase the Report/query efficiency by filtering out irrelevant SectionTypes and Timers
			
			if (segmentIds == null || segmentIds.length == 0)
			{
				this.segmentIds = ((SegmentsModel)element).getSegmentIds(false);	// To do all Segments we have to explicitly specify all the SegmentIds.
				
				sectionTypeIds = super.getFilterSectionTypeIds(true);				// And we can defer to the parent RunWiget's section type filtering.
			}
			else
			{
				ArrayList<Integer> sectionTypes = new ArrayList<Integer>();

				Segment segment;
				Integer tmp;

				this.segmentIds = segmentIds;
				
				// Filter out any SectionTypes that are not relevant to the specified Segments
				for (int i=0; i<segmentIds.length; i++)
					if ((segment = ((SegmentsModel)element).getSegment(segmentIds[i])) != null)
						if (!sectionTypes.contains(tmp = new Integer(segment.section)))
							sectionTypes.add(tmp);
					
				sectionTypeIds = new int[sectionTypes.size()];
				for (int i=0; i<sectionTypeIds.length; i++)
					sectionTypeIds[i] = sectionTypes.get(i).intValue();
			}

			// Filter out any main (Total) Section Timers that are not relevant to the SectionTypes of the specified Segments.
			timerIds = new int[sectionTypeIds.length];
			for (int i=0; i<timerIds.length; i++)
				timerIds[i] = parentRunWidget.getFiltersWidget().getTotalTimerId(sectionTypeIds[i]);
		}
		
		public boolean getFilterBySegments()
		{
			return true;
		}
		
		public int [] getFilterSegmentIds()
		{
			return segmentIds;
		}
		
		public String getFilterSegmentsMode()
		{
			return SELECTED_MODE;
		}
		
		public int [] getFilterSectionTypeIds(boolean rootOnly)
		{
			return sectionTypeIds;
		}
		
		public int [] getFilterTimerIds()
		{
			return timerIds;
		}
		
		public int [] getFilterAgentIds()
		{
			return new int[0];
		}

		public int [] getFilterIterations()
		{
			return new int[0];
		}
	}
}
