package com.scapatech.controller.testruntimemodel;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.telegraf.TelegrafTestHarness;
import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testruntimemodel.messages.APIFailureMessage;
import com.scapatech.utils.HexData;
import com.scapatech.utils.ScapaBoost;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

/**
* An <code>Emitter</code> object is created for each virtual user (aka emitter agent) performing
* the task associated with this modality
*/
public class Emitter
{
	protected Modality modality;
	
	protected String host = null;
	protected long startTimeStamp;
	protected long time;
	protected int think;
	protected int iteration;
	protected int ident;
	protected int agentId;
	protected int startConcurrency;
	protected boolean initialised;
	protected boolean reportedHost;
    
	protected Object currentExecutionHistoryEvent;

	protected HashMap<String, Object> blobs = new HashMap<String, Object>();
	
	protected HashMap<String, TransportAgent> transportAgents = new HashMap<String, TransportAgent>();
	
	protected int [] scripts = new int[0]; // The indices of this array correspond to the actual script-list-index values specific to this Agent. Its values are the indices into a super-list of all unique named scripts, managed by the parent Modality.
	
	transient String scriptCmdsCache = null;
	transient String scriptNamesCache = null;

	public Emitter(Modality m, int ident, int agentId)
    {
    	this.modality = m;
    	
    	this.ident = ident;
    	
        modality.getTimerManager().registerEmitterWithTimers(ident);
        
        this.agentId = agentId;
    }
    
    public Emitter(Modality modality, Element element)
    {
    	this(modality, Integer.valueOf(element.getAttribute("ident")).intValue(), Integer.valueOf(element.getAttribute("agentID")).intValue());
    	
    	time = DocumentHelper.getDomLongAttribute(element, "time", time);
    	think = DocumentHelper.getDomNumericAttribute(element, "think", think);
    	initialised = DocumentHelper.getDomBooleanAttribute(element, "initialised", initialised);
    	iteration = DocumentHelper.getDomNumericAttribute(element, "iteration", iteration);
    	startTimeStamp = DocumentHelper.getDomLongAttribute(element, "startTimeStamp", startTimeStamp);
    	startConcurrency = DocumentHelper.getDomNumericAttribute(element, "startConcurrency", startConcurrency);
    	
    	String scriptListIndices = element.getAttribute("scriptListIndices");
    	
    	if (!Utilities.isBlank(scriptListIndices))
    	{
    		String [] slis = scriptListIndices.split(",");
    		
    		scripts = new int[slis.length];
    		
    		for (int i=0; i<scripts.length; i++)
    			scripts[i] = Integer.parseInt(slis[i]);
    	}
    }
    
    public int getIdent()
    {
    	return ident;
    }

    public Object getCurrentEvent() 
    {
    	return currentExecutionHistoryEvent;
    }
    
    public void setEmitterStdTimerProperty(String methodDesc, int ident, int timestamp, String propertyName, String propertyValue) throws SCException
    {
    	modality.getStppdbHarness().setEmitterStdTimerProperty(methodDesc, agentId, iteration, ident, propertyName, propertyValue);
    	
		if (propertyName.equals("Script"))
		{
			scriptCmdsCache = propertyValue;
			
			if (scriptNamesCache != null)
				registerScriptNames();
		}
		else if (propertyName.equals("ScriptNames"))
		{
			scriptNamesCache = propertyValue;
			
			if (scriptCmdsCache != null)
				registerScriptNames();
		}
    }
    
    /**
     * Each Emitter essentially has a list of scripts and a list of script names; potentially completely different from those of its siblings, depending on generalisation.
     * The parent Modality keeps a master list of all unique script names. Each Emitter must register its particular list of script names with the master list and thereby map
     * its own script-list-indices (that it receives from the engine) to the corresponding indices in the master list. The Emitter's scripts ArrayList embodies the mapping.
     */
    private void registerScriptNames()
    {
		String [] scriptCmds = scriptCmdsCache.split("__SCAPA_CMDLIST_DELIM__");
		
		String [] scriptNames = scriptNamesCache.split(",");
		
		if (scriptCmds != null)
		{
			scripts = new int[scriptCmds.length];
			
			for (int i=0; i<scripts.length; i++)
				scripts[i] = modality.registerScript(i<scriptNames.length?scriptNames[i]:"Untitled");
		}
		else
			scripts = new int[0];
    }
    
    public void setEmitterTimerProperty(String methodDesc, int ident, int timestamp, String propertyName, String propertyValue) throws SCException
    {
    	modality.getStppdbHarness().setEmitterTimerProperty(methodDesc, agentId, iteration, ident, propertyName, propertyValue);
    }

    public void addMessage(String methodDesc, int ident, long timeStamp, String s) throws SCException
    {
    	if (modality.getTest().createExecutionHistory || (modality.getTest().createStppdb() && modality.getTest().storeCbeInStppdb())) 
		{
        	int logLevelId = modality.getTest().stppdbHarness.stppdbInfoLogTypeId;
        	int ehLogLevel = Logger.INFO;
        	String scriptName = null;
        	
        	String sl = s.toLowerCase();
        	
        	if (sl.startsWith("[error]")) 
        	{
        		logLevelId = modality.getTest().stppdbHarness.stppdbErrorLogTypeId;
        		ehLogLevel = Logger.ERROR;

        		s = s.substring(7).trim();
        	}
        	else if (sl.startsWith("[warning]")) 
        	{
        		logLevelId = modality.getTest().stppdbHarness.stppdbWarningLogTypeId;
        		ehLogLevel = Logger.WARNING;

        		s = s.substring(9).trim();
        	}
        	else if (sl.startsWith("[info]")) 
        	{
        		s = s.substring(6).trim();
        	}
        	else 
        	{
        		logLevelId = modality.getTest().stppdbHarness.stppdbErrorLogTypeId;
        		ehLogLevel = Logger.ERROR;
        	}
        	
        	
        	if (s.startsWith("[SLI:"))
        	{
    	    	int sliEnd = s.indexOf("] ");
    	    	if (sliEnd > 0 && sliEnd < 16)
    	    	{	
    	    		String slistr = s.substring(5, sliEnd).trim();
    	    		
    	    		int sli = Integer.parseInt(slistr);
    	    		
    	    		if (sli > 0 || slistr.equals("0"))
    	    		{
    	    			int scriptIndex = sli >= 0 && sli < scripts.length ? scripts[sli] : -1;	// The sli maps to an index in the list of unique named-scripts, managed by the timers-manager.
    					scriptName = scriptIndex >= 0 && scriptIndex < modality.getScriptsCount() ? modality.getScript(scriptIndex) : null;

    					s = s.substring(sliEnd + 2);
    	    		}
    	    	}
        	}
        	
        	modality.getExecutionHistoryHarness().addMessage(timeStamp, ehLogLevel, s, getCurrentEvent());
        	
        	modality.getStppdbHarness().addMessage(methodDesc, agentId, iteration, (int)timeStamp, s, logLevelId, scriptName);
		}
    }
        
    private String describeAgent()
    {
    	return "Agent[" + agentId + "]";
    }
    
    void update(String methodDesc, int ident, long timeStamp, Object [] values) throws SCException
    {
    	int stage = modality.getStage();
    	boolean handled = true;
    	
        if (values == null)	// The emitter agent has started some component (INITIALISE, EXECUTE, or FINALISE) of its task
        {
            startTimeStamp = timeStamp;	// Keep track of the time at which this emitter agent starts the task component

            startConcurrency = modality.getActiveTasks();	// Keep track of the number of active tasks

            modality.incrementActiveTasks(1);
            
            if (stage == Modality.EXECUTE)	// Metric histories are only updated during the EXECUTE component
            {
            	modality.getHarness().metricUpdated(Modality.USERCOUNT, timeStamp, 1f, false);
                iteration++;
            }
            
            currentExecutionHistoryEvent = modality.getExecutionHistoryHarness().emitterStarted(timeStamp, agentId);
            
            if (modality.getLogLevel() > Logger.DEBUG && (stage == Modality.EXECUTE || stage == Modality.INITIALISE || stage == Modality.FINALISE))
           		modality.debug(methodDesc, describeAgent() + " started " + Modality.describeStage(stage) + " - StartConcurrency=" + startConcurrency);
        }
        else if (stage == Modality.INITIALISE || stage == Modality.FINALISE || stage == Modality.EXECUTE)
        {
        	String id;
        	
        	switch (values.length)
        	{
        	case 1:
        		
        		if (stage == Modality.INITIALISE || stage == Modality.FINALISE)
        		{
                    // The emitter agent has completed its INITIALISE or FINALISE component

                    time = timeStamp - startTimeStamp;	// Calculate the time taken to perform the INITIALISE or FINALISE task component
                    
                    int finishConcurrency = modality.getActiveTasks();
                    
                    modality.incrementActiveTasks(-1);

					int failures = ((Integer)values[0]).intValue();
					
					if (modality.getStage() == Modality.INITIALISE)
						modality.incrementInitRun();
					else if (modality.getStage() == Modality.FINALISE)
						modality.incrementFinRun();
					
					modality.applicationEmitterFinitialised(modality.getTest().engine2ControllerTime(timeStamp), time, failures);
					
                    if (failures == 0)
                    {
                        // INITIALISE or FINALISE task component finished with success
                    	
                    	if (modality.getLogLevel() > Logger.DEBUG)
                    		modality.debug(methodDesc, describeAgent() + " completed " + Modality.describeStage(stage) + " successfully - Time:" + time + "ms, Concurrency:" + finishConcurrency);
                    	
                        // Note initialiseSuccessCount is used for both initialisation and finalisation
                        modality.incrementFinitialiseSuccessCount();

                        // Update the initialisation/finalisation success progress indicator
                		modality.getHarness().updateUsercountIndicator((double)modality.getFinitialiseSuccessCount());
                    	modality.getHarness().updateUsercountText((double)modality.getFinitialiseSuccessCount());
                    }
                    else
                    {
                        // Task component finished with failure
                    	
                    	if (modality.getLogLevel() > Logger.DEBUG)
                    		modality.debug(methodDesc, describeAgent() + " completed " + Modality.describeStage(stage) + " with " + failures + " api failure" + (failures>1?"s":"") + " - Time:" + time + "ms, Concurrency:" + finishConcurrency);

                        // initialiseFailsCount is used for both initialisation and finalisation
                        modality.incrementFinitialiseFailsCount();

                        // Update the initialisation/finalisation failure progress indicator
                   		modality.getHarness().updateInitFailsIndicator((double)modality.getFinitialiseFailsCount());


                   		//modality.getStatconHarness().incrementMaxUsercount(-1);
                   		modality.incrementMaxUsercount(-1);
                   		//if (usercount != null)
                        //	usercount.setMaxBound(usercount.getMaxBound() + i);

                   	}
                    
                    modality.showProgressFinitialisation(failures);
                    
                    modality.getExecutionHistoryHarness().emitterFinitialised(timeStamp, agentId, failures);
                    
                    currentExecutionHistoryEvent = null;

                    // Update the response time indicator
                    modality.getHarness().updateResponseTimeIndicator(ScapaTest.millis2Secs((int)time));
                    
                    if (modality.getStage() == Modality.INITIALISE)
                    	initialised = startTimeStamp > 0;
                    	
                    if (initialised)
                    {
                    	modality.getStppdbHarness().emitterFinitialised(methodDesc, agentId, (int)startTimeStamp, (int)timeStamp, failures, startConcurrency, finishConcurrency);

                    	modality.getTelegrafHarness().timing(methodDesc, "Total", null, TelegrafTestHarness.SECTION_TIMER_TYPE, host, agentId, 1, startTimeStamp, timeStamp, 0, failures, startConcurrency, finishConcurrency);
                    }
                    
                    /*
                    if (modality.getTest().createStppdb())
                    {
                    	try
						{
                    		if (modality.getStage() == Modality.INITIALISE)
                    			initialised = startTimeStamp > 0;	//Dodgy - why only when creating stppdb
                    		
                    		if (initialised)
                    			modality.getTest().getStppdb().timing(modality.getStage() == Modality.INITIALISE ? getStppdbInitialisationTimerId() : getStppdbFinalisationTimerId(), agentId, 1, (int)startTimeStamp, (int)timeStamp, 0, failures, startConcurrency, finishConcurrency);
						}
                    	catch (Throwable t)
						{
                    		t.printStackTrace();
						}
                    }
                    */
        		}
        		else
        		{
                    // The emitter agent has started a sub-sequence timer
                    modality.getTimerManager().emitterStartedTimer(methodDesc, ident, values, timeStamp, iteration);
        		}
        		break;
        		
        	case 2:
        		
				id = ""+values[0];
				
    			if (id.equals("WRAPPER_HOST"))	// Emitter agent reports its host
    			{
    				if (!reportedHost)	// Only ever do it once (an emitter agent cannot logically change host during its life-span).
    				{	
    					host = values[1].toString();
    					modality.getStppdbHarness().emitterHostReport(methodDesc, agentId, host);
    					reportedHost = true;
    				}
    			}
    			else if (stage == Modality.EXECUTE)
        		{
                    // The emitter agent has finished its EXECUTE component
            		
            		Integer iident = new Integer(ident);

                    // Calculate the time taken to perform the EXECUTE component
                    time = timeStamp - startTimeStamp;

                    modality.usurpPadder(timeStamp);
                       
                    // First member of values array is think time
                    think = ((Integer)values[0]).intValue();

                	// Second member of values array is count of API failures (any number greater than zero is interpreted a complete task component failure)
                    int failures = ((Integer)values[1]).intValue();
                    
					Integer isleep = modality.getSleepTimeAddition(iident);
					int sleep = 0;
					if (isleep != null)
					{
						sleep = isleep.intValue();
						modality.setSleepTimeAddition(iident, new Integer(0));
					}
					
					int finishConcurrency = modality.emitterFinished(timeStamp, (int)time, think + sleep, failures);
					
                	if (modality.getLogLevel() > Logger.DEBUG)
                	{
                		String sleepTimeAdditionMessage = "";
                		if (sleep > 0)
                			sleepTimeAdditionMessage = ", SleepTimeAddition:" + sleep + "ms";
                			
                		if (failures == 0)
                			modality.debug(methodDesc, describeAgent() + " completed " + Modality.describeStage(stage) + " successfully - Time:" + time + "ms, Wait:" + think + "ms" + sleepTimeAdditionMessage + ", Concurrency:" + finishConcurrency);
                		else
                			modality.debug(methodDesc, describeAgent() + " completed " + Modality.describeStage(stage) + " with " + failures + " api failure" + (failures>1?"s":"") + " - Time:" + time + "ms, Wait:" + think + "ms" + sleepTimeAdditionMessage + ", Concurrency:" + finishConcurrency);
                	}

					//project.getDataService().write(getDescriptor(metricNames[RESPONSE_TIME]), timeStamp, Project.millis2Secs((int)time));

					modality.getHarness().metricUpdated(Modality.RESPONSE_TIME, timeStamp, ScapaTest.millis2Secs((int)time), false);
					modality.getHarness().metricUpdated(Modality.THINK, timeStamp, ScapaTest.millis2Secs(think + sleep), false);
					modality.getHarness().metricUpdated(Modality.USERCOUNT, timeStamp, -1f, false);
					modality.getHarness().metricUpdated(Modality.THROUGHPUT, timeStamp, 1f, false);
					modality.getHarness().metricUpdated(Modality.FAILS, timeStamp, failures == 0 ? 0f : 1f, false);
                    
                    modality.getExecutionHistoryHarness().emitterFinished(timeStamp, agentId, think, sleep, failures, getCurrentEvent());
                    
                    modality.applicationEmitterExecuted(modality.getTest().engine2ControllerTime(timeStamp), time, think + sleep, failures);

                    currentExecutionHistoryEvent = null;

                    if (startTimeStamp > 0)
                    {
                    	modality.getStppdbHarness().emitterFinishedTimer(methodDesc, modality.getStppdbHarness().getStppdbExecuteTimerId(), agentId, iteration, (int)startTimeStamp, (int)timeStamp, think + sleep, failures, startConcurrency, finishConcurrency);
                    	
                    	modality.getTelegrafHarness().timing(methodDesc, "Total", null, TelegrafTestHarness.SECTION_TIMER_TYPE, host, agentId, iteration, startTimeStamp, timeStamp, think + sleep, failures, startConcurrency, finishConcurrency);
                    }
        		}
        		else
        			handled = false;
        		break;
        		
        	case 3:
        		
        		if (stage == Modality.EXECUTE)
        		{
        			// The emitter agent has finished a sub-sequence timer
        			modality.getTimerManager().emitterFinishedTimer(methodDesc, ident, agentId, host, values, timeStamp);
        		}
        		else
        			handled = false;
        		break;
        		
        	case 4:
        		
				id = ""+values[0];

            	if (id.equals("API_FAIL")) 
				{
					//API_FAIL
					String stringid = "User Agent " + agentId;
					String message = "API call "+values[1]+" at position "+values[2]+" failed";
		            APIFailureMessage apiFailMessage = new APIFailureMessage(modality.getNiceName(), stringid, message, timeStamp);
		            modality.getTest().addMessage(methodDesc, apiFailMessage);
				}
				else if (id.equals("SLEEP_TIME")) 
				{
					//SLEEP_TIME

					if (modality.getStage() == Modality.EXECUTE)
					{
						int toadd = Integer.parseInt("" + values[2]);

						Integer iident = new Integer(ident);
						
						Integer total = modality.getSleepTimeAddition(iident);
						if (total != null)
							toadd = toadd + total.intValue();

						total = new Integer(toadd);

						modality.setSleepTimeAddition(iident, total);
					}
					else
						handled = false;
				}
				else if (id.equals("PICKER_INDEX"))
				{
					String group = ""+values[1];
					String picker = ""+values[2];
					int picked_index = Integer.parseInt(""+values[3]);
					
		        	addMessage(methodDesc, ident, timeStamp,"[info]Group "+group+" picked "+picked_index+" (using "+picker+" picker)");
				}
				else if (id.equals("PARAMETER_VALUE")) 
				{
					String group = ""+values[1];
					String parameter = ""+values[2];
					String picked_value = ""+values[3];
					
		        	addMessage(methodDesc, ident, timeStamp,"[info]Group "+group+" parameter "+parameter+" had value ["+picked_value+"]");
				}
				else if (id.equals("API_WAIT")) 
				{
					int millis = Integer.parseInt(""+values[1]);
					//double thinks = Double.parseDouble(""+values[2]);
					String orig = ""+values[3];
					double mult = millis / Double.parseDouble(orig);
					
					modality.getExecutionHistoryHarness().apiWait(timeStamp, millis, orig, mult);
				}
				else if (id.equals("API_START")) 
				{
					String procedure = ""+values[1];
					
					modality.getExecutionHistoryHarness().apiStart(timeStamp, procedure);
				}
				else if (id.equals("BLOB_START")) 
				{
					if (modality.getTest().createExecutionHistory) 
					{
						String name = ""+values[1];
						
						synchronized(blobs) 
						{
							ByteArrayOutputStream bout = new ByteArrayOutputStream();
							blobs.put(name,bout);
						}
					}
				}
				else if (id.equals("BLOB_END")) 
				{
					if (modality.getTest().createExecutionHistory) 
					{
						String name = ""+values[1];
					
						synchronized(blobs) 
						{
							//convert from hex to raw data
							ByteArrayOutputStream bout = (ByteArrayOutputStream)blobs.get(name);
							
							byte[] dat = HexData.hexStringToByteArray(new String(bout.toByteArray()));
							blobs.put(name,dat);
						}
					}
				}
				else if (id.equals("BLOB_PART")) 
				{
					if (modality.getTest().createExecutionHistory)
					{
						String name = ""+values[1];
						String hexdata = ""+values[2];
					
						synchronized(blobs) 
						{
							ByteArrayOutputStream bout = (ByteArrayOutputStream)blobs.get(name);
							try 
							{
								bout.write(hexdata.getBytes());
								bout.flush();
							}
							catch (IOException e)
							{
								modality.warning(methodDesc, "Blob write failure", e);
							}
						}
					}
				}
				else if (id.equals("VERDICT")) 
				{
					String verdictId = ""+values[1];
					String text = ""+values[2];
					String blob = ""+values[3];
					
					if (modality.getTest().createExecutionHistory)
					{
						byte[] blobdata = null;

						synchronized(blobs) 
						{
							blobdata = (byte[])blobs.remove(blob);
						}
						
						modality.getExecutionHistoryHarness().verdict(timeStamp, verdictId, text, blobdata);
					}
				}
				else if (id.equals("API_FINISH"))
				{
					String procedure = ""+values[1];
					int retcode = Integer.parseInt(""+values[2]);
					
					modality.getExecutionHistoryHarness().apiFinish(timeStamp, procedure, retcode);
				}
				else if (id.equals("THIN_CLIENT"))
				{
					modality.debug(methodDesc, "Received (unused) ThinClient event (autoresonate:" + values[1] + ", bandwidth:" + values[2] + ", wait-multiplier:" + values[3] + ")");
				}
				else if (id.equals("WRAPPER_MANAGENT"))
				{
					int transportAgentId = ((Integer)values[1]).intValue();
					int mode = ((Integer)values[2]).intValue();	// Valid values are 0, 1, and 2 meaning destroy, create, and set-property respectively.
					String config = "" + values[3];
					
					TransportAgent agent = getTransportAgent(methodDesc, timeStamp, agentId, transportAgentId, mode == 1);
					
					if (agent != null)
					{
						if (mode == 0)
						{
							agent.terminate(methodDesc);
							transportAgents.remove(agent);
							
							addMessage(methodDesc, ident, timeStamp,"[info]TestController::TransportAgent#" + transportAgentId + " - Destroyed");
						}
						else if (mode == 2)
							agent.setProperty(methodDesc, config);
					}
				}
				else
					handled = false;
        		break;
        		
        	case 5:
        		
				id = ""+values[0];

				/*
    			if (id.equals("WRAPPER_STATS"))
    			{
    				modality.getStppdbHarness().emitterMetricsReport(methodDesc, agentId, iteration, (int)timeStamp, values[1].toString(), ((Integer)values[2]).intValue(), values[3].toString(), ((Integer)values[4]).intValue());
    				
    				modality.getTelegrafHarness().emitterMetricsReport(methodDesc, agentId, iteration, (int)timeStamp, values[1].toString(), ((Integer)values[2]).intValue(), values[3].toString(), ((Integer)values[4]).intValue());
    			}
    			else*/ if (id.equals("WRAPPER_TRANSPORT"))
            	{
    				int transportAgentId = ((Integer)values[1]).intValue();
    				Object data = values[2];
    				int dataSize = ((Integer)values[3]).intValue();
    				boolean lastChunk = ((Integer)values[4]).intValue() != 0;
    				
    				getTransportAgent(methodDesc, timeStamp, agentId, transportAgentId, true).handleData(methodDesc, timeStamp, dataSize, data, lastChunk);
            	}
    			else
    				handled = false;

        		break;
        		
        	case 6:

				id = ""+values[0];

    			if (id.equals("WRAPPER_STATS"))
    			{
					int sli = ((Integer)values[5]).intValue();	// The script-list-index (for this user).
					int scriptIndex = sli >= 0 && sli < scripts.length ? scripts[sli] : -1;	// The sli maps to an index in the list of unique named-scripts, managed by the timers-manager.
					String scriptName = scriptIndex >= 0 && scriptIndex < modality.getScriptsCount() ? modality.getScript(scriptIndex) : null;

    				modality.getStppdbHarness().emitterMetricsReport(methodDesc, agentId, iteration, (int)timeStamp, values[1].toString(), ((Integer)values[2]).intValue(), values[3].toString(), ((Integer)values[4]).intValue(), scriptName);
    				
    				modality.getTelegrafHarness().emitterMetricsReport(methodDesc, agentId, iteration, (int)timeStamp, values[1].toString(), ((Integer)values[2]).intValue(), values[3].toString(), ((Integer)values[4]).intValue(), scriptName);
    			}

        		break;
        		
        	case 7:

            	//wrapper timer
				try 
				{
					int sli = ((Integer)values[6]).intValue();	// The script-list-index (for this user).
					int scriptIndex = sli >= 0 && sli < scripts.length ? scripts[sli] : -1;	// The sli maps to an index in the list of unique named-scripts, managed by the timers-manager.
					String scriptName = scriptIndex >= 0 && scriptIndex < modality.getScriptsCount() ? modality.getScript(scriptIndex) : null;

					modality.getTimerManager().emitterWrapperTimer(methodDesc, ident, agentId, host, values[0].toString(), values[1].toString(), ((Integer)values[2]).intValue(), ((Integer)values[3]).intValue(), ((Integer)values[4]).intValue(), timeStamp, iteration, ((Integer)values[5]).intValue() > 0, sli != -99, scriptIndex, scriptName);
				}
				catch (Throwable t) 
				{
					modality.error(methodDesc, "Unexpected exception handling sub-sequence timer", t);	
				}

        		break;
        		
        	case 10:
        		
        		modality.getTest().modalityRequestStop(methodDesc);
        		break;
        		
        	default:
        		handled = false;
        	}
        }
        else
        	handled = false;
        
        if (!handled)
        	modality.warning(methodDesc, describeAgent() + " received (and ignored) unexpected engine event");
    }
    
    public void save(Document document, Element parent)
    {
    	Element emitterElement = document.createElement("emitter");
    	
    	emitterElement.setAttribute("ident", String.valueOf(ident));
    	emitterElement.setAttribute("agentID", String.valueOf(agentId));
    	emitterElement.setAttribute("time", String.valueOf(time));
    	emitterElement.setAttribute("think", String.valueOf(think));
    	emitterElement.setAttribute("initialised", String.valueOf(initialised));
    	emitterElement.setAttribute("iteration", String.valueOf(iteration));
    	emitterElement.setAttribute("startTimeStamp", String.valueOf(startTimeStamp));
    	emitterElement.setAttribute("startConcurrency", String.valueOf(startConcurrency));
    	
    	if (scripts.length > 0)
    	{
    		StringBuffer buf = new StringBuffer();
    		for (int i=0; i<scripts.length; i++)
    		{
    			if (i>0)
    				buf.append(",");
    			buf.append(scripts[i]);
    		}
    		emitterElement.setAttribute("scriptListIndices", buf.toString());
    	}
    	else
    		emitterElement.setAttribute("scriptListIndices", "");
    	
        parent.appendChild(emitterElement);
    }
    
    private TransportAgent getTransportAgent(String methodDesc, long timeStamp, int agentId, int transportAgentId, boolean create) throws SCException
    {
		String key = "" + agentId + "_" + transportAgentId;
		TransportAgent agent = transportAgents.get(key);
		
		if (agent == null && create)
		{
			transportAgents.put(key, agent = new TransportAgent(methodDesc, transportAgentId));
			
			if (agent.logger != null)
				addMessage(methodDesc, ident, timeStamp,"[info]TestController::TransportAgent#" + transportAgentId + " - Created - File:[" + agent.logger.getFile().getPath() + "]");
			else
				addMessage(methodDesc, ident, timeStamp,"[error]TestController::TransportAgent#" + transportAgentId + " - Agent created, but failed to create file for data-dump.");
		}
		
		return agent;
    }
    
    class TransportAgent
    {
    	int transportAgentId;
    	StringBuffer packetBuffer;
    	FileLogger logger;
    	
    	String dataFormat = "influx";
    	String contentEncoding = "identity";
    	
    	public TransportAgent(String methodDesc, int transportAgentId) throws SCException
    	{
    		this.transportAgentId = transportAgentId;
    		packetBuffer = new StringBuffer();
    		
    		String [] workspaceLocationEnv = new String[]{"ALLUSERSPROFILE", "USERPROFILE", "TEMP", "TMP", "HOMEDRIVE"};
    		
    		for (int i=0; logger == null && i<workspaceLocationEnv.length; i++)
    		{
    			String logDir = Utilities.getEnvironmentVariable(workspaceLocationEnv[i], null);
    			
    			if (logDir != null)
    			{
   					logDir = logDir + (logDir.endsWith("\\") || logDir.endsWith("/") ? "" : "\\") + "Scapa\\TransportAgents";
   					
   					File fDir = new File(logDir);
   					
   					if ((fDir.exists() || fDir.mkdirs()) && fDir.exists())
   					{
   						StringBuffer fileBaseName = new StringBuffer();
   						
   						try
   						{
   							STCTest test = (STCTest)modality.getTest();
   							
   							String projectName = test.getProjectName();
   							String title = test.getTitle();
   							
   							if (projectName != null && !projectName.equals(""))
   							{
   								fileBaseName.append(projectName + "_");

   								if (!Utilities.isBlank(test.getProjectSnapshotId()))
	   								fileBaseName.append(test.getProjectSnapshotId() + "(" + modality.getNiceName() + ")_");
	   							else if (title != null && !title.equals(""))
   	   								fileBaseName.append(title + "(" + modality.getNiceName() + ")_");
   	   							else
   	   								fileBaseName.append(modality.getNiceName() + "_");
   							}
   							else if (title != null && !title.equals(""))
   								fileBaseName.append(title + "(" + modality.getNiceName() + ")_");
   							else
   								fileBaseName.append(modality.getNiceName() + "_");

   							fileBaseName.append("USR" + agentId + "_TRA" + transportAgentId + "_");
   							
   							long runGuid = test.getPreConfiguredRunGuid();
   							if (runGuid == 0 && test.stppdbHarness != null)
   								runGuid = test.stppdbHarness.getRunGuid(methodDesc);
   							if (runGuid != 0)
   								fileBaseName.append("RUN" + runGuid + "_");
   						}
   						catch (ClassCastException ignore){}
   						
   						fileBaseName.append(new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS").format(new Date(System.currentTimeMillis())) + "_J" + Utilities.getPID() + ".tra");

   						File logFile = new File(logDir + "\\" + fileBaseName.toString());
   						
   						try
   						{
   							logger = new FileLogger(logFile);
   						}
   						catch (Exception e)
   						{
   							modality.warning(methodDesc, "TransportAgent#" + transportAgentId + " failed to create data-dump file '" + logFile.getPath() + "'", e);
   						}
   					}
    			}
    		}
    	}
    	
    	public void setProperty(String methodDesc, String nvp)
    	{
    		String [] operands = nvp.split("=");
    		
    		if (operands.length == 2)
    		{
    			String name = operands[0].trim();
    			String value = operands[1].trim();
    			
    			if (name.equalsIgnoreCase("data_format"))
    				dataFormat = value;
    			else if (name.equalsIgnoreCase("content_encoding"))
    				contentEncoding = value;
    		}
    	}
    	
    	public void handleData(String methodDesc, long timeStamp, int size, Object data, boolean lastChunk) throws SCException
    	{
    		if (data instanceof String)	// Data should always be a String (plain-text). If its essentially binary (e.g. gzip) then it will have been hex-encoded.
    		{
				packetBuffer.append((String)data);
			
				if (lastChunk)
				{
        			boolean handled = false;
        			
        			String packet = packetBuffer.toString();
        			int len = packetBuffer.length();
        			
        			packetBuffer = new StringBuffer();
        			
            		if (modality.getLogLevel() >= Logger.INFO)
            			modality.log(methodDesc, "TestController::TransportAgent#" + transportAgentId + " received " + size + " bytes - Data packet of " + len + " bytes complete");
            		
            		if (modality.getTelegrafHarness().isOn())
            		{
           				modality.getTelegrafHarness().sendData(methodDesc, modality, "TestController::TransportAgent#" + transportAgentId, packet, contentEncoding.equalsIgnoreCase("gzip"));
           				handled = true;
            		}
        			
        			if (!handled && logger != null)
        			{
        				if (contentEncoding.equalsIgnoreCase("gzip"))
        				{
        					try
        					{
        						logger.flog(methodDesc, new String(Utilities.gunzip(ScapaBoost.base64Decode(packet))));
        					}
        					catch (Exception e)
        					{
        						throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to decode data packet", e);
        					}
        				}
        				else
        					logger.flog(methodDesc, packet);
        				
        				handled = true;
        			}
        				
        			if (!handled)
        				addMessage(methodDesc, ident, timeStamp,"[info]TestController::TransportAgent#" + transportAgentId + " received data packet of " + len + " bytes");
	        	}
	    		else if (modality.getLogLevel() >= Logger.VERBOSE)
					modality.verbose(methodDesc, "TestController::TransportAgent#" + transportAgentId + " received " + size + " bytes");
			}
    		else	// We don't transport binary data yet, so we should never get here.
    			addMessage(methodDesc, ident, timeStamp,"[warning]TestController::TransportAgent#" + transportAgentId + " received " + size + " bytes of binary data (DataObjectType: " + data.getClass().getSimpleName() + ") - Data dropped.");
    	}
    	
    	public void terminate(String methodDesc)
    	{
    		if (logger != null)
    		{
    			logger.close();
    			logger = null;
    		}
    	}
    }
}
