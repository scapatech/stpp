package com.scapatech.testeditor.widgets.controllers.model;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.SCProtocol;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.MediatorsCache;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmTestControllers;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmController extends CtmElement
{
	String host = "localhost";
	int port = SCProtocol.SC_DEFAULT_PORT;
	
	ScapaJapiController scapaJapiController;

	boolean connected = false;
	ScapaJapiException connectionException;
	
	String workspace = null;
	MediatorsCache mediators = new MediatorsCache();
	
	boolean containsRunningTests = false;
	
	CtmTestControllers testControllers;
	
	public CtmController(CtmControllers parent, String host, int port) 
	{
		super(parent, host + ":" + port);
		
		this.host = host;
		this.port = port;
		
		try
		{
			getScapaJapiController();
		}
		catch (ScapaJapiException e){}
	}
	
	private void connect() throws ScapaJapiException
	{
		try
		{
			mediators.clear();
			
			scapaJapiController = scapaapi().controllerConnect(host, port);
			connected = true;
			
			if (getCtmControllers().getMode() == CtmControllers.CLASSIC_MODE)
			{
				// We only want to be in here if we're the main Controllers model, which, for now, is identifiable because it's the only one in CLASSIC_MODE
				
				mediators.populate(scapaJapiController);
				testControllers = new CtmTestControllers(this);
			}
		}
		catch (ScapaJapiException e)
		{
			connected = false;
			connectionException = e;
			throw e;
		}
	}
	
	public ScapaJapiController getScapaJapiController() throws ScapaJapiException
	{
		if (scapaJapiController == null)
		{
			connect();	// create the connection
		}
		else
		{
			try
			{
				scapaJapiController.ping();	// test the connection
				connected = true;
			}
			catch(Exception e)
			{
				connected = false;
				cleanup();
				
				connect();	// re-connect if broken
			}
		}
		
		return scapaJapiController;
	}
	
	public void cleanup()
	{
		connected = false;
		
		mediators.clear();

		if (scapaJapiController != null)
		{
			try
			{
				scapaJapiController.disconnect();
			}
			catch (Exception e){}
			scapaJapiController = null;
		}
		
		if (testControllers != null)
		{
			testControllers.stop();
			testControllers = null;
		}
	}
	
	public boolean isConnected()
	{
		return connected;
	}
	
	public ScapaJapiException getConnectionException()
	{
		return connectionException;
	}
	
	public MediatorsCache getMediators()
	{
		return mediators;
	}
	
	public CtmTestControllers getCtmTestControllers()
	{
		if (testControllers == null && getCtmControllers().getMode() == CtmControllers.CLASSIC_MODE)
			testControllers = new CtmTestControllers(this);
		
		return testControllers;
	}
	
	public CtmController getCtmController()
	{
		return this;
	}
	
	public boolean hasChildren()
	{
		return isConnected() ? super.hasChildren() : false; 
	}
	
	public IUITreeElement[] getChildren()
	{
		if (isConnected())
		{
			IUITreeElement[] kids = super.getChildren();
			
			if (getCtmControllers().minimalTree && kids.length == 1) // minimalTree preference means if we are only showing 1 Controller special sub-folder, we can hide it in the tree	
				return kids[0].getChildren();
			else
				return kids;
		}
		else
			return new IUITreeElement[0];
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		children.clear();
		
		getCtmControllers().createSpecialFolders(this, children);
		
		markChildrenCached(true);
	}
	
	public CtmControllerSpecialFolder getSpecialFolder(short type)
	{
		CtmControllerSpecialFolder specialFolder = null;
		for (int i=0; i<children.size() && specialFolder == null; i++)
			if (((CtmControllerSpecialFolder)children.get(i)).type == type)
				specialFolder = (CtmControllerSpecialFolder)children.get(i);
			
		return specialFolder;
	}
	
	public CtmControllerSpecialFolder getFirstSpecialFolder()
	{
		CtmControllerSpecialFolder specialFolder = null;
		
		try
		{
			specialFolder = (CtmControllerSpecialFolder)children.get(0);
		}
		catch (Throwable ignore){}
		
		return specialFolder;
	}

	public String getTypeLabel()
	{
		return "Controller";
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(isConnected() ? (containsRunningTests ? TestEditorImageManager.IMG_HOST_RUNNING : TestEditorImageManager.IMG_HOST) : TestEditorImageManager.IMG_HOST_INVALID);
	}
	
	public String getName()
	{
		return getID();
	}
	
	public String getWorkspace() throws ScapaJapiException
	{
		return workspace == null ? (workspace = getScapaJapiController().getWorkspace()) : workspace;
	}
	
	public String getTreeLabelPath()
	{
		return getName() + (isConnected() ? "" : " (not connected)");
	}
	
	public String getID()
	{
		return host + ":" + port;
	}
	
	public String getHost()
	{
		return host;
	}
	
	public int getPort()
	{
		return port;
	}
	
	public String getUniqueSettingsId()
	{
		return host + "_" + port;
	}
	
	public boolean equals(Object o)
	{
		return o instanceof CtmController && ((CtmController)o).getID().equalsIgnoreCase(getID());
	}
	
	public boolean isVisibleInMinimalTree()
	{
		return super.isVisibleInMinimalTree() && getCtmControllers().getControllers().size() > 1;
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer(super.getInformation());

		try
		{
			info.append("\n\nWorkspace:  " + getWorkspace());
			
			info.append("\n\nDefinition:  A (Scapa) Controller is a service, with an associated Workspace. It implements all of Scapa's testing and automation functionality and provides end-user network-access to that functionality via the ScapaAPI.");
		}
		catch (ScapaJapiException ignore){}
		
		return info.toString();
	}
	
	public void scan(ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		boolean changed = false;
		boolean childrenChanged = false;
		
		boolean connectedOld = connected;
		
		try
		{
			getScapaJapiController();
		}
		catch (ScapaJapiException e){}

		changed = connected != connectedOld;
		childrenChanged = changed;
		
		if (connected && scapaJapiController != null)
		{
			if (!getScapaJapiController().needsUpgrade())
			{	
				if (runningTests != null)
					runningTests = runningTests.getChild(CtmRunningTestsTreeNode.TYPE_WORKSPACE, getWorkspace());
				
				if (!changed)
					changed = runningTests != null ? !containsRunningTests : containsRunningTests;
				
				containsRunningTests = runningTests != null;
				
				handleScanChange(scapaJapiController, changed, childrenChanged, changedNodes, fullScan, pollee, runningTests, autoSelect);
			}
		}
		else if (changed)
		{
			markChildrenCached(false);
			
			if (changedNodes != null)
				changedNodes.add(this);
		}
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		boolean changed = false;
		
		if (runningTests != null)
			runningTests = runningTests.getChild(CtmRunningTestsTreeNode.TYPE_WORKSPACE, getWorkspace());
		
		if (!changed)
			changed = runningTests != null ? !containsRunningTests : containsRunningTests;
		
		containsRunningTests = runningTests != null;
		
		handleScanChange(cntrlr, changed, false, changedNodes, fullScan, pollee, runningTests, autoSelect);
	}

	protected boolean shouldScanChildren(CtmIPollee pollee)
	{
		return isConnected() ? super.shouldScanChildren(pollee) : false;
	}
}
