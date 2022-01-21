package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentsCheckTree;

public class SegmentStartAction extends Action
{
	SegmentsCheckTree segmentsTree;
	
	public SegmentStartAction(SegmentsCheckTree segmentsTree)
	{
		super("Start Custom Segment", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_START_SEGMENT));
		
		this.segmentsTree = segmentsTree;
	}
	
	public void run()
	{
		try
		{
			segmentsTree.addSegment(true);
		}
		catch (Throwable t)
		{
			MessageDialog.openError(segmentsTree.getShell(), getText(), t.getMessage());
		}
	}
}
