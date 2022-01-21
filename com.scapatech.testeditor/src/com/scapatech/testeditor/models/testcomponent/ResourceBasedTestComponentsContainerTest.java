package com.scapatech.testeditor.models.testcomponent;

import java.io.File;

import org.eclipse.core.resources.IContainer;
import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.ResourcesPlugin;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;

public class ResourceBasedTestComponentsContainerTest extends TEMTestComponentsContainerTest
{
	protected IContainer testSuiteContainer;
	protected IContainer taskFileContainer;
	
	public IContainer getTestSuiteContainer()
	{
		return testSuiteContainer;
	}
	
	public IContainer getTaskFileContainer()
	{
		return taskFileContainer;
	}
	
	public void setTaskFileContainer(IContainer container)
	{
		this.taskFileContainer = container;
	}
	
	public void removeChild(TEMElement child)
	{
		super.removeChild(child);
		
		// Remove the file
		IFile file = ResourcesPlugin.getWorkspace().getRoot().getFile(((ResourceBasedTestComponent)child).getFilePath());
		new File(file.getLocation().toString()).delete();
	}
}
