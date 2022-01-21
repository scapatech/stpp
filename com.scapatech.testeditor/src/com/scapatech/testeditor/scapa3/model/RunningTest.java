/*
 * Created on 10-Oct-2011
 */
package com.scapatech.testeditor.scapa3.model;

import java.net.InetAddress;
import java.text.SimpleDateFormat;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCController;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.scapa3.views.controllers.Scapa3ControllersView;

/**
 * @author Neil Sanderson
 */
public class RunningTest extends ControllerElement
{
	String name = "";
	long startTime = 0;
	
	//public static final SimpleDateFormat SDF = new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss");
	
	public static final SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a");
	
	public static final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, d MMM yyyy");
	
	public RunningTest(RunningTests parent, String runningTest)
	{
		super(parent);
		
		String [] parsed = parseFileName(runningTest);

		name = parsed[0];
		startTime = Long.valueOf(parsed[1]);
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_RUN_RUNNING);
	}
	
	public String getText()
	{
		return name + (startTime > 0 ? (" - Started: " + formatTime(startTime)) : "");
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer();
		
		info.append("A " + getClassName() + " is a Scapa test that is a currently executing (live)\n\n");
		info.append("Test Name:\t" + name + "\n");
		info.append("Test Started:\t" + (startTime > 0 ? formatTime(startTime) : "Unknown") + "\n");		
		info.append("\n");

		info.append("\nResults Database File");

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
			info.append(getController().getWorkspace() + "\\" + SCController.RESULTS_DIRECTORY + "\\" + name + "_" + startTime + "." + SCController.RESULTS_FILE_EXTENSION + "\n");
		}
		catch (Exception e)
		{
			info.append("Error: GetWorkspace() query failed - " + e.getClass().getSimpleName() + "(" + e.getMessage() + ")");
		}
		
		return info.toString();
	}

	
	public static String getClassName()
	{
		return TestEditorPlugin.getString("SCAPA_RUNNING_TEST_CLASS_NAME");
	}
	
	public String getID()
	{
		return getController().getID() + Scapa3ControllersView.ID_SEPARATOR + name + (startTime > 0 ? "_" + startTime : "");
	}
}
