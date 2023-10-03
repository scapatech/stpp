package com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import org.eclipse.jface.action.IContributionManager;
import org.eclipse.jface.action.Separator;
import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.StppdbResultSet;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.projects.CtmRun;
import com.scapatech.testeditor.widgets.controllers.runwidget.RunWidget;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.IShowTitles;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTree;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeComponent;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeElement;
import com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker.IdsCheckTreeSegment;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentAddAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentDeleteAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentFinishAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.SegmentStartAction;
import com.scapatech.testeditor.widgets.controllers.runwidget.actions.ShowTitlesAction;
import com.scapatech.ui.widgets.treeble.TreeAdapter;
import com.scapatech.ui.widgets.treeble.TreebleColumn;
import com.scapatech.utils.logger.LogStack;

public class SegmentsCheckTree extends IdsCheckTree implements IShowTitles
{
	public static final SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss SSS");
	
	// Columns in underlying data model (database query result-set)
	static final int MODEL_COMPONENT_COL = 0;
	static final int MODEL_SEGMENT_COL = 1;
	static final int MODEL_SEGTYPE_COL = 2;
	static final int MODEL_START_COL = 3;
	static final int MODEL_FINISH_COL = 4;
	static final int MODEL_ITERATIONS_COL = 5;
	static final int MODEL_FAILED_ITERATIONS_COL = 6;
	static final int MODEL_PRIORITY_COL = 7;

	// Columns in presentation table
	static final int SEGMENT_COL = 0;
	static final int START_COL = 1;
	static final int FINISH_COL = 2;
	static final int ITERATIONS_COL = 3;
	static final int FAILED_ITERATIONS_COL = 4;
	static final int PRIORITY_COL = 5;
	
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
		// Note: the refreshData argument is currently ignored.
		
		logStack.startMethod(this, "updateUI(" + (automatic?"auto":"user") + ")");
		
		CtmRun run = parentRunWidget.getRun();
		
		if (run == null)
			setUIElement(null);
		else
		{
			boolean fullRefresh = true;
			
			ScapaJapiController cntrlr = run.getScapaJapiController();
			
			if (automatic && element != null && element instanceof SegmentsModel)
			{
				StppdbResultSet currentResultSet = resultSet;
				
				if (currentResultSet != null)
				{
					String oldStructureString = getResultSetStructureString();

					resultSet = run.stppdbQuery(logStack, cntrlr, getCachedRunCountSQL(), "GetCachedSegmentRunCounts");
					
					if (oldStructureString.equals(getResultSetStructureString()))
					{
						resultSet = currentResultSet;
						
						fullRefresh = !refreshUnfinishedSegments(logStack);
					}
				}
			}
			
			if (fullRefresh)
			{
				resultSet = run.stppdbQuery(logStack, cntrlr, getCachedRunCountSQL(), "GetCachedSegmentRunCounts(fullRefresh)");
				
				setUIElement(createModel(logStack), run.getUniqueSettingsId());
				
				refreshUnfinishedSegments(logStack);
			}
		}
		
		logStack.finishMethod();
	}
	
	private boolean refreshUnfinishedSegments(LogStack logStack) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "refreshUnfinishedSegments()");
		
		boolean ok = true;
		
		int [] segmentIds = ((SegmentsModel)element).getUnfinishedSegmentIds(false);
		
		StppdbResultSet openSegments = parentRunWidget.getRun().stppdbQuery(logStack, null, getUnfinishedSegmentsRunCountSQL(segmentIds), "CalculateUnfinishedSegmentRunCounts");
		
		for (int i=0; i<openSegments.getRowCount() && ok; i++)
		{
			long openSegmentId = openSegments.getCellAsLong(i, MODEL_SEGMENT_COL);
			
			Segment segment = ((SegmentsModel)element).getSegment(openSegmentId);
			
			if (ok = segment != null)
			{
				segment.startTime = openSegments.getCellAsLongWithDefault(i, MODEL_START_COL, 0);
				segment.finishTime = openSegments.getCellAsLongWithDefault(i, MODEL_FINISH_COL, 0);
				segment.runCount = openSegments.getCellAsInt(i, MODEL_ITERATIONS_COL);
				segment.failCount = openSegments.getCellAsInt(i, MODEL_FAILED_ITERATIONS_COL);

				refresh(segment, false);
			}
		}
		
		Segment testMainLoopSegment = ((SegmentsModel)element).getTestMainLoopSegment();
		if (testMainLoopSegment != null)
		{
			testMainLoopSegment.runCount = parentRunWidget.getIterationsCount();
			testMainLoopSegment.failCount = parentRunWidget.getFailedIterationsCount();
			
			refresh(testMainLoopSegment, false);
		}
			
		logStack.finishMethod();
		
		return ok;
	}

	private boolean refreshActiveSegments(LogStack logStack, boolean unfinishedSegmentsOnly) throws ScapaJapiException, SCException
	{
		logStack.startMethod(this, "refreshActiveSegments(" + (unfinishedSegmentsOnly?"unfinishedOnly":"") + ")");
		
		boolean ok = true;
		
		// First we have to construct an array of segment ids which are the selected custom segments
		
		ArrayList<Integer> checkedCustomSegmentIds = new ArrayList<Integer>();
		int [] segmentIds = getCheckedSegmentIds();
		
		// Loop 1 gives us all selected segment ids
		for(int i=0; i<segmentIds.length; i++)
		{
			Segment s = ((SegmentsModel)element).getSegment(segmentIds[i]);
			
			if (s.isCustom())
			{
				if (unfinishedSegmentsOnly)
				{
					if (s.finishTime == 0)
					{
						checkedCustomSegmentIds.add(new Integer(segmentIds[i]));
					}
				}
				else
					checkedCustomSegmentIds.add(new Integer(segmentIds[i]));
			}					
		}
		
		segmentIds = new int[checkedCustomSegmentIds.size()];
		
		// Loop 2 gives us all selected custom segment ids
		for(int i=0; i<segmentIds.length; i++)
			segmentIds[i] = checkedCustomSegmentIds.get(i).intValue();
		
		// Now we can pass the selected, custom, segment ids array into our sql function
		
		StppdbResultSet openSegments = parentRunWidget.getRun().stppdbQuery(logStack, null, getCalculatedRunCountSQL(unfinishedSegmentsOnly, segmentIds), "CalculateSegmentRunCounts");
		
		for (int i=0; i<openSegments.getRowCount() && ok; i++)
		{
			long openSegmentId = openSegments.getCellAsLong(i, MODEL_SEGMENT_COL);
			
			Segment segment = ((SegmentsModel)element).getSegment(openSegmentId);
			
			if (ok = segment != null)
			{
				segment.startTime = openSegments.getCellAsLongWithDefault(i, MODEL_START_COL, 0);
				segment.finishTime = openSegments.getCellAsLongWithDefault(i, MODEL_FINISH_COL, 0);
				segment.runCount = openSegments.getCellAsInt(i, MODEL_ITERATIONS_COL);
				segment.failCount = openSegments.getCellAsInt(i, MODEL_FAILED_ITERATIONS_COL);

				refresh(segment, false);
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
	
	public String getSQL(LogStack logStack)
	{
		return getCalculatedRunCountSQL(false, null);
	}
	
	private String getCachedRunCountSQL()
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
		sql.append("\tSegments.SegmentId");
		
		return sql.toString();
	}
	
	private String getCalculatedRunCountSQL(boolean unfinishedSegmentsOnly, int [] segmentIds) 
	{
		StringBuffer sql = new StringBuffer();
		
		StringBuffer segmentIdsClause = null;
		
		if (segmentIds != null && segmentIds.length > 0)
		{
			segmentIdsClause = new StringBuffer("Segment IN (");
			
			for (int i=0; i<segmentIds.length; i++)
				segmentIdsClause.append((i==0?"":",") + segmentIds[i]);
			
			segmentIdsClause.append(")");
		}	
		
		sql.append("SELECT\n");
		sql.append("\tComponent,\n");
		sql.append("\tSegment,\n");
		sql.append("\tType,\n");
		sql.append("\tStart,\n");
		sql.append("\tFinish,\n");
		sql.append("\tIFNULL (Runs, 0) AS Runs,\n");
		sql.append("\tIFNULL (Fails, 0) AS Fails,\n");
		sql.append("\tPriority\n");
		sql.append("FROM\n");
		sql.append("(\n");
		sql.append("\tSELECT\n");
		sql.append("\t\tSegments.ComponentId AS Component,\n");
		sql.append("\t\tSegments.SegmentId AS Segment,\n");
		sql.append("\t\tSegments.SegmentTypeId AS Type,\n");
		sql.append("\t\tSegments.StartTime AS Start,\n");
		sql.append("\t\tSegments.FinishTime AS Finish,\n");
		sql.append("\t\tSegmentTypesLookup.Priority AS Priority\n");
		sql.append("\tFROM\n");
		sql.append("\t\tSegments\n");
		sql.append("\t\tJOIN SegmentTypesLookup USING (SegmentTypeId)\n");
		sql.append("\t\tJOIN Runs USING (RunId)\n");
		sql.append("\tWHERE\n");
		sql.append("\t\tRunGuid=" + getRunGuid() + "\n");
		sql.append("\t\tAND\n");
		sql.append("\t\tPriority>=200\n");
		if (unfinishedSegmentsOnly)
		{
			sql.append("\t\tAND\n");
			
			if (segmentIdsClause == null)
			{
				sql.append("\t\tFinish IS NULL\n");
			}
			else
			{
				sql.append("\t\t(\n");
				sql.append("\t\t\tFinish IS NULL\n");
				sql.append("\t\t\tOR\n");
				sql.append("\t\t\t" + segmentIdsClause + "\n");
				sql.append("\t\t)\n");
			}
		}
		else
		{
			if (segmentIdsClause != null)
			{
				sql.append("\t\tAND\n");
				sql.append("\t\t" + segmentIdsClause + "\n");
			}
		}
		sql.append(")\n");
		sql.append("LEFT JOIN\n");
		sql.append("(\n");
		sql.append("\tSELECT\n");
		sql.append("\t\tSegments.SegmentId AS Segment,\n");
		sql.append("\t\tTimers.TimerId AS Timer,\n");
		sql.append("\t\tCOUNT(Timings.TimingId) AS Runs,\n");
		sql.append("\t\tSUM(CASE WHEN Timings.FailCount > 0 THEN 1 ELSE 0 END) AS Fails\n");
		sql.append("\tFROM\n");
		sql.append("\t\tTimings\n");
		sql.append("\t\tJOIN Timers USING (TimerId)\n");
		sql.append("\t\tJOIN Sections USING (SectionId)\n");
		sql.append("\t\tJOIN Components USING (ComponentId)\n");
		sql.append("\t\tJOIN Runs USING (RunId)\n");
		sql.append("\t\tJOIN Segments ON\n");
		sql.append("\t\t(\n");
		sql.append("\t\t\tSegments.RunId = Runs.RunId\n");
		sql.append("\t\t\tAND\n");
		sql.append("\t\t\t(\n");
		sql.append("\t\t\t\tSegments.ComponentId IS NULL\n");
		sql.append("\t\t\t\tOR\n");
		sql.append("\t\t\t\tSegments.ComponentId = Components.ComponentId\n");
		sql.append("\t\t\t)\n");
		sql.append("\t\t\tAND\n");
		sql.append("\t\t\tTimings.FinishTime > Segments.StartTime\n");
		sql.append("\t\t\tAND\n");
		sql.append("\t\t\t(\n");
		sql.append("\t\t\t\tSegments.FinishTime IS NULL\n");
		if (!unfinishedSegmentsOnly)
		{
			sql.append("\t\t\t\tOR\n");
			sql.append("\t\t\t\tTimings.FinishTime <= Segments.FinishTime\n");
		}
		sql.append("\t\t\t)\n");
		sql.append("\t\t)\n");
		sql.append("\tWHERE\n");
		sql.append("\t\tRunGuid=" + getRunGuid() + "\n");
		sql.append("\t\tAND\n");
		sql.append("\t\tTimers.IsSubSequence=0\n");
		if (unfinishedSegmentsOnly)
		{
			sql.append("\t\tAND\n");
			
			if (segmentIdsClause == null)
			{
				sql.append("\t\tSegments.FinishTime IS NULL\n");
			}
			else
			{
				sql.append("\t\t(\n");
				sql.append("\t\t\tSegments.FinishTime IS NULL\n");
				sql.append("\t\t\tOR\n");
				sql.append("\t\t\t" + segmentIdsClause + "\n");
				sql.append("\t\t)\n");
			}
		}
		else
		{
			if (segmentIdsClause != null)
			{
				sql.append("\t\tAND\n");
				sql.append("\t\t" + segmentIdsClause + "\n");
			}
		}
		sql.append("\tGROUP BY\n");
		sql.append("\t\tSegment\n");
		sql.append(") USING (Segment)\n");
		sql.append("ORDER BY\n");
		sql.append("\tComponent,\n");
		sql.append("\tSegment\n");
		
		return sql.toString();
	}
	
	private String getUnfinishedSegmentsRunCountSQL(int [] segmentIds) 
	{
		StringBuffer sql = new StringBuffer();
		
		StringBuffer segmentIdsClause = null;
		
		if (segmentIds != null && segmentIds.length > 0)
		{
			segmentIdsClause = new StringBuffer("Segment IN (");
			
			for (int i=0; i<segmentIds.length; i++)
				segmentIdsClause.append((i==0?"":",") + segmentIds[i]);
			
			segmentIdsClause.append(")");
		}
		
		sql.append("SELECT\n");
		sql.append("\tSegments.ComponentId AS Component,\n");
		sql.append("\tSegments.SegmentId AS Segment,\n");
		sql.append("\tSegments.SegmentTypeId AS Type,\n");
		sql.append("\tSegments.StartTime AS Start,\n");
		sql.append("\tSegments.FinishTime AS Finish,\n");
		sql.append("\tCOUNT(Timings.TimingId) AS Runs,\n");
		sql.append("\tSUM(CASE WHEN Timings.FailCount > 0 THEN 1 ELSE 0 END) AS Fails,\n");
		sql.append("\tSegmentTypesLookup.Priority AS Priority\n");
		sql.append("FROM\n");
		sql.append("\tTimings\n");
		sql.append("\tJOIN Timers USING (TimerId)\n");
		sql.append("\tJOIN Sections USING (SectionId)\n");
		sql.append("\tJOIN Components USING (ComponentId)\n");
		sql.append("\tJOIN Runs USING (RunId)\n");
		sql.append("\tJOIN Segments ON\n");
		sql.append("\t(\n");
		sql.append("\t\tSegments.RunId = Runs.RunId\n");
		sql.append("\t\tAND\n");
		sql.append("\t\t(\n");
		sql.append("\t\t\tSegments.ComponentId IS NULL\n");
		sql.append("\t\t\tOR\n");
		sql.append("\t\t\tSegments.ComponentId = Components.ComponentId\n");
		sql.append("\t\t)\n");
		sql.append("\t\tAND\n");
		sql.append("\t\t\tTimings.FinishTime > Segments.StartTime\n");
		sql.append("\t)\n");
		sql.append("\t\tJOIN SegmentTypesLookup USING (SegmentTypeId)\n");
		sql.append("\tWHERE\n");
		sql.append("\t\tSections.SectionTypeId=2\n");
		sql.append("\t\tAND\n");
		sql.append("\t\tTimers.IsSubSequence=0\n");
		sql.append("\t\tAND\n");
		sql.append("\t\t" + segmentIdsClause + "\n");
		sql.append("\tGROUP BY\n");
		sql.append("\t\tSegment\n");
		sql.append("\tORDER BY\n");
		sql.append("\t\tComponent,\n");
		sql.append("\t\tSegment");
		
		return sql.toString();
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
		return element != null && element instanceof SegmentsModel ? ((SegmentsModel)element).getCheckedSegmentIds() : new int[0];
	}
	
	public int [] getCheckedTestSegmentIds()
	{
		return element != null && element instanceof SegmentsModel ? ((SegmentsModel)element).getCheckedTestSegmentIds() : new int[0];
	}

	public int [] getCheckedComponentSegmentIds(int componentId)
	{
		return element != null && element instanceof SegmentsModel ? ((SegmentsModel)element).getCheckedComponentSegmentIds(componentId) : new int[0];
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
			
			manager.add(new Separator());
		}
		
		manager.add(new ShowTitlesAction("Show Column Titles", this));
		
		super.fillContributionManager(manager);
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
			
			logStack.startMethod(this, "open()");
			open(logStack, 0);
			logStack.finishMethod();
		}
		
		public int open(LogStack logStack, int row) throws SCException
		{
			IdsCheckTreeElement element;
			
			while (row < resultSet.getRowCount())
			{
				element = resultSet.getCellAsIntWithDefault(row, MODEL_COMPONENT_COL, 0) == 0 ? new Segment(this) : new Component(this);
				children.add(element);
				row = element.open(logStack, row);
			}
			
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
		
		public int [] getCheckedSegmentIds()
		{
			ArrayList<Integer> checkedSegmentIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
			{
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Component)
					((Component)child).getCheckedSegmentIds(checkedSegmentIds);
				else if (child instanceof Segment)
				{
					if (child.isChecked() && child.isFiltered())
						checkedSegmentIds.add(new Integer((int)child.getId()));
				}
			}
			
			int [] result = new int[checkedSegmentIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = checkedSegmentIds.get(i).intValue();
			
			return result;
		}

		public int [] getCheckedTestSegmentIds()
		{
			ArrayList<Integer> checkedTestSegmentIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			for (int i=0; i<children.size(); i++)
				if ((child = (IdsCheckTreeElement)children.get(i)) instanceof Segment && child.isChecked() && child.isFiltered())
					checkedTestSegmentIds.add(new Integer((int)child.getId()));
			
			int [] result = new int[checkedTestSegmentIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = checkedTestSegmentIds.get(i).intValue();
			
			return result;
		}
		
		public int [] getCheckedComponentSegmentIds(int componentId)
		{
			ArrayList<Integer> checkedComponentSegmentIds = new ArrayList<Integer>();
			IdsCheckTreeElement child;
			
			boolean foundBranch = false;
			for (int i=0; i<children.size() && !foundBranch; i++)
				if ((foundBranch = (child = (IdsCheckTreeElement)children.get(i)) instanceof Component && child.getId() == componentId))
					if (child.isChecked() && child.isFiltered())
						((Component)child).getCheckedSegmentIds(checkedComponentSegmentIds);
			
			int [] result = new int[checkedComponentSegmentIds.size()];
			for (int i=0; i<result.length; i++)
				result[i] = checkedComponentSegmentIds.get(i).intValue();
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
		
		public void getCheckedSegmentIds(ArrayList<Integer> checkedSegmentIds)
		{
			if (isChecked() && isFiltered())
			{
				Segment segment;
			
				for (int i=0; i<children.size(); i++)
				{
					segment = (Segment)children.get(i);
					
					if (segment.isChecked() && segment.isFiltered())
						checkedSegmentIds.add(new Integer((int)segment.getId()));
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
						
						if (isTestMainLoopSegment = segmentTypeName.equals("Test MainLoop"))
						{
							runCount = parentRunWidget.getIterationsCount();
							failCount = parentRunWidget.getFailedIterationsCount();
						}
						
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
			return super.getIdPath(logStack) + TreeAdapter.ITEM_LEVEL_SEPARATOR + startTime; 
		}
	}
	
	public void addSegment(LogStack logStack, boolean openSegment) throws ScapaJapiException, SCException
	{
		//String methodDesc = "addSegment(" + (openSegment?"open":"closed") + ")";
		
		logStack.startMethod(this, "addSegment(" + (openSegment?"open":"closed") + ")");
		
		// Get the cntrlr and runguid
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
						StppdbResultSet tmp = run.stppdbQuery(logStack, cntrlr, getCalculatedRunCountSQL(false, new int[]{(int)segmentId}), "GetCalculatedRunCount");
						
						if (tmp != null)
						{
							int runCount = tmp.getCellAsIntWithDefault(0, MODEL_ITERATIONS_COL, 0);
							int failCount = tmp.getCellAsIntWithDefault(0, MODEL_FAILED_ITERATIONS_COL, 0);
							
							run.stppdbUpdate(cntrlr, "UPDATE Segments Set RunCount=" + runCount + ", FailCount=" + failCount + " WHERE SegmentId=" + segmentId);
						}
					}
					
					// Refresh the tree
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
			CtmRun run = parentRunWidget.getRun();
			ScapaJapiController cntrlr = run.getScapaJapiController();

			seg.startTime = startTime;
			seg.finishTime = finishTime;

			try
			{
				run.helper.setSegmentStartTime(logStack, (int)segmentId, startTime);
				run.helper.setSegmentFinishTime(logStack, (int)segmentId, finishTime);
			}
			catch (Throwable t)
			{
				run.helper.refreshSegmentsData(logStack);
			}
			
			String sql = "UPDATE Segments SET StartTime=" + startTime + ", FinishTime=" + (finishTime > startTime ? finishTime : "NULL") + " WHERE SegmentId=" + segmentId;
			run.stppdbUpdate(cntrlr, sql);
			
			StppdbResultSet tmp = run.stppdbQuery(logStack, cntrlr, getCalculatedRunCountSQL(false, new int[]{(int)segmentId}), "CalculateSegmentRunCount");
			if (tmp != null)
			{
				seg.runCount = tmp.getCellAsIntWithDefault(0, MODEL_ITERATIONS_COL, 0);
				seg.failCount = tmp.getCellAsIntWithDefault(0, MODEL_FAILED_ITERATIONS_COL, 0);
				
				sql = "UPDATE Segments Set RunCount=" + seg.runCount + ", FailCount=" + seg.failCount + " WHERE SegmentId=" + segmentId;
				run.stppdbUpdate(cntrlr, sql);
			}
			
			refresh(seg, false);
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
}
