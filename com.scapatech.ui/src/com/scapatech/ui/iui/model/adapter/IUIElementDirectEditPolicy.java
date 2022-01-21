/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited.
 *
 * Contributors:
 *     Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui.iui.model.adapter;

import org.eclipse.gef.Request;
import org.eclipse.gef.commands.Command;
import org.eclipse.gef.editpolicies.ComponentEditPolicy;
import org.eclipse.gef.requests.DirectEditRequest;

import com.scapatech.ui.iui.element.UIElementIPropertySource;

public class IUIElementDirectEditPolicy extends ComponentEditPolicy 
{
	public static String REQ_CHANGE_UIPROPERTY = "change.iui.property";//$NON-NLS-1$
	
	public static String IUIELEMENT_ROLE = "iuielement";
	
	public Command getCommand(Request request) {
		if (REQ_CHANGE_UIPROPERTY.equals(request.getType()))
			return getUIPropertyChangeCommand((IUIPropertyChangeRequest)request);
		return super.getCommand(request);
	}
	

	protected Command getUIPropertyChangeCommand(IUIPropertyChangeRequest request) 
	{
		IUIPropertyChangeCommand cmd = new IUIPropertyChangeCommand();
		
		UIElementIPropertySource source = request.getSource();
		String propertyName = request.getName();
		
		cmd.setSource(request.getSource());
		cmd.setPropertyName(propertyName);
		cmd.setOldValue(source.getUIProperty(propertyName).getValueObject());
		cmd.setNewValue(request.getValue());
		
		return cmd;
	}

	protected void showCurrentEditValue(DirectEditRequest request) 
	{
		//String value = (String)request.getCellEditor().getValue();
		//((Label)getHostFigure()).setText(value);
		
		
		//hack to prevent async layout from placing the cell editor twice.
		//	getHostFigure().getUpdateManager().performUpdate();
	}
}
