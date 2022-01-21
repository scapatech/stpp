package com.scapatech.testeditor.widgets.testcomponent.scapapapitask.wizard;

import org.eclipse.jface.wizard.IWizardPage;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

public class TypeSelectionPage extends WizardPage
{
	public static final int TASK_NEW_EMPTY = 0;
	public static final int TASK_FILE_NEW = 1;
	public static final int TASK_FILE_OPEN = 2;
	public static final int TASK_FILE_IMPORT = 3;
	public static final int TASK_TEMPLATE = 4;
	public static final int TASK_CAPTURE = 5;
	public static final int TASK_TOOL = 6;
	
	Button [] buttons = new Button[7];

	String [] labels = new String[]{"New Emtpy",
									"File Reference (New)",
									"File Reference (Existing)",
									"File Import",
									"Scapa Template",
									"Scapa Capture Tool",
									"Scapa Graphical UI Tool"};
	
	String [] pageIDs = new String[]{	NewTestComponentWizard.CONNECTOR_SELECTION_PAGE,
										NewTestComponentWizard.NEW_TASK_FILE_PAGE,
										NewTestComponentWizard.OPEN_TASK_FILE_PAGE,
										NewTestComponentWizard.IMPORT_TASK_FILE_PAGE,
										NewTestComponentWizard.TEMPLATE_SELECTION_PAGE,
										NewTestComponentWizard.CAPTURE_PAGE,
										NewTestComponentWizard.GUI_SELECTION_PAGE};
	
	String [] descriptions = new String[]{	"A Scapa SUT connector must be selected and then a new empty TestComponenet (based on that SUT connector) will be created and added, embedded within the test.",
											"A Scapa SUT connector must be selected and then a new empty Scapa .task file (based on that SUT connector) will be created in the local file system.\nThe test will retain only a reference to that file.\nAny external modifications to the file will be reflected in this test's behaviour next time it is run.",
											"An existing Scapa .task file in the local file system must be selected, and the test will then retain only a reference to that file.\nAny external modifications to that .task file will be reflected in this test's behaviour next time it is run.",
											"An existing Scapa .task file in the local file system will be selected, imported and embedded into this test behaviour. No reference to the original file is retained.",
											"A Scapa TestComponent Template must be selected. The test will retain a reference to that template along with an embedded repository of the template's custom configuration data.",
											"A Scapa Capture Tool must be selected and operated, after which the newly captured behaviour will be retained as a TestComponent, embedded within the test.",
											"A Scapa Graphical Tool must be selected."};
	
	Text descriptionText;
	
	protected TypeSelectionPage(String pageName)
	{
		super(pageName);
	}

	public void createControl(Composite parent)
	{
		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayout(new GridLayout(2, false));

		//composite.setBackground(new Color(getShell().getDisplay(), new RGB(182, 217, 173)));
		
		Composite buttonsComposite = new Composite(composite, SWT.NONE);
		buttonsComposite.setLayoutData(new GridData(GridData.VERTICAL_ALIGN_BEGINNING));
		buttonsComposite.setLayout(new GridLayout());
		
		TypeSelectionPageSelectionListener selectionListener = new TypeSelectionPageSelectionListener();
		
		for (int i=0; i<buttons.length; i++)
		{
			buttons[i] = new Button(buttonsComposite, SWT.RADIO);
			buttons[i].setText(labels[i]);
			buttons[i].addSelectionListener(selectionListener);
		}
		
		descriptionText = new Text(composite, SWT.MULTI | SWT.WRAP);
		descriptionText.setLayoutData(new GridData(GridData.FILL_BOTH));
		descriptionText.setEditable(false);

		setControl(composite);
	}
	
	class TypeSelectionPageSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			boolean found = false;
			for (int i=0; i<buttons.length && !found; i++)
				if ((found = (buttons[i] == e.getSource())) == true)
					descriptionText.setText(descriptions[i]);
		}
	}
	
	public IWizardPage getNextPage()
	{
		return getWizard().getPage(pageIDs[getSelectedIndex()]);
	}
	
	protected int getSelectedIndex()
	{
		for (int i=0; i<buttons.length; i++)
			if (buttons[i].getSelection())
				return i;
		
		return 0;
	}
}
