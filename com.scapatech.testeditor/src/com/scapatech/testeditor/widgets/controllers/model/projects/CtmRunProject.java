package com.scapatech.testeditor.widgets.controllers.model.projects;

import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Set;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.widgets.controllers.model.CtmIPollee;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.testeditor.widgets.controllers.model.projects.tests.CtmTest;
import com.scapatech.testeditor.widgets.controllers.model.runningtests.CtmRunningTestsTreeNode;
import com.scapatech.ui.iui.element.IUITreeElement;

public class CtmRunProject extends CtmProject
{
	public CtmRunProject(CtmFolder parent, String name)
	{
		super(parent, name);
	}
	
	protected int cacheChildrenCount() throws ScapaJapiException
	{
		return getLatestTestsCount(getScapaJapiController());
	}
	
	protected void cacheChildren() throws ScapaJapiException
	{
		// Any local Tests that are 'dirty' take precedence (in our local model) over the latest versions on the Controller, even if they've been deleted on the Controller.
		
		Hashtable<String, CtmTest> dirtyChildren = new Hashtable<String, CtmTest>();
		Set<String> dirtyIds;
		CtmTest test;
		
		// Cache the dirty Tests
		for (int i=0; i<children.size(); i++)
			if ((test = (CtmTest)children.get(i)).isDirty())
				dirtyChildren.put(test.getName(), test);
		dirtyIds = dirtyChildren.keySet();

		// Clear the local model
		children.clear();
		
		// Create the new local model...
		
		String [] tests = getLatestTests(getScapaJapiController());
		String testId;
		for (int i=0; i<tests.length; i++)
		{
			testId = tests[i];
			
			if (dirtyIds.contains(testId))
			{
				children.add(dirtyChildren.get(testId));	// Either re-insert the existing, 'dirty' tests...
				dirtyIds.remove(testId);
			}
			else
				children.add(new CtmTest(this, testId));	// ...or create fresh ones from the latest Controller versions
		}
		
		// Finally, re-insert any that may have been deleted on the Controller.
		String[] remotelyDeleted = dirtyIds.toArray(new String[dirtyIds.size()]);
		for (int i=0; i<remotelyDeleted.length; i++)
			children.add(dirtyChildren.get(remotelyDeleted[i]));

		markChildrenCached(true);
	}
	
	private final String [] getLatestTests(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTests(getName());
	}
	
	private final int getLatestTestsCount(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return cntrlr.projectGetTestsCount(getName());
	}

	public CtmTest getTest(String name)
	{
		CtmTest test = null;
		
		for (int i=0; i<children.size() && test == null; i++)
		try
		{
			test = ((CtmTest)children.get(i)).getName().equals(name) ? (CtmTest)children.get(i) : test; 
		}
		catch (ClassCastException ignore){}
		
		return test;
	}
	
	public ArrayList<String> getTestNames()
	{
		ArrayList<String> names = new ArrayList<String>();
		
		for (int i=1; i<children.size(); i++)
		try
		{
			names.add(((CtmTest)children.get(i)).getName()); 
		}
		catch (ClassCastException ignore){}
		
		return names;
	}
	
	public void scan(ScapaJapiController cntrlr, ArrayList<CtmElement> changedNodes, boolean fullScan, CtmIPollee pollee, CtmRunningTestsTreeNode runningTests, ArrayList<CtmElement> autoSelect) throws ScapaJapiException
	{
		boolean changed = false;
		
		if (!(changed = getLatestTestsCount(cntrlr) != childrenCountCache) && shouldScanChildren(pollee))
		{
			String [] tests = getLatestTests(cntrlr);
			
			if (!(changed = tests.length != children.size()))
				for (int i=0; i<children.size() && !changed; i++)
				{
					IUITreeElement child = children.get(i); 
	
					if (!(changed = !(child instanceof CtmTest)))
						changed = !((CtmElement)child).getName().equals(tests[i]);
				}
		}
		
		handleScanChange(cntrlr, changed, changed, changedNodes, fullScan, pollee, runningTests, autoSelect);
	}
	
	public String getInformation()
	{
		StringBuffer info = new StringBuffer(super.getInformation());
		
		try
		{
			info.append("\n\nProject Folder - " + getCtmController().getScapaJapiController().getWorkspace() + "\\" + getControllerWorkspaceRelativePath());
			
			info.append("\n\nProject Database - " + getCtmController().getScapaJapiController().getWorkspace() + "\\" + getControllerWorkspaceRelativePath() + "\\.prj");
			
			info.append("\n\nA Project is a logical container for a collection of inter-related artefacts (Scenarios, Workflows, Tests, Snapshots, and Runs) which collectively provide a complete testing and automation framework/toolset.");
		}
		catch (ScapaJapiException e)
		{
			
		}
		
		return info.toString();
	}
	
}
