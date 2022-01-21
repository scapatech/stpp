package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;

public abstract class IdsCheckTreeComponent extends IdsCheckTreeElement
{
	public IdsCheckTreeComponent(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(int column)
	{
		return column == 0 ? getRun().helper.getComponentName((int)id) : "";
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_COMPONENT);
	}
}
