package com.scapatech.actions.commandline;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.FileDialog;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteLoopSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMFinalisationSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMInitialisationSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMWait;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMOut;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.Invoker2Action;

public class ImportCommandsFromTextFileAction extends Invoker2Action 
{
	static String newClientHandleValue = "CAFFAFFE";
	static int preCallSleep = 100;
	
	public void run()
	{
		section.setWaitCursor(true);
		
		try
		{
			FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
			fileDialog.setText(getText());
				
			String file = fileDialog.open();
			
			if (file != null)
			{
				TEMTestComponent component = (TEMTestComponent)testSuiteElement;
				TEMExecuteLoopSection mainLoop = (TEMExecuteLoopSection)component.getExecute().getSections()[TEMExecute.EXECUTE];
				TEMApiCall call;
				TEMData data;
				
				TEMOut clientHandle = getClientHandleArg();
				
				BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file)));
				String line = reader.readLine();
				
				while (line != null) 
				{
					if (!line.equals(""))
					{
						mainLoop.addChild(new TEMWait(mainLoop, preCallSleep, TEMWait.HUMAN));
						
						mainLoop.addChild(call = new TEMApiCall(mainLoop, "CallCommand"));
						
						data = (TEMData)call.getDatas().get(0);
						if (clientHandle == null)
							data.getIn().setValue(newClientHandleValue);
						else
						{
							data.getIn().setValue(clientHandle.getValue());
							if (clientHandle.getParameter() != null)
								data.getIn().setParameter(clientHandle.getParameter());
						}
						
						data = (TEMData)call.getDatas().get(1);
						data.getIn().setValue(line);
					}
					
					line = reader.readLine();
				}
					
				section.markDirty();
				section.getViewer().refresh(testSuiteElement);
			}
		}
		catch (Exception e)
		{
			MessageDialog.openError(getShell(), "Form Cache Error", e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
	
	/*
	 * Find the client handle which is the first (and only) argument of an existing 'Startup' call.
	 */
	TEMOut getClientHandleArg() throws TEMInvalidTestException
	{
		TEMOut out = null;
		
		TEMTestComponent component = (TEMTestComponent)testSuiteElement;
		
		ArrayList children;
		Object child;
		
		for (int s=TEMExecute.INITIALISE; s<TEMExecute.FINALISE && out == null; s++)
		{
			children = component.getExecute().getSections()[s].getExecuteChildren();

			for (int i=0; i<children.size() && out == null; i++)
				if ((child = children.get(i)) instanceof TEMApiCall)
					if (((TEMApiCall)child).getProcedure().equals("Startup"))
						out = ((TEMData)((TEMApiCall)child).getDatas().get(0)).getOut();
		}
		
		if (out == null)
		{
			// We didn't find one, so we'll make one...
			
			TEMApiCall call;
			TEMData data;
			
			TEMInitialisationSection initialisation = (TEMInitialisationSection)component.getExecute().getSections()[TEMExecute.INITIALISE];
			TEMFinalisationSection finalisation = (TEMFinalisationSection)component.getExecute().getSections()[TEMExecute.FINALISE];

			initialisation.addChild(call = new TEMApiCall(initialisation, "Startup"));
			data = (TEMData)call.getDatas().get(0);
			out = data.getOut();
			out.setValue(newClientHandleValue);
			
			finalisation.addChild(call = new TEMApiCall(finalisation, "Cleanup"));
			data = (TEMData)call.getDatas().get(0);
			data.getIn().setValue(newClientHandleValue);
			data.getOut().setValue(newClientHandleValue);
		}
		
		return out;
	}
}