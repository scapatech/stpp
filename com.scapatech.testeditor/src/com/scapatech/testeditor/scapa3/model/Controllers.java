/*
 * Created on 07-Oct-2011
 */
package com.scapatech.testeditor.scapa3.model;

import java.util.ArrayList;

import org.eclipse.jface.viewers.ILabelProvider;
import org.eclipse.jface.viewers.ILabelProviderListener;
import org.eclipse.jface.viewers.ITreeContentProvider;
import org.eclipse.jface.viewers.Viewer;
import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.scapa3.views.controllers.Scapa3ControllersView;

/**
 * @author Neil Sanderson
 */
public class Controllers extends ArrayList implements ILabelProvider, ITreeContentProvider
{
	public static final String CONTROLLERS_VIEW_CONTROLLERS = "CONTROLLERS_VIEW_CONTROLLERS";

	public Controllers()
	{
		super();
		
		try
		{
			//String config = "localhost:::10232::::::gibbon:::30728::::::flacile:::783";
			
			String config = TestEditorPlugin.getDefault().getPreferenceStore().getString(CONTROLLERS_VIEW_CONTROLLERS);
			
			if (config == null || config.trim().length() == 0)
				config = "localhost";
			
			String [] controllers = config.split(Scapa3ControllersView.ID_SEPARATOR + Scapa3ControllersView.ID_SEPARATOR);
			
			for (int i=0; i<controllers.length; i++)
				add(new Controller(controllers[i]));
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	public void inputChanged(Viewer viewer, Object oldInput, Object newInput)
	{
	}
	
	public Object[] getElements(Object inputElement)
	{
		return toArray();
	}

	public Object getParent(Object element)
	{
		return ((ControllerElement)element).getParent();
	}
	
	public boolean hasChildren(Object element)
	{
		return ((ControllerElement)element).hasChildren();
	}
	
	public Object[] getChildren(Object element)
	{
		return ((ControllerElement)element).getChildren();
	}
	
	public Image getImage(Object element)
	{
		return ((ControllerElement)element).getImage();
	}
	
	public String getText(Object element)
	{
		return ((ControllerElement)element).getText();
	}
	
	public boolean isLabelProperty(Object element, String property)
	{
		return true;
	}

	public void addListener(ILabelProviderListener listener){}

	public void removeListener(ILabelProviderListener listener){}

	public void dispose(){}
	
	public String getID()
	{
		StringBuffer id = new StringBuffer();
		
		for (int i=0; i<size(); i++)
			id.append((i>0?(Scapa3ControllersView.ID_SEPARATOR + Scapa3ControllersView.ID_SEPARATOR):("")) + ((Controller)get(i)).getID());
		
		return id.toString();
	}
	
	public void saveConfig()
	{
		TestEditorPlugin.getDefault().getPreferenceStore().setValue(CONTROLLERS_VIEW_CONTROLLERS, getID());
	}
}
