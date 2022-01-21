package com.scapatech.testeditor.widgets.testcomponent.toggle;

import org.eclipse.jface.dialogs.IDialogSettings;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.dirtiable.IEdit;
import com.scapatech.testeditor.models.dirtiable.IEditProvider;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.widgets.controllers.IUpdateable;
import com.scapatech.testeditor.widgets.controllers.model.element.ITestComponentWrapper;
import com.scapatech.ui.widgets.dialogsettings.IDialogSettingsProvider;
import com.scapatech.ui.widgets.dialogsettings.ScapaDialogSettings;
import com.scapatech.utils.document.DocumentHelperException;

public class TestComponentToggleWidget extends Composite implements SelectionListener, TestComponentCreationListener, IDialogSettingsProvider, IEditProvider, IUpdateable
{
	Composite mainComposite;
	Composite controlComposite;
	TestComponentMultiWidget multiWidget;
	Button [] buttons = new Button[0]; 
	
	ScapaDialogSettings settings;
		
	public TestComponentToggleWidget(Composite parent, IEditorFrame editor)
	{
		this(parent, editor, null);
	}
	
	public TestComponentToggleWidget(Composite parent, IEditorFrame editor, String title)
	{
		super(parent, SWT.NONE);
		
		setLayout(new FillLayout());
		
		if (title != null)
		{
			mainComposite = new Group(this, SWT.NONE);
			if (title.length() > 0)
				((Group)mainComposite).setText(title);
		}
		else
			mainComposite = new Composite(this, SWT.NONE);
		
		
		mainComposite.setLayout(new GridLayout(2, false));
		((GridLayout)mainComposite.getLayout()).horizontalSpacing = 0;
		((GridLayout)mainComposite.getLayout()).marginWidth = 0;
		((GridLayout)mainComposite.getLayout()).marginHeight = 0;
		
		multiWidget = new TestComponentMultiWidget(mainComposite, editor);
		multiWidget.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		multiWidget.setEditor(TestComponentMultiWidget.BASE_EDITOR);
		
		controlComposite = new Composite(mainComposite, SWT.NONE);
		controlComposite.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
		controlComposite.setLayout(new GridLayout());
		((GridLayout)controlComposite.getLayout()).marginWidth = 3;
		((GridLayout)controlComposite.getLayout()).marginHeight = 3;
		
		updateViewControls(false);
	}
	
	public void setCreationName(String name)
	{
		multiWidget.setCreationName(name);
	}
	
	public void allowCreation()
	{
		multiWidget.setTestComponentCreationListener(this);
	}
	
	public void setUnparseableTaskText(String txt)
	{
		multiWidget.setUnparseableTaskText(txt);
	}
	
	public void setTestComponent(TEMTestComponent tc, String uniqueSettingsId)
	{
		multiWidget.setTestComponent(tc, uniqueSettingsId, null);
		
		updateViewControls(true);
	}
	
	public void setCtmTask(ScapaJapiController cntrlr, ITestComponentWrapper ctmTask) throws DocumentHelperException, TEMInvalidTestException, ScapaJapiException
	{
		multiWidget.setCtmTask(cntrlr, ctmTask);
		
		updateViewControls(true);
	}

	public void setBestEditor()
	{
		multiWidget.setBestEditor(null);
		
		for (int i=0; i<buttons.length; i++)
			buttons[i].setSelection(((Integer)buttons[i].getData()).intValue() == multiWidget.getEditor());
	}
	
	public void setEditor(int editorID)
	{
		int buttonIndex = -1;
		
		for (int i=0; i<buttons.length; i++)
			if(((Integer)buttons[i].getData()).intValue() == editorID)
			{
				buttonIndex = i;
				buttons[i].setSelection(true);
			}
			else
				buttons[i].setSelection(false);
		
		if (buttonIndex >= 0)
			buttonPressed(buttons[buttonIndex]);
	}
	
	public TEMTestComponent getTestComponent()
	{
		return multiWidget.testComponent;
	}
	
	public void save()
	{
		multiWidget.save();
	}
	
	public void saveSettings()
	{
		multiWidget.getSettings().save();
	}
	
	private void updateViewControls(boolean editorUpdated)
	{
		int currentEditorID = multiWidget.getEditor();
		
		for (int i=0; i<buttons.length; i++)
		{
			if (buttons[i] != null)
			{
				if (!buttons[i].isDisposed())
					buttons[i].dispose();
				buttons[i] = null;
			}
		}

		int [] editorIDs = TestComponentMultiWidget.getValidEditorIDs(getTestComponent(), multiWidget.getEditorHint());
		
		if (editorIDs.length > 0)
		{
			if (editorIDs.length > 1)
			{
				buttons = new Button[editorIDs.length];
				
				GridData buttonGD = new GridData();
				//buttonGD.widthHint = 15;
				//buttonGD.heightHint = 15;
				
				int newEditorButtonIndex = -1;
				
				for (int i=0; i<editorIDs.length; i++)
				{
					buttons[i] = new Button(controlComposite, SWT.TOGGLE);
					buttons[i].setLayoutData(buttonGD);
					buttons[i].setData(new Integer(editorIDs[i]));
					buttons[i].setToolTipText(TestComponentMultiWidget.editorNames[editorIDs[i]]);
					buttons[i].setImage(TestEditorImageManager.INSTANCE.getImage(TestComponentMultiWidget.editorImageNames[editorIDs[i]]));
					
					//System.out.println("Button[" + i + "] - '" +  
					
					if (editorIDs[i] == currentEditorID)
						newEditorButtonIndex = i;
				}
				
				if (getTestComponent() == null)
				{
					for (int i=0; i<buttons.length; i++)
						buttons[i].setEnabled(false);
				}
				else
				{
					boolean myEditorUpdated = editorUpdated;
					
					if (newEditorButtonIndex < 0)
					{
						multiWidget.setBestEditor(editorIDs);

						currentEditorID = multiWidget.getEditor();
						
						for (int i=0; i<buttons.length; i++)
						{
							if (((Integer)buttons[i].getData()).intValue() == currentEditorID)
							{
								newEditorButtonIndex = i;
								myEditorUpdated = true;	// UI has been updated by call to setBestEditor().
							}
						}
						
						if (newEditorButtonIndex < 0) // This should really never happen
							newEditorButtonIndex = 0;	
					}
					
					buttons[newEditorButtonIndex].setSelection(true);
					
					for (int i=0; i<buttons.length; i++)
						buttons[i].addSelectionListener(this);
					
					if (!myEditorUpdated)
						buttonPressed(buttons[newEditorButtonIndex]);
				}
			}
			else
			{
				multiWidget.setEditor(editorIDs[0]);
				multiWidget.layout(true);
			}
		}
		
		controlComposite.layout(true);
		mainComposite.layout(true);
	}
	
	public void widgetDefaultSelected(SelectionEvent arg0)
	{
		widgetSelected(arg0);
	}

	public void widgetSelected(SelectionEvent arg0)
	{
		try
		{
			buttonPressed((Button)arg0.getSource());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	private void buttonPressed(Button src)
	{
		if (src.getSelection())
		{
			if (src.getData() instanceof Integer)
			{
				multiWidget.setEditor(((Integer)src.getData()).intValue());
				
				for (int i=0; i<buttons.length; i++)
					buttons[i].setSelection(buttons[i] == src);
			}
		}
		
		multiWidget.layout(true);
		
		saveSettings();
	}

	public void testComponentCreated() 
	{
		updateViewControls(false);
	}

	public void putDialogSettings(IDialogSettings settings)
	{
		if (settings != null)
			multiWidget.putDialogSettings(settings);
	}

	public void getDialogSettings(IDialogSettings settings) 
	{
		if (settings != null)
			multiWidget.getDialogSettings(settings);
	}

	public IEdit getIEditor() 
	{
		return multiWidget.getIEditor();
	}

	public void iUIUpdate()
	{
		multiWidget.iUIUpdate();
	}
	
	public void dispose()
	{
		multiWidget.dispose();
		super.dispose();
	}
}
