package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.utils.logger.LogStack;

public abstract class IdsCheckTreeTimer extends IdsCheckTreeElement
{
	protected boolean scriptBased = false;
	protected boolean eventBased = true;
	
	public IdsCheckTreeTimer(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public void configure(boolean scriptBased, boolean eventBased)
	{
		this.scriptBased = scriptBased;
		this.eventBased = eventBased;
	}
	
	public String present(LogStack logStack, int column)
	{
		return column == 0 ? getRun().helper.getTimerName(logStack, (int)id) : "";
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(scriptBased ? (eventBased ? TestEditorImageManager.IMG_TIMER_SCRIPT : TestEditorImageManager.IMG_TIMER_SETSCRIPT) : (eventBased ? TestEditorImageManager.IMG_TIMER : TestEditorImageManager.IMG_TIMER_SET));
	}
}
