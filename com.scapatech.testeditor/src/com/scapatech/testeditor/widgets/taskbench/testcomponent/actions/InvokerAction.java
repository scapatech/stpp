package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.swt.widgets.Shell;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.mediator.DomCentral;
import com.scapatech.controller.mediator.IDomManipulator;
import com.scapatech.controller.mediator.IMediator;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorCreationException;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.controller.mediator.ParameterFinder;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.actions.TestSuiteElementAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration.InvokerConfig;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.EclipseDisplayer;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.collator.EclipseInterceptorMediator;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Invoker;
import com.scapatech.utils.application.SubInvoker;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

public class InvokerAction extends TestSuiteElementAction
{
	static ArrayList interceptors = new ArrayList();
	static ArrayList resourceTerminators = new ArrayList();	

	static
	{
		interceptors.add("com.scapatech.collator.http_1_1.Http_1_1InterceptorInvoker");
		interceptors.add("com.scapatech.web.collator.WebInterceptorInvoker");
		resourceTerminators.add("com.scapatech.mediator.http_1_1.Http_1_1ResourceTerminatorMediatorInvoker");
		resourceTerminators.add("com.scapatech.web.mediator.WebResourceTerminatorMediatorInvoker");
	}
	
	Invoker invoker;
	
	EclipseDisplayer displayer;
	
	Shell shell;
	
	IMediator currentMediator;
	
	Element element;
	
	boolean mediatorAbandoned = false;
	
	public InvokerAction(TEMTestComponent usecase, Invoker invoker, ScapaTreeSection section)
	{
		super(usecase, invoker.getDescription(), invoker.getDescription(), null, section);
		
		setText(ConnectorLabels.getInvokerDescription(usecase, invoker.getName()));
		setToolTipText(getText());

		this.invoker = invoker;
		
		try
		{
			setImageDescriptor(ImageDescriptor.createFromURL(new URL(TestEditorPlugin.getDefault().getBundle().getEntry("/"), "applications/" + usecase.getApplicationName() + "/" + invoker.getImage())));
		}
		catch (Exception e)
		{
			TestEditorPlugin.DBG.error("InvokerAction constructor caught " + e);
			TestEditorPlugin.DBG.logVisibleError(e,"InvokerAction constructor caught " + e,false);
		}
	}
	
    private String getInvokersConfigFilePath()
    {
    	String path = ((TEMTestComponent)testSuiteElement).getInvokersConfigFilePath(); // Scapa 3 TestComponents should always return a non-null path (though it may be empty).
    	
    	if (path == null)
    	{
    		// If a TestComponent returns null from getInvokersConfigFilePath(), that is a sign that alternatives should be tried.
    		// For now the only alternative available is our ComponentSettingsProvider...
    		
    		ComponentSettingsProvider settingsProvider = new ComponentSettingsProvider((TEMTestComponent)testSuiteElement);
    		settingsProvider.getSettings().open();
    		
    		path = settingsProvider.getInvokersConfigPath();
    	}
    	
    	return path;
    }


	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Invoker");
		
		section.setWaitCursor(true);
		
		String [] removees = new String[0];
		
		if (interceptors.contains(((SubInvoker)invoker.getSubInvokers().get(0)).getInvokeClass()))			
		{
			try
			{
				ArrayList tmpInvokers = ((TEMTestComponent)testSuiteElement).getConnector().getInvokers();
				
				for (int ti=0; ti<tmpInvokers.size(); ti++)
				{
					ArrayList tmpSubInvokers = ((Invoker)tmpInvokers.get(ti)).getSubInvokers();
					
					for (int tj=0; tj<tmpSubInvokers.size(); tj++)
					{
						if (resourceTerminators.contains(((SubInvoker)tmpSubInvokers.get(tj)).getInvokeClass()))
						{
							String configurationURI = getInvokersConfigFilePath();
							
							if (configurationURI != null && configurationURI.trim().length() > 0) 
							{
								try 
								{
									Document configDoc = (new DocumentHelper()).fetchDocumentFromXMLContainer(configurationURI, false);
									NodeList invokersLs = configDoc.getElementsByTagName("invokers");
									
									if (invokersLs.getLength() == 1) 
									{
										NodeList settings = ((Element)invokersLs.item(0)).getElementsByTagName("setting");
										
										for (int i = 0; i < settings.getLength(); i++)
										{
											InvokerConfig nextInvConf = new InvokerConfig((Element)settings.item(i));
											
											if (nextInvConf.isEnabled() && resourceTerminators.contains(nextInvConf.getID()))												
												removees = nextInvConf.getEnabledParameterStringArray();
										}
									}
								}
								catch(Exception ex) 
								{
									ex.printStackTrace();
								}
							}
							else
								removees = ((SubInvoker)tmpSubInvokers.get(tj)).getParameters();
						}
					}
				}
			}
			catch (Throwable t)
			{
				t.printStackTrace();
			}
		}
	
		displayer = section.getEclipseDisplayer(this, true, ((TEMTestComponent)testSuiteElement).getName(), removees);
			
		shell = displayer.getShell();
		
		section.setWaitCursor(false);
		
		(new Thread(new InvokeRunner())).start();
	}
	
	public Invoker getInvoker()
	{
		return invoker;
	}
	
	class InvokeRunner implements Runnable, IDomManipulator
	{
		boolean domCentralLocked;
		
		HashMap invokerParameterMap;
				
		public void run()
		{
			FileLogger logger = null;
			
			try
			{
				DomCentral domCentral = new DomCentral(null);
				
				domCentral.setUsecase(((TEMTestComponent)testSuiteElement).getDomElement().getOwnerDocument(), ((TEMTestComponent)testSuiteElement).getApplicationName());
				domCentral.setTestCaseName(((TEMTestComponent)testSuiteElement).getTest().getName());
				domCentral.setTestComponentName(((TEMTestComponent)testSuiteElement).getName());
				
				domCentral.addDomManipulator(this);
				
				buildInvokerParameterMap();
				
				ArrayList invokes = invoker.getSubInvokers();
				
				String taskFileName = "\\00000_0_";
				
				for (int i=0; i<invokes.size(); i++)
				{
					if (i==0 && invokes.size()>1)
					{
						logger = new FileLogger(Utilities.fileSafeName(((TEMTestComponent)testSuiteElement).getName() + "__" + invoker.getName()).replace(' ', '_'));
						logger.setLogLevel(Logger.INFO);
						
						displayer.setLogger(logger);
					}

					if (!mediatorAbandoned)
					{
						SubInvoker subInvoker = (SubInvoker)invokes.get(i);
						
						String invokeClass = subInvoker.getInvokeClass();
						String invokeClassShortName = invokeClass.substring(invokeClass.lastIndexOf(".") + 1, invokeClass.length());
						String [] parameters = subInvoker.getParameters();
						
						
						String logTaskDir = displayer.getLogTaskDir();
						//Save just before parameter invoker but only during capture (getLogTaskDir is set) and if there is anything to run in the parameter invoker
						if (logTaskDir != null && invokeClass.equals(ParameterFinder.class.getName()) && (parameters.length > 0 || hasOtherConfiguration(invokeClass)) && (logTaskDir.trim().length() > 0) && (new File(logTaskDir).exists()) ){
							domCentral.requestLock(this);
							String serialised = (new DocumentHelper()).convertDocumentToString(domCentral.getUsecase(this));
							element = (new DocumentHelper()).fetchScapaDocFromXMLContainer(serialised, true).getDocumentElement();
							(new DocumentHelper()).storeDocument(element.getOwnerDocument(), logTaskDir + taskFileName + domCentral.getTestComponentName() + ".task");
							domCentral.releaseLockWithoutUpdate(this);
							taskFileName = "\\00000_0a_";
						}
						
						if (!subInvoker.isMediator())	// Otherwise its a 'Collator' which means we need to clear the task
						{
							domCentral.requestLock(this);
							Document usecaseDoc = domCentral.getUsecase(this);
							Element usecasePrime = usecaseDoc.getDocumentElement();
		
							NodeList declares = usecasePrime.getElementsByTagName( "declare" );
							for (int j=0; j<declares.getLength(); j++ )
							{
								Element declare = (Element) declares.item(j);
								while ( declare.hasChildNodes() )
								{
									declare.removeChild( declare.getFirstChild() );
								}
							}
							
							NodeList executes = usecasePrime.getElementsByTagName( "execute" );
							for (int j=0; j<executes.getLength(); j++)
							{
								Element execute = (Element) executes.item(j);
								while ( execute.hasChildNodes() )
								{
									execute.removeChild( execute.getFirstChild() );
								}
							}
							
							domCentral.setChanged(true);
							domCentral.releaseLockWithUpdate(this);
			
							invokeClass = EclipseInterceptorMediator.class.getName();
								
							parameters = new String[parameters.length + 1];
							parameters[0] = subInvoker.getInvokeClass();
								
							for (int j=1; j<parameters.length; j++)
								parameters[j] = subInvoker.getParameters()[j-1];
							
							displayer.setStatus(TestEditorPlugin.getString("INVOKER_ACTION_STARTING_COLLATOR")+" " + invokeClassShortName + ") ...");
						}
						else
						{
							displayer.setStatus(TestEditorPlugin.getString("INVOKER_ACTION_STARTING_MEDIATOR")+" " + invokeClassShortName + ") ...");
						}
	
						currentMediator = createMediator(invokeClass);
						currentMediator.setDomCentral( domCentral );

						if (hasOtherConfiguration(invokeClass))
						{
							parameters = getInvokerParameters(invokeClass);
							StringBuffer prs = new StringBuffer();
							
							if (parameters != null)
							{
								for (int k = 0; k < parameters.length; k++) 
								{
									prs.append(k>0?", ":"");
									prs.append("\"");
									if (invokeClass.equals(ParameterFinder.class.getName()))
									{
										try
										{
											prs.append(ParameterFinder.getRuleName(parameters[k]));
										}
										catch (Exception e)
										{
											prs.append(parameters[k]);
										}
									}
									else
										prs.append(parameters[k]);
									prs.append("\"");
								}
							}
							displayer.setStatus(TestEditorPlugin.getString("INVOKER_ACTION_PARAMETERS")+" " + (parameters != null && prs != null && prs.length() > 0 ? prs.toString() : "<none>"));
						}
	
						currentMediator.setParameters(parameters);
						currentMediator.setDisplayer(displayer);
						
						try
						{
							if (isEnabledInvoker(invokeClass)) 
							{
								currentMediator.execute();					
								displayer.setStatus(TestEditorPlugin.getString("INVOKER_ACTION_COMPLETE_SUCCESSFUL")+" " + invokeClassShortName + ")\n");
							}
							else 
							{
								displayer.setStatus(TestEditorPlugin.getString("INVOKER_ACTION_OMIT_EXECUTION")+" " + invokeClassShortName + TestEditorPlugin.getString("INVOKER_ACTION_OMIT_ESECUTION1")+"\n");
							}
						}
						catch (MediatorDomException e)
						{
							displayer.setError(TestEditorPlugin.getString("INVOKER_ACTION_CANT_RUN_MEDIATOR")+" " + invokeClassShortName + ")\n" + e.getMessage() + "\n");
						}
						
						currentMediator = null;					
					}
				}
						
				if (!mediatorAbandoned)
				{
					domCentral.requestLock(this);
					// domCentral.getUsecase(this) will give us the captured DOM model,
					// however, we have to serialise/deserialise it through DocumentHelper
					// in order to obtain Scapa's proprietory non-ascii encoding scheme.
					
					//displayer.setStatus("Serialising captured DOM (to encode non-ascii characters)");
					String serialised = (new DocumentHelper()).convertDocumentToString(domCentral.getUsecase(this));

					//displayer.setStatus("De-serialising captured DOM (now with non-ascii characters encoded)");
					element = (new DocumentHelper()).fetchScapaDocFromXMLContainer(serialised, true).getDocumentElement();
					
					String logTaskDir = displayer.getLogTaskDir();
					//Post processing save
					if (logTaskDir != null && logTaskDir.trim().length() > 0 && new File(logTaskDir).exists())
					{
						(new DocumentHelper()).storeDocument(element.getOwnerDocument(), logTaskDir + taskFileName + domCentral.getTestComponentName() + ".task");
					}
					domCentral.releaseLockWithoutUpdate(this);
				}
				
				try
				{
					domCentral.removeDomManipulator(this);
				}
				catch ( Exception e )
				{
					TestEditorPlugin.DBG.error("DomTree error encountered - " + e);
					TestEditorPlugin.DBG.logVisibleError(e,"DomTree error encountered",false);
				}
				
				if (!mediatorAbandoned)
				{
					//displayer.setStatus("Finished - Press OK to update TestComponent");
					displayer.setStatus(TestEditorPlugin.getString("INVOKER_ACTION_FINISHED"));
					displayer.enableOKButton();
				}
			}
			catch (TEMInvalidTestException e)
			{
				//displayer.setStatus("Error: " + e.getClass() + "\nMessage: " + e.getMessage());
				displayer.setError(TestEditorPlugin.getString("INVOKER_ACTION_ERROR")+" " + e.getClass() + "\n"+TestEditorPlugin.getString("INVOKER_ACTION_MESSAGE")+" " + e.getMessage());
				TestEditorPlugin.DBG.error("Invoker Action Run caught - " + e);
				TestEditorPlugin.DBG.logVisibleError(e,"Invoker Action Run caught - " + e,false);
			}
			catch (MediatorCreationException e)
			{
				//displayer.setStatus("Error: " + e.getClass() + "\nMessage: " + e.getMessage());
				displayer.setError(TestEditorPlugin.getString("INVOKER_ACTION_ERROR")+" " + e.getClass() + "\n"+TestEditorPlugin.getString("INVOKER_ACTION_MESSAGE")+" " + e.getMessage());
				TestEditorPlugin.DBG.error("Invoker Action Run caught - " + e);
				TestEditorPlugin.DBG.logVisibleError(e,"Invoker Action Run caught - " + e,false);
			}
			catch (DocumentHelperException e)
			{
				//displayer.setStatus("Error: " + e.getClass() + "\nMessage: " + e.getMessage());
				displayer.setError(TestEditorPlugin.getString("INVOKER_ACTION_ERROR")+" " + e.getClass() + "\n"+TestEditorPlugin.getString("INVOKER_ACTION_MESSAGE")+" " + e.getMessage());
				TestEditorPlugin.DBG.error("Invoker Action Run caught - " + e);
				TestEditorPlugin.DBG.logVisibleError(e,"Invoker Action Run caught - " + e,false);
			}
			catch (MediatorAbandonException e)
			{
				displayer.setStatus(TestEditorPlugin.getString("INVOKER_ACTION_ABANDON") +" "+ e.getMessage());
				TestEditorPlugin.DBG.error("Invoker Action Run caught - " + e);
				TestEditorPlugin.DBG.logVisibleError(e,"Invoker Action Run caught - " + e,false);
			}
			catch (MediatorDomException e)
			{
				displayer.setError(TestEditorPlugin.getString("INVOKER_ACTION_ERROR")+" " + e.getClass() + "\n"+TestEditorPlugin.getString("INVOKER_ACTION_MESSAGE")+" " + e.getMessage());
				TestEditorPlugin.DBG.error("Invoker Action Run caught - " + e);
				TestEditorPlugin.DBG.logVisibleError(e,"Invoker Action Run caught - " + e,false);
			}
			
			if (logger != null)
			{
				logger.close();
				logger = null;
				
				displayer.setLogger(logger);
			}
		}
		
	    public IMediator createMediator(String classname) throws MediatorCreationException
	    {
	        try
	        {
	            return (IMediator)Class.forName(classname).newInstance();
	        }
	        catch (Throwable t)
	        {
	            throw new MediatorCreationException("Unable to instantiate '" + classname + "' - " + t.getClass().getSimpleName() + "(" + t.getMessage() + ")");
	        }
	    }   
	    
		private void buildInvokerParameterMap() {
			invokerParameterMap = new HashMap();
			
			String configurationURI = getInvokersConfigFilePath();
			
			if (configurationURI == null || configurationURI.equals("")) {
				// do nothing
			} else {
				try {
					// create an instance of the configuration document
					DocumentHelper dh = new DocumentHelper();
					Document configDoc = dh.fetchDocumentFromXMLContainer(configurationURI, false);
					
					// identify invoker configs and get settings if any
					NodeList invokersLs = configDoc.getElementsByTagName("invokers");
					if (invokersLs.getLength() == 1) {
						NodeList settings = ((Element)invokersLs.item(0)).getElementsByTagName("setting");
						
						// create InvokerConfigurations and store in HashMap
						InvokerConfig nextInvConf;
						for (int i = 0; i < settings.getLength(); i++) {
							nextInvConf = new InvokerConfig((Element)settings.item(i));
							invokerParameterMap.put(nextInvConf.getID(), nextInvConf);
						}
					}
					
				} catch(Exception ex) {
					// warn the user
				}
			}
		}
		
		private boolean isEnabledInvoker(String invokerClassName) {
			InvokerConfig invConf = (InvokerConfig)invokerParameterMap.get(invokerClassName);
			
			if (invConf == null) {
				// if no configuration exists the default will be assumed, that is the invoker is enabled
				return true;
			} else {
				// else use the configuration
				return invConf.isEnabled();
			}
		}
		
		private boolean hasOtherConfiguration(String invokerClassName) {
			Object o = invokerParameterMap.get(invokerClassName);
			return (o != null ? true : false);
		}
		
		private String[] getInvokerParameters(String invokerClassName) {
			InvokerConfig invConf = (InvokerConfig)invokerParameterMap.get(invokerClassName);
			
			if (invConf == null) {
				return null;
			} else {
				return invConf.getEnabledParameterStringArray();
			}
		}

		public void display(Document usecase){}

		public boolean hasLock()
		{
			return domCentralLocked;
		}
    
		public void setLock(boolean input)
		{
			domCentralLocked = input;
		}

		public void freeze(){}
    
		public void unfreeze(){}
    
		public void setDomCentral(DomCentral input) throws MediatorDomException{}
	}
	
	public void abandon()
	{
		if (currentMediator != null)
		{
			mediatorAbandoned = true;
			currentMediator.abandon();
		}
		
		section.getViewer().setSelection(new StructuredSelection(testSuiteElement));
	}
	
	public void finish()
	{
		try
		{
			((TEMTestComponent)testSuiteElement).setDomElement(element);
			section.getViewer().refresh(testSuiteElement);
			section.markDirty();
			section.getViewer().setSelection(new StructuredSelection(testSuiteElement));
		}
		catch (Exception e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_OPEN_ERROR"), TestEditorPlugin.getString("INVOKER_ACTION_CANT_UPDATE_TEST")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
		}
	}
}
