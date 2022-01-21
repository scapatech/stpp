package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.dnd.Clipboard;
import org.eclipse.swt.widgets.Display;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCaseElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.dnd.TestSuiteElementTransfer;
import com.scapatech.utils.document.DocumentHelperException;

import java.util.*;


public class PasteAction extends TestSuiteElementAction
{	
	public PasteAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		//super(testSuiteElement, "Paste", "Paste", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_PASTE), section);
		super(testSuiteElement, TestEditorPlugin.getString("GENERIC_PASTE"), TestEditorPlugin.getString("GENERIC_PASTE"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_PASTE), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Paste Action");		
		section.setWaitCursor(true);

		boolean cancelled = false;
		boolean pasteAdd = false;
	
		if (testSuiteElement.getDomNodeName().equals(TEMTestComponentElement.DOM_TIMER_NAME))
		{
			try
			{
				Element elly = testSuiteElement.getDomElement();
				if (elly.getAttribute("type").equalsIgnoreCase("start"))
				{
					String name = elly.getAttribute("name");
					
					MessageDialog dg = new MessageDialog(
							getShell(),
							"Paste Into Timer",
							null,
							"Paste Target is Sub-Sequence/Timer - \"" + name + "\"\n\nPress Yes to append the clipboard contents onto the end of \"" + name + "\".\n\nPress No to insert them before it.",
							MessageDialog.QUESTION_WITH_CANCEL, 
							new String[]{
								IDialogConstants.YES_LABEL, 
								IDialogConstants.NO_LABEL, 
								IDialogConstants.CANCEL_LABEL},
							SWT.NONE
							);
					
					switch(dg.open()) 
					{
						case 0: 
							//yes
							pasteAdd = true;
							break;
						case 1:
							//no
							break;
						case 2:
							//cancel
							cancelled = true;
							break;
					}					
				}
			}
			catch (Throwable t){}
		}

		if (!cancelled)
		{
			Clipboard clipboard = new Clipboard(Display.getDefault());
			
			Element [] elements = (Element[])clipboard.getContents(TestSuiteElementTransfer.getInstance());
			
			if (elements != null)
			{
				StringBuffer invalidElementMessages = new StringBuffer();
				
				boolean pasted = false;
				int namecount = 0;
				for (int i=0; i<elements.length; i++)
				{
					try
					{
						// Have had to accomodate for pasting of testcases into a testsuite (which requires passing the name
						// and description of the items to be copied to the paste functions)
						 
						if (elements[i].getNodeName() == TEMTestComponentElement.DOM_TASK_NAME)
						{
							String name = (String)names.get(namecount);						
							String description = (String) descriptions.get(namecount);
							//name = testSuiteElement.getUniqueTestComponentName(name);
							testSuiteElement.paste_usecase(elements[i],name,description);
							
							// Also update macros accordingly
	//						((ScapaBehaviourSection)section).addUsecase(name);
							pasted = true;
							namecount++;						
						}
						else if ((elements[i].getNodeName() == TEMTestCaseElement.DOM_MACRO_NAME))
						{
							String name = (String)names.get(namecount);
							String description = (String) descriptions.get(namecount);
							
							testSuiteElement.paste(elements[i],name,description);
							pasted = true;
							namecount++;
						}
						else if (elements[i].getNodeName() == TEMTestComponentElement.DOM_GROUP_NAME)
						{
							ArrayList parameters = null;						
							synchronized(additionalData)
							{
								Set keySet = additionalData.keySet();
								Iterator keyIterator = keySet.iterator();
								while (keyIterator.hasNext())
								{
									Element key = (Element) keyIterator.next();
									if (key.toString().equals(elements[i].toString()))
									{
										parameters = (ArrayList) additionalData.get(key);
									}
								}							
							}
							
							if (parameters == null)
								testSuiteElement.paste(elements[i]);
							else
								testSuiteElement.paste(elements[i],parameters);
							
							pasted = true;
						}
						else
						{
							if (pasteAdd)
								testSuiteElement.pasteAdd(elements[i]);
							else
								testSuiteElement.paste(elements[i]);
							
							pasted = true;
						}
					}
					catch (DocumentHelperException e)
					{
						TestEditorPlugin.DBG.logVisibleError(e,"DocumentHelper Error",false);					
						invalidElementMessages.append("\n" + e.getMessage());
					}
					catch (TEMInvalidTestException e)
					{
						TestEditorPlugin.DBG.logVisibleError(e,"Invalid Test Suite Exception - Unable to Paste",false);					
						invalidElementMessages.append("\n" + e.getMessage());
					}
				}
							
				clipboard.dispose();
				
				if (pasted)
				{
					section.getViewer().refresh(testSuiteElement.getParent());
					section.getViewer().setSelection(section.getViewer().getSelection());
					section.markDirty();
				}
				
				if (invalidElementMessages.length() > 0)
				{
					if (pasted)
					{
	//					MessageDialog.openInformation(getShell(), "Not All Elements Could Be Pasted", "Not all elements in the Clipboard could be pasted.\n\n" + invalidElementMessages.toString());
						//MessageDialog.openInformation(getShell(), "Not All Elements Could Be Pasted", "Certain elements in the Clipboard could not be pasted due to element conflicts.");
						MessageDialog.openInformation(getShell(), TestEditorPlugin.getString("PASTE_ACTION_OPEN_INFO_ELMTS_NOT_PASTED"), TestEditorPlugin.getString("PASTE_ACTION_OPEN_INFO_ELMTS_NOT_PASTED1"));
					}
					else
					{
	//					MessageDialog.openError(getShell(), "No Elements Could Be Pasted", "None of the elements in the Clipboard could be pasted.\n\n" + invalidElementMessages.toString());
						//MessageDialog.openError(getShell(), "No Elements Could Be Pasted", "None of the elements in the Clipboard could be pasted due to element conflicts.");
						MessageDialog.openError(getShell(), TestEditorPlugin.getString("PASTE_ACTION_OPEN_ERROR_NO_ELMTS_PASTED"), TestEditorPlugin.getString("PASTE_ACTION_OPEN_ERROR_NO_ELMTS_PASTED1"));
					}
				}
			}
		}
		
		section.setWaitCursor(false);
	}
}
