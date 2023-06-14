package com.scapatech.testeditor.widgets.controllers.runwidget.actions;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.runwidget.filters.segments.SegmentsCheckTree;
import com.scapatech.utils.logger.LogStack;

public class SegmentAddAction extends Action
{
	SegmentsCheckTree segmentsTree;
	
	public SegmentAddAction(SegmentsCheckTree segmentsTree)
	{
		super("Add Custom Segment", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_ADD_SEGMENT));
		
		this.segmentsTree = segmentsTree;
	}
	
	public void run()
	{
		try
		{
			LogStack logStack = new LogStack(this, getText());
			segmentsTree.addSegment(logStack, false);
		}
		catch (Throwable t)
		{
			MessageDialog.openError(segmentsTree.getShell(), getText(), t.getMessage());
		}
	}
}
