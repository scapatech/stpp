package com.scapatech.testeditor.widgets.taskbench.testcomponent.editors;

import org.eclipse.core.resources.IFolder;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IPath;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.dialogs.ContainerSelectionDialog;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.testcomponent.ResourceBasedTestComponentsContainerTest;
import com.scapatech.testeditor.widgets.taskbench.generic.ScapaTreeSection;
import com.scapatech.testeditor.widgets.taskbench.generic.editors.ElementEditor;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.GrabbingTitlePanel;
import com.scapatech.testeditor.widgets.taskbench.generic.widgets.TitlePanel;
import com.scapatech.testeditor.widgets.taskbench.testcomponent.tables.TestCasesTable;

public class TestEditor extends ElementEditor
{
	Text fileText;
	Button fileButton;
	
    public TestEditor(Composite parent, TEMTestComponentsContainerTest test, ScapaTreeSection section) throws TEMInvalidTestException
    {
        super(parent, test, section);
		TestEditorPlugin.DBG.info("Test Editor constructor");
		
		Composite fileComposite = new Composite(new TitlePanel(northPanel, TestEditorPlugin.getString("TESTCOMPONENT_TEST_EDITOR_DEFAULT_TASK_FILE")), SWT.NONE);
		fileComposite.setBackground(getBackground());
		fileComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		fileComposite.setLayout(new GridLayout(2, false));
		((GridLayout)fileComposite.getLayout()).marginHeight = 0;
		((GridLayout)fileComposite.getLayout()).marginWidth = 0;
		
		fileText = new Text(fileComposite, SWT.FULL_SELECTION | SWT.SINGLE | SWT.BORDER | SWT.READ_ONLY);
		fileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		fileText.setText(((ResourceBasedTestComponentsContainerTest)element).getTaskFileContainer().getFullPath().toString());
		
		fileButton = new Button(fileComposite, SWT.PUSH);
		fileButton.setText(TestEditorPlugin.getString("TESTCOMPONENT_TEST_EDITOR_BROWSE_BUTTON"));
		
		fileButton.addSelectionListener(new TestEditorSelectionListener());
		fileButton.setLayoutData(new GridData());
		((GridData)fileButton.getLayoutData()).heightHint = fileText.computeSize(SWT.DEFAULT, SWT.DEFAULT).y;
		
		TestCasesTable table = new TestCasesTable(new GrabbingTitlePanel(centerPanel, TestEditorPlugin.getString("TESTCOMPONENTS_FORM_GENERAL_INFO")), test, this,section);
		table.setLayoutData(new GridData(GridData.FILL_BOTH));
		
		setMinHeight(220);
		
		setContent(content);
    }
    
	class TestEditorSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			TestEditorPlugin.DBG.info("Test Editor - widget selection detected");			
			
			//try
			{
				Object source = e.getSource();
				
				if (source == fileButton)
				{
				    ContainerSelectionDialog dialog = new ContainerSelectionDialog(getShell(), ((ResourceBasedTestComponentsContainerTest)element).getTaskFileContainer(), true, "Folder Name");
				    dialog.open();
				    Object[] result = dialog.getResult();
				    
				    if (dialog.getReturnCode() == ContainerSelectionDialog.OK)
				    {
				    	if (result != null)
				    	{
						    if (result.length > 0)
						    {
						    	if (result[0] instanceof IPath)
						    	{
							    	IFolder folder = ResourcesPlugin.getWorkspace().getRoot().getFolder((IPath)result[0]);
							    	
							    	if (!((ResourceBasedTestComponentsContainerTest)element).getTaskFileContainer().toString().equals(folder.toString()))
					    			{
							    		((ResourceBasedTestComponentsContainerTest)element).setTaskFileContainer(folder);
							    		fileText.setText(((ResourceBasedTestComponentsContainerTest)element).getTaskFileContainer().getFullPath().toString());
							    		markDirty();
					    			}
						    	}
						    }
				    	}	
				    }
				}
			}
			/*catch (InvalidTestSuiteException ex)
			{
				TestEditorPlugin.DBG.error("Cannot Update TestCase"+ex.getMessage());
				TestEditorPlugin.DBG.logVisibleError(ex,"Cannot Update TestCase",false);
				MessageDialog.openError(getShell(), "Cannot Update TestCase", ex.getMessage());
			}*/
		}
	}
}
