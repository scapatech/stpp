package com.scapatech.preferences.ThinClient;

import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPreferencePage;

import com.scapatech.testeditor.TestEditorPlugin;

public class PreferencePage extends org.eclipse.jface.preference.PreferencePage	implements IWorkbenchPreferencePage 
{
	public static final String PREFS = "THINCLIENT_PREFERENCES__";
	public static final String LEGACY_UI = "legacyUI";
	
	Button legacyUICheckBox;

	public PreferencePage() 
	{
		super();
	}

	public PreferencePage(String title) 
	{
		super(title);
	}

	public PreferencePage(String title, ImageDescriptor image) 
	{
		super(title, image);
	}

	protected Control createContents(Composite parent)
	{
		Composite spacer = new Composite(parent, SWT.NONE);
		spacer.setLayout(new GridLayout());
		
		legacyUICheckBox = new Button(spacer, SWT.CHECK);
		legacyUICheckBox.setText("Use legacy \"Script Configuration\" dialog");
		
		legacyUICheckBox.setSelection(TestEditorPlugin.getDefault().getPreferenceStore().getBoolean(PREFS+LEGACY_UI));
		
		return spacer;
	}

	public void init(IWorkbench workbench) {
		setPreferenceStore(TestEditorPlugin.getDefault().getPreferenceStore());
	}
	
	protected void performDefaults() 
	{
		legacyUICheckBox.setSelection(TestEditorPlugin.getDefault().getPreferenceStore().getDefaultBoolean(PREFS+LEGACY_UI));
	}			
	
	
	public boolean performOk()
	{
		TestEditorPlugin.getDefault().getPreferenceStore().setValue(PREFS+LEGACY_UI, legacyUICheckBox.getSelection());

		/*
		try {
			EmailActionProvider provider = new EmailActionProvider();
			provider.toPreferenceStore(EditorPlugin.getDefault().getPreferenceStore(),control.writeToClonedAction());
			setErrorMessage(null);
		} catch (InvalidDataException e) {
			setErrorMessage(e.getMessage());
			EditorPlugin.DBG.error("Error storing email action preferences",e);
			return false;
		}
		*/

		return super.performOk();
	}
}
