package com.scapatech.mediator.ThinClient;

import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.widgets.Display;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.controller.mediator.MediatorAbandonException;
import com.scapatech.controller.mediator.MediatorAdapter;
import com.scapatech.controller.mediator.MediatorDomException;
import com.scapatech.sdom.task.TaskElementNames;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.ShellDisplayer;
import com.scapatech.utils.document.DocumentHelperException;

public class ThinClientTaskProcessor extends MediatorAdapter
{
    private Document usecase = null;
    
    // Can't throw exceptions from run() method of Runnable so 
    // we have to catch it inside the run() method and store it 
    // in this buffer 'exception', so we can then throw it from the
    // execute() method of this MediatorInvoker
    MediatorDomException exception;
	
    public void	execute() throws MediatorDomException, MediatorAbandonException
    {
		Display.getDefault().syncExec(new DialogDisplayerThread());
		
		if (exception != null) throw exception;
    }
    
    class DialogDisplayerThread implements Runnable
	{
    	public void run()
    	{
    		try
			{
    			runCatch();
			}
    		catch (MediatorDomException e)
			{
    			exception = e;
			}
    	}
    	
    	void runCatch() throws MediatorDomException
    	{
    		domCentral.addDomManipulator(ThinClientTaskProcessor.this);
            domCentral.requestLock(ThinClientTaskProcessor.this);
                   
            usecase = domCentral.getUsecase(ThinClientTaskProcessor.this);
            
            ThinClientTaskCreator task = new ThinClientTaskCreator();

            task.setTestCaseName(domCentral.getTestCaseName());
        	task.setTestComponentName(domCentral.getTestComponentName());
        	
        	
        	boolean emptyUsecase = true;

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
            	//if (MessageDialog.openConfirm(displayer.getDialogShell(), "Confirm Overwrite", "The TestComponent '" + domCentral.getTestComponentName() + " does not conform to the ThinClient template.\n\nReason : " + e.getMessage() + "\n\nIf you proceed, the TestComponent will be overwritten from the ThinClient template.\n\nPress OK to proceed."))
            	if (MessageDialog.openConfirm(getDisplayer().getDialogShell(), TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MSG_DIA_CONF_OVERW"), TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MSG_DIA_THE_TEST", new String[]{domCentral.getTestComponentName(), e.getMessage()})))
            	{
            		while (usecase.getDocumentElement().hasChildNodes())
            			usecase.getDocumentElement().removeChild(usecase.getDocumentElement().getFirstChild());
            		
            		//usecase.replaceChild(usecase.getDocumentElement(), usecase.createElement();
            		task.createTask(usecase);
            	}
            	else
            	{
	    			domCentral.releaseLockWithoutUpdate(ThinClientTaskProcessor.this);
	    			domCentral.removeDomManipulator(ThinClientTaskProcessor.this);
	
	            	throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MED_EXCP_PROB_OPEN")+"\n" + e.getMessage());
            	}
			}

            ThinClientTaskProcessorDialog dialog = new ThinClientTaskProcessorDialog(getDisplayer().getDialogShell(), task);
            dialog.open();
            
    		if (dialog.getReturnCode() == Dialog.OK)
    		{
    			try
				{
    				task.updateDocument(usecase);

    				domCentral.setChanged(true);
	    			domCentral.releaseLockWithUpdate(ThinClientTaskProcessor.this);
	    			domCentral.removeDomManipulator(ThinClientTaskProcessor.this);
				}
                catch (DocumentHelperException e)
    			{
	    			domCentral.releaseLockWithoutUpdate(ThinClientTaskProcessor.this);
	    			domCentral.removeDomManipulator(ThinClientTaskProcessor.this);

                	throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MED_EXCP_PROB_UPDATE")+"\n" + e.getMessage());
    			}
    		}
    		else
    		{
    			domCentral.releaseLockWithoutUpdate(ThinClientTaskProcessor.this);
    			domCentral.removeDomManipulator(ThinClientTaskProcessor.this);

    			throw new MediatorDomException(TestEditorPlugin.getString("THIN_CLI_TASK_PROC_MED_EXCP_CONFIG_CANCEL"));
    		}
    	}
	}
    
	ShellDisplayer getDisplayer()
	{
		return (ShellDisplayer)displayer;
	}
}
