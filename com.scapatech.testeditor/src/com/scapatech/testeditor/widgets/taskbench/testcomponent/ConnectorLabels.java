package com.scapatech.testeditor.widgets.taskbench.testcomponent;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.application.Application;

public class ConnectorLabels
{
	static boolean usePluginProperties = false;
	
	public static String getConnectorDescription(TEMTestComponentElement tce)
	{
		try
		{
			if (usePluginProperties)
			{
				String key = tce.getPresentationConnector().getNLSConnectorDescriptionKey();
				String value = TestEditorPlugin.getString(key);
				
				return value.equals(key) ? tce.getPresentationConnector().getDescription() : value;
			}
			else
				return tce.getPresentationConnector().getDescription();
		}
		catch (TEMInvalidTestException e)
		{
			return "Connector Description Not Found";
		}
	}
	
    public static String getInvokerName(TEMTestComponentElement tce, String invokerName)
    {
		try
		{
			if (usePluginProperties)
			{
				String key = tce.getConnector().getNLSInvokerNameKey(invokerName);
				String value = TestEditorPlugin.getString(key);
				
				return value.equals(key) ? invokerName : value;
			}
			else
				return invokerName;
		}
		catch (TEMInvalidTestException e)
		{
			return "Invoker Name Not Found";
		}
    }
    
    public static String getInvokerDescription(TEMTestComponentElement tce, String invokerName)
    {
		try
		{
			if (usePluginProperties)
			{
				String key = tce.getConnector().getNLSInvokerDescriptionKey(invokerName);
				String value = TestEditorPlugin.getString(key);
				
				return value.equals(key) ? tce.getConnector().getInvokerDescription(invokerName) : value;
			}
			else
				return tce.getConnector().getInvokerDescription(invokerName);
		}
		catch (TEMInvalidTestException e)
		{
			return "Invoker Description Not Found";
		}
    }
    
    public static String getInvoker2Name(TEMTestComponentElement tce, String invoker2Name)
    {
		try
		{
			if (usePluginProperties)
			{
				String key = tce.getConnector().getNLSInvoker2NameKey(invoker2Name);
				String value = TestEditorPlugin.getString(key);
				
				return value.equals(key) ? invoker2Name : value;
			}
			else
				return invoker2Name;
		}
		catch (TEMInvalidTestException e)
		{
			return "Invoker2 Name Not Found";
		}

    }
    
    public static String getInvoker2Description(TEMTestComponentElement tce, String invoker2Name)
    {
		try
		{
			if (usePluginProperties)
			{
				String key = tce.getConnector().getNLSInvokerDescriptionKey(invoker2Name);
				String value = TestEditorPlugin.getString(key);
				
				return value.equals(key) ? tce.getConnector().getInvoker2Description(invoker2Name) : value;
			}
			else
				return tce.getConnector().getInvoker2Description(invoker2Name);
		}
		catch (TEMInvalidTestException e)
		{
			return "Invoker2 Description Not Found";
		}
    }
    
    public static String getType(TEMTestComponentElement tce, String type)
	{
		try
		{
			if (usePluginProperties)
			{
				String key = tce.getConnector().getNLSTypeKey(type);
				String value = TestEditorPlugin.getString(key);
				
				return value.equals(key) ? type : value;
			}
			else
				return type;
		}
		catch (TEMInvalidTestException e)
		{
			return type;
		}
	}
    
    public static String getProcedure(TEMTestComponentElement tce, String procedureName)
    {
		try
		{
			if (usePluginProperties)
			{
				String key = tce.getConnector().getNLSProcedureKey(procedureName);
				String value = TestEditorPlugin.getString(key);
				
				return value.equals(key) ? procedureName : value;
			}
			else
				return procedureName;
		}
		catch (TEMInvalidTestException e)
		{
			return procedureName;
		}
    }
    
    public static String getData(TEMTestComponentElement tce, String procedureName, String argumentDescription)
    {
		try
		{
			if (usePluginProperties)
			{
				String key = tce.getConnector().getNLSDataKey(procedureName, argumentDescription);
				String value = TestEditorPlugin.getString(key);
				
				return value.equals(key) ? argumentDescription : value;
			}
			else
				return argumentDescription;
		}
		catch (TEMInvalidTestException e)
		{
			return argumentDescription;
		}
    }	
}
