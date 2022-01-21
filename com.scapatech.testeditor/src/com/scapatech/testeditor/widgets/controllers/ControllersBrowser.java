package com.scapatech.testeditor.widgets.controllers;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.ControlListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.testeditor.widgets.controllers.model.CtmControllers;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;

public class ControllersBrowser extends Composite implements ISelectionChangedListener, IDialogSettingsProvider, ControlListener
{
	static final String WEIGHT = "weight";
	static final String SHOW_DETAILS = "show_details";
	
	SashForm sash;
	ControllersTree controllerTasksTree;
	ConsoleWidget browser;
	
	ScapaDialogSettings settings;
	int weight = 40;
	boolean showDetails = true;
	
	CtmElement result = null;
	
	ControllersBrowser(Composite parent)
	{
		super(parent, SWT.NONE);
		
		getSettings().open();
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;
		
        sash = new SashForm(this, SWT.HORIZONTAL);
        sash.setLayoutData(new GridData(GridData.FILL_BOTH));
        //((GridData)sash.getLayoutData()).widthHint = 1000;
        //((GridData)sash.getLayoutData()).heightHint = 100;
        
        sash.setBackground(parent.getBackground());
        
        controllerTasksTree = new ControllersTree(sash, null, null);
	}

	public ControllersBrowser(Composite parent, CtmControllers controllers, CtmElement root, String uniqueTreeSettingsId)
	{
		this(parent);
		
        controllerTasksTree.setUIElement(controllers, root, uniqueTreeSettingsId);
        
        setShowDetails(showDetails);
		
		controllerTasksTree.getTreeViewer().addSelectionChangedListener(this);
	}
	
	public ISelectionProvider getSelectionProvider()
	{
		return controllerTasksTree.getTreeViewer();
	}
	
	void createBrowser(Composite parent)
	{
		browser = new ConsoleWidget(parent);
        browser.setBackground(getBackground());

        browser.setLayoutData(new GridData(GridData.FILL_BOTH));
        
        updateBrowser();
        
        browser.addControlListener(this);
	}
	
	public void setShowDetails(boolean sd)
	{
		showDetails = sd;
		
		if(showDetails)
		{
			if (browser == null)
			{
				createBrowser(sash);

	    		if (weight > 100)
	    			weight = 40;
	    		
	            sash.setWeights(new int[]{100-weight, weight});
			}
		}
		else
		{
			if (browser != null)
			{
				browser.dispose();
				browser = null;
			}
		}
		
		sash.layout(true);
		
		if (controllerTasksTree.getSelectedObject() != null)
			controllerTasksTree.getTreeViewer().reveal(controllerTasksTree.getSelectedObject());		
		
		getSettings().save();
	}
	
	public boolean getShowDetails()
	{
		return showDetails;
	}
	
	public CtmElement getSelected()
	{
		return (CtmElement)controllerTasksTree.getSelectedObject();
	}
	
	public void selectionChanged(SelectionChangedEvent evt)
	{
		updateBrowser();
	}
	
	void updateBrowser()
	{
		if (browser != null)
			browser.selectionChanged(null, controllerTasksTree.getTreeViewer().getSelection());
	}
	
	public ScapaDialogSettings getSettings()
	{
		return settings == null ? (settings = new ScapaDialogSettings(this, null)) : settings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		weight = ScapaDialogSettings.getInt(settings, WEIGHT, weight);
		showDetails = ScapaDialogSettings.getBoolean(settings, SHOW_DETAILS, showDetails);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(WEIGHT, weight);
		settings.put(SHOW_DETAILS, showDetails);
	}

	public void controlMoved(ControlEvent arg0) {}

	public void controlResized(ControlEvent arg0)
	{
		int [] w = sash.getWeights();
		int total = 0;
		
		for (int i=0; i<w.length; i++)
			total += w[i];
		
		weight = (int)(((float)w[1]/total) * 100);
		
		getSettings().save();
	}
}
