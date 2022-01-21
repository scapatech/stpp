package com.scapatech.ui.widgets.file;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IAdaptable;

import org.eclipse.jface.viewers.DecoratingLabelProvider;
import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.ISelectionChangedListener;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.jface.viewers.SelectionChangedEvent;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.jface.viewers.TreeViewer;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.jface.viewers.ViewerFilter;
import org.eclipse.jface.wizard.WizardPage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
//import org.eclipse.ui.internal.ide.IDEWorkbenchPlugin;
//import org.eclipse.ui.model.WorkbenchContentProvider;
import org.eclipse.ui.model.WorkbenchLabelProvider;
import org.eclipse.ui.model.BaseWorkbenchContentProvider;

public class WorkspaceFileSelectionPage extends WizardPage
{
	TreeViewer viewer;
	
	Button createNewButton;
	
	protected String[] extensions;

	protected int selectionStyle;
	
	IResource currentSelection;
	
	public WorkspaceFileSelectionPage(String pageName, String title, String description, int selectionStyle) 
	{
		super(pageName);
		
		setTitle(title);
		setDescription(description);
		
		this.selectionStyle = selectionStyle;
	}
	
	public boolean canFlipToNextPage()
	{
		return (getSelectedFile() != null);
	}
	
	public IResource getSelectedFile()
	{
		try
		{
			ISelection selection = viewer.getSelection();
			List data = new ArrayList();
			
			if (!selection.isEmpty()) 
			{
				if (selection instanceof IStructuredSelection) 
				{
					IStructuredSelection sel = (IStructuredSelection)selection;
					for (Iterator i = sel.iterator();i.hasNext();) 
					{
						Object next = i.next();
	
						if(next instanceof IResource)
						{
							IResource ir = (IResource)next;
							if(ir.getType() == IResource.FILE)
							{
								return ir;
							}
						}
					}
				}
			}
		}
		catch(Exception e) {}
		
		return null;
	}
	
	public void setSelectedFile(IResource selected)
	{
		this.currentSelection = selected;
	}
	
	public void setExtensions(String [] extensions) 
	{
		this.extensions = extensions; 
		//extensions = ((ImportDescriptorsWizard)getWizard()).getDescriptorsImportSourceSelectionWizardPage().getExtensions();
		
		if (viewer != null)
			if (!viewer.getControl().isDisposed())
				viewer.refresh(true);
	}
	
	public String getToolTip() 
	{
		return null;
	}

	public void createControl(Composite parent) 
	{
		Composite control = new Composite(parent, SWT.NONE);
		control.setLayout(new GridLayout());
		
		viewer = new TreeViewer(control, selectionStyle | SWT.H_SCROLL |SWT.V_SCROLL |SWT.BORDER);
		
		viewer.getControl().setLayoutData(new GridData(GridData.FILL_BOTH));
		
		viewer.setUseHashlookup(true);
		viewer.setContentProvider(new BaseWorkbenchContentProvider());
		//viewer.setLabelProvider(new DecoratingLabelProvider(new WorkbenchLabelProvider(), IDEWorkbenchPlugin.getDefault().getWorkbench().getDecoratorManager().getLabelDecorator()));
		viewer.setLabelProvider(new WorkbenchLabelProvider());
		viewer.addFilter(new FilePatternFilter());

		viewer.setInput(ResourcesPlugin.getWorkspace().getRoot());
		
		viewer.expandToLevel(2);
		
		if (currentSelection != null)
			viewer.setSelection(new StructuredSelection(currentSelection), true);
		
		viewer.addSelectionChangedListener(new WFSPSelectionChangedListener());
		
		createNewButton = new Button(control, SWT.PUSH);
		createNewButton.setText("Create New...");
		createNewButton.setLayoutData(new GridData(GridData.HORIZONTAL_ALIGN_END));
		
		createNewButton.addSelectionListener(new WFSPSelectionListener());
		
		//setControl(viewer.getControl());
		setControl(control);
	}
	
	protected void initFilters(TreeViewer viewer) 
	{
		viewer.addFilter(new FilePatternFilter());
		
		/*
		if (workingSet != null) 
		{
			workingSetFilter.setWorkingSet(workingSet);
			viewer.addFilter(workingSetFilter);
		}
		*/
	}

	private class FilePatternFilter extends ViewerFilter 
	{
		/** Select all folders and files matching the desired file extensions
		 * @see org.eclipse.jface.viewers.ViewerFilter#select(org.eclipse.jface.viewers.Viewer, java.lang.Object, java.lang.Object)
		 */
		public boolean select(Viewer viewer, Object parentElement, Object element) 
		{
			//System.out.println("Filter:[" + element + "]");
			
			if (extensions == null || extensions.length == 0)
				return true;
	    
			IResource resource = null;
	        
			if (element instanceof IResource) 
	        {
	            resource = (IResource) element;
	        }
	        else if (element instanceof IAdaptable) 
	        {
	            IAdaptable adaptable = (IAdaptable) element;
	            resource = (IResource) adaptable.getAdapter(IResource.class);
	        }
	        
	        if (resource != null && !resource.isDerived()) 
	        {
	        	if (resource.getType() != IResource.FILE)
	        		return true;
	        	
	        	String extension = resource.getFileExtension();
	        	
	        	if (extension == null)
	        	{
		        	for (int i = 0; i < extensions.length;i++) 
		        	{
		            	if (extensions[i].trim().length() == 0)
		            		return true;
		            }
	        	}
	        	else
	        	{
		        	for (int i = 0; i < extensions.length;i++) 
		        	{
		            	if (extension.equalsIgnoreCase(extensions[i]))
		            		return true;
		            }
	        	}
	        }
	        return false;
		}
	}

	class WFSPSelectionChangedListener implements ISelectionChangedListener
	{
		public void selectionChanged(SelectionChangedEvent event) 
		{
			getWizard().getContainer().updateButtons();
		}
	}
	
	class WFSPSelectionListener extends SelectionAdapter
	{
		public void widgetSelected(SelectionEvent e)
		{
			Object src = e.getSource();
			
			if (src == createNewButton)
			{
				FileSelection.createWorkspaceFile(getShell(), null, null, getTitle(), getDescription(), null);
			}
		}
	}
}
