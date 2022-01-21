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
public class Results extends ControllerElement
{
	transient String lastResults = "";
	
	public Results(Controller parent)
	{
		super(parent);
	}
	
	public Image getImage()
	{
		return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
	}
	
	public String getText()
	{
		return "Results";
	}
	
	public static String getClassName()
	{
		return "Scapa Test Results";
	}
	
	public String getLastResults()
	{
		return lastResults;
	}
	
	public boolean getResults() throws Exception
	{
		boolean changed = false;
		out().writeShort(SCProtocol.SC_WS__GET_RESULTS_FILES);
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
				byte [] resultsBytes = new byte[size];
			
				in().readFully(resultsBytes, 0, size);
				
				tmp = new String(new String(resultsBytes));
			}
			
			if (!tmp.equals(lastResults))
			{
				changed = true;
				children = new ArrayList();
				lastResults = tmp;
				
				if (lastResults.length() > 0)
				{
					String [] resultsArray = lastResults.split(",");
				
					for (int i=0; i<resultsArray.length; i++)
						children.add(new Result(this, resultsArray[i]));
				}
			}
      	}
		
		return changed;
	}
}
