/*
 * Created on 07-Oct-2011
 */
package com.scapatech.testeditor.scapa3.model;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.scapatech.controller.SCProtocol;

/**
 * @author Neil Sanderson
 */
public class RunningTests extends ControllerElement
{
	transient String lastRunningTests = "";
	
	public RunningTests(Controller parent)
	{
		super(parent);
	}
	
	public Image getImage()
	{
		return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
	}
	
	public String getText()
	{
		return "Running Tests";
	}
	
	public static String getClassName()
	{
		return "Running Tests";
	}
	
	public String getLastRunningTests()
	{
		return lastRunningTests;
	}
	
	public boolean getRunningTests() throws Exception
	{
		boolean changed = false;
		
		out().writeShort(SCProtocol.SC_WS__GET_RUNNINGTEST_FILES);
      	out().writeInt(0);
      	out().flush();

      	int errorTypeCode = in().readInt();
      	
      	if (errorTypeCode != 0)
      	{
	    	int errorMsgLen = in().readInt();
	    	
	    	if (errorMsgLen > 0)
	    	{
				byte [] errorMsgBytes = new byte[errorMsgLen];
				
				in().readFully(errorMsgBytes, 0, errorMsgLen);
				
				String errorMsg = new String(errorMsgBytes);
				
				System.err.println(errorMsg);
	    	}
	    	
			changed = true;
			children = new ArrayList();
     	}
      	else
      	{
			int size = in().readInt();
			String tmp = "";
			
			if (size > 0)
			{
				byte [] runningTestsBytes = new byte[size];
			
				in().readFully(runningTestsBytes, 0, size);
				
				tmp = new String(new String(runningTestsBytes));
			}
			
			if (!tmp.equals(lastRunningTests))
			{
				changed = true;
				children = new ArrayList();
				lastRunningTests = tmp;
				
				if (lastRunningTests.length() > 0)
				{
					String [] runningTestsArray = lastRunningTests.split(",");
			
					for (int i=0; i<runningTestsArray.length; i++)
						children.add(new RunningTest(this, runningTestsArray[i]));
				}
			}
      	}
		
		return changed;
	}
}
