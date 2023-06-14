package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.utils.logger.LogStack;

public abstract class IdsCheckTreeComponent extends IdsCheckTreeElement
{
	public IdsCheckTreeComponent(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(LogStack logStack, int column)
	{
		return column == 0 ? getRun().helper.getComponentName(logStack, (int)id) : "";
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_COMPONENT);
	}
}
