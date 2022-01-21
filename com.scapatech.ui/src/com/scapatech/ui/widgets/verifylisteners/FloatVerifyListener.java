/**********************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited and others
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors: 
 * Scapa Technologies Limited - Initial API and implementation
 **********************************************************************/

package com.scapatech.ui.widgets.verifylisteners;

import org.eclipse.swt.events.VerifyEvent;
import org.eclipse.swt.events.VerifyListener;
import org.eclipse.swt.widgets.Text;

public class FloatVerifyListener implements VerifyListener
{
	// This code not currently used - should remove any starting zeros to give a decent 
	// representation of a float.
	
	public String remove_starting_zeros(String text)
	{
		if (text.equals(""))
			return text;
					
		int i = 0;
		
		while (text.charAt(i) == '0' && i < text.length())
			i++;
		if ((i != 0) && (text.charAt(i) != '.') && (i != text.length()))
		{
			text = text.substring(0,i-1);			
		}
		return text;		
	}
		
	public void verifyText(VerifyEvent e)
	{
		if (e.text.length() == 0)
		{
			e.doit = true;
		}
		else
		{
			String text = ((Text) e.getSource()).getText();
			
			int start = e.start;
			int end = e.end;
									
			String new_text = text.substring(0,start) + e.text + text.substring(end,text.length());
			if (new_text.equals("."))
			{
				new_text = "0.";
				e.text = "0.";								
			}			
			try
			{
				Float.parseFloat(new_text);
				e.doit = true;
			}
			catch (NumberFormatException ex)
			{
				e.doit = false;
			}
		}		
	}
}
