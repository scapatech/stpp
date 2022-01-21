/*
 * Created on 10-Oct-2011
 */
package com.scapatech.testeditor.scapa3.model;

import java.net.InetAddress;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCController;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;

/**
 * @author Neil Sanderson
 */
public class Result extends ControllerElement
{
	String name = "";
	long startTime = 0;
	
	public Result(Results parent, String result)
	{
		super(parent);
		
		String [] parsed = parseFileName(result);

		name = parsed[0];
		startTime = Long.valueOf(parsed[1]);
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(getController().getRunningTests().getLastRunningTests().contains(getID()) ? TestEditorImageManager.IMG_STPPDB_LIVE : TestEditorImageManager.IMG_STPPDB);
	}
	
	public String getText()
	{
		return name + (startTime > 0 ? (" - Created: " + formatTime(startTime)) : "");
	}
	
	public static String getClassName()
	{
		return TestEditorPlugin.getString("SCAPA_RESULTS_DATABASE_CLASS_NAME");
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer();
		
		info.append("A " + getClassName() + " is created by a " + RunningTest.getClassName() + ", as a repository for its results data\n\n");
		info.append("Test Name:\t" + name + "\n");
		info.append("Test Started:\t" + (startTime > 0 ? formatTime(startTime) : "Unknown") + "\n");
		info.append("\n");

		info.append("Status:\t" + (getController().getRunningTests().getLastRunningTests().contains(getID()) ? "Live":"Historical") + "\n");
			
		info.append("\nDatabase File");

		String host = getController().getHost();
		
		try
		{
			if (InetAddress.getByName(host).isLoopbackAddress() || InetAddress.getByName(host).getHostAddress().equals(InetAddress.getLocalHost().getHostAddress()))
				info.append(":\n");
			else
				info.append(" (on host: " + host + "):\n");
		}
		catch (Exception e)
		{
			info.append(" (on host: " + host + "):\n");
		}

		try
		{
			info.append(getController().getWorkspace() + "\\" + SCController.RESULTS_DIRECTORY + "\\" + getID() + "." + SCController.RESULTS_FILE_EXTENSION + "\n");
		}
		catch (Exception e)
		{
			info.append("Error: GetWorkspace() query failed - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		}
		
		return info.toString();
	}
	
	public String getID()
	{
		return name + (startTime > 0 ? "_" + startTime : "");
	}
}
