package com.scapatech.testeditor.testharness;


import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.controller.testruntimemodel.exceptions.CompileException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectConfigurationException;
import com.scapatech.controller.testruntimemodel.exceptions.ProjectFileParseException;
import com.scapatech.controller.testruntimemodel.iface.ITestHarness;
import com.scapatech.controller.testruntimemodel.listeners.TestCompletionListener;
import com.scapatech.controller.testruntimemodel.listeners.TestFailListener;
import com.scapatech.controller.testruntimemodel.messages.TestProgressMessage;
import com.scapatech.engine.connector.EngineException;
import com.scapatech.engine.connector.EngineInterface;
import com.scapatech.engine.connector.ListenerException;
import com.scapatech.engine.profile.ProfileException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.scapa3.model.Controller;
import com.scapatech.testeditor.scapa3.model.ControllerException;
import com.scapatech.testeditor.widgets.taskbench.testcase.editors.DistributionPoller;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.license.License;
import com.scapatech.utils.license.LicenseHelperException;
import com.scapatech.utils.license.LicenseManager;

/**
 * 
 * The <code>Project</code> class embodies a Scapa test (based on an 
 * underlying .test file) opened in the TestBench. It acts as a container
 * for a collection of variables and objects which represent the complete
 * state of that test.
 *
 * The <code>Project</code> is responsible for presenting an interface to 
 * external objects by which its state can be edited. It is also responsible
 * for constructing the set of GUI components by which the user can configure
 * and execute the Project (create, configure and run Scapa's runtime engine).
 *
 * The <code>Project</code> is responsible for compilation of its state into
 * a .sea file.
 *
 * The <code>Project</code> also acts as the mechanism by which events 
 * from the runtime engine are reflected in the GUI.
 */

public class ApplicationTest extends ScapaTest
{
	public static boolean DEBUG_STRESSER_SEA = true;

    TEMTestCase macro = null;
    
    protected String sequenceName;

    long reconnectTime = -1;

    private String workspace = null;
	private String stppdbDir = null;
	
    String controllerHost = "localhost";
    int controllerPort = SCProtocol.SC_DEFAULT_PORT;
    int connectBackPort = SCProtocol.SC_DEFAULT_RECONNECTION_PORT;
    
    TestFailListener fail_listener;
	TestCompletionListener completion_listener;
    
	public ApplicationTest(ITestHarness foundation, String file) throws ProjectConfigurationException
	{
		this(foundation);
    
        setFile(file); 
	}
    
    public ApplicationTest(ITestHarness foundation) throws ProjectConfigurationException
	{
		super(foundation);

		eventCoordinator = new ApplicationEventCoordinator(this);
	} 

    public void open(String methodDesc, Document doc) throws ProjectFileParseException
    {
    	try
		{
    		super.open(methodDesc, doc);
    		
            Element docElement = doc.getDocumentElement();
            
            //setOffset(Integer.parseInt(docElement.getAttribute("engineOffset")));
            
            //creationTimestamp = Long.parseLong(docElement.getAttribute("startTime"));
            
       		initialised = DocumentHelper.getDomBooleanAttribute(docElement, "initialised", initialised);
       		stopRequested = DocumentHelper.getDomBooleanAttribute(docElement, "stopped", stopRequested);
       		paused = DocumentHelper.getDomBooleanAttribute(docElement, "paused", paused);
       		
       		totalInitialisationFailure = DocumentHelper.getDomBooleanAttribute(docElement, "totalInitialisationFailure", totalInitialisationFailure);
       		partialInitialisationFailure = DocumentHelper.getDomBooleanAttribute(docElement, "partialInitialisationFailure", partialInitialisationFailure);
            
            eventCoordinator.setRootSpawnID(Integer.parseInt(docElement.getAttribute("rootSpawnID")));
            eventCoordinator.setTestAgentID(Integer.parseInt(docElement.getAttribute("testAgentID")));
            eventCoordinator.setSampleVariableID(Integer.parseInt(docElement.getAttribute("sampleVariableID")));

            controllerHost = docElement.getAttribute("controllerHost");
            controllerPort = DocumentHelper.getDomNumericAttribute(docElement, "controllerPort", controllerPort);
            connectBackPort = DocumentHelper.getDomNumericAttribute(docElement, "connectBackPort", connectBackPort);
            
            NodeList mappingsNodes = docElement.getElementsByTagName("mappings");
            
            for (int i=0; i<mappingsNodes.getLength(); i++)
            {
            	Element mappingsElement = (Element)mappingsNodes.item(i);
            	
            	NodeList mappingNodes = mappingsElement.getElementsByTagName("mapping");
            	
            	for (int j=0; j<mappingNodes.getLength(); j++)
            	{
            		Element mappingElement = (Element)mappingNodes.item(j);
            		
            		int id = Integer.parseInt(mappingElement.getAttribute("id"));
            		Modality m = getModality(mappingElement.getAttribute("modality"));

            		if (m != null)
            			eventCoordinator.addMapping(id, m);
            	}
            }

            // Store min wait time from licenses.
            ArrayList<License> licenses = new LicenseManager().getAllValidLicenses();
            for (int i=0; i<licenses.size(); i++)
            	if (licenses.get(i).getMinWaitTime() < minimumLicensedWaitTime)
            		minimumLicensedWaitTime = licenses.get(i).getMinWaitTime();
		}
		catch (LicenseHelperException e)
		{
			throw new ProjectFileParseException(e.getMessage());
		}
    }
    
    public Document getDoc() throws IOException, DocumentHelperException
    {
        Document doc = super.getDoc();
    
        Element docElement = doc.getDocumentElement();

    	//docElement.setAttribute("name", testCase.getName());
        
        docElement.setAttribute("controllerHost", controllerHost);
        docElement.setAttribute("controllerPort", String.valueOf(controllerPort));
        docElement.setAttribute("connectBackPort", String.valueOf(connectBackPort));
        
        return doc;
    }
    
    public void validateDistribution() throws Exception
    {
    	if (macro != null)
    	{
    		Controller controller = new Controller(macro.getDistribution().getScapaController().getController(), macro.getDistribution().getScapaController().getControllerPort());
    		
			if (controller.connect())
			{
		        DocumentHelper helper = new DocumentHelper();
		        Document doc = helper.blankDocument("validate_distribution");
		    
		        // Save the document element
		        Element d = macro.getDistribution().getHosts().getValidationDomElement(doc, null);
		        doc.getDocumentElement().appendChild(d);
		        
		        String distributionString = helper.convertDocumentToStringNoDTD(doc);

		    	controller.out().writeShort(SCProtocol.SC__VALIDATE_ENGINE_DISTRIBUTION);
				
				try
				{
					int len = distributionString.length();
					
			      	controller.out().writeInt(len);
					
			      	controller.out().write(distributionString.getBytes(), 0, len);
			      	
			      	controller.out().flush();
			      	
			    	int resultLen = controller.in().readInt();
			    	
			    	if (resultLen > 0)
			    	{
						byte [] resultBytes = new byte[resultLen];
						
						controller.in().readFully(resultBytes, 0, resultLen);
						
						String result = new String(resultBytes);
						
						Document resultDoc = new DocumentHelper().fetchDocumentFromXMLContainer(result, false);
						
						//String report = macro.getDistribution().getHosts().getReadableValidationReport(resultDoc.getDocumentElement());
						String report = getReadableValidationReport(resultDoc.getDocumentElement());
						
						if (report != null)
							throw new EngineException(report);
			    	}
				}
				catch (Exception e)
				{
					throw new EngineException(e.getMessage());
				}
				
				controller.cleanup();
			}
			else
				throw new Exception("Cannot connect to Scapa Controller");
    	}
    }
    
	public String getReadableValidationReport(Element report)
	{
		StringBuffer result = new StringBuffer();
		
		Element hostsNode = (Element)report.getFirstChild();
		
		NodeList hosts = hostsNode.getElementsByTagName("host");
		
		TEMHosts theHosts = macro.getDistribution().getHosts();
		
		for (int i=0; i<hosts.getLength(); i++)
		{
			Element host = (Element)hosts.item(i);
			
			String name = host.getAttribute("name");
			int port = DocumentHelper.getDomNumericAttribute(host, "port", 10000);
			
			com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHost h = i==0 ? theHosts.getInstanceHost() : theHosts.getMachineHost(name, port);
			
			boolean connected = DocumentHelper.getDomBooleanAttribute(host, "connected", h.connected);
			String msg = host.getAttribute("msg");
			
			if (!connected)
			{
				String userMsg = null;
				
				try
				{
					int errorCode = Integer.parseInt(msg);
					
					if (errorCode == 0)
						userMsg = "Error Code = 0";
					else if (errorCode > 0)
						userMsg = Utilities.getWindowsErrorMessage(errorCode).trim();
					else
						userMsg = DistributionPoller.getMessage(errorCode).trim();
				}
				catch (Exception e)
				{
					userMsg = msg;
				}

				result.append((result.length() == 0 ? "" : "\n") + h.getName() + ":" + h.getPort() + " - " + userMsg);
				
				if (i==0)
					break;
			}
		}
		
		if (result.length() == 0)
			return null;
		else
		{
			result.insert(0, "The following Scapa Client hosts are not available...\n\n");
			return result.toString();
		}
	}

	/**
	 * Needed to create/open Project from outside of Eclipse - need to make the workspace explicit 
	 * @param workspace
	 */
	public void setWorkspace(String workspace)
	{
		this.workspace = workspace;
	}
	
	public String getWorkspace()
	{
		return workspace;
	}
	
	public void setStppdbDir(String dir)
	{
		this.stppdbDir = dir;
	}
	
	public String getStppdbDir()
	{
		return stppdbDir;
	}
	
	public String getControllerHost()
	{
		return controllerHost;
	}
	
	public int getControllerPort()
	{
		return controllerPort;
	}

	public int getConnectBackPort()
	{
		return connectBackPort;
	}
	
	public String getStatModelName()
	{
		return "Scapa Test Run - " + (uiHarness != null ? uiHarness.getTestCaseName() : "UNKNOWN") + " " + dateTimeFormat.format(new Date(getAgentTimestamp()));
	}

    public long getAgentTimestamp()
    {
    	if (reconnectTime > 0)
    		return reconnectTime;
    	
    	return getTestRunCreationTime();
    }
    
    public long millisSinceModelCreation() 
    {
        return System.currentTimeMillis() - testRunCreatedTimestamp;
    }

    public String getTitle() 
    {
    	return testFilePath == null ? super.getTitle() : (new File(testFilePath)).getName();
    }     

	public void addModalityFromState(String methodDesc, Element element) throws ProjectFileParseException
	{
        try
        {
        	ApplicationModality m = new ApplicationModality(this);
        	m.setModalityElementFromState(methodDesc, element);
            addModality(m);
        }
        catch (ProjectConfigurationException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }    
	}   
	
	public void addModality(String methodDesc, String name, int count, int additional, int taskSeqPickerStartIndex, int initConcurrency, int finiConcurrency, String taskXML) throws ProjectFileParseException
	{
        try
        {
        	ApplicationModality m = new ApplicationModality(this);
        	m.setModalityElementFromProps(methodDesc, name, count, additional, taskSeqPickerStartIndex, initConcurrency, finiConcurrency, taskXML);
            addModality(m);
        }
        catch (ProjectConfigurationException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }    
	}

    /**
     * Add a modality (task) to this Project
     * @param file the full path name of the .task file
     */
    public void addModality(String methodDesc, String file) throws ProjectConfigurationException
    {
        addModality(new ApplicationModality(methodDesc, file, this));
    }
    
	/**
	 * Add a modality (task) to this Project
	 * @param element a 'modality' DOM element
	 */
	public void addModality(String methodDesc, Element element) throws ProjectFileParseException
	{
        try
        {
            addModality(new ApplicationModality(element, this));
        }
        catch (ProjectConfigurationException e)
        {
            throw new ProjectFileParseException(e.getMessage());
        }    
	}    

    void runFailed(String msg, Exception e)
    {
    	fail_listener.runFailed(msg + "\n\n" + e.getMessage());
       	
        eventCoordinator.setRunning(false);
        prepareForConfiguration();
    }
    
    /**
     * This is the entry point from which a Project run may be initiated by an
     * external object.
     * This method also doubles up as the restart (un-pause) entry point, basically
     * because both run and restart are called from the play button on the
     * executePanel
     */
    public void run(String methodDesc) 
    { 
    	methodDesc += "::" + getClass().getSimpleName() + ".run";
        
        if (!hasSufficientHosts(methodDesc))
        	return;
        
        uiHarness.run();

        if (paused)
        {
            try
            {
            	restart();
            }
            catch (SCException e)
            {
            	e.printStackTrace();
            }
        }
        else
        {
            uiHarness.enableAbort(true);
            
            // WARNING - THIS HAS TO HAPPEN HERE - SCAPAFRAME GETS THE STAT MODEL NAME AFTER THIS METHOD
            // IF THIS CHANGES LATER THE STAT MODEL NAMES WILL NOT MATCH IN THE GRAPHER
            markCreationTime(methodDesc);
            
            perfmonHarness.initialise();

            /*  Initiate the run in a new thread. The thread is a class variable 
                so that it can be aborted if the user decides to abort the run
                during the lifetime of the starter thread */
            starterThread = new Thread(threadGroup, new Starter());
            starterThread.setName(getClass().getSimpleName() + "::Starter");
            starterThread.start();
        }
    } 
    
    /**
     * This inner class implements the Runnable interface necessary
     * for a thread other than the main AWT thread to perform initiation
     * of a Project run.
     */
    class Starter implements Runnable
    {
        public void run()
        {
        	boolean runAnyway = true;
        	
        	try
        	{
        		validateDistribution();
        	}
        	catch (Exception e)
        	{
        		if (uiHarness != null)
        			runAnyway = uiHarness.confirmMessage("Possible Engine Distribution Problem", e.getMessage() + "\n\nDo you wish to continue ?") == javax.swing.JOptionPane.YES_OPTION;
        		else
        			runAnyway = false;
        	}
        	
        	if (runAnyway)
        	{
                // Mark the Event Coordinator as 'running' in the broadest possible sense
                eventCoordinator.setRunning(true);
                
               	uiHarness.setCursor(new java.awt.Cursor(java.awt.Cursor.WAIT_CURSOR));

                prepareForCompilation();
                
                try 
                { 
                    if (compile(getClass().getSimpleName(), null, true))  // compile
                    {
                        ((ApplicationEventCoordinator)eventCoordinator).run();    // run
                    }
                    else
                    {
                        // Reset if compilation is stopped by user because of unwrapped index picker situation
                        eventCoordinator.setRunning(false);
                        prepareForConfiguration();
                    }    
                } 
                catch(CompileException e) 
                {
                	runFailed("Engine Compilation Error", e);
                } 
                catch(ProfileException e)
                {
                	runFailed("Engine Profiling Error", e);
                }
                catch(ListenerException e)
                {
                	runFailed("Engine Listener Error", e);
                }
                catch(EngineException e)
                {
                	runFailed("Engine Error", e);
                }    
                catch(ControllerException e)
                {
                	runFailed("Controller Error", e);
                }    
                catch(SCException e)
                {
                	runFailed("Controller Error", e);
                }    
        	}
        	else
        	{
        		runFailed("Engine Distribution Error", new ControllerException("Test Run Abandoned"));
        	}
        }
    } 
    
    public ApplicationEventCoordinator getEventCoordinator() 
    {
    	return (ApplicationEventCoordinator)eventCoordinator;
    }
    
    public boolean disconnect(String methodDesc)
    {
    	try
		{
      	    for (int i=0; i<modalities.size(); i++)
      	        getModality(i).stopPadder();
    		
    		eventCoordinator.disconnect();
    		
    		runCompleted(methodDesc);
    		
    		return true;
		}
    	catch (Exception e)
		{
    		return false;
		}
    }
    
    public void autoTerminate(boolean abort, long delay)
    {
    	try
		{
    		((ApplicationEventCoordinator)eventCoordinator).autoTerminate(abort, delay);
		}
    	catch (Exception e)
		{
    		error(getClass().getSimpleName() + "::autoTerminate", "Unexpected exception", e);
		}
    }
	
	public void setController(String controller)
	{
		if (controller != null && controller.trim().length() > 0 && eventCoordinator != null)
		{
			String [] components = controller.split(":");
			
			if (components.length > 0)
				controllerHost = components[0];
			
			if (components.length > 1)
			{
				try
				{
					controllerPort = Integer.parseInt(components[1]);
				}
				catch (Exception e){}
			}
		}
	}
	
	public void setTestFailListener(TestFailListener listener)
	{
		fail_listener = listener;
	}	
	
	public void setTestCompletionListener(TestCompletionListener listener)
	{
		completion_listener = listener;
	}	

    public boolean createStppdb()
    {
    	if (createSTPPDB)
   			return getStppdbDir() != null && getStppdbDir().trim().length() > 0;
    	else
    		return false;
    }
    
    TestEditorImageManager getImageManager()
    {
    	return TestEditorPlugin.img;
    }

    public void createResultsModels(String methodDesc)
    {
		executionHistoryHarness.initialise(getTestRunCreationTime());
		
		if (createStppdb())
		{
			try
			{
				if (stppdbHarness.getDBPath().length() == 0)
					stppdbHarness.setDB(new ApplicationSTPPDB(methodDesc, this));
			}
			catch (Throwable t)
			{
				error(methodDesc, "Unexpected exception creating STPPDB", t);
			}
		}
    }
    
    public void reconnect(String methodDesc, EngineInterface ie) throws EngineException, SCException
    {
    	eventCoordinator.setRunning(true);
    	
    	reconnectTime = System.currentTimeMillis();
    	
    	setReconnectionBufferFlushed(false);

		createResultsModels(methodDesc);
		
		if (createStppdb())
			stppdbHarness.createRun(methodDesc);

		for (int i=0; i<modalities.size(); i++)
			((ApplicationModality)getModality(i)).reconnect(eventCoordinator);

    	((ApplicationEventCoordinator)eventCoordinator).reconnect(ie);
	}
    
    public void prepareForInitialisation(String methodDesc) throws SCException
    {
		createResultsModels(methodDesc);
		if (createStppdb())
			stppdbHarness.createRun(methodDesc);
		
        for (int i=0; i<getModalities().size(); i++)
            getModality(i).prepareForInitialisation();
    }

    
    /**
     * Places the Project in initialisationCompleted mode (aka execution mode).
     * InitialisationCompleted mode covers the period of time between the runtime
     * engine starting and finishing its execution phase.
     * @param timeStamp a timeStamp generated by the runtime engine. The number of milliseconds
     * elapsed since the program began running
     */
    public void initialisationCompleted(String methodDesc, int timeStamp) throws SCException
    {
    	methodDesc += getClass().getSimpleName() + "::initialisationCompleted";
    	
    	//int localTimeStamp = engineTS2LocalTS(timeStamp);
    	
    	uiHarness.initialisationCompleted(timeStamp);
    	
        // Apply to modalities
        for (int i=0; i<getModalities().size(); i++)
            getModality(i).initialisationCompleted(methodDesc, timeStamp);
        
        /*  Determine if a total initialisation failure has occurred, i.e. if all virtual users
            across all modalities have failed to initialise */
        totalInitialisationFailure = true;
        partialInitialisationFailure = false;
        
        for (int i=0; i<getModalities().size(); i++)
        {
            if (getModality(i).getFinitialiseSuccessCount() > 0)
            	totalInitialisationFailure = false;
            
            if (getModality(i).getFinitialiseSuccessCount() < getModality(i).getArtificialUserLimit())
            	partialInitialisationFailure = true;
        }   
        
        stppdbHarness.initialisationFinished(methodDesc, timeStamp);        
        
        uiHarness.unlockStatusMessage();
        
        if (totalInitialisationFailure)
        {
        	String msg = "All virtual users failed to initialise. The test will have to be stopped.";
        	
        	addMessage(methodDesc, new TestProgressMessage(System.currentTimeMillis(), msg));

        	if (sequenceName == null)
            	uiHarness.displayMessage("Total Initialisation Failure", msg);
            
            //unconfirmedStop();
        	uiHarness.stop();
            
            if (sequenceName == null)
            	fail_listener.runFailed("All virtual users failed to initialise.");
        }
        else
        {
            /*  Start the threads for each modality which pad out their metric history buffers
                with 'null' values */
            for (int i=0; i<getModalities().size(); i++)
                ((ApplicationModality)getModality(i)).startPadder(timeStamp);

           	uiHarness.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        } 
        
       	uiHarness.showControls(true);
        
        initialised = true;
    }
    
    /**
     * Places the Project in prepareForFinalisation mode.
     * PrepareForFinalisation mode covers the period of time between the runtime engine starting
     * its finalisation sequence and the runtime engine being destructed.
     */
    public void prepareForFinalisation(String methodDesc, int timestamp) throws SCException
    {
    	methodDesc += getClass().getSimpleName() + "::prepareForFinalisation";
    	
    	//super.prepareForFinalisation(methodDesc, timestamp);
    	
        // Apply to the modalities
        for (int i=0; i<getModalities().size(); i++)
            getModality(i).prepareForFinalisation();
        
        stppdbHarness.prepareForFinalisation(methodDesc, timestamp);
        
        /*  Stop the thread which periodically triggers updates of the metric value displays */
        uiHarness.stopGraphing();
        
        shutdown();
    }
    
    /**
     * Basically a program abort triggered when the runtime engine encounters a fatal error.
     * Stops all TestBench threads and returns to configuration mode.
     */
    public void runFailed(String methodDesc)
    {
    	uiHarness.stopGraphing();
        
      	for (int i=0; i<modalities.size(); i++)
      	    getModality(i).stopPadder();
      	    
      	stopStarter();
          	
      	stopConditionLogger();
      	
        prepareForConfiguration();
    }
    
    /**
     * Performs final Project-level cleanup when a run has completed cleanly
     */
    public void runCompleted(String methodDesc)
    {
    	executionHistoryHarness.runCompleted(System.currentTimeMillis());
    	
   		uiHarness.stopGraphing();
        
        stppdbHarness.close();
        
        completion_listener.runCompleted("");
        
        prepareForConfiguration();            
    }
}
