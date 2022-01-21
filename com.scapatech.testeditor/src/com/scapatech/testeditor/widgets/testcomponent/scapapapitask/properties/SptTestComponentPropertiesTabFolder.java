package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.properties;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.widgets.Composite;

import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTestComponent;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTest;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.properties.editors.SptTestEditorEditor;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.properties.editors.SptTestNameDescriptionEditor;
import com.scapatech.ui.widgets.PersistedTabFolder;

public 	class SptTestComponentPropertiesTabFolder extends PersistedTabFolder
{
	SptTestNameDescriptionEditor nameEditor;
	SptTestEditorEditor editorComposite;
	
	SptTest test;
	SptTestComponent modality;
	
	public SptTestComponentPropertiesTabFolder(Composite parent, SptTest test, SptTestComponent modality, String persistenceID)
	{
		super(parent, SWT.TOP, persistenceID + "_Tabber");
		
		this.test = test;
		this.modality = modality;

		CTabItem tabItem;
		
		tabItem = new CTabItem(getTabFolder(), SWT.NONE);
		tabItem.setText("Name");
		nameEditor = new SptTestNameDescriptionEditor(getTabFolder(), modality);
		tabItem.setControl(nameEditor);

		tabItem = new CTabItem(getTabFolder(), SWT.NONE);
		tabItem.setText("Pool");
		Composite usersComposite = new Composite(getTabFolder(), SWT.NONE);
		tabItem.setControl(usersComposite);
		
		tabItem = new CTabItem(getTabFolder(), SWT.NONE);
		tabItem.setText("Load");
		Composite driveComposite = new Composite(getTabFolder(), SWT.NONE);
		tabItem.setControl(driveComposite);

		tabItem = new CTabItem(getTabFolder(), SWT.NONE);
		tabItem.setText("Edit");
		editorComposite = new SptTestEditorEditor(getTabFolder(), modality);
		tabItem.setControl(editorComposite);

		tabItem = new CTabItem(getTabFolder(), SWT.NONE);
		tabItem.setText("File");
		Composite fileComposite = new Composite(getTabFolder(), SWT.NONE);
		tabItem.setControl(fileComposite);

		tabsAdded();
	}
	
	public void apply()
	{
		nameEditor.apply();
		editorComposite.apply();
	}
}
