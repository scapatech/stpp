package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.utils.logger.LogStack;

public abstract class IdsCheckTreeSection extends IdsCheckTreeElement
{
	protected boolean isTimer = false;
	
	public IdsCheckTreeSection(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(LogStack logStack, int column)
	{
		return column == 0 ? getRun().helper.getSectionName(logStack, (int)id) : "";
	}
	
	public Image getImage()
	{
		LogStack logStack = new LogStack(this, "getImage()");
		
		String imageId = TestEditorImageManager.IMG_EXECUTE;
		
		String sectionName = getRun().helper.getSectionTypeName(logStack, getSectionTypeId());
		
		if (sectionName.equals("Initialisation"))
			imageId = isTimer ? TestEditorImageManager.IMG_TIMER_INITIALISE : TestEditorImageManager.IMG_INITIALISE;
		else if (sectionName.equals("Main Loop"))
			imageId = isTimer ? TestEditorImageManager.IMG_TIMER_MAINLOOP : TestEditorImageManager.IMG_LOOP;
		else if (sectionName.equals("Finalisation"))
			imageId = isTimer ? TestEditorImageManager.IMG_TIMER_FINALISE : TestEditorImageManager.IMG_FINALISE;
		else if (sectionName.equals("Script"))
			imageId = TestEditorImageManager.IMG_SCRIPT2;
			
		return TestEditorImageManager.INSTANCE.getImage(imageId);
	}

	public int getSectionTypeId()
	{
		LogStack logStack = new LogStack(this, "getSectionTypeId()");
		return getRun().helper.getSectionTypeId(logStack, (int)id);
	}
}
