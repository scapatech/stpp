package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearchProperty;
import com.scapatech.controller.testeditmodel.testcomponent.TEMFileBasedTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.ResourceBasedTestComponent;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.ConnectorLabels;

public class UsecaseEditor extends ElementEditor
{
	Text nameText;
	Text connectorText;
	Text descriptionText;
	Text fileText;
	
	UsecaseEditorModifyListener modifyListener;
	
    public UsecaseEditor(Composite parent, TEMTestComponent usecase, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, usecase, section);
        
		TestEditorPlugin.DBG.info("Usecase Editor constructor - assigning widgets");
			
		modifyListener = new UsecaseEditorModifyListener();

		if (usecase.isReadOnly())
			nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER | SWT.READ_ONLY);
		else
			nameText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("GENERIC_NAME_TEXT")), SWT.FULL_SELECTION | SINGLE_MULTI | SWT.BORDER);
		
		nameText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		nameText.setText(((TEMTestComponent)element).getName());
		if (!usecase.isReadOnly())
			nameText.addModifyListener(modifyListener);

		if (element instanceof ResourceBasedTestComponent || element instanceof TEMFileBasedTestComponent)
		{
			fileText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("USE_CASE_EDITOR_TASK_FILE_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
			fileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
			
			try
			{
				fileText.setText(((ResourceBasedTestComponent)element).getFilePath().toString());
			}
			catch (Throwable t)
			{
				try
				{
					fileText.setText(((TEMFileBasedTestComponent)element).getFile().getPath());
				}
				catch (Throwable tt){}
			}
		}

		connectorText = new Text(new TitlePanel(northPanel, TestEditorPlugin.getString("USE_CASE_EDITOR_CONNECTOR_TEXT")), SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
		connectorText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		//connectorText.setText(((TestComponent)element).getConnector().getDescription());
		//connectorText.setText(((TestComponent)element).getNLSConnectorDescription());
		connectorText.setText(ConnectorLabels.getConnectorDescription((TEMTestComponent)element));

		Composite composite = new Composite(centerPanel, SWT.NONE);
		composite.setLayout(new GridLayout());
		composite.setBackground(getBackground());
		
		GrabbingTitlePanel descriptionPanel = new GrabbingTitlePanel(composite, TestEditorPlugin.getString("GENERIC_DESCRIPTION"));
		descriptionPanel.setLayoutData(new GridData(GridData.FILL_BOTH));
		 
		if (usecase.isReadOnly())
			descriptionText = new Text(descriptionPanel, SWT.FULL_SELECTION | SWT.MULTI | SWT.WRAP | SWT.BORDER | SWT.READ_ONLY);
		else
			descriptionText = new Text(descriptionPanel, SWT.FULL_SELECTION | SWT.MULTI | SWT.WRAP | SWT.BORDER);

		
		descriptionText.setLayoutData(new GridData(GridData.FILL_BOTH));		
		descriptionText.setText(((TEMTestComponent)element).getDescription());

		if (!usecase.isReadOnly())
			descriptionText.addModifyListener(modifyListener);	
				
		setMinHeight(200);
		
		setContent(content);
    }
    
    
	/* 
	 *  Facility to update macro sequence and configuration details if a testsuite is renamed
	 */
	public void updateMacros(String oldName, String newName) throws TEMInvalidTestException
	{
		section.renameMacros(oldName,newName);		
	}
	
	class UsecaseEditorModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			TestEditorPlugin.DBG.info("Usecase Editor - key release detected");
			
			Object source = event.getSource();

			if (source == nameText)
			{
				String newName = nameText.getText();
				
				if (!((TEMTestComponent)element).getName().equals(newName))
				{
					try
					{
						// Check if the macros can be correctly renamed, and update them
						String oldName = ((TEMTestComponent)element).getName();
												
						((TEMTestComponent)element).setName(nameText.getText());
						
						updateMacros(oldName,newName);							
						
						titleLabel.setText(TestEditorPlugin.getString("TESTCOMPONENT_EDITOR_LABEL",newName));							
						titleLabel.pack();
						titleLabel.redraw();
					
						updateTree(element);
						markDirty();
					}
					catch (TEMInvalidTestException e)
					{
						MessageDialog.openError(getShell(), TestEditorPlugin.getString("USE_CASE_EDITOR_OPENERROR_CANNOT_RENAME"), e.getMessage());
					}
				}
			}
			else if (source == descriptionText)
			{
				((TEMTestComponent)element).setDescription(descriptionText.getText());
				markDirty();
			}
		}
	}
	
	public void showSearchResult(TEMSearchProperty searchProperty)
	{
		Text text = null;
		
		if (searchProperty.propertyName.equals("name"))
		{
			text = nameText;
		}
		else if (searchProperty.propertyName.equals("description"))
		{
			text = descriptionText;
		}

		if (text != null)
		{
			showSearchResult(searchProperty, text);
		}
	}
	
}

