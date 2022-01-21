package com.scapatech.ui.models.controllerfiles;

import org.eclipse.swt.graphics.Image;
import org.eclipse.ui.ISharedImages;
import org.eclipse.ui.PlatformUI;

import com.scapatech.ui.iui.element.IUITreeElement;

public class ControllerFolder extends ControllerFilesElement
{
	String lastFiles = null;
	String lastFolders = null;
	
	public ControllerFolder(ControllerFolder parent, String name)
	{
		super(parent, name);
	}
	
	public IUITreeElement[] getChildren()
	{
		String path = getPath();
		
		String [] folders = getControllerFiles().getFolders(path);
		String [] files = getControllerFiles().getFiles(path);
		
		children.clear();
			
		for (int i=0; i<folders.length; i++)
			children.add(createControllerFolder(folders[i]));
			
		for (int i=0; i<files.length; i++)
			children.add(createControllerFile(files[i]));
		
		return children.toArray(new IUITreeElement[children.size()]);
	}
	
	protected ControllerFile createControllerFile(String file)
	{
		return new ControllerFile(this, file);
	}
	
	protected ControllerFolder createControllerFolder(String folder)
	{
		return new ControllerFolder(this, folder);
	}
	
	public Image getImage()
	{
		return PlatformUI.getWorkbench().getSharedImages().getImage(ISharedImages.IMG_OBJ_FOLDER);
	}
	
	public ControllerFile getModelChildFile(String name)
	{
		ControllerFile f = null;
		
		for(int i=0; i<children.size() && f == null; i++)
			if (children.get(i) instanceof ControllerFile)
				if (((ControllerFile)children.get(i)).getName().equals(name))
					f = (ControllerFile)children.get(i);
		
		return f;
	}
}
