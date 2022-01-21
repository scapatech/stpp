package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.dnd.Clipboard;
import org.eclipse.swt.widgets.Display;
import org.w3c.dom.Element;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.dnd.TestSuiteElementTransfer;
import com.scapatech.utils.document.DocumentHelperException;

public class CopyAction extends TestSuiteElementCollectiveAction
{
	public CopyAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("GENERIC_COPY"), TestEditorPlugin.getString("GENERIC_COPY"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_COPY), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Copy Action");
		names.clear();
		descriptions.clear();
		section.setWaitCursor(true);
		
		Element [] datas = new Element[testSuiteElements.size()];
				
		TestSuiteElementTransfer transfer = TestSuiteElementTransfer.getInstance();
		
		try
		{
			for (int i=0; i<testSuiteElements.size(); i++)
			{
				TEMElement element = (TEMElement)testSuiteElements.get(i);
				if (element instanceof TEMGroup)
				{
					TEMGroup group = (TEMGroup) element;
					ArrayList paramGroupList = group.getParameters();
					
					/*
					ArrayList newList = new ArrayList();
					for (int j=0; j<paramGroupList.size(); j++)
					{
						try
						{
							Parameter p = (Parameter) paramGroupList.get(j);
							String uniqueName = getUnique
							newList.add(new Parameter(group,p.getDeclare().getUniqueParameterName(p.getName())));							
							//newList.add(new Parameter(group, p.getName()));
						}
						catch (InvalidTestSuiteException e)
						{
							e.printStackTrace();
						}
					}
					additionalData.put(element.getDomElement(),newList);
					*/
					additionalData.put(element.getDomElement(),group.getParameters());
				}
				else if (element instanceof TEMTestComponent)
				{
					names.add(((TEMTestComponent)element).getName());
					descriptions.add(((TEMTestComponent)element).getDescription()); 
				}
				if (element instanceof TEMTestCase)
				{
					names.add(((TEMTestCase)element).getName());
					descriptions.add(((TEMTestCase)element).getDescription());					
				}
				datas[i] = element.getDomElement();
			}
			
			Clipboard clipboard = new Clipboard(Display.getDefault());
			clipboard.setContents(new Object[]{datas}, new TestSuiteElementTransfer[]{transfer});
			clipboard.dispose();
		}
		catch (DocumentHelperException e)
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("COPY_ACTION_CANT_COPY"), TestEditorPlugin.getString("COPY_ACTION_CANT_COPY1")+"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			TestEditorPlugin.DBG.error("Cannot Cut Element");			
			TestEditorPlugin.DBG.logVisibleError(e,"Cannot Cut Element",false);
		}
		
		section.setWaitCursor(false);
	}
}
