package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration;

import java.io.File;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;

import com.scapatech.testeditor.TestEditorPlugin;

public class InvokerConfigWizardFilePage extends WizardPage implements SelectionListener
{
	InvokerConfigWizard wizard;
	
	Button useDefaultButton;
	Button useCurrentButton;
	Button useAnotherButton;
	Button createNewButton;
	
	Label 	fileLabel;
	Text 	fileText;
	Button 	fileBrowseButton;

	public InvokerConfigWizardFilePage(InvokerConfigWizard wizard)
	{
		super(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_FILE_PAGE"));
		
		this.wizard = wizard;
		
		setTitle(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_POST_PROC_SOURCE"));
		setDescription(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_POST_PROC_SOURCE_DESC"));
	}
	
	public void createControl(Composite parent) 
	{
		TestEditorPlugin.DBG.info("Creating Invoker Dialog Control - File Page");
		
		Composite pageArea = new Composite(parent, SWT.NONE);
		pageArea.setLayout(new GridLayout());
		
		useDefaultButton = new Button(pageArea, SWT.RADIO);
		useDefaultButton.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_BUTTON_USEDEFAULT"));
		useDefaultButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		useDefaultButton.addSelectionListener(this);
		
		useCurrentButton = new Button(pageArea, SWT.RADIO);
		useCurrentButton.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_BUTTON_CURR_CONFG"));
		useCurrentButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		useCurrentButton.addSelectionListener(this);
		
		useAnotherButton = new Button(pageArea, SWT.RADIO);
		useAnotherButton.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_BUTTON_IMPORT_CONFIG"));
		useAnotherButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		useAnotherButton.addSelectionListener(this);
		
		createNewButton = new Button(pageArea, SWT.RADIO);
		createNewButton.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_BUTTON_CREATE_CONFIG"));
		createNewButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		createNewButton.addSelectionListener(this);

		Composite fileComposite = new Composite(pageArea, SWT.NONE);
		fileComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		fileComposite.setLayout(new GridLayout(3,false));
		
		fileLabel = new Label(fileComposite, SWT.NONE);
		fileLabel.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_CONFIGURATION_FILE") + ":");
		
		fileText = new Text(fileComposite, SWT.BORDER);
		fileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		fileText.setEditable(false);
		
		fileBrowseButton = new Button(fileComposite, SWT.PUSH);
		fileBrowseButton.setText(TestEditorPlugin.getString("GENERIC_BUTTON_BROWSE"));
		fileBrowseButton.addSelectionListener(this);
		
		if (wizard.configurationFilePath == null || wizard.configurationFilePath.equals(""))
		{
			useDefaultButton.setSelection(true);
			
			useCurrentButton.setEnabled(false);
			
			configureWidget("", false, false);
		}
		else
		{
			useCurrentButton.setSelection(true);
			
			configureWidget(wizard.configurationFilePath, true, false);
		}

		setControl(pageArea);
	}
	
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	public void widgetSelected(SelectionEvent e)
	{
		Object source = e.getSource();
		boolean meaningfulEvent = true; // A meaningful event is when one of the radio buttons is selected (as opposed to de-selected)
		
		if (source == useDefaultButton && useDefaultButton.getSelection())
			configureWidget("", false, false);
		else if (source == useCurrentButton && useCurrentButton.getSelection())
			configureWidget(wizard.configurationFilePath, true, false);
		else if (source == useAnotherButton && useAnotherButton.getSelection())
		{
			configureWidget("", true, true);
			browse();
		}
		else if (source == createNewButton && createNewButton.getSelection())
		{
			configureWidget("", true, true);
			browse();
		}
		else if (source == fileBrowseButton)
			browse();
		else
			meaningfulEvent = false;
		
		if (meaningfulEvent)
			getWizard().getContainer().updateButtons();
	}

	void configureWidget(String path, boolean useFile, boolean enableFileSelection)
	{
		fileText.setText(path);

		fileLabel.setEnabled(useFile);
		fileText.setEnabled(enableFileSelection);
		fileBrowseButton.setEnabled(enableFileSelection);
		
		wizard.configuration = null;
	}

	public String getCurrentPath()
	{
		return fileText.getText();
	}
	
	public byte getCurrentMode()
	{
		if (createNewButton.getSelection())
			return InvokerConfigWizard.CREATE_CONFIG;
		else if (useAnotherButton.getSelection())
			return InvokerConfigWizard.SELECT_CONFIG;
		else if (useCurrentButton.getSelection())
			return InvokerConfigWizard.CURRENT_CONFIG;
		else
			return InvokerConfigWizard.DEFAULT_CONFIG;
	}
	
	public boolean canFlipToNextPage()
	{
		return getCurrentMode() == InvokerConfigWizard.DEFAULT_CONFIG || !getCurrentPath().equals("");
	}

	public IWizardPage getNextPage()
	{
		InvokerConfigWizardSettingsPage nextPage = null;
		
		try
		{
			if (wizard.configuration == null)
			{
				if (useDefaultButton.getSelection() || createNewButton.getSelection())
					wizard.setDefaultConfig();
				else
					wizard.setConfigFromFile(getCurrentPath());
			}
			
			nextPage = wizard.mainSettingsPage;
		}
		catch(Exception ex)
		{
			MessageDialog.openError(getShell(), getTitle(), "Invalid Configuration - " + ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")");
		}
		
		if (nextPage != null)
			nextPage.onEnterPage();
		
		return nextPage;
	}
	
	void browse()
	{
		FileDialog fileDialog = new FileDialog(getShell(), useAnotherButton.getSelection() ? SWT.OPEN : SWT.SAVE);
		fileDialog.setFilterExtensions(new String[]{"*.cfg"});
		
		String myFilterPath = getCurrentPath();
		
		if (myFilterPath != null && !myFilterPath.equals(""))
			myFilterPath = new File(myFilterPath).getParent();
		
		if (myFilterPath == null || myFilterPath.equals(""))
			myFilterPath = wizard.filterPath;
		
		if (myFilterPath != null)
			fileDialog.setFilterPath(myFilterPath);
	
		String selectedFile = fileDialog.open();
		if (selectedFile != null)
		{
			if (!selectedFile.endsWith(".cfg"))			// Make sure it has a ".cfg" extension
				selectedFile = selectedFile + ".cfg";
			
			if (selectedFile.equals(wizard.configurationFilePath))
			{
				// User has chosen the configuration file that is already associated with the TestComponent.
				// We'll reset the mode to 'use current config'.
				
				MessageDialog.openInformation(getShell(), getTitle(), "Selected configuration file is already associated with this Component");
				
				useCurrentButton.setSelection(true);
				useAnotherButton.setSelection(false);
				createNewButton.setSelection(false);
				
				configureWidget(selectedFile, true, false);
			}
			else
				configureWidget(selectedFile, true, true);
			
			wizard.updateFilterPathFromFile(getCurrentPath());
		}
	}
}
