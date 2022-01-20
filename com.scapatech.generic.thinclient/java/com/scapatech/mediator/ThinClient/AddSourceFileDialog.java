package com.scapatech.mediator.ThinClient;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.emf.common.util.URI;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.dialogs.ResourceSelectionDialog;

import com.scapatech.testeditor.TestEditorPlugin;

public class AddSourceFileDialog extends Dialog
{
	Text workspacePathText, sdmPathText;
	Button workspacePathButton;
	
	String [] result = new String[3];
	
	ArrayList sourceFiles;
	String defaultSDMFolderPath;
	
	int editeeIndex = -1;
	boolean thickClient;
	
	public AddSourceFileDialog(Shell shell, ArrayList sourceFiles, String defaultSDMFolderPath, boolean thickClient)
	{
		super(shell);
		
		setShellStyle(getShellStyle() | SWT.RESIZE);
		
		this.sourceFiles = sourceFiles;
		this.defaultSDMFolderPath = defaultSDMFolderPath;
		this.thickClient = thickClient;
	}
	
	public AddSourceFileDialog(Shell shell, ArrayList sourceFiles, String defaultSDMFolderPath, boolean thickClient, int editeeIndex)
	{
		this(shell, sourceFiles, defaultSDMFolderPath, thickClient);
		
		this.editeeIndex = editeeIndex;
	}
	
	public Point getInitialSize()
	{
		return new Point(420, 150);
	}

	
	public Control createDialogArea(Composite parent)
	{
		//getShell().setText(((editeeIndex >=0)?"Edit":"Add") + " Script Source File");
		getShell().setText(((editeeIndex >=0)?TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_INDEX_EDIT"):TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_INDEX_ADD")) + " "+TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_SCRIPT"));
		
		ASFDSelectionListener selectionListener = new ASFDSelectionListener();
		
		Composite composite = new Composite(parent, SWT.NONE);
		composite.setLayoutData(new GridData(GridData.FILL_BOTH));
		composite.setLayout(new GridLayout(3, false));
		
		Label workspacePathLabel = new Label(composite, SWT.NONE);
		workspacePathLabel.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.VERTICAL_ALIGN_CENTER));
		workspacePathLabel.setText(TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_TXT_WORKS_PATH"));
		
		workspacePathText = new Text(composite, SWT.BORDER);
		workspacePathText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		if (editeeIndex >= 0) workspacePathText.setText(((String[])sourceFiles.get(editeeIndex))[1]);
		
		workspacePathButton = new Button(composite, SWT.PUSH);
		workspacePathButton.setText("...");
		workspacePathButton.addSelectionListener(selectionListener);
		
		Label sdmPathLabel = new Label(composite, SWT.NONE);
		sdmPathLabel.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_FILL | GridData.VERTICAL_ALIGN_CENTER));
		sdmPathLabel.setText(TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_TXT_SDM_PATH"));
		sdmPathLabel.setEnabled(!thickClient);
		
		sdmPathText = new Text(composite, SWT.BORDER);
		sdmPathText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		if (editeeIndex >= 0) 
		{
			sdmPathText.setText(thickClient ? "n/a" : ((String[])sourceFiles.get(editeeIndex))[2]);
		}
		sdmPathText.setEnabled(!thickClient);
		sdmPathText.setEditable(!thickClient);
		
		return composite;
	}
	
	public void okPressed()
	{
		String message = getValidationMessage();
		
		if (message == null)
		{
			if (editeeIndex >= 0)
				result[0] = ((String[])sourceFiles.get(editeeIndex))[0];
			else
				result[0] = "false";
			
			result[1] = workspacePathText.getText();
			
			if (thickClient)
				result[2] = "";
			else
				result[2] = sdmPathText.getText();
			
			super.okPressed();
		}
		else
		{
			MessageDialog.openError(getShell(), TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_OPEN_ERR_PROB_PATHS"), message);
		}
	}
	
	public String [] getResult()
	{
		return result;
	}
	
	private String getValidationMessage()
	{
		File file = new File(ResourcesPlugin.getWorkspace().getRoot().getLocation() + workspacePathText.getText());
		if (!file.exists())
		{
			try
			{
				file.createNewFile();
			}
			catch (IOException e)
			{
				//return "Workspace file \"" + workspacePathText.getText() + "\" does not exist";
				return TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_RETRN_WORKS_NO_EXIST", workspacePathText.getText());
			}
		}
		
		if (!thickClient)
		{
			String validURIMessage = getSDMPathValidationMessage(sdmPathText.getText(), true);
			
			if (validURIMessage != null) return validURIMessage;
	
			for (int i=0; i<sourceFiles.size(); i++)
			{
				if (i != editeeIndex)
				{
					if (((String[])sourceFiles.get(i))[1].equals(workspacePathText.getText()))
					{
						//return "Workspace file \"" + workspacePathText.getText() + "\" is already referenced";
						return TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_RETRN_ALREADY_REF", workspacePathText.getText());
					}
		
					if (((String[])sourceFiles.get(i))[2].equals(sdmPathText.getText()))
					{
					    //TODO TestEditorPlugin.getString
						return "SDM file path \"" + sdmPathText.getText() + "\" is already referenced";
					}
				}
			}
			
			defaultSDMFolderPath = (new File(sdmPathText.getText())).getParent();
			
			System.out.println("new default : \n\t" + defaultSDMFolderPath);
		}
		
		return null;
	}
	
	private String getSDMPathValidationMessage(String filePath, boolean mustBeFile)
	{
		try
		{
			URI sdmURI = URI.createFileURI(filePath);
			
			if (!sdmURI.hasAbsolutePath())
			{
				return TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_RETRN_SDM_MUST_BE_VALID", filePath);
			}
			
			if (!(sdmURI.segmentCount() > 0))
			{
				return TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_RETRN_SDM_NOT_VALID_PATH", filePath);
			}
			
			for (int i=0; i<sdmURI.segmentCount(); i++)
			{
				System.out.println("Checking validity of [" + URI.decode(sdmURI.segment(i)) + "] = " + URI.validSegment(URI.decode(sdmURI.segment(i))));
				
				if (!URI.validSegment(URI.decode(sdmURI.segment(i))))
				{
					//return "The SDM path \"" + filePath + "\" is not a valid file path\nSegment \"" + URI.decode(sdmURI.segment(i)) + "\" contains invalid characters.";
					return TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_RETRN_SDM_NOT_VALD_PATH_SEG", new String[]{""+filePath+""+ URI.decode(sdmURI.segment(i))});
				}
			}
			
			if (mustBeFile)
			{
				if (sdmURI.fileExtension() == null)
				{
					return TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_RETRN_SDM_NO_EXT_FOUND", filePath);
				}
				
				if (sdmURI.fileExtension().trim().equals(""))
				{
					return TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_RETRN_SDM_NO_VAL_EXT_FOUND", filePath);
				}
			}
		}
		catch (IllegalArgumentException e)
		{
			return TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_RETRN_SDM_NO_VAL_FIL_PATH", filePath) + "\n" + e.getMessage();
		}
		return null;
	}
	
	class ASFDSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object source = e.getSource();
			
			if (source == workspacePathButton)
			{
			    ResourceSelectionDialog dialog = new ResourceSelectionDialog(getShell(), ResourcesPlugin.getWorkspace().getRoot(), TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_SCRIPT"));
			    dialog.open();
			    Object[] result = dialog.getResult();
			    
			    if (dialog.getReturnCode() == ResourceSelectionDialog.OK)
			    {
			    	if (result != null)
			    	{
					    if (result.length > 0)
					    {
					    	if (result.length > 1)
					    	{
					    		MessageDialog.openError(getShell(), TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_OPEN_ERR_CANT_SEL_SRC"), TestEditorPlugin.getString("ADD_SRC_FILE_DIAL_OPEN_ERR_CANT_SEL_SRC1"));
					    	}
					    	else
					    	{
					    		if (result[0] instanceof IFile)
						    	{
									setPaths((IFile)result[0]);
						    	}
					    	}
					    }
			    	}	
			    }
			}
		}
	}
	
	private void setPaths(IFile file)
	{
		URI fileURI = URI.createPlatformResourceURI(file.getFullPath().toString());
		fileURI = fileURI.deresolve(URI.createPlatformResourceURI("/"));
		
		workspacePathText.setText("/" + fileURI.toString());
		
		if (!thickClient)
		{
			String sdmPath = sdmPathText.getText().trim();
			if (sdmPath.trim().equals("")) sdmPath = defaultSDMFolderPath;
			
			String validationMessage = this.getSDMPathValidationMessage(sdmPath, false);
			
			if (validationMessage != null)
			{
				sdmPathText.setText("C:\\Program Files\\Scapa Platform\\UserFiles\\" + file.getName());
			}
			else
			{
				try
				{
					URI sdmURI = URI.createFileURI(sdmPath);
					
					if ((sdmURI.fileExtension() != null) && !(sdmURI.fileExtension().trim().equals("")))
					{
						sdmPath = (new File(sdmPath)).getParent();
					}
					sdmPathText.setText(sdmPath + (sdmPath.endsWith(File.separator)?"":File.separator) + file.getName());
					
				}
				catch (IllegalArgumentException e)
				{
					sdmPathText.setText("C:\\Program Files\\Scapa Platform\\UserFiles\\" + file.getName());
				}
			}
	
			defaultSDMFolderPath = (new File(sdmPathText.getText().trim())).getParent();
		}
	}
	
	public String getDefaultSDMPath()
	{
		return defaultSDMFolderPath;
	}
}
