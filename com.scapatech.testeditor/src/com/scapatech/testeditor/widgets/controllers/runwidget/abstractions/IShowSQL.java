package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions;

import com.scapatech.utils.logger.LogStack;

public interface IShowSQL
{
	public String getSQL(LogStack logStack);
	
	public String getSQLName();
}
