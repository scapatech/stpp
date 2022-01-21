package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;

public abstract class IdsCheckTreeSection extends IdsCheckTreeElement
{
	public IdsCheckTreeSection(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(int column)
	{
		return column == 0 ? getRun().helper.getSectionName((int)id) : "";
	}
	
	public Image getImage()
	{
		String imageId = TestEditorImageManager.IMG_EXECUTE;
		
		String sectionName = getRun().helper.getSectionName((int)id);		
		
		if (sectionName.equals("Initialisation"))
			imageId = TestEditorImageManager.IMG_INITIALISE;
		else if (sectionName.equals("Main Loop"))
			imageId = TestEditorImageManager.IMG_LOOP;
		else if (sectionName.equals("Finalisation"))
			imageId = TestEditorImageManager.IMG_FINALISE;
			
		return TestEditorImageManager.INSTANCE.getImage(imageId);
	}

	public int getSectionTypeId()
	{
		return getRun().helper.getSectionTypeId((int)id);
	}
}
