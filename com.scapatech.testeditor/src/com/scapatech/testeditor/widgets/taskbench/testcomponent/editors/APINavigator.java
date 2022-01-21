package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.ISelectionProvider;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.swt.SWT;
import org.eclipse.swt.browser.Browser;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.events.ControlEvent;
import org.eclipse.swt.events.ControlListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentElement;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.Category;

public class APINavigator extends Composite implements ISelectionChangedListener, IDialogSettingsProvider, ControlListener
{
	static final String WEIGHT = "weight";
	static final String SHOW_DETAILS = "show_details";
	static final String SHOW_C = "show_C";
	
	Application application;
	SashForm sash;
	APITree apiTree;
	Text text;
	Browser browser;
	
	ScapaDialogSettings settings;
	int weight = 40;
	boolean showDetails = false;
	boolean showC = false;
	
	String result = null;
	
	public APINavigator(Composite parent, TEMTestComponentElement selected) throws TEMInvalidTestException
	{
		super(parent, SWT.NONE);
		
		this.application = selected.getConnector();

		TEMApiCall selectedApi = null;
		
		if (selected instanceof TEMApiCall)
			selectedApi = (TEMApiCall)selected;
		
		getSettings().open();
		
		setLayout(new GridLayout());
		((GridLayout)getLayout()).marginHeight = 0;
		((GridLayout)getLayout()).marginWidth = 0;
		
        sash = new SashForm(this, SWT.VERTICAL);
        sash.setLayoutData(new GridData(GridData.FILL_BOTH));
        sash.setBackground(parent.getBackground());
        
        apiTree = new APITree(sash, application, selectedApi, showC);
        apiTree.setLayoutData(new GridData(GridData.FILL_BOTH));
        ((GridData)apiTree.getLayoutData()).widthHint = 200;
        ((GridData)apiTree.getLayoutData()).heightHint = 200;
        
        apiTree.getTreeViewer().setInput(application.getRootCategory());
        
       	setShowDetails(showDetails);
		
		apiTree.getSelectionProvider().addSelectionChangedListener(this);
		
		setResult();
	}
	
	public ISelectionProvider getSelectionProvider()
	{
		return apiTree.getSelectionProvider();
	}
	
	void createBrowser(Composite parent)
	{
        browser = new Browser(sash, SWT.BORDER);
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
		
		if (apiTree.getSelectedObject() != null)
			apiTree.getTreeViewer().reveal(apiTree.getSelectedObject());		
		
		getSettings().save();
	}
	
	public boolean getShowDetails()
	{
		return showDetails;
	}
	
	public void setShowC(boolean sc)
	{
		showC = sc;
		
		apiTree.showC(showC);
		
		updateBrowser();
		
		getSettings().save();
	}

	public boolean getShowC()
	{
		return showC;
	}

	void setResult()
	{
		try
		{
			result = (String)apiTree.getSelectedObject();
		}
		catch (Exception e)
		{
			result = null;
		}
	}
	
	public String getResult()
	{
		return result;
	}
	
	public void selectionChanged(SelectionChangedEvent evt)
	{
		setResult();
		
		updateBrowser();
	}
	
	void updateBrowser()
	{
		if (browser != null)
		{
			Object selection = apiTree.getSelectedObject();
			
			if (selection instanceof String)
				browser.setText(application.getProcedureHtml((String)selection, showC, true));
			else if (selection instanceof Category)
				browser.setText(((Category)selection).getHtml());
			else
				browser.setText("" + System.currentTimeMillis());
		}
	}
	
	protected ScapaDialogSettings getSettings()
	{
		if (settings == null)
			settings = new ScapaDialogSettings(this, application.getApplicationName());
		
		return settings;
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		weight = ScapaDialogSettings.getInt(settings, WEIGHT, weight);
		showDetails = ScapaDialogSettings.getBoolean(settings, SHOW_DETAILS, showDetails);
		showC = ScapaDialogSettings.getBoolean(settings, SHOW_C, showC);
	}

	public void getDialogSettings(IDialogSettings settings)
	{
		settings.put(WEIGHT, weight);
		settings.put(SHOW_DETAILS, showDetails);
		settings.put(SHOW_C, showC);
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
	
	public void saveSelection()
	{
		apiTree.getSettings().save();
	}
}
