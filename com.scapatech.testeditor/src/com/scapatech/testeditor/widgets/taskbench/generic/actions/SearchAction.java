package com.scapatech.testeditor.widgets.taskbench.generic.actions;

import org.eclipse.jface.dialogs.MessageDialog;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.search.ScapaSearchDialog;

public class SearchAction extends TestSuiteElementAction
{
	public SearchAction(TEMElement testSuiteElement, ScapaTreeSection section)
	{
		//super(testSuiteElement, "Search", "Search", TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SEARCH), section);
		super(testSuiteElement, TestEditorPlugin.getString("GENERIC_SEARCH"), TestEditorPlugin.getString("GENERIC_SEARCH"), TestEditorImageManager.INSTANCE.getImageDescriptor(TestEditorImageManager.IMG_SEARCH), section);
	}
			
	public void run()
	{
		try
		{
			section.openSearchDialog(testSuiteElement);

			section.getSearchDialog().open();
			
			//TEMSearchProperty selectionOnClose = section.getSearchDialog().getSelectionOnClose(); 
			
			section.closeSearchDialog();
			
			//section.showSearchResult(selectionOnClose);
			
			/*
			ScapaSearchDialog dialog = new ScapaSearchDialog(getShell(), section, testSuiteElement);
			dialog.open();
			section.setSearchDialogVisible(false);
			
			section.showSearchResult(dialog.getSelectionOnClose());
			*/
		}
		catch (TEMInvalidTestException e)
		{
			//MessageDialog.openError(getShell(), "Error Opening Search Dialog", "Could not open Scapa Search Dialog\n\n" + e.getMessage());
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("SEARCH_ACTION_OPEN_ERROR_SEARCH"),TestEditorPlugin.getString("SEARCH_ACTION_OPEN_ERROR_SEARCH1")+"\n\n" + e.getMessage());
			
		}
	}
}
