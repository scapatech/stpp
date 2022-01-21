package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentsCheckTree;

public class SegmentDeleteAction extends Action
{
	SegmentsCheckTree segmentsTree;
	
	public SegmentDeleteAction(SegmentsCheckTree segmentsTree)
	{
		super("Delete Custom Segment", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_REMOVE));
		
		this.segmentsTree = segmentsTree;
	}
	
	public void run()
	{
		try
		{
			segmentsTree.removeSegment();
		}
		catch (Throwable t)
		{
			MessageDialog.openError(segmentsTree.getShell(), getText(), t.getMessage());
		}
	}
}
