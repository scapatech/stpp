package com.scapatech.ui.selections;

import java.util.ArrayList;

import org.eclipse.jface.viewers.ISelection;
import org.eclipse.jface.viewers.IStructuredSelection;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.ISelectionListener;
import org.eclipse.ui.ISelectionService;
import org.eclipse.ui.IStartup;
import org.eclipse.ui.IWorkbench;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;

import com.scapatech.choreography.dataservice.api.Descriptor;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.properties.source.IPropertiesCallback;
import com.scapatech.ui.properties.source.IPropertiesView;

public class ViewSelectionSourceListener implements ISelectionListener, IStartup, IPropertiesCallback
{
	private static final Object LOCK = new Object();
	private static boolean setup = false;
	public static ViewSelectionSourceListener INSTANCE = new ViewSelectionSourceListener(); 
	
	public void earlyStartup() 
	{
		synchronized(LOCK) 
		{
			if (!setup) 
			{
				setup = true;
				Display.getDefault().syncExec(new Setup());
			}
		}               
	}
	
	private static class Setup implements Runnable 
    {
		public void run() 
        {     
            ISelection sel = null;
            
			IWorkbench workbench = PlatformUI.getWorkbench();
            if (workbench != null)
            {
                IWorkbenchWindow window = workbench.getActiveWorkbenchWindow();
                if (window != null)
                {
                    ISelectionService service = window.getSelectionService();
                    if (service != null) 
                    {
                        service.addSelectionListener(INSTANCE);                          
                        sel = service.getSelection();
                        if (sel instanceof IStructuredSelection)
                        {
                            INSTANCE.selectionChanged(window.getActivePage().getActivePart(),sel);
                        }
                    }
                    else
                        ScapaUIPlugin.DBG.warning("Unable to register with workbench : Workbench.getInstance() is null");                                        
                }
                else
                {
                    IWorkbenchWindow[] windows = workbench.getWorkbenchWindows();
                    
                    for (int i = 0; i < windows.length; i++) 
                    {
                        ISelectionService service = windows[i].getSelectionService();
                        if (service != null) 
                        {
                            service.addSelectionListener(INSTANCE);
                            sel = service.getSelection();                            
                        }
                        else
                        	ScapaUIPlugin.DBG.warning("Unable to register with workbench : Selection is null");                        
                    }
                }
            }
            else 
            	ScapaUIPlugin.DBG.warning("Unable to register with workbench : Workbench.getInstance() is null");            
		}        
	}
	
	
	ArrayList listeners = new ArrayList();
	
	public void addSelectionListener(ISelectionListener listener)
	{
		listeners.add(listener);
	}
	
	public void removeSelectionListener(ISelectionListener listener)
	{
		if (listeners.contains(listener))
			listeners.remove(listener);
	}

	private IWorkbenchPart previousPart;
	private ISelection previousSelection;
	
	public void selectionChanged(IWorkbenchPart part, ISelection selection)
	{
		synchronized(this)
		{
			previousPart = part;
			previousSelection = selection;
			for (int i=0; i<listeners.size(); i++)
			{
				((ISelectionListener) listeners.get(i)).selectionChanged(part, selection);
			}
		}
	}
	
	public IWorkbenchPart getPreviousSelectionPart()
	{
		synchronized(this)
		{
			return previousPart;
		}
	}
	
	public ISelection getPreviousSelection()
	{
		synchronized(this)
		{
			return previousSelection;
		}
	}

	public void update(IPropertiesView sourceView)
	{
		for (int i=0; i<propertiesViews.size(); i++)
		{
			if (sourceView == null)
			{
				((IPropertiesView) propertiesViews.get(i)).update();
			}
			else
			{
				if (!sourceView.equals((IPropertiesView) propertiesViews.get(i)))
					((IPropertiesView) propertiesViews.get(i)).update();
			}
		}
	}
	
	ArrayList propertiesViews = new ArrayList();
	
	public IPropertiesCallback getCallbackInterface(IPropertiesView view)
	{
		if (!propertiesViews.contains(view))
			propertiesViews.add(view);
		return this;
	}

	public void removeCallbackInterface(IPropertiesView view) {
		propertiesViews.remove(view);
	}
	
	public void updateDescriptor(Descriptor descriptor)
	{
	}
}
