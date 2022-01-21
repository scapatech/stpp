package com.scapatech.ui.iui.model.adapter;

import org.eclipse.core.resources.IResource;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.ui.internal.ide.model.WorkbenchFile;

import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;

public class ChoreographyFileAdapter extends WorkbenchFile
{
	OrchestrationFileProvider provider;
	
	Object [] children = new Object[0];
	
	public ChoreographyFileAdapter(OrchestrationFileProvider provider)
	{
		this.provider = provider;
		
		/*
		children[0] = new AllComponentsWorkbenchAdapter(this, provider);
		children[1] = new AllGroupsWorkbenchAdapter(this, provider);
		children[2] = new RuntimeContainerWorkbenchAdapter(this, provider);
		*/
	}

	public Object [] getChildren(Object element)
	{
		return children;
	}
	
    public ImageDescriptor getImageDescriptor(Object object)
    {
    	return ScapaUIPlugin.imageManager.getImageDescriptor(ScapaUIImageManager.IMG_DEFAULT);
    }
    
    protected ImageDescriptor getBaseImage(IResource resource) 
    {
    	return ScapaUIPlugin.imageManager.getImageDescriptor(ScapaUIImageManager.IMG_DEFAULT);
    }
    
}