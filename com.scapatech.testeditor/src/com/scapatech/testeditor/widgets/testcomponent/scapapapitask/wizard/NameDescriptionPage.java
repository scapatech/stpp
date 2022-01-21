package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard;

import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.properties.editors.SptTestNameDescriptionEditor;

public class NameDescriptionPage extends WizardPage
{
	SptTestNameDescriptionEditor editor;
	
	protected NameDescriptionPage(String pageName)
	{
		super(pageName);
	}

	public void createControl(Composite parent) 
	{
		editor = new SptTestNameDescriptionEditor(parent, null);
		setControl(editor);
	}
	
	public String getTaskName()
	{
		return editor.getEditName();
	}
	
	public String getTaskDescription()
	{
		return editor.getEditDescription();
	}
}
