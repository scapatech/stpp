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

	/**
	 * The 'Data Parent' refers to the element's parent in the result-set data grid.
	 * This is normally the same thing as the parent element/node in the presentation tree (TreeModel), but not in the case of Sections,
	 * or more specifically Scripts - A Script is a special type of Section whose presentation parent is one of Test's main Sections,
	 * but that parent Section's id is not part of the result-set row for this Script Section. We skip past it to the parent Segment
	 * or Component (or whatever). 
	 */
	public IdsCheckTreeElement getDataParent()
	{
		if (parent != null && parent instanceof IdsCheckTreeSection)
			return (IdsCheckTreeElement)parent.getParent();
		
		return super.getDataParent();
	}
}
