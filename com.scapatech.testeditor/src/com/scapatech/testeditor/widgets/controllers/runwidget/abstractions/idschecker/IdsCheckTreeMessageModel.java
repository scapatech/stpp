package com.scapatech.testeditor.widgets.controllers.runwidget.abstractions.idschecker;

import com.scapatech.controller.SCException;
import com.scapatech.utils.logger.LogStack;

public 	class IdsCheckTreeMessageModel extends IdsCheckTreeElement
{
	public IdsCheckTreeMessageModel(String msg)
	{
		super(null, 0);
		
		children.add(new MessageElement(this, msg));
	}
	
	class MessageElement extends IdsCheckTreeElement
	{
		String msg;
		public MessageElement(IdsCheckTreeMessageModel parent, String msg)
		{
			super(parent, 0);
			this.msg = msg;
		}

		public int open(LogStack logStack, int row) throws SCException
		{
			return row;
		}
		
		public String present(LogStack logStack, int col)
		{
			return col == 0 ? msg : ""; 
		}
	}

	public int open(LogStack logStack, int row) throws SCException
	{
		return row;
	}
}

