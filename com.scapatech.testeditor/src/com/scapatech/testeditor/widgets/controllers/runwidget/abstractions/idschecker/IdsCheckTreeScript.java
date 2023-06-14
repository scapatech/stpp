package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import com.scapatech.utils.logger.LogStack;

public abstract class IdsCheckTreeScript extends IdsCheckTreeSection
{
	public IdsCheckTreeScript(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(LogStack logStack, int column)
	{
		return column == 0 ? getRun().helper.getSectionName(logStack, (int)getId()) : "";
	}
}
