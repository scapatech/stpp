package com.scapatech.testbench.model;

import java.io.File;
import java.io.IOException;
import java.util.EventObject;

import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Display;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMFileBasedTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.ui.ScapaUIImageManager;
import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.file.FileSelection;
import com.scapatech.utils.document.DocumentHelperException;

public class TestbenchFileProvider extends TestbenchProviderAdapter
{
	File file;
	
	boolean dirty;
	
	public TestbenchFileProvider() throws TEMInvalidTestException, DocumentHelperException
	{
		this("com.scapatech.scapapapi");
	}
	
	public TestbenchFileProvider(String application) throws TEMInvalidTestException, DocumentHelperException
	{
		TEMTestComponentsContainerTest test = new TEMTestComponentsContainerTest();
		TEMFileBasedTestComponent testComponent = new TEMFileBasedTestComponent(test);
		test.addChild(testComponent);
		
		testComponent.setName("Untitled");
		testComponent.setApplicationName(application);
		
		markDirty();
		
		model = testComponent;
		
		commandStack.addCommandStackListener(this);
	}
	
	public TestbenchFileProvider(File file) throws TEMInvalidTestException, DocumentHelperException
	{
		this.file = file;
		
		TEMTestComponentsContainerTest test = new TEMTestComponentsContainerTest();
		TEMFileBasedTestComponent testComponent = new TEMFileBasedTestComponent(test);
		test.addChild(testComponent);
		
		testComponent.setName("Untitled");
		
		if (file != null && file.exists() && file.length() > 0)
		{
			String name = file.getName();
			
			if (name.indexOf(".") > 0)
				name = name.substring(0, name.lastIndexOf("."));
			
			testComponent.setFile(file);
			testComponent.refreshFromFile();
			testComponent.setName(name);
		}
		else
			markDirty();

		model = testComponent;
		
		commandStack.addCommandStackListener(this);
	}
	
	public File getFile()
	{
		return file;
	}
	
	public void setFile(File file)
	{
		this.file = file;
	}
	
	public Image getImage()
	{
		return ScapaUIPlugin.imageManager.getImage(ScapaUIImageManager.IMG_DEFAULT);
	}
	
	public String getDescription()
	{
		if (file == null)
			return "Untitled";
		else
		{
			String name = file.getName();
			
			if (name.indexOf(".") > 0)
				name = name.substring(0, name.lastIndexOf("."));
			
			return name + " - " + file.getPath();
		}
	}
	
	public String getShortDescription()
	{
		if (file == null)
			return getDescription();
		else
			return file.getName();
	}
	
	public void commandStackChanged(EventObject event)
	{
		try
		{
			saveModelToFile();
		}
		catch (Throwable t)
		{
			t.printStackTrace();
		}
	}
	
	public void saveModelToFile() throws IOException, DocumentHelperException, TEMInvalidTestException
	{
		if (file == null)
		{
			file = FileSelection.createLocalFile(Display.getDefault().getActiveShell(), "Save As...", null, new String[]{"*.task"}, null);
			
			if (file.exists())
				if (!MessageDialog.openQuestion(Display.getDefault().getActiveShell(), "Confirm Overwrite", "File - '" + file.getPath() + "' already exists!\n\nAre you sure you want to overwrite it?"))
					file = null;
		}
		
		if (file != null && getModel() instanceof TEMFileBasedTestComponent)
			((TEMFileBasedTestComponent)getModel()).setFile(file);
		
		if (file != null)
		{
			getModel().save();
			
			clearDirty();
		}
	}
	
	public void markDirty()
	{
		dirty = true;
	}
	
	public void clearDirty()
	{
		dirty = false;
	}
	
	public boolean isDirty()
	{
		return dirty;
	}
}