package com.scapatech.testeditor.widgets.taskbench.testcomponent.wizard;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.dialogs.ResourceSelectionDialog;

import com.scapatech.testeditor.TestEditorPlugin;

public class VariantsFileSelectionPage extends WizardPage
{
	public static final int TAB_SEPARATOR		= 0;
	public static final int SPACE_SEPARATOR		= 1;
	public static final int COMMA_SEPARATOR		= 2;
	public static final int COLON_SEPARATOR		= 3;
	public static final int SEMICOLON_SEPARATOR	= 4;
	public static final int AND_SEPARATOR		= 5;
	public static final int BAR_SEPARATOR		= 6;
	public static final int CUSTOM_SEPARATOR	= 7;

	public char [] separatorValues = new char[]{'\t', ' ', ',', ':', ';', '&', '|', ' '};
	public String [] separatorDescriptions = new String[]{TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR_TAB"), TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR_SPACE"), TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR_COMMA"), TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR_COLON"), TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR_S_COLON"), TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR_AND"), TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR_BAR"), TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR_CUSTOM")};
	
	IFile file;
	
	Button browseFileSystemButton, browseWorkspaceButton;
	Text fileText;
	
	Combo separatorCombo;
	Text separatorText;
	Button contiguousButton;
	Button headersButton;
	
	String initialFileName = "";
	
	/**
	 * Constructor for NameDescriptionWizardPage
	 * @param pageName
	 */
	public VariantsFileSelectionPage(String pageName)
	{
		super(pageName);

		TestEditorPlugin.DBG.info("Variants File Selection Page constructor");		
		
		setTitle(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SPECIFY_FILE"));
		setDescription(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SPECIFY_FILE1"));
		
		//setMessage("Specify a file, either by entering its full path, or using the Browse button to navigate the local file system.", WizardPage.INFORMATION);
	}

	/**
	 * @see org.eclipse.jface.dialogs.IDialogPage#createControl(org.eclipse.swt.widgets.Composite)
	 */
	public void createControl(Composite parent)
	{
		TestEditorPlugin.DBG.info("Variants File Selection Page create control");		
		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayout(new GridLayout());
		composite.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		Group fileGroup = new Group(composite, SWT.NONE);
		fileGroup.setText(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SPECIFY_FILE"));
		fileGroup.setBackground(parent.getBackground());
		fileGroup.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		fileGroup.setLayout(new GridLayout(3, false));
		
		Composite fileComposite = new Composite(fileGroup, SWT.NONE);
		//fileComposite.setBackground(new Color(getShell().getDisplay(), new RGB(14, 217, 161)));
		fileComposite.setBackground(parent.getBackground());
		fileComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL | GridData.VERTICAL_ALIGN_BEGINNING));
		fileComposite.setLayout(new GridLayout(2, false));
		
		Label label = new Label(fileComposite, SWT.NONE);
		label.setBackground(parent.getBackground());
		label.setText(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_LABEL_FILE"));
		
		fileText = new Text(fileComposite, SWT.BORDER);
		fileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		fileText.setText(initialFileName);
		
		Composite buttonsComposite = new Composite(fileGroup, SWT.NONE);
		//buttonsComposite.setBackground(new Color(getShell().getDisplay(), new RGB(153, 15, 200)));
		buttonsComposite.setBackground(parent.getBackground());
		buttonsComposite.setLayout(new GridLayout());
		
		browseFileSystemButton = new Button(buttonsComposite, SWT.PUSH);
		browseFileSystemButton.setText(TestEditorPlugin.getString("GENERIC_BUTTON_BROWSE"));
		
		/*
		browseWorkspaceButton = new Button(buttonsComposite, SWT.PUSH);
		browseWorkspaceButton.setText("Browse Workspace");
		browseWorkspaceButton.setEnabled(false);
		*/

		Group parseGroup = new Group(composite, SWT.NONE);
		parseGroup.setText(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_CONFIG_FILE"));
		//parseGroup.setBackground(new Color(getShell().getDisplay(), new RGB(84, 14, 206)));
		parseGroup.setBackground(parent.getBackground());
		parseGroup.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		parseGroup.setLayout(new GridLayout());
		
		Text describeText = new Text(parseGroup, SWT.READ_ONLY | SWT.MULTI | SWT.WRAP);
		describeText.setText(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SPEC_FILE_DESC"));
		describeText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		((GridData)describeText.getLayoutData()).heightHint = 40;

		Composite separatorComposite = new Composite(parseGroup, SWT.NONE);
		//separatorComposite.setBackground(new Color(getShell().getDisplay(), new RGB(73, 200, 147)));
		separatorComposite.setBackground(parent.getBackground());
		separatorComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		separatorComposite.setLayout(new GridLayout(4, false));
		
		Label separatorLabel = new Label(separatorComposite, SWT.NONE);
		separatorLabel.setBackground(parent.getBackground());
		separatorLabel.setText(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SEPARATOR"));
		
		separatorCombo = new Combo(separatorComposite, SWT.NONE);
		separatorCombo.setItems(separatorDescriptions);
		separatorCombo.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		separatorCombo.select(TAB_SEPARATOR);
		
		separatorText = new Text(separatorComposite, SWT.BORDER);
		separatorText.setText((new Character(separatorValues[TAB_SEPARATOR])).toString());
		separatorText.setEnabled(false);
		
		contiguousButton = new Button(parseGroup, SWT.CHECK);
		contiguousButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		contiguousButton.setText(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_CONT_BUTTON"));
		
		headersButton = new Button(parseGroup, SWT.CHECK);
		headersButton.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		headersButton.setText(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_HEADERS_BUTTON"));

		VariantsFileSelectionPageSelectionListener selectionListener = new VariantsFileSelectionPageSelectionListener();
		browseFileSystemButton.addSelectionListener(selectionListener);
		//browseWorkspaceButton.addSelectionListener(selectionListener);
		separatorCombo.addSelectionListener(selectionListener);
		
		VariantsFileSelectionPageModifyListener modifyListener = new VariantsFileSelectionPageModifyListener();
		fileText.addModifyListener(modifyListener);
		separatorText.addModifyListener(modifyListener);

		checkFile();
		//setPageComplete(!getFile().equals(""));
		
		setControl(composite);
	}
	
	public void setFile(String file)
	{
		System.out.println("Setting file [" + file + "]");
		if (file != null)
		{
			initialFileName = file;
			
			if (fileText != null)
			{
				fileText.setText(initialFileName);
			}
		}
			
	}
	
	class VariantsFileSelectionPageSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent event)
		{
			Object source = event.getSource();
			
			if (source == browseFileSystemButton)
			{
				FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
				fileDialog.setText(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_SELECT_VAR"));
			
				String file = fileDialog.open();

				if ( file != null )
				{
					fileText.setText(file);
					checkFile();
					//
					//setPageComplete(!getFile().equals(""));
				}
			}
			else if (source == browseWorkspaceButton)
			{
				ResourceSelectionDialog dialog = new ResourceSelectionDialog(getShell(), ResourcesPlugin.getWorkspace().getRoot(), "wibble");
				//dialog.setInitialSelections(selectedResources);
				dialog.open();

				Object [] result = dialog.getResult();
				
			}
			else if (source == separatorCombo)
			{
				separatorText.setEnabled(separatorCombo.getSelectionIndex() == CUSTOM_SEPARATOR);
				separatorText.setText((new Character(separatorValues[separatorCombo.getSelectionIndex()])).toString());
				if (separatorCombo.getSelectionIndex() == CUSTOM_SEPARATOR)
				{
					separatorText.setFocus();
					separatorText.selectAll();
				} 
			}
		}
	}
	
	class VariantsFileSelectionPageModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent event)
		{
			Object source = event.getSource();
			
			if (source == separatorText)
			{
				String newText = separatorText.getText();
				
				if (newText.length() == 0)
				{
					newText = new String(new char[]{separatorValues[CUSTOM_SEPARATOR]});
				}
				else if (newText.length() > 1)
				{
					newText = newText.substring(0,1);
				}

				if (!newText.equals(separatorText.getText()))
				{
					separatorText.setText(newText);
				}
				
				separatorValues[CUSTOM_SEPARATOR] = separatorText.getText().toCharArray()[0];
			}
			else if (source == fileText)
			{
				checkFile();
			}
		}
	}
	
	void checkFile()
	{
		if (getFile().equals(""))
		{
			setMessage(TestEditorPlugin.getString("VARIANTS_FILE_SELECTION_PAGE_MSG"), WizardPage.ERROR);
			setPageComplete(false);
		}
		else
		{
			setMessage(null, WizardPage.INFORMATION);
			setPageComplete(true);
		}
	}
	
	public String getFile()
	{
		return fileText.getText().trim();
	}
	
	public char getSeparatorCharacter()
	{
		return separatorValues[separatorCombo.getSelectionIndex()];
	}
	
	public boolean isContiguousSeparator()
	{
		return contiguousButton.getSelection();
	}

	public boolean isFirstRowHeaders()
	{
		return headersButton.getSelection();
	}
}
