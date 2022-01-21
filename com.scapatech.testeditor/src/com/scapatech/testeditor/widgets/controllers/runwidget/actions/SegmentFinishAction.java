package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentsCheckTree;

public class SegmentFinishAction extends Action
{
	SegmentsCheckTree segmentsTree;
	
	public SegmentFinishAction(SegmentsCheckTree segmentsTree)
	{
		super("Finish Custom Segment", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_MARK_FINISH));
		
		this.segmentsTree = segmentsTree;
	}
	
	public void run()
	{
		try
		{
			segmentsTree.finishSegment();
		}
		catch (Throwable t)
		{
			MessageDialog.openError(segmentsTree.getShell(), getText(), t.getMessage());
		}
	}
}
