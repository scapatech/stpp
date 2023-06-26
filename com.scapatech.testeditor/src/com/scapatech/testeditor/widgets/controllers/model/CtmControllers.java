package com.scapatech.testeditor.widgets.controllers.model;

import java.util.ArrayList;

import org.eclipse.jface.dialogs.IInputValidator;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.swt.widgets.Shell;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.element.HostPort;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestControllers;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmControllers extends CtmElement
{
	public static final int CLASSIC_MODE	= 0;
	public static final int EDIT_MODE		= 2;
	public static final int RUN_MODE		= 3;
	public static final int ANALYSE_MODE	= 4;
	
	short [] specialFolders = new short [] {CtmControllerSpecialFolder.PROJECTS, CtmControllerSpecialFolder.TASKS, CtmControllerSpecialFolder.RESULTS, CtmControllerSpecialFolder.RUNTIME, CtmControllerSpecialFolder.STANDARD_TEMPLATES};

	boolean minimalTree = true;
	boolean showEmptyFolders = true;
	boolean showIds = false;
	boolean autoRefresh = true;
	boolean useAdvancedRunView = true;
	String zoomee = "";
	
	CtmPoller poller;
	CtmIPollee pollee;
	
	ScapaJapi scapaJapi;
	
	int mode = CLASSIC_MODE;
	
	CtmTestControllers testControllers;
	
	public CtmControllers(int mode)
	{
		super(null, "Controllers");
		
		this.mode = mode;
		
		scapaJapi = new ScapaJapi();
		//try{scapaJapi.setLogLevel(2);}catch (ScapaJapiException e){e.printStackTrace();}
	}

	public CtmControllers(int mode, short [] specials, boolean minimalTree)
	{
		this(mode);
		
		specialFolders = new short[specials.length];
		System.arraycopy(specials, 0, specialFolders, 0, specials.length);
		
		this.minimalTree = minimalTree;
	}
	
	public ScapaJapi scapaapi()
	{
		return scapaJapi;
	}
	
	public CtmControllers getCtmControllers()
	{
		return this;
	}
	
	public CtmTestControllers getCtmTestControllers()
	{
		return testControllers;
	}
	
	public void refreshTestControllers()
	{
		for (int i=0; i<children.size(); i++)
			((CtmController)children.get(i)).refreshTestControllers();
	}
	
	public int getMode()
	{
		return mode;
	}
	
	public boolean isConnected(String host, int port)
	{
		boolean connected = false;
		CtmController tmp;
		for (int i=0; i<children.size() && !connected; i++)
			connected = (tmp = (CtmController)children.get(i)).getHost().equals(host) && tmp.getPort() == port;
		
		return connected;
	}
	
	public void addController(CtmController controller)
	{
		if (!isConnected(controller.getHost(), controller.getPort()))
			children.add(controller);
	}
	
	public void removeController(CtmController controller)
	{
		children.remove(controller);
		
		refreshTestControllers();
	}
	
	class ScapaControllerIDValidator implements IInputValidator
	{
		public String isValid(String str)
		{
			String invalidMsg = null;
			
			if ((invalidMsg = str.equals("") ? "Specify host name" : null) == null)
			{
				HostPort hp = new HostPort(str, SCProtocol.SC_DEFAULT_PORT);
				
				if ((invalidMsg = hp.validate()) == null)
					for (int i=0; i<children.size() && invalidMsg == null; i++)
						invalidMsg = ((CtmController)children.get(i)).getID().equals(hp.getID()) ? "Already connected" : invalidMsg;
			}
			
			return invalidMsg;
		}
	}
	
	public CtmController createAddController(Shell shell)
	{
		CtmController newController = null;
		
		InputDialog dialog = new InputDialog(shell, "Connect Controller", TestEditorPlugin.getString("CONTROLLERS_VIEW_SPECIFY_CONTROLLER"), "", new ScapaControllerIDValidator());
		dialog.open();
		
		if (dialog.getReturnCode() == InputDialog.OK)
		{
			HostPort hp = new HostPort(dialog.getValue(), SCProtocol.SC_DEFAULT_PORT);
			
			newController = new CtmController(this, hp.host, hp.port);
			addController(newController);
			
			refreshTestControllers();
		}
		
		return newController;
	}
	
	public int getControllersCount()
	{
		return children.size();
	}
	
	public ArrayList<CtmController> getControllers()
	{
		ArrayList<CtmController> controllers = new ArrayList<CtmController>();
		for (int i=0; i<children.size(); i++)
			controllers.add((CtmController)children.get(i));
		
		return controllers;
	}
	
	public IUITreeElement[] getChildren()
	{
		IUITreeElement[] kids = super.getChildren();
		
		if (minimalTree && kids.length == 1)	// minimalTree preference means if there is only one Controller, we can hide its node in the tree
			return kids[0].getChildren();
		else
			return kids;
	}
	
	public String getTreeLabelPath(String path)
	{
		return path;
	}
	
	public String getFileNameSafePath(String path)
	{
		return path;
	}

	public void createSpecialFolders(CtmController controller, ArrayList<IUITreeElement> controllerChildren)
	{
		for (int i=0; i<specialFolders.length; i++)
			if (specialFolders[i] == CtmControllerSpecialFolder.STANDARD_TEMPLATES)
			{
				controllerChildren.add(new CtmControllerTemplatesFolder(controller, CtmControllerSpecialFolder.STANDARD_TEMPLATES, SCController.STANDARD_TEMPLATES_PROJECT_ID));
				//controllerChildren.add(new CtmControllerSystemTemplatesFolder(controller));
			}
			else if (specialFolders[i] == CtmControllerSpecialFolder.CUSTOM_TEMPLATES)
			{
				controllerChildren.add(new CtmControllerTemplatesFolder(controller, CtmControllerSpecialFolder.CUSTOM_TEMPLATES, SCController.CUSTOM_TEMPLATES_PROJECT_ID));
				//controllerChildren.add(new CtmControllerWorkspaceTemplatesFolder(controller));
			}
			else
				controllerChildren.add(new CtmControllerSpecialFolder(controller, specialFolders[i]));
	}
	
	public short [] getSpecialFolders()
	{
		return specialFolders;
	}
	
	public String [] getSpecialFolderNames()
	{
		String [] names = new String[specialFolders.length];
		
		for (int i=0; i<names.length; i++)
			names[i] = CtmControllerSpecialFolder.getNameForType(specialFolders[i]);
		
		return names;
	}
	
	public void setSpecialFolderNames(String [] names)
	{
		// There could be invalid special folder names in the list provided.
		// Don't add those to our internal 'specialFolders' array.
		
		short tmpShort;
		ArrayList<Short> tmpShorts = new ArrayList<Short>();
		
		for (int i=0; i<names.length; i++)
			if ((tmpShort = CtmControllerSpecialFolder.getTypeForName(names[i])) >= 0)
				tmpShorts.add(new Short(tmpShort));
		
		specialFolders = new short[tmpShorts.size()];

		for (int i=0; i<specialFolders.length; i++)
			specialFolders[i] = tmpShorts.get(i).shortValue();
		
		/*
		specialFolders = new short[names.length];
		
		for (int i=0; i<specialFolders.length; i++)
			specialFolders[i] = CtmControllerSpecialFolder.getTypeForName(names[i]);
		*/
	}

	public int getSpecialFoldersCount()
	{
		return specialFolders.length;
	}
	
	public boolean getShowSpecialFolder(short specialFolder)
	{
		for (int i=0; i<specialFolders.length; i++)
			if (specialFolders[i] == specialFolder)
				return true;
		
		return false;
	}
	
	public void setShowSpecialFolder(boolean show, short specialFolder)
	{
		if (show != getShowSpecialFolder(specialFolder))
		{
			short [] tmp = new short[specialFolders.length];
			System.arraycopy(specialFolders, 0, tmp, 0, specialFolders.length);
			
			if (show)
			{
				specialFolders = new short[tmp.length + 1];
				System.arraycopy(tmp, 0, specialFolders, 0, tmp.length);
				
				specialFolders[specialFolders.length - 1] = specialFolder;
			}
			else
			{
				int offset = 0;
				
				specialFolders = new short[tmp.length - 1];
				
				for (int i=0; i<tmp.length; i++)
					if (tmp[i] == specialFolder)
						offset = 1;
					else
						specialFolders[i-offset] = tmp[i];
			}
			
			ArrayList<CtmController> controllers = getControllers();
			for (int i=0; i<controllers.size(); i++)
				controllers.get(i).markChildrenCached(false);
		}
	}
	
	public void setShowEmptyFolders(boolean showEmptyFolders)
	{
		this.showEmptyFolders = showEmptyFolders;
	}
	
	public boolean getShowEmptyFolders()
	{
		return showEmptyFolders;
	}

	public void setMinimalTree(boolean minimalTree)
	{
		this.minimalTree = minimalTree;
	}
	
	public boolean getMinimalTree()
	{
		return minimalTree;
	}
	
	public void setShowIds(boolean showIds)
	{
		this.showIds = showIds;
	}
	
	public boolean getShowIds()
	{
		return showIds;
	}
	
	public void setAutoRefresh(boolean autoRefresh)
	{
		this.autoRefresh = autoRefresh;
	}
	
	public boolean getAutoRefresh()
	{
		return autoRefresh;
	}

	public boolean isVisibleInMinimalTree()
	{
		return false;
	}
	
	public void setUseAdvancedRunView(boolean useAdvancedRunView)
	{
		this.useAdvancedRunView = useAdvancedRunView;
	}
	
	public boolean getUseAdvancedRunView()
	{
		return useAdvancedRunView;
	}
	
	public void setZoomee(String zoomee)
	{
		this.zoomee = zoomee;
	}
	
	public String getZoomee()
	{
		return zoomee;
	}
	
	public void shutdown()
	{
		if (testControllers != null)
			testControllers.cleanup();
		
		ArrayList<CtmController> controllers = getControllers();
		
		for (int i=0; i<controllers.size(); i++)
		try
		{
			controllers.get(i).cleanup();
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
	}
	
	public void startPolling(CtmIPollee pollee)
	{
		this.pollee = pollee;
				
		refreshTestControllers();
		
		if (poller == null)
			new Thread(null, poller = new CtmPoller(this, pollee), "AutoRefresh").start();
	}
	
	static boolean ENFORCE_CONCH = false;
 
	public void requestConch(String methodDesc) throws CtmException, InterruptedException
	{
		if (ENFORCE_CONCH && poller != null)
			poller.requestConch(methodDesc);
	}
	
	public void relinquishConch(String methodDesc, boolean immediateEffect)
	{
		if (ENFORCE_CONCH && poller != null)
			poller.relinquishConch(methodDesc, immediateEffect);
	}
	
	public CtmIPollee getPollee()
	{
		return pollee;
	}
}
