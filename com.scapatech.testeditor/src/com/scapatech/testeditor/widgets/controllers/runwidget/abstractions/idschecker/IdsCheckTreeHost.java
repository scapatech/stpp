package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;

public abstract class IdsCheckTreeHost extends IdsCheckTreeElement
{
	public IdsCheckTreeHost(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(int column)
	{
		return column == 0 ? getRun().helper.getHostName((int)id) : "";
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_HOST);
	}
}
