package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.properties.editors;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.widgets.testcomponent.scapapapitask.model.SptTestComponent;
import com.scapatech.testeditor.widgets.testcomponent.toggle.TestComponentMultiWidget;

public class SptTestEditorEditor extends Composite
{
	Button [] buttons;
	
	Text descriptionText;
	
	int [] validEditorIDs;
	
	SptTestComponent modality;
	
	public SptTestEditorEditor(Composite parent, SptTestComponent modality)
	{
		super(parent, SWT.NONE);
		
		this.modality = modality;

		setLayout(new GridLayout(2, false));
		
		Composite buttonsComposite = new Composite(this, SWT.NONE);
		buttonsComposite.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
		buttonsComposite.setLayout(new GridLayout());
		
		EditorEditorSelectionListener selectionListener = new EditorEditorSelectionListener();
		
		try
		{
			TEMTestComponent tc = modality.getTestComponent();
			validEditorIDs = TestComponentMultiWidget.getValidEditorIDs(tc, 0);
		}
		catch (Exception e)
		{
			validEditorIDs = TestComponentMultiWidget.getValidEditorIDs(null, 0);
		}
		
		int currentEditorButtonIndex = 0;
		
		buttons = new Button[validEditorIDs.length];
		
		for (int i=0; i<buttons.length; i++)
		{
			buttons[i] = new Button(buttonsComposite, SWT.RADIO);
			buttons[i].setText(TestComponentMultiWidget.editorNames[validEditorIDs[i]]);
			buttons[i].addSelectionListener(selectionListener);
			
			if (modality.getEditor() == validEditorIDs[i])
				currentEditorButtonIndex = i;
		}
		
		descriptionText = new Text(this, SWT.MULTI | SWT.WRAP);
		descriptionText.setLayoutData(new GridData(GridData.FILL_BOTH));
		descriptionText.setEditable(false);
		
		buttons[currentEditorButtonIndex].setSelection(true);
	}
	
	class EditorEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			boolean found = false;
			for (int i=0; i<buttons.length && !found; i++)
				if ((found = (buttons[i] == e.getSource())) == true)
					descriptionText.setText(TestComponentMultiWidget.editorDescriptions[validEditorIDs[i]]);
		}
	}
	
	protected int getSelectedIndex()
	{
		for (int i=0; i<buttons.length; i++)
			if (buttons[i].getSelection())
				return i;
		
		return 0;
	}
	
	public void apply()
	{
		modality.setEditor(validEditorIDs[getSelectedIndex()]);
	}
}
