/*
 * Created on 30-Jul-2003
 *
 * To change the template for this generated file go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
package com.scapatech.testeditor.widgets.taskbench.generic;

import org.eclipse.jface.action.IToolBarManager;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.widgets.taskbench.generic.search.ScapaSearchDialog;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.InvokerAction;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.mediator.EclipseDisplayer;

/**
 * @author Neil Sanderson
 *
 * To change the template for this generated type comment go to
 * Window>Preferences>Java>Code Generation>Code and Comments
 */
public interface ScapaTreeSection
{
	public void setWaitCursor(boolean waitCursor);
	
	public Shell getShell();
	
	public TreeViewer getViewer();
	
	public boolean objectHasTreeItem(Object obj);
	
	public void markDirty();
	
	public void openSearchDialog(TEMElement element) throws TEMInvalidTestException;
	
	public void closeSearchDialog();

	public ScapaSearchDialog getSearchDialog();

	public void showSearchResult(TEMSearchProperty searchProperty);
	
	public void fillContextToolBar(IToolBarManager manager);
	
	public String getContainerPath();
	
	public void renameMacros(String oldName, String newName) throws TEMInvalidTestException;
	
	public void removeElement(String name) throws TEMInvalidTestException;
	
	public EclipseDisplayer getEclipseDisplayer(InvokerAction invokerAction, boolean showDialog, String testComponentName, String [] removees);
	
	public void resetDistributionPollee();

	public void reconfigureDistributionPoller();
	
	public void setDistributionPollerReconfigured();

	public void usurpDistributionPoller();
	
	public ScapaJapiController getController();
}


