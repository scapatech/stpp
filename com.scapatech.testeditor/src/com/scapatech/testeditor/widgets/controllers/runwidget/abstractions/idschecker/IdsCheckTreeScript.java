package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

public abstract class IdsCheckTreeScript extends IdsCheckTreeSection
{
	public IdsCheckTreeScript(IdsCheckTreeElement parent, int idColumn)
	{
		super(parent, idColumn);
	}
	
	public String present(int column)
	{
		return column == 0 ? getRun().helper.getSectionName((int)getId()) : "";
	}
}
