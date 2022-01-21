package com.scapatech.testeditor.widgets.taskbench.testcomponent.actions.invokerconfiguration;

import java.net.URL;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.TabFolder;
import org.eclipse.swt.widgets.TabItem;
import org.eclipse.swt.widgets.Table;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.InvokerConfigurationTable;

public class InvokerConfigWizardSettingsPage extends WizardPage implements SelectionListener
{
	InvokerConfigWizard wizard;
	
	InvokerConfigurationTable[] configTables;
	Button[] checkBoxes;
	TabFolder tabFolder;
	
	Button addButton;
	Button deleteButton;
	Button resetButton;
	Button resetAllButton;
	
	public InvokerConfigWizardSettingsPage(InvokerConfigWizard wizard)
	{
		super(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_PAGE"));
		
		setTitle(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_POST_PROCESSOR_CONFIG"));
		setDescription(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_INDIVIDUAL_POST_PROC"));
		
		this.wizard = wizard;
	}
	
	public void createControl(Composite parent)
	{
		TestEditorPlugin.DBG.info("Creating Invoker Dialog Control - Settings Page");
		
		Composite dialogArea = new Composite(parent, SWT.NONE);
		dialogArea.setLayout(new GridLayout());
					
		tabFolder = new TabFolder(dialogArea, SWT.NONE);
		tabFolder.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		Composite controlComposite = new Composite(dialogArea, SWT.NONE);
		controlComposite.setLayout(new GridLayout(4, true));
		
		addButton = new Button(controlComposite, SWT.PUSH);
		addButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		addButton.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_BUTTON_ADD"));
		addButton.addSelectionListener(this);
		
		deleteButton = new Button(controlComposite, SWT.PUSH);
		deleteButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		deleteButton.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_BUTTON_DELETE"));
		deleteButton.addSelectionListener(this);
		
		resetButton = new Button(controlComposite, SWT.PUSH);
		resetButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		resetButton.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_BUTTON_RESET"));
		resetButton.addSelectionListener(this);
		
		resetAllButton = new Button(controlComposite, SWT.PUSH);
		resetAllButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL));
		resetAllButton.setText(TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_BUTTON_DEFAULT"));
		resetAllButton.addSelectionListener(this);
		
		try
		{
			int invokerCount = wizard.defaultConfiguration.length; 
			
			TabItem[] tabItems = new TabItem[invokerCount];
			Composite[] tabPanels = new Composite[invokerCount];
			checkBoxes = new Button[invokerCount]; 
			configTables = new InvokerConfigurationTable[invokerCount];
			InvokerConfig config;
			
			for (int i=0; i<invokerCount; i++)
			{
				config = wizard.defaultConfiguration[i];
				
				tabItems[i] = new TabItem(tabFolder, SWT.NONE);
				tabItems[i].setToolTipText(config.getDescription());
				tabItems[i].setImage(ImageDescriptor.createFromURL(new URL(TestEditorPlugin.getDefault().getBundle().getEntry("/"), "applications/" + wizard.testComponent.getUsecase().getApplicationName() + "/" + config.getImageName())).createImage());
				
				tabPanels[i] = new Composite(tabFolder, SWT.NONE);
				tabPanels[i].setLayout(new GridLayout());

				tabItems[i].setControl(tabPanels[i]);
		
				checkBoxes[i] = new Button(tabPanels[i], SWT.CHECK);
				checkBoxes[i].setText(config.getDescription());
				checkBoxes[i].setSelection(config.isEnabled());
				checkBoxes[i].addSelectionListener(this);

				configTables[i] = new InvokerConfigurationTable(tabPanels[i], config);
				configTables[i].setLayoutData(new GridData(SWT.FILL,SWT.FILL,true,true));
				((GridData)configTables[i].getLayoutData()).heightHint = 200;
				((GridData)configTables[i].getLayoutData()).widthHint = 200;
				configTables[i].getViewer().getTable().addSelectionListener(this);
			}
		}
		catch(Exception ex)
		{
			MessageDialog.openError(getShell(), getTitle(), "Unexpected exception creating invoker configuration control\n\n" + ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")");
		}
		
		tabFolder.addSelectionListener(this);
		
		setControl(dialogArea);
	}
	
	public void onEnterPage()
	{
		boolean defaultConfig = wizard.chooseFilePage.getCurrentMode() == InvokerConfigWizard.DEFAULT_CONFIG;
		
		for (int i=0; i<configTables.length; i++)
		{
			checkBoxes[i].setSelection(wizard.configuration[i].isEnabled());
			checkBoxes[i].setEnabled(!defaultConfig);
			
			configTables[i].setConfiguration(wizard.configuration[i]);
			configTables[i].setEditable(!defaultConfig);
		}
		
		addButton.setEnabled(!defaultConfig);
		deleteButton.setEnabled(false);
		resetButton.setEnabled(!defaultConfig);
		resetAllButton.setEnabled(!defaultConfig);
	}
	
	public void widgetDefaultSelected(SelectionEvent e)
	{
		widgetSelected(e);
	}
	public void widgetSelected(SelectionEvent e)
	{
		try
		{
			Object source = e.getSource();
			
			if (source instanceof Button)
			{
				if (source == addButton)
					configTables[tabFolder.getSelectionIndex()].addItem(new InvokerConfigParam(true, TestEditorPlugin.getString("INVOKER_CONFIG_ACTION_NEW_ITEM")));
					
				else if (source == deleteButton)
					configTables[tabFolder.getSelectionIndex()].removeSelectedItem();
	
				else if (source == resetButton)
					reset(tabFolder.getSelectionIndex());
	
				else if (source == resetAllButton)
					for (int i=0; i<tabFolder.getItemCount(); i++) 
						reset(i);

				else // Must be one of the checkboxes
					wizard.configuration[tabFolder.getSelectionIndex()].setEnabled(((Button)source).getSelection());
			}
			else if (source instanceof Table || source instanceof TabFolder)
			{
				// do nothing - we're just listening so we can enable/disable the delete button when the user changes tab, or selects something in a table
			}
			
			deleteButton.setEnabled(wizard.chooseFilePage.getCurrentMode() != InvokerConfigWizard.DEFAULT_CONFIG && configTables[tabFolder.getSelectionIndex()].getViewer().getTable().getSelectionCount() > 0);

		}
		catch (Exception ex)
		{
			MessageDialog.openError(getShell(), getTitle(), "Unexpected Exception - " + ex.getClass().getSimpleName() + "(" + ex.getMessage() + ")");
		}
	}

	private void reset(int tabIndex)
	{
		wizard.resetConfig(tabIndex);
		
		checkBoxes[tabIndex].setSelection(wizard.configuration[tabIndex].isEnabled());
		configTables[tabIndex].refreshItems();			
	}
}

