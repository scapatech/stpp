package com.scapatech.actions.ThinClient.model;

import java.util.ArrayList;

import com.scapatech.actions.ThinClient.model.properties.Maskable;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.utils.iui.element.UIElementAdapter;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UIEnumerationItem;
import com.scapatech.utils.iui.properties.UITextProperty;

public class VDI extends UIEnumerationItem
{
	Masks masks = new Masks();
	
	String vdiMask;
	String serverMask;
	String clientMask;
	
	ArrayList<String> ignoredProperties = new ArrayList<String>();
	
	public VDI(String name, String description, String attributeValue, String vdiMask, String serverMask, String clientMask)
	{
		super(name, description, attributeValue);
		
		this.vdiMask = vdiMask;
		this.serverMask = serverMask;
		this.clientMask = clientMask;
		
		//maskStandard();
	}
	
	public VDI(String name, String description, String attributeValue)
	{
		this(name, description, attributeValue, null, null, null);
	}
	
	public void checkUIProperties(ArrayList<IUIProperty> props) throws TEMInvalidTestException
	{
		for (int i=0; i<props.size(); i++)
			checkUIProperty((IUIProperty)props.get(i));
	}
	
	public void checkUIProperty(IUIProperty property) throws TEMInvalidTestException
	{
		if (property instanceof Maskable && property instanceof ITaskProperty)
		{
			String state = null;
			String instruct = null;
			
			if (((ITaskProperty)property).getTaskProperty().isGeneralised())
			{
				state = "parameterised";
				instruct = "De-parameterise";
			}
			
			if (((ITaskProperty)property).getTaskProperty().isFragmented())
			{
				state = "fragmented";
				instruct = "De-fragment";
			}

			if (state != null)
				throw new TEMInvalidTestException("Applying the VDI mask: '" + getName() + "' involves overwriting the value for the ThinClient property: '" + property.getName() + "'. This property is currently " + state + ", therefore the VDI mask cannot be applied.\n\n" + instruct + " this property and try again.");
		}
	}
	
	public void maskUIProperties(ArrayList<IUIProperty> props, boolean initial)
	{
		for (int i=0; i<props.size(); i++)
			maskUIProperty((IUIProperty)props.get(i), initial);
	}
		
	public void maskUIProperty(IUIProperty property, boolean initial)
	{
		IUIProperty mask = masks.getUIProperty(property.getAttributeName());
		
		if (mask == null)
		{
			property.setVisible(true);
			
			if (property instanceof Maskable)
				((Maskable)property).unmask();
		}
		else
		{
			property.setVisible(mask.getVisible());
			
			if (mask.getName().length() > 0)
				property.setName(mask.getName());
			
			if (mask.getDescription().length() > 0)
				property.setDescription(mask.getDescription());
			
			if (property instanceof Maskable)
				((Maskable)property).mask(getAttributeValue(), mask.getDefaultValueObject().toString(), initial);
		}
	}
	
	public void addMask(String id, String name, String description, boolean visible, String defaultValue)
	{
		IUIProperty mask = masks.getUIProperty(id);
		
		if (mask == null)
		{
			UITextProperty p = new UITextProperty(name, "", defaultValue, description, id);
			p.setVisible(visible);
			
			masks.getUIProperties().add(p);
		}
		else
		{
			if (name != null && name.length() > 0)
				mask.setName(name);
			
			if (description != null && description.length() > 0)
				mask.setDescription(description);

			if (defaultValue != null)
				mask.setDefaultValueObject(defaultValue);
			
			mask.setVisible(visible);
		}
	}
	
	public void addMask(String id, String name, String description, boolean visible)
	{
		addMask(id, name, description, visible, "");
		
		if (!visible)
			ignoredProperties.add(id);	// The mask makes the property invisible, and there is no new value specified, so the mask is essentially just saying that the property is ignored/irrelevant at runtime.
	}
	
	public boolean isPropertyIgnored(String id)
	{
		return ignoredProperties.contains(id);
	}
	
	/*
	void maskStandardee()
	{
		if (serverMask != null && serverMask.length() > 0)
		{
			addMask(ThinClientTask.SCAPA_SERVER_STDPROP, serverMask, "", true);
			//addMask(ThinClientTask.DOMAIN_STDPROP, serverMask + " Domain", "", true);
		}
		
		if (vdiMask != null && vdiMask.length() > 0)
		{
			addMask(ThinClientTask.APPLICATION_STDPROP, vdiMask + " Published Application", "", true);
		}

		if (clientMask != null && clientMask.length() > 0)
		{
			addMask(ThinClientTask.MANUAL_STDPROP, clientMask + " Launch Command", "", true);
			addMask(ThinClientTask.LAUNCH_TIMEOUT_RCPROP, clientMask + " Startup Timeout", "", true);
			addMask(ThinClientTask.FINAlIZE_TIMEOUT_RCPROP, clientMask + " Shutdown Timeout", "", true);
			addMask(ThinClientTask.KILL_CLIENT_ON_CONNECT_FAIL_RCPROP, "Kill " + clientMask + " on Connect Fail", "", true);
			addMask(ThinClientTask.KILL_CLIENT_ON_DISCONNECT_FAIL_RCPROP, "Kill " + clientMask + " on Disconnect Fail", "", true);
			addMask(ThinClientTask.SESSION_CLIENT_WINDOW_TITLE_RCPROP, clientMask + " Window Title Validator", "", true);
			addMask(ThinClientTask.SESSION_CLIENT_WINDOW_CLASS_RCPROP, clientMask + " Window Class Validator", "", true);
			
			addMask(ThinClientTask.PRECONNECT_STDPROP, clientMask + " Pre-Launch Command", "", true);
			addMask(ThinClientTask.PRE_CONNECTION_CMD_TIMEOUT_RCPROP, clientMask + " Pre-Launch Command Timeout", "", true);
			addMask(ThinClientTask.PRECONNECT_DELAY_STDPROP, clientMask + " Pre-Launch Command Delay", "", true);
		}
	}
	*/
	
	public UIElementAdapter getMasks()
	{
		return masks;
	}
	
	class Masks extends UIElementAdapter{}
}

