package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;

public abstract class IdsCheckTreeSection extends IdsCheckTreeElement
{
	protected boolean isTimer = false;
	
	public IdsCheckTreeSection(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(int column)
	{
		return column == 0 ? getRun().helper.getSectionName((int)id) : "";
		
		//return column == 0 ? getRun().helper.getSectionTypeName(getSectionTypeId()) : "";
	}
	
	public Image getImage()
	{
		String imageId = TestEditorImageManager.IMG_EXECUTE;
		
		String sectionName = getRun().helper.getSectionTypeName(getSectionTypeId());
		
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
		return getRun().helper.getSectionTypeId((int)id);
	}
}
