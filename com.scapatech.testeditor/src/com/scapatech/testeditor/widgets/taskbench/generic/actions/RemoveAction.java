package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import java.util.Iterator;

import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.viewers.StructuredSelection;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcase.TEMTestCase;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMPairedMarker;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.TestSuiteLabels;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;

public class RemoveAction extends TestSuiteElementCollectiveAction
{
	public RemoveAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		super(testSuiteElement, TestEditorPlugin.getString("REMOVE_ACTION_REMOVE"), TestEditorPlugin.getString("REMOVE_ACTION_REMOVE_SELEC_ELMNT"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_REMOVE), section);
	}
			
	public void run()
	{
		TestEditorPlugin.DBG.info("(Action Running) Remove Action");		
		section.setWaitCursor(true);
		
		Iterator iterator = testSuiteElements.iterator();
		
		boolean taskFilesRemoved = false;
		
		TEMElement remaining = null;
		
		while (iterator.hasNext())
		{
			TEMElement next = (TEMElement)iterator.next();
			
			try
			{
				if (next instanceof TEMPairedMarker)
				{
					TEMPairedMarker element2 = ((TEMExecuteSection)(((TEMPairedMarker)next).getParent())).getPair((TEMPairedMarker) next);
					if (element2 != null)
						element2.getParent().removeChild(element2);
				}
				else if (next instanceof TEMTestComponent)
				{
					section.removeElement(((TEMTestComponent)next).getName());
					taskFilesRemoved = true;
				}
				else if (next instanceof TEMTestCase)
				{
					section.removeElement(((TEMTestCase)next).getName());	
				}

				if (!iterator.hasNext())
					remaining = next.getParent().getPostDeletionSelected(next);
				
				next.getParent().removeChild(next);
			}
			catch (TEMInvalidTestException e)
			{
				TestEditorPlugin.DBG.logVisibleError(e,"Cannot Remove Element",false);
				MessageDialog.openError(getShell(), TestEditorPlugin.getString("REMOVE_ACTION_CANT_REMV_ELEMENT"), TestEditorPlugin.getString("REMOVE_ACTION_CANT_REMV_ELEMENT1", TestSuiteLabels.getLabel(next, false)) +"\n\n" + e.getClass().getName() + "\n" + e.getMessage());
			}
		}

		// Refresh the workspace if any TestComponents have been removed
		if (taskFilesRemoved)
		{
			try
			{
				ResourcesPlugin.getWorkspace().getRoot().refreshLocal(IResource.DEPTH_INFINITE, null);
			}
			catch (CoreException e){}
		}
		
		if (remaining != null) section.getViewer().setSelection(new StructuredSelection(remaining));
		section.getViewer().refresh();
		section.markDirty();
		
		section.setWaitCursor(false);
	}
}