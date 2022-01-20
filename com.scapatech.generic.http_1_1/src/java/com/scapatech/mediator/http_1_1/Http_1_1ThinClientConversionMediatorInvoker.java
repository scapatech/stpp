package com.scapatech.mediator.http_1_1;

import java.util.ArrayList;

import com.scapatech.controller.mediator.TestComponentMediatorAdapter;
import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.utils.application.Application;

public final class Http_1_1ThinClientConversionMediatorInvoker extends TestComponentMediatorAdapter
{
	static final boolean VERBOSE = false;
	
	public final void transformTestComponent(TEMTestComponent tc)throws TEMInvalidTestException
	{
	    try
	    {
	    	tc.setApplicationName("com.scapatech.generic.ThinClient");
	    	
	    	Application thinClientApplication = tc.getTest().getApplication(tc.getApplicationName());
	    	
	    	// Remove any calls not supported by the ThinClient connector.
	    	int i = 0;
	    	ArrayList children = tc.getExecute().getAllChildren();
	    	while (i<children.size())
	    	{
				TEMElement child = (TEMElement)children.get(i++);
				
				if (child instanceof TEMApiCall)
				{
					if(!thinClientApplication.containsProcedure(((TEMApiCall)child).getProcedure()))
					{
						child.getParent().removeChild(child);
						displayer.setStatus("Omitting call '" + ((TEMApiCall)child).getProcedure() + "'. It is not supported by Scapa for ThinClient.");
					}
				}
	    	}
	    		
	    	// Move all http calls into Initialisation section
	    	TEMExecuteSection initialisationSection = tc.getExecute().getSections()[TEMExecute.INITIALISE];
	    	for (i=TEMExecute.EXECUTE; i<=TEMExecute.FINALISE; i++)
	    	{
	    		TEMExecuteSection section = tc.getExecute().getSections()[i];
	    		while(section.getChildren().length > 0)
	    		{
	    			TEMExecuteChild child = (TEMExecuteChild)section.getChildren()[0];
	    			section.removeChild(child);
	    			
	    			child.setParent(initialisationSection);
	    			initialisationSection.addChild(child);
	    		}
	    	}
	    	
	    	children = tc.getExecute().getAllChildren();

	    	TEMApiCall launchICACall = null;
			TEMParameter icaFileParameter = null;
			
			if (VERBOSE)
				displayer.setStatus("Looking for last occurence of request call for resource \"launch.ica\"...");
			
			i = 0;
			while (i < children.size())
			{
				TEMElement child = (TEMElement)children.get(i++);
				
				if (child.getParent() != tc.getExecute().getSections()[TEMExecute.FINALISE])
				{
					if (child instanceof TEMApiCall)
					{
						if(((TEMApiCall)child).getProcedure().equalsIgnoreCase("httpCreateRequest") || ((TEMApiCall)child).getProcedure().equalsIgnoreCase("httpGET") || ((TEMApiCall)child).getProcedure().equalsIgnoreCase("httpPOST"))//$NON-NLS-1$
						{										
							String resource = ((TEMData)((TEMApiCall)child).getDatas().get(4)).getIn().getUnfragmentedValue();
							
							if(!((resource.indexOf("launch.ica") == -1) || ((resource.indexOf("NFuse_UID") == -1) && (resource.indexOf("NFuse_Token") == -1) && (resource.indexOf("CTX_Token") == -1))))
							{
								launchICACall = (TEMApiCall)child;
							}
						}
					}
				}
			}
			
			if (launchICACall != null)
			{
				if (launchICACall.getProcedure().equalsIgnoreCase("httpCreateRequest"))
				{
					if (VERBOSE)
						displayer.setStatus("Found httpCreateRequest call for resource \"launch.ica\". Looking for corresponding httpGetResponseBody call...");
					
					i = children.indexOf(launchICACall) + 1;
					TEMData createRequestHandle = (TEMData)launchICACall.getDatas().get(9);
					
					while (i < children.size())
					{
						TEMElement child = (TEMElement)children.get(i++);
						
						if (child instanceof TEMApiCall)
						{
							if (((TEMApiCall)child).getProcedure().equalsIgnoreCase("httpGetResponseBody"))
							{
								TEMData getResponseBodyHandle = (TEMData)((TEMApiCall)child).getDatas().get(0);
						
								if (getResponseBodyHandle.getParameter() != null && createRequestHandle.getParameter() != null)
								{
									if (getResponseBodyHandle.getParameter() == createRequestHandle.getParameter())
									{
										icaFileParameter = ((TEMData)((TEMApiCall)child).getDatas().get(1)).getParameter();
									}
								}
							}
						}
					}
				}
				else
				{
					if (VERBOSE)
						displayer.setStatus("Found " + launchICACall.getProcedure() + " call for resource \"launch.ica\". Looking for corresponding httpGetLastResponse call...");
					
					i = children.indexOf(launchICACall) + 1;
					TEMData clientHandle = (TEMData)launchICACall.getDatas().get(0);
					
					while (i < children.size())
					{
						TEMElement child = (TEMElement)children.get(i++);
						
						if (child instanceof TEMApiCall)
						{
							if (((TEMApiCall)child).getProcedure().equalsIgnoreCase("httpGetLastResponse"))
							{
								TEMData getResponseBodyHandle = (TEMData)((TEMApiCall)child).getDatas().get(0);
						
								if (getResponseBodyHandle.getParameter() != null && clientHandle.getParameter() != null)
								{
									if (getResponseBodyHandle.getParameter() == clientHandle.getParameter())
									{
										icaFileParameter = ((TEMData)((TEMApiCall)child).getDatas().get(2)).getParameter();
									}
								}
							}
						}
					}
				
				}
			}
			
			TEMExecuteSection parent = (TEMExecuteSection)(icaFileParameter == null ? tc.getExecute().getSections()[TEMExecute.EXECUTE] : launchICACall.getParent());
			
			TEMParameter thinClientHandleParameter = new TEMParameter(tc.getDeclare(), tc.getDeclare().getParameter("P0") == null ? "P0" : tc.getDeclare().getUniquelyIndexedParameterName("P0_"), "ThinClient_CLIENT", "");
			thinClientHandleParameter.setVariable(true);
			thinClientHandleParameter.setSampledIntent(TEMSampled.OUT);
			tc.getDeclare().addParameter(thinClientHandleParameter);
			
			TEMGroup usersGroup = new TEMGroup(tc.getDeclare(), tc.getDeclare().getGroup("users") == null ? "users" : tc.getDeclare().getUniquelyIndexedParameterName("users_"));
			usersGroup.setPicker(TEMGroup.INDEX);
			usersGroup.setPickerWraps(true);
			tc.getDeclare().addGroup(usersGroup);
			
			TEMParameter userParameter = new TEMParameter(usersGroup, tc.getDeclare().getParameter("P1") == null ? "P1" : tc.getDeclare().getUniquelyIndexedParameterName("P1_"), "ThinClient_USER", "");
			usersGroup.addParameter(userParameter);
			
			TEMParameter passwordParameter = new TEMParameter(usersGroup, tc.getDeclare().getParameter("P2") == null ? "P2" : tc.getDeclare().getUniquelyIndexedParameterName("P2_"), "ThinClient_PASSWORD", "");
			usersGroup.addParameter(passwordParameter);

			TEMApiCall call = new TEMApiCall(parent, "ThinClientStartup");
			((TEMData)call.getDatas().get(0)).getOut().setParameter(thinClientHandleParameter);
			((TEMData)call.getDatas().get(1)).getIn().setValue("ICA");
			((TEMData)call.getDatas().get(2)).getIn().setParameter(userParameter);
			((TEMData)call.getDatas().get(3)).getIn().setParameter(passwordParameter);
			((TEMData)call.getDatas().get(5)).getIn().setValue("0");
			((TEMData)call.getDatas().get(7)).getIn().setValue("640");
			((TEMData)call.getDatas().get(8)).getIn().setValue("480");
			((TEMData)call.getDatas().get(9)).getIn().setValue("c:\\program files\\scapa platform");
			((TEMData)call.getDatas().get(10)).getIn().setParameter(icaFileParameter == null ? null : icaFileParameter);
			((TEMData)call.getDatas().get(12)).getIn().setValue("5000");
			parent.addChild(call);
			
			TEMExecuteSection startUpCallParent = parent;
			
			call = new TEMApiCall(parent, "ThinClientSetRecoveryConfig");
			((TEMData)call.getDatas().get(0)).getIn().setParameter(thinClientHandleParameter);
			((TEMData)call.getDatas().get(1)).getIn().setValue(defaultRecoverySettings);
			parent.addChild(call);
			
			call = new TEMApiCall(parent, "ThinClientSetManualClient");
			((TEMData)call.getDatas().get(0)).getIn().setParameter(thinClientHandleParameter);
			parent.addChild(call);
			
			call = new TEMApiCall(parent, "ThinClientSetScript");
			((TEMData)call.getDatas().get(0)).getIn().setParameter(thinClientHandleParameter);
			((TEMData)call.getDatas().get(5)).getIn().setValue("1");
			parent.addChild(call);
			
			call = new TEMApiCall(parent, "ThinClientInitialize");
			((TEMData)call.getDatas().get(0)).getIn().setParameter(thinClientHandleParameter);
			parent.addChild(call);
			
			parent = tc.getExecute().getSections()[TEMExecute.EXECUTE];
			
			call = new TEMApiCall(parent, "ThinClientStart");
			((TEMData)call.getDatas().get(0)).getIn().setParameter(thinClientHandleParameter);
			parent.addChild(call);

			call = new TEMApiCall(parent, "ThinClientListener");
			((TEMData)call.getDatas().get(0)).getIn().setParameter(thinClientHandleParameter);
			parent.addChild(call);

			call = new TEMApiCall(parent, "ThinClientFinish");
			((TEMData)call.getDatas().get(0)).getIn().setParameter(thinClientHandleParameter);
			parent.addChild(call);
			
			parent = startUpCallParent == tc.getExecute().getSections()[TEMExecute.EXECUTE] ? tc.getExecute().getSections()[TEMExecute.EXECUTE] : tc.getExecute().getSections()[TEMExecute.FINALISE];
			
			call = new TEMApiCall(parent, "ThinClientCleanup");
			((TEMData)call.getDatas().get(0)).getIn().setParameter(thinClientHandleParameter);
			parent.addChild(call);
	    }
		catch(Throwable thr)
		{
		    throw (new TEMInvalidTestException(thr.getMessage()));
		}
	}
	
	
	/*
	 * This defaultRecoverySettings string is a duplicate of the one in the ThinClient connector. 
	 */
	public static final String defaultRecoverySettings = new String(
			"' ***** Session Configuration *****"
		+	"\n'idle time allowed before session closes and reconnection attempted"
		+	"\nsessionTimeout	100000000	'default value 100000000ms (27+ hours) 0 to disable timeout"
		+	"\n"
		+	"\n'Maximum number of attempts to reconnect to session"
		+	"\nmaxReconnect	10	'default value 10 times, 0 to never attempt reconnect, -1 unlimited reconnection"
		+	"\n"
		+	"\n'Disable autoresonation (for conflict with 3rd party software)"
		+	"\nautoresonate	ENABLE	'default value ENABLE, options ENABLE/DISABLE"
		+	"\n\n"
		+	"\n' ***** Script Configuration *****"
		+	"\n'idle time allowed before script is shutdown"
		+	"\nscriptTimeout	300000	'default value 300000ms (5 mins) 0 to turn off"
		+	"\n"
		+	"\n'Maximum number of attempts to shutdown/recover/restart the script"
		+	"\nmaxScriptAttempt 10	'default value 10 attempts, 0 to never restart script"
		+	"\n"
		+	"\n'script to clear up session after script failed"
		+	"\n'recoveryScript \"C:\\Program Files\\Scapa Platfrom\\UserFiles\\recovery.bat\"	'optional"
		+	"\n"
		+	"\n'On script timeout a Screendump will be taken and saved to file"
		+	"\nscreenDumpOnTimeout	FALSE	'default value FALSE, options TRUE/FALSE"
		+	"\n\n"
		+	"\n' ***** Initalization Configuration *****"
		+	"\n'time allowed for session to launch (pre login)"
		+	"\nlaunchTimeout	40000	'default value 40000ms (40 secs) 0 to turn off"
		+	"\n"
		+	"\n'time allowed before attempting to get rid of any unexpected dialogs when starting session"
		+	"\nstartupTimeout	30000	'default value 30000ms (30 secs) 0 to turn off"
		+	"\n"
		+	"\n'maximum attempts to get rid of unexpected dialogs"
		+	"\nmaxDialogAttempt 5	'default value 5 times, 0 to disable"
		+	"\n"
		+	"\n'keystroke to use to get rid of dialogs"
		+	"\nkeystroke	RETURN	'default is the return/enter key, options RETURN/ESCAPE/SPACE or single charactor"
		+	"\n"
		+	"\n'pre-set sub-sequence timers in session login phase"
		+	"\ntimeSessionStartUp	FALSE	'default value FALSE, options TRUE/FALSE/VERBOSE");
}