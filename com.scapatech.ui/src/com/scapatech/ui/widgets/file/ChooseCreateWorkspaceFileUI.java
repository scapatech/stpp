package com.scapatech.ui.widgets.file;

import java.io.File;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IAdaptable;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.Path;

import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.ITreeSelection;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.jface.viewers.ViewerFilter;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.ModifyEvent;
import org.eclipse.swt.events.ModifyListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.model.WorkbenchLabelProvider;
import org.eclipse.ui.model.BaseWorkbenchContentProvider;

public class ChooseCreateWorkspaceFileUI extends Composite
{
	TreeViewer viewer;
	Text folderText, fileText;
	Composite errorComposite;
	Label errorImgLabel, errorMsgLabel, fileLabel;
	
	String extension;
	String extensionDescription;
	
	FileValidatee validatee;
	
	IFile file;

	public ChooseCreateWorkspaceFileUI(Composite parent, FileValidatee validatee, String description, String extension, String extensionDescription, IFile initialSelection) 
	{
		super(parent, SWT.NONE);
		
		this.validatee = validatee;
		this.extension = extension;
		this.extensionDescription = extensionDescription;
		
		setLayout(new GridLayout());
		
		Label descriptionLabel = new Label(this, SWT.WRAP);
		descriptionLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		descriptionLabel.setText(description);
		
		Composite folderComposite = new Composite(this, SWT.NONE);
		folderComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		folderComposite.setLayout(new GridLayout(2,false));
		((GridLayout)folderComposite.getLayout()).marginWidth = 0;
		((GridLayout)folderComposite.getLayout()).marginHeight = 0;

		Label label = new Label(folderComposite, SWT.NONE);
		label.setText("Parent Folder:");
		folderText = new Text(folderComposite, SWT.BORDER);
		folderText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		folderText.setEditable(false);

		viewer = new TreeViewer(this, SWT.SINGLE | SWT.H_SCROLL |SWT.V_SCROLL |SWT.BORDER);
		viewer.getControl().setLayoutData(new GridData(GridData.FILL_BOTH));
		viewer.setUseHashlookup(true);
		viewer.setContentProvider(new BaseWorkbenchContentProvider());
		viewer.setLabelProvider(new WorkbenchLabelProvider());
		viewer.addFilter(new FilePatternFilter());
		viewer.setInput(ResourcesPlugin.getWorkspace().getRoot());
		
		Composite fileComposite = new Composite(this, SWT.NONE);
		fileComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		fileComposite.setLayout(new GridLayout(2,false));
		((GridLayout)fileComposite.getLayout()).marginWidth = 0;
		((GridLayout)fileComposite.getLayout()).marginHeight = 0;
		
		label = new Label(fileComposite, SWT.NONE);
		label.setText("File Name:");
		fileText = new Text(fileComposite, SWT.BORDER);
		fileText.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		errorComposite = new Composite(this, SWT.NONE);
		errorComposite.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		errorComposite.setLayout(new GridLayout(2, false));
		((GridLayout)errorComposite.getLayout()).marginWidth = 0;
		((GridLayout)errorComposite.getLayout()).marginHeight = 0;
		((GridLayout)errorComposite.getLayout()).marginTop = 5;
		errorImgLabel = new Label(errorComposite, SWT.NONE);
		errorMsgLabel = new Label(errorComposite, SWT.NONE);
		errorMsgLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		new Label(errorComposite, SWT.NONE);
		fileLabel = new Label(errorComposite, SWT.NONE);
		fileLabel.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
		
		viewer.addSelectionChangedListener(new WFSPSelectionChangedListener());
		
		if (initialSelection != null)
		{
			if (initialSelection.exists())
				viewer.setSelection(new StructuredSelection(initialSelection), true);
			else
			{
				fileText.setText(initialSelection.getName());
				viewer.setSelection(new StructuredSelection(initialSelection.getParent()), true);
			}
		}
		
		fileText.addModifyListener(new WFSPModifyListener());
	}
	
	class WFSPSelectionChangedListener implements ISelectionChangedListener
	{
		public void selectionChanged(SelectionChangedEvent event) 
		{
			refresh();
		}
	}
	
	class WFSPModifyListener implements ModifyListener
	{
		public void modifyText(ModifyEvent e) 
		{
			validate();
		}
	}
	
	void refresh()
	{
		IResource resource = (IResource)((ITreeSelection)viewer.getSelection()).getFirstElement();

		if (resource == null)
		{
			folderText.setText("");
			fileText.setText("");
		}
		else
		{
			IContainer container = null;
			
			if (resource instanceof IContainer)
			{
				container = (IContainer)resource;
			}
			else
			{
				IFile f = (IFile)resource;
				
				fileText.setText(f.getName());
				
				container = f.getParent();
			}
		
			String folderStr = container.getFullPath().toString();
			if (folderStr.startsWith("/") || folderStr.startsWith("\\"))
				folderStr = folderStr.substring(1);
			
			folderText.setText(folderStr);
		}
		
		validate();
	}
	
	void validate()
	{
		boolean valid = false;
		
		String folderStr = folderText.getText();
		String fileStr = fileText.getText();
		
		fileLabel.setText("");
		
		if (folderStr.length() == 0)
		{
			errorImgLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_ERROR_TSK));
			errorMsgLabel.setText("No containing folder is specified.");
		}
		else if (fileStr.length() == 0)
		{
			errorImgLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_ERROR_TSK));
			errorMsgLabel.setText("No file name is specified.");
		}
		else
		{
			boolean invalid = false;
			String invalidChar = "\\/:*?\"<>|";
			
			for (int i=0; i<invalidChar.length() && !invalid; i++)
				invalid = fileStr.indexOf(invalidChar.charAt(i)) >= 0;
				
			if (invalid)
			{
				errorImgLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_ERROR_TSK));
				errorMsgLabel.setText("File name cannot contain any of the following characters:");
				fileLabel.setText("  " + invalidChar);
			}
			else
			{
				fileStr = "/" + folderStr + "/" + fileStr;
				
				file = ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(fileStr));
				
				if (file.getFileExtension() == null)
				{
					IPath path = file.getLocation().addFileExtension(extension);
					file = ResourcesPlugin.getWorkspace().getRoot().getFileForLocation(path);
				}
	
				if (file.getFileExtension() != null && extension != null && !file.getFileExtension().equals(extension))
				{
					errorImgLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_ERROR_TSK));
					errorMsgLabel.setText("File must have a ." + extension + " extension.");
					
					file = null;
				}
				else
				{
					errorImgLabel.setImage(PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJS_INFO_TSK));
					errorMsgLabel.setText((file.exists() ? "Use existing" : "Create new") + " " + (extensionDescription == null ? "":extensionDescription) + " file:");
					
					valid = true;
				}
				
				if (file != null)
				{
					String pathStr = file.getFullPath().toString();
					if (pathStr.startsWith("/") || pathStr.startsWith("\\"))
						pathStr = pathStr.substring(1);
					
					fileLabel.setText("  " + pathStr);
				}
			}
		}
		
		if (validatee != null)
			validatee.setValid(valid);
	}
	
	public IFile getFile()
	{
		return file;
	}
	
	private class FilePatternFilter extends ViewerFilter 
	{
		public boolean select(Viewer viewer, Object parentElement, Object element) 
		{
			if (extension == null || extension.length() == 0)
				return true;
	    
			IResource resource = null;
	        
			if (element instanceof IResource) 
	        {
	            resource = (IResource)element;
	        }
	        else if (element instanceof IAdaptable) 
	        {
	            IAdaptable adaptable = (IAdaptable) element;
	            resource = (IResource)adaptable.getAdapter(IResource.class);
	        }
	        
	        if (resource != null && !resource.isDerived()) 
	        {
	        	if (resource.getType() != IResource.FILE)
	        		return true;
	        	
	        	String fileExtension = resource.getFileExtension();
	        	
	        	if (fileExtension != null)
	        	{
	            	if (fileExtension.equalsIgnoreCase(extension))
		            		return true;
	        	}
	        }
	        return false;
		}
	}
}
