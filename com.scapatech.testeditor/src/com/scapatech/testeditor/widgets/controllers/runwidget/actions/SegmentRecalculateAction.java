package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentsCheckTree;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.utils.logger.LogStack;

public class SegmentRecalculateAction extends Action
{
	boolean all;
	SegmentsCheckTree segmentsTree;
	
	public SegmentRecalculateAction(SegmentsCheckTree segmentsTree, boolean all)
	{
		super(all?"Recalculate All Segments":"Recalculate Selected Segment", null);
		
		this.all = all;
		
		this.segmentsTree = segmentsTree;
	}
	
	public void run()
	{
		try
		{
			segmentsTree.recalculateSegments(new LogStack(this, getText()), all, getText());
		}
		catch (Throwable t)
		{
			Debugger.showErrorDialog(segmentsTree.getShell(), getText(), null, t);
		}
	}
}
