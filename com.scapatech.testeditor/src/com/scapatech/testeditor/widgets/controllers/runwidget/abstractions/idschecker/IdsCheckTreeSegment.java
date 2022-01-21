package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;

public abstract class IdsCheckTreeSegment extends IdsCheckTreeElement
{
	protected boolean component = false;
	
	public IdsCheckTreeSegment(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(int column)
	{
		return column == 0 ? getRun().helper.getSegmentName((int)id) : "";
	}
	
	public Image getImage()
	{
		String imageId = TestEditorImageManager.IMG_MARK;
		boolean openSegment = getRun().helper.getSegmentFinishTime((int)id) == 0;
		boolean componentSegment = getRun().helper.getSegmentComponent((int)id) != 0;
		boolean customSegment = getRun().helper.isSegmentCustom((int)id);
		
		if (openSegment)
		{
			if (customSegment)
				imageId = componentSegment ? TestEditorImageManager.IMG_SEGMENT_COMPONENT_CUSTOM_OPEN : TestEditorImageManager.IMG_SEGMENT_TEST_CUSTOM_OPEN;
			else
				imageId = componentSegment ? TestEditorImageManager.IMG_SEGMENT_COMPONENT_OPEN : TestEditorImageManager.IMG_SEGMENT_TEST_OPEN;
		}
		else
		{
			if (customSegment)
				imageId = componentSegment ? TestEditorImageManager.IMG_SEGMENT_COMPONENT_CUSTOM_CLOSED : TestEditorImageManager.IMG_SEGMENT_TEST_CUSTOM_CLOSED;
			else
				imageId = componentSegment ? TestEditorImageManager.IMG_SEGMENT_COMPONENT_CLOSED : TestEditorImageManager.IMG_SEGMENT_TEST_CLOSED;
		}
			
		return TestEditorImageManager.INSTANCE.getImage(imageId);
	}
}
