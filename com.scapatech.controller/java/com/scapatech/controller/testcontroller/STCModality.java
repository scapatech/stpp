package com.scapatech.controller.testcontroller;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIn;
import com.scapatech.controller.testruntimemodel.Emitter;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.Ramper;
import com.scapatech.controller.testruntimemodel.XMLHolder;
import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectConfigurationException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.controller.testruntimemodel.timers.SSTimerManager;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;

public class STCModality extends Modality
{
    public static Object classLock = new Object();
    
    public STCModality(STCTest test)
    {
        setTest(test);

        for (int h=0; h<4; h++)
            conditions[h] = new Vector();

        ramper = new Ramper(this);
        
        timerManager = new SSTimerManager(this);
	}

    public STCModality(STCTest project, String name)
    {
    	this(project);
    	
    	this.name = name;
    	nicename = name;
    }

    public STCModality(String methodDesc, String file, STCTest project) throws ProjectConfigurationException
    {
        this(project);
        initialiseFromFile(methodDesc, file);
    }
	
    public STCModality(String methodDesc, String xml, String name, STCTest project) throws ProjectConfigurationException, ProjectFileParseException
    {
        this(project);
        initialiseFromTask(methodDesc, xml, name);
    }

    public STCModality(String methodDesc, Element element, STCTest project) throws ProjectConfigurationException, ProjectFileParseException
    {
        this(project);

        setModalityElement(methodDesc, element);
    }

    public void save(Document document) throws java.io.IOException
    {
    	Element element = getModalityElement(document);
    	
    	element.setAttribute("name", name);
    	element.setAttribute("stage", String.valueOf(stage));
    	element.setAttribute("cntl", String.valueOf(getMode() == Modality.NUMBER_MODE ? activeTasks : cntl));
    	
    	element.setAttribute("activeTasks", String.valueOf(activeTasks));
    	
    	element.setAttribute("toggling", String.valueOf(toggling));
    	
       	element.setAttribute("initialiseSuccessCount", String.valueOf(finitialiseSuccessCount));
       	element.setAttribute("initialiseFailsCount", String.valueOf(finitialiseFailsCount));
       	element.setAttribute("initialisationFailed", String.valueOf(initialisationFailed));
       	
       	element.setAttribute("initRun", String.valueOf(initRun));
       	element.setAttribute("finRun", String.valueOf(finRun));
       	element.setAttribute("runCount", String.valueOf(runCount));
       	
        // Runtime engine identifiers (received during engine construction).
        Element runtimeElement = document.createElement("runtime");
        runtimeElement.setAttribute("ident",					String.valueOf(getIdent()));
        runtimeElement.setAttribute("groupAgentID",				String.valueOf(getGroupAgentID()));
        runtimeElement.setAttribute("modeVariableID",			String.valueOf(getModeVariableID()));
       	runtimeElement.setAttribute("autoresonateVariableID",	String.valueOf(getAutoresonateVariableID()));
       	runtimeElement.setAttribute("bandwidthVariableID",		String.valueOf(getBandwidthVariableID()));
       	runtimeElement.setAttribute("waitMultiplierID",			String.valueOf(getWaitMultiplierID()));
       	runtimeElement.setAttribute("cntlVariableID",			String.valueOf(getCntlVariableID()));
       	runtimeElement.setAttribute("thinkVariableID",			String.valueOf(getThinkVariableID()));
       	runtimeElement.setAttribute("rampWaitVariableID",		String.valueOf(getRampWaitVariableID()));
       	runtimeElement.setAttribute("rampMultVariableID",		String.valueOf(getRampMultVariableID()));
       	
       	Element emittersElement = document.createElement("emitters");
       	
       	Enumeration emitterKeys = emitters.keys();
       	
       	while(emitterKeys.hasMoreElements())
       		((Emitter)emitters.get(emitterKeys.nextElement())).save(document, emittersElement);

       	runtimeElement.appendChild(emittersElement);
       	element.appendChild(runtimeElement);
       	
       	// Sleep Time Additions
       	Element sleepTimeAdditionsElement = document.createElement("sleepTimeAdditions");
       	Enumeration sleepTimeAdditionKeys = sleepTimeAdditions.keys();
       	while(sleepTimeAdditionKeys.hasMoreElements())
       	{
       		try
			{
       			Integer ident = (Integer)sleepTimeAdditionKeys.nextElement();
       			
       			int additionalSleepTime = ((Integer)sleepTimeAdditions.get(ident)).intValue();
       			
       			if (additionalSleepTime > 0)
       			{
       				Element emitterAdditionalSleepElement = document.createElement("emitter");
       				emitterAdditionalSleepElement.setAttribute("ident", "" + ident.intValue());
       				emitterAdditionalSleepElement.setAttribute("additionalSleep", "" + ident.intValue());
       				
       				sleepTimeAdditionsElement.appendChild(emitterAdditionalSleepElement);
       			}	
			}
       		catch (Exception e){}
       	}
       	element.appendChild(sleepTimeAdditionsElement);
    }

    public STCTest getControllerTest()
    {
        return (STCTest)getTest();
    }
    
    protected boolean checkPopulation(XMLHolder holder) throws CompileException
    {
    	return true;
    }
    
	/**
	 * Returns a modified, 'runnable', version of the behaviour (task xml) associated with this Modality so that...
	 * 
	 * 1. Any 'ControllerAutoConnect' call is replaced by a dynamically configured 'ControllerConnect' call.
	 * 2. Any 'TestControllerStartTest' call, whose results database is not already explicit, is preceded by an appropriate call to set its results database dynamically.
	 * 3. Any 'TestControllerStartTest' call, whose ParentRunGuid is not already explicit, is preceded by an appropriate call to set its ParentRunGuid dynamically.
	 * 4. Any 'PerfmonTestControllerStart' call, whose results database and/or ParentRunGuid are not explicit, is configured to set them dynamically.
	 * 
	 */
    protected String getRunnableBehaviour() throws CompileException
    {
    	String methodDesc = STCModality.this.getClass().getSimpleName() + ".getRunnableBehaviour";
    	
    	if (getEnvironment().equalsIgnoreCase("com.scapatech.scapapapi") || getEnvironment().equalsIgnoreCase("com.scapatech.generic.ThinClient") || needsDecrypted)
    	{
    		if (needsDecrypted && Utilities.isBlank(encryptor))
    			throw new CompileException("Component contains encrypted Parameters, but no Encryption Key");
    			
    		try
    		{
    			TEMTestComponent editable = TEMTestComponent.constructFromTask(getBehaviour(), getName());
    			
    			if (needsDecrypted)
    			{
    				ArrayList encParams = editable.getDeclare().getAllParameters(XMLHolder.SCAPA_ENC_TYPE);	// Note the resulting ArrayList will also contain other string-based Parameters because their types are all 'equivalent'.
    				
    				if (encParams.size() > 0)
    				{
    					TEMParameter p;
						ArrayList vs;
        				TEMParameterChild c;
						
	    				for (int i=0; i<encParams.size(); i++)
	    				{
	    					p = (TEMParameter)encParams.get(i);
	    					
	    					if (p.getType().equals(XMLHolder.SCAPA_ENC_TYPE))
	    					{
		    					vs = p.getVariants();
		    					
		    					if (vs.size() > 0)
		    					{
		    						if (!getControllerTest().compileTimeControllerAutoUnlocked)
		    						{
		    							getControllerTest().compileTimeController.autoUnlock();
		    							getControllerTest().compileTimeControllerAutoUnlocked = true;
		    						}
			    					
			    					for (int j=0; j<vs.size(); j++)
			    					{
			    						c = (TEMParameterChild)vs.get(j);
			    						c.setValue(getControllerTest().compileTimeController.decrypt(encryptor, c.getValue()));
			    					}
		    					}
		    					
		    					p.setType("string");
	    					}
	    				}
    				}
    			}
    			
    			if (getEnvironment().equalsIgnoreCase("com.scapatech.scapapapi"))
    			{
	    			TEMExecuteSection [] sections = editable.getExecute().getSections();
	
	    			TEMExecuteSection section;
	    			Object child;
	    			TEMApiCall call;
	    			TEMApiCall newCall;
	    			int j = 0;
	    			TEMParameter param0, param1, param2;
	    			ArrayList<TEMParameter> explicitTestControllerSTPPDBs = new ArrayList<TEMParameter>(); 
	    			ArrayList<TEMParameter> explicitTestControllerParentRunGuids = new ArrayList<TEMParameter>();
	    			ArrayList<TEMParameter> explicitTestControllerProjectInfos = new ArrayList<TEMParameter>();
	    			
	    			Hashtable<TEMParameter, TEMApiCall> testControllersWithUnspecifiedEngineDistrib = new Hashtable<TEMParameter, TEMApiCall>();
	    			
	    			for (int i=0; i<sections.length; i++)
	    			{
	    				section = sections[i];
	    				j=0;
	    				
	    				while (j < section.getExecuteChildren().size())
	    				{
	    					if ((child = section.getExecuteChildren().get(j)) instanceof TEMApiCall)
	        				{
	        					call = (TEMApiCall)child;
	        					
	        					if (call.getProcedure().equals("ControllerAutoConnect"))
	        					{
	        						// Replace ControllerAutoConnect with ControllerConnect
	        						
	        						param0 = ((TEMData)call.getDatas().get(0)).getIn().getParameter();
	        						param1 = ((TEMData)call.getDatas().get(1)).getOut().getParameter();
	        						
	        						newCall = new TEMApiCall(section, "ControllerConnect");
	        						
	        						((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
	        						((TEMData)newCall.getDatas().get(1)).getOut().setParameter(param1);
	        						((TEMData)newCall.getDatas().get(2)).getIn().setValue("localhost");
	        						((TEMData)newCall.getDatas().get(3)).getIn().setValue("" + getControllerTest().getEventCoordinator().getControllerPort());
	        						
	        						section.insertChild(newCall, call);
	        						section.removeChild(call);
	        					}
	        					//else if (call.getProcedure().equals("TestControllerConfigureSetProjectSnapshotId") || call.getProcedure().equals("TestControllerConfigureSetProjectTestId") || call.getProcedure().equals("TestControllerConfigureSetResultsDatabasePath"))
	        					else if (call.getProcedure().equals("TestControllerConfigureSetResultsDatabasePath"))	
	        					{
	        						// Cache any TestController references that have an explicit results-database already specified in the task
	        						
	        						param1 = ((TEMData)call.getDatas().get(1)).getIn().getParameter();
	        						if (param1 != null)
	        							explicitTestControllerSTPPDBs.add(param1);
	        					}
	        					else if (call.getProcedure().equals("TestControllerConfigureSetParentRunGuid"))
	        					{
	        						// Cache any TestController references that have an explicit parentRunGuid already specified in the task
	
	        						param1 = ((TEMData)call.getDatas().get(1)).getIn().getParameter();
	        						if (param1 != null)
	        							explicitTestControllerParentRunGuids.add(param1);
	        					}
	        					else if (call.getProcedure().equals("TestControllerConfigureSetProjectInfo"))
	        					{
	        						// Cache any TestController references that have explicit ProjectInfo already specified in the task
	
	        						param1 = ((TEMData)call.getDatas().get(1)).getIn().getParameter();
	        						if (param1 != null)
	        							explicitTestControllerProjectInfos.add(param1);
	        					}
	        					else if (call.getProcedure().equals("TestControllerStartTest"))
	        					{
	        						// Insert new apis before TestControllerStartTest to specify its results database and parentRunGuid dynamically (if not already explicitly specified in the task).
	        						
	        						param0 = ((TEMData)call.getDatas().get(0)).getIn().getParameter();
	        						param1 = ((TEMData)call.getDatas().get(1)).getIn().getParameter();
	
	        						if (param0 != null && param1 != null)
	        						{
		        						if (!explicitTestControllerSTPPDBs.contains(param1))
		        						{
		        							/*
		        							if (getControllerTest().useProjectSnapshot())
		        							{
		        								newCall = new TEMApiCall(section, "TestControllerConfigureSetProjectTestId");
	
		        								((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
		        								((TEMData)newCall.getDatas().get(1)).getIn().setParameter(param1);
		                						((TEMData)newCall.getDatas().get(2)).getIn().setValue(getControllerTest().getProjectName());
		                						((TEMData)newCall.getDatas().get(3)).getIn().setValue(getControllerTest().getProjectTestId());
		                						
			            						section.insertChild(newCall, call);
			            						
			        							j++;
	
			        							newCall = new TEMApiCall(section, "TestControllerConfigureSetProjectSnapshotId");
		        								
		        								((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
		        								((TEMData)newCall.getDatas().get(1)).getIn().setParameter(param1);
		                						((TEMData)newCall.getDatas().get(2)).getIn().setValue(getControllerTest().getProjectName());
		                						((TEMData)newCall.getDatas().get(3)).getIn().setValue(getControllerTest().getProjectSnapshotId());
		        							}
		        							else if (getControllerTest().useProjectTest())
		        							{
		        								newCall = new TEMApiCall(section, "TestControllerConfigureSetProjectTestId");
	
		        								((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
		        								((TEMData)newCall.getDatas().get(1)).getIn().setParameter(param1);
		                						((TEMData)newCall.getDatas().get(2)).getIn().setValue(getControllerTest().getProjectName());
		                						((TEMData)newCall.getDatas().get(3)).getIn().setValue(getControllerTest().getProjectTestId());
		        							}
		        							else
		        							{
		        							*/
		        								newCall = new TEMApiCall(section, "TestControllerConfigureSetResultsDatabasePath");
		        								
		        								((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
		        								((TEMData)newCall.getDatas().get(1)).getIn().setParameter(param1);
		                						((TEMData)newCall.getDatas().get(2)).getIn().setValue(getControllerTest().getResultFile());
		        							//}
		        							
		            						section.insertChild(newCall, call);
		            						
		        							j++;
		        						}
		        						
		        						if (!explicitTestControllerProjectInfos.contains(param1))
		        						{
		        							newCall = new TEMApiCall(section, "TestControllerConfigureSetProjectInfo");
		            						
		            						((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
		            						((TEMData)newCall.getDatas().get(1)).getIn().setParameter(param1);
		            						((TEMData)newCall.getDatas().get(2)).getIn().setValue(String.valueOf(getControllerTest().getProjectName()));
		            						((TEMData)newCall.getDatas().get(3)).getIn().setValue(String.valueOf(getControllerTest().getProjectSnapshotId()));
		            						((TEMData)newCall.getDatas().get(4)).getIn().setValue(String.valueOf(getControllerTest().getProjectSnapshotName()));
		            						
		            						section.insertChild(newCall, call);
		            						
		            						j++;
		        						}
	
		        						if (!explicitTestControllerParentRunGuids.contains(param1))
		        						{
		        							newCall = new TEMApiCall(section, "TestControllerConfigureSetParentRunGuid");
		            						
		            						((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
		            						((TEMData)newCall.getDatas().get(1)).getIn().setParameter(param1);
		            						((TEMData)newCall.getDatas().get(2)).getIn().setValue(String.valueOf(getControllerTest().stppdbHarness.getRunGuid(methodDesc)));
		            						
		            						section.insertChild(newCall, call);
		            						
		            						j++;
		        						}
	        						}
	        					}
	        					else if (call.getProcedure().equals("PerfmonTestControllerStart"))
	        					{
	        						// Just have to modify a couple of arguments in PerfmonTestControllerStart call (unless they're already set)
	        						
	        						TEMIn resultsDatabaseIn = ((TEMData)call.getDatas().get(11)).getIn();
	        						TEMIn parentRunGuidIn = ((TEMData)call.getDatas().get(12)).getIn();
	        						
	        						if (resultsDatabaseIn.getParameter() == null && resultsDatabaseIn.getValue().equals(""))
	       								resultsDatabaseIn.setValue(getControllerTest().getResultFile());
	        						
	        						if (parentRunGuidIn.getParameter() == null && parentRunGuidIn.getValue().equals(""))
	        							parentRunGuidIn.setValue("" + getControllerTest().stppdbHarness.getRunGuid(methodDesc));
	        					}
	        					else if (call.getProcedure().equals("TestControllerAutoConnect"))
	        					{
	        						// Replace TestControllerAutoConnect with TestControllerConnect
	        						
	        						param0 = ((TEMData)call.getDatas().get(0)).getIn().getParameter();	// ScapaApiClient
	        						param1 = ((TEMData)call.getDatas().get(1)).getIn().getParameter();	// Controller
	        						param2 = ((TEMData)call.getDatas().get(2)).getOut().getParameter();	// Test-Controller
	        						
	        						if (param0 != null && param1 != null && param2 != null)
	        						{
		        						newCall = new TEMApiCall(section, "TestControllerConnect");
		        						
		        						((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
		        						((TEMData)newCall.getDatas().get(1)).getIn().setParameter(param1);
		        						((TEMData)newCall.getDatas().get(2)).getIn().setValue("" + getControllerTest().getTestControllerPort());
		        						((TEMData)newCall.getDatas().get(3)).getOut().setParameter(param2);
		        						
		        						section.insertChild(newCall, call);
		        						section.removeChild(call);
	        						}
	        					}
	        					else if (call.getProcedure().equals("TestControllerCreate")
	        							|| call.getProcedure().equals("TestControllerCreateInProc"))
	        					{
	        						param2 = ((TEMData)call.getDatas().get(2)).getOut().getParameter();	// Test-Controller
	        						
	        						if (param2 != null)
	        							testControllersWithUnspecifiedEngineDistrib.put(param2, call);
	        					}
	        					else if (call.getProcedure().equals("TestControllerConfigureSetEngineDistribution")
	        							|| call.getProcedure().equals("TestControllerConfigureSetInstanceHost")
	        							|| call.getProcedure().equals("TestControllerConfigureAddAgentHost"))
	        					{
	        						param1 = ((TEMData)call.getDatas().get(1)).getIn().getParameter();	// Test-Controller
	        						
	        						if (param1 != null && testControllersWithUnspecifiedEngineDistrib.get(param1) != null)
        								testControllersWithUnspecifiedEngineDistrib.remove(param1);
	        					}
	        				}
	    					
	    					j++;
	    				}
	    			}
	    			
	    			if (testControllersWithUnspecifiedEngineDistrib.size() > 0)
	    			{
		    			// For each TestController, if it's engine distribution isn't explicitly specified in the task, then we'll explicitly specify one
	    				// based on the default, i.e. all on localhost. In theory this shouldn't be required, but there's a mysterious bug where the engine
	    				// sometimes, for certain tests, enters a death-spiral near the end of initialisation. It is not at all clear what causes this,
	    				// but including an explicit engine-distribution call in the task seems to avert it for some reason ???
	
	    				Enumeration<TEMParameter> keys = testControllersWithUnspecifiedEngineDistrib.keys();
	    				
	    				while (keys.hasMoreElements())
	    				{
	    					param2 = keys.nextElement();	// The hashtable key is the TestController parameter

	    					call = testControllersWithUnspecifiedEngineDistrib.get(param2);	// The hashtable value is the TestControllerCreate call
	    					
    						param0 = ((TEMData)call.getDatas().get(0)).getIn().getParameter();	// ScapaApiClient parameter
    						
    						if (param0 != null && param2 != null)
    						{
    							section = (TEMExecuteSection)call.getParent();
    							
        						newCall = new TEMApiCall(section, "TestControllerConfigureSetEngineDistribution");
        						
        						((TEMData)newCall.getDatas().get(0)).getIn().setParameter(param0);
        						((TEMData)newCall.getDatas().get(1)).getIn().setParameter(param2);
        						((TEMData)newCall.getDatas().get(2)).getIn().setValue("localhost");
        						
        						section.insertChildAfter(newCall, call);
    						}
	    				}
	    			}
    			}
    			else if (getEnvironment().equalsIgnoreCase("com.scapatech.generic.ThinClient"))
    			{
	    			TEMExecuteSection [] sections = editable.getExecute().getSections();
	
	    			TEMExecuteSection section;
	    			Object child;
	    			TEMApiCall call;
	    			int j = 0;
	    			
	    			ScapaJapi scapi = ((STCEventCoordinator)getTest().getEventCoordinator()).getTestController().getScapi();
	    			
	    			for (int i=0; i<sections.length; i++)
	    			{
	    				section = sections[i];
	    				j=0;
	    				
	    				while (j < section.getExecuteChildren().size())
	    				{
	    					if ((child = section.getExecuteChildren().get(j)) instanceof TEMApiCall)
	        				{
	        					call = (TEMApiCall)child;
	        					
	        					if (call.getProcedure().equals("ThinClientSetScriptCryptKeys"))
	        					{
	        						ArrayList datas = call.getDatas();
	        						
	        						if (datas.size() > 1)
	        						{
			    						if (!getControllerTest().compileTimeControllerAutoUnlocked)
			    						{
			    							getControllerTest().compileTimeController.autoUnlock();
			    							getControllerTest().compileTimeControllerAutoUnlocked = true;
			    						}
	        								
	        	        				for (int k=1; k<datas.size(); k++)
		        						{
		        							String value = ((TEMData)datas.get(k)).getIn().getValue();
		        							((TEMData)datas.get(k)).getIn().setValue(value + ":" + scapi.shInIntrnl(SCProtocol.SHINT_TRAN, getControllerTest().compileTimeController.getKeyValue(value)));
		        						}
	        						}
	        					}
	        				}
	    					
	    					j++;
	    				}
	    			}
    			}
    			
    			return new DocumentHelper().convertDocumentToStringNoDTD(editable.getDomElement().getOwnerDocument());
    		}
    		catch (Exception e)
    		{
    			throw e instanceof CompileException ? (CompileException)e : new CompileException(e.getMessage());
    		}
    	}
    	
    	return super.getRunnableBehaviour();
    }
}