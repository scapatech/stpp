package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.dnd.Clipboard;
import org.eclipse.swt.widgets.Display;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.dnd.TestSuiteElementTransfer;
import com.scapatech.utils.document.DocumentHelperException;

public class CutAction extends TestSuiteElementCollectiveAction
{
	public CutAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("GENERIC_CUT"), TestEditorPlugin.getString("GENERIC_CUT"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_CUT), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Cut Action");		
		names.clear();
		descriptions.clear();
		
		section.setWaitCursor(true);
		
		ArrayList elementsForBuffer = new ArrayList();

		TestSuiteElementTransfer transfer = TestSuiteElementTransfer.getInstance();
		
		try
		{
			for (int i=0; i<testSuiteElements.size(); i++)
			{
				boolean proceedWithCut = true;
				
				TEMElement element = (TEMElement)testSuiteElements.get(i);
				 
				/*
				if (element instanceof Macro)
				{
					proceedWithCut = !((ScapaMacroSection)section).isMacroScheduled(((Macro)element).getName());
					
					if (!proceedWithCut)
					{
						MessageDialog.openInformation(getShell(), "Cannot Remove TestCase", "The TestCase \"" + ((Macro)element).getName() + "\" is scheduled to be run automatically.\nYou must remove all scheduled jobs which reference this Testcase\nbefore it can be deleted");
					}
				}
				if (element instanceof Sequence)
				{
					proceedWithCut = !((ScapaMacroSection)section).isSequenceScheduled(((Sequence)element).getName());
					
					if (!proceedWithCut)
					{
						MessageDialog.openInformation(getShell(), "Cannot Remove Control Sequence", "The Control Sequence \"" + ((Sequence)element).getName() + "\" is scheduled to be run automatically.\nYou must remove all scheduled jobs which reference this Control Sequence\nbefore it can be deleted");
					}
				}
				*/

				if (proceedWithCut)
				{
					Element el = element.getDomElement();
					elementsForBuffer.add(el);
					
					element.getParent().removeChild(element);	
					
					try
					{
						if (element instanceof TEMGroup)
						{
							TEMGroup group = (TEMGroup) element;
							ArrayList paramGroupList = group.getParameters();
							synchronized(additionalData)
							{							
								additionalData.put(el,paramGroupList);
							}
						}
						else if (element instanceof TEMTestComponent)
						{
							names.add(((TEMTestComponent)element).getName());
							descriptions.add(((TEMTestComponent)element).getDescription()); 
							section.removeElement(((TEMTestComponent)element).getName());
						}
						else if (element instanceof TEMTestCase)
						{
							names.add(((TEMTestCase)element).getName());
							descriptions.add(((TEMTestCase)element).getDescription());
							section.removeElement(((TEMTestCase)element).getName());
						}
					}
					catch (TEMInvalidTestException e)
					{
						//MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_CANT_CUT_ELEMENT"), TestEditorPlugin.getString("CUT_ACTION_CANT_CUT")+" " + element.getTreeLabel() + "\"\n" + TestEditorPlugin.getString("GENERIC_THIS_TESTSUITE") + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
						MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_CANT_CUT_ELEMENT"), TestEditorPlugin.getString("CUT_ACTION_CANT_CUT", TestSuiteLabels.getLabel(element, false)) + "\n\n" + e.getClass().getName() + "\n" + e.getMessage());
						TestEditorPlugin.DBG.logVisibleError(e,"Could not cut element \"" + TestSuiteLabels.getLabel(element, false) + "\"\nfrom this TestSuite\n\n" + e.getClass().getName(),false);					
						TestEditorPlugin.DBG.error("Cannot Cut Element");
					}
				}
			}
			
			Element [] datas = new Element[elementsForBuffer.size()];
			for (int i=0; i<datas.length; i++) datas[i] = (Element)elementsForBuffer.get(i);
			
			Clipboard clipboard = new Clipboard(Display.getDefault());
			clipboard.setContents(new Object[]{datas}, new TestSuiteElementTransfer[]{transfer});
			clipboard.dispose();
			
			section.getViewer().refresh();
			section.markDirty();
		}
		catch (DocumentHelperException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("GENERIC_CANT_CUT_ELEMENT"), TestEditorPlugin.getString("CUT_ACTION_CANT_CUT_SELEC_ELEMTS")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			TestEditorPlugin.DBG.error("Cannot Cut Elements");			
			TestEditorPlugin.DBG.logVisibleError(e,"Cannot Cut Elements",false);
		}
		
		section.setWaitCursor(false);
	}
}
