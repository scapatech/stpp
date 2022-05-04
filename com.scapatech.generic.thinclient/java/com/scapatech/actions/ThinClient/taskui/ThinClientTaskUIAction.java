package com.scapatech.actions.ThinClient.taskui;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.actions.ThinClient.model.ThinClientTask;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.mediator.ThinClient.ThinClientTaskCreator;
import com.scapatech.mediator.ThinClient.ThinClientTaskCreatorException;
import com.scapatech.mediator.ThinClient.ThinClientTaskProcessorDialog;
import com.scapatech.preferences.ThinClient.PreferencePage;
import com.scapatech.sdom.task.TaskElementNames;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.Invoker2Action;
import com.scapatech.utils.document.DocumentHelperException;

public class ThinClientTaskUIAction extends Invoker2Action 
{
	ThinClientTask task = null;	
	
	public void run()
	{
		section.setWaitCursor(true);
		
		try
		{
			boolean legacy = TestEditorPlugin.getDefault().getPreferenceStore().getBoolean(PreferencePage.PREFS + PreferencePage.LEGACY_UI);
			
			if (legacy)
			{
				Document usecase = ((TEMTestComponent)testSuiteElement).getDomElement().getOwnerDocument();
	            
	            ThinClientTaskCreator task = new ThinClientTaskCreator();

	            task.setTestCaseName(((TEMTestComponent)testSuiteElement).getTest().getName());
	        	task.setTestComponentName(((TEMTestComponent)testSuiteElement).getName());
	        	
	        	boolean emptyUsecase = true;
	        	boolean openDialog = true;

	        	NodeList nl = usecase.getElementsByTagName(TaskElementNames.DECLARE);
				if (nl.getLength() < 1)
				{
					throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MED_EXCP_MISS_DECL"));
				}
				else if (nl.getLength() > 1)
				{
					throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MED_EXCP_MULT_DECL"));
				}
				else
				{
					Element declare = (Element) nl.item(0);
					if (declare.getChildNodes().getLength() > 0) emptyUsecase = false; 
				}

	        	nl = usecase.getElementsByTagName(TaskElementNames.EXECUTE);
				if (nl.getLength() < 1)
				{
					throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MED_EXCP_MISS_EXEC"));
				}
				else if (nl.getLength() > 1)
				{
					throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MED_EXCP_MULT_EXEC"));
				}
				else
				{
					Element execute = (Element) nl.item(0);
					if (execute.getChildNodes().getLength() > 0) emptyUsecase = false; 
				}
	            
	        	try
				{
	            	if (emptyUsecase)
	            	{
	            		while (usecase.getDocumentElement().hasChildNodes())
	            			usecase.getDocumentElement().removeChild(usecase.getDocumentElement().getFirstChild());

	            		task.createTask(usecase);

	            	}
	            	else
	        		{
	            		task.openDocument(usecase);
	        		}
				}
	            catch (ThinClientTaskCreatorException e)
				{
	            	if (MessageDialog.openConfirm(getShell(), TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MSG_DIA_CONF_OVERW"), TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MSG_DIA_THE_TEST", new String[]{((TEMTestComponent)testSuiteElement).getName(), e.getMessage()})))
	            	{
	            		while (usecase.getDocumentElement().hasChildNodes())
	            			usecase.getDocumentElement().removeChild(usecase.getDocumentElement().getFirstChild());
	            		
	            		task.createTask(usecase);
	            	}
	            	else
	            		openDialog = false;
				}

	        	if (openDialog)
	        	{
		            ThinClientTaskProcessorDialog dialog = new ThinClientTaskProcessorDialog(getShell(), task);
		            dialog.open();
		            
		    		if (dialog.getReturnCode() == Dialog.OK)
		    		{
		    			try
						{
		    				task.updateDocument(usecase);
		    				
							((TEMTestComponent)testSuiteElement).setDomElement(usecase.getDocumentElement());
							
							section.markDirty();
							section.getViewer().refresh(testSuiteElement);
		    				
						}
		                catch (DocumentHelperException e)
		    			{
		                	throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MED_EXCP_PROB_UPDATE")+"\n" + e.getMessage());
		    			}
		    		}
	        	}
			}
			else
			{
				TEMTestComponent editee = ((TEMTestComponent)testSuiteElement).duplicate();
				
				editee.getTest().setDeclareNavigationIndex((TEMTestComponent)editee, editee.getTest().getDeclareNavigationIndex((TEMTestComponent)testSuiteElement));
				
				try
				{
					task = new ThinClientTask(editee, section.getController());
					
					if (!task.recoveryConfigOk())
						MessageDialog.openWarning(getShell(), "Invalid Recovery Config", "The 'Recovery Configuration File' argument of api call 'ThinClientSetRecoveryConfig' could not be parsed correctly and separated into a valid set of name-value pairs (properties), each with its own dedicated editing control within the diallog.\n\nThe dialog can still opened, but an extra 'Recovery Config' section will be available where the 'Recovery Configuration File' value must be edited directly.");
						
				}
				catch (TEMInvalidTestException e)
				{
					if (MessageDialog.openConfirm(getShell(), "Invalid ThinClient TestComponent Structure", "The existing TestComponent structure cannot be interpreted by the ThinClient Dialog.\n\nProblem: " + e.getMessage() + "\n\nNote: If you choose to continue a new ThinClient TestComponent will be created and presented for editing in the dialog. Your original TestComponent will be overwritten only if/when you press OK on that dialog.\n\nPress OK to continue."))
					{
						editee.clear();
						task = new ThinClientTask(editee, section.getController());
					}
				}
					
				if (task != null)
				{
					ThinClientTaskUIDialog dialog = new ThinClientTaskUIDialog(getShell(), getText() + " - '" + ((TEMTestComponent)testSuiteElement).getName() + "'", task, null);
					dialog.open();
					
					if (dialog.getReturnCode() == ThinClientTaskUIDialog.OK)
					{
						((TEMTestComponent)testSuiteElement).setDomElement(task.getTC().getDomElement());
						
						editee.getTest().setDeclareNavigationIndex((TEMTestComponent)testSuiteElement, task.getTC().getTest().getDeclareNavigationIndex(task.getTC()));
						editee.getTest().removeDeclareNavigationIndex(task.getTC());
						
						section.markDirty();
						section.getViewer().refresh(testSuiteElement);
					}
					
					editee.getTest().removeDeclareNavigationIndex(editee);
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
			MessageDialog.openError(getShell(), "ThinClient Task UI Error", e.getClass().getName() + "\n" + e.getMessage());
		}
		
		section.setWaitCursor(false);
	}
}