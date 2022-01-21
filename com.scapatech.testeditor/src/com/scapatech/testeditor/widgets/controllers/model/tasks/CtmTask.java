package com.scapatech.testeditor.widgets.controllers.model.tasks;

import java.util.ArrayList;

import org.eclipse.swt.graphics.Image;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.testeditor.widgets.controllers.model.element.ITestComponentWrapper;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFile;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;
import com.scapatech.utils.document.DocumentHelperException;

public class CtmTask extends CtmFile implements ITestComponentWrapper
{
	protected TEMTestComponent testComponent;
	
	public CtmTask(CtmFolder parent, String name)
	{
		super(parent, name);
	}
	
	public String getTypeLabel()
	{
		return "Task";
	}
	
	public Image getImage()
	{
		try
		{
			return TestEditorImageManager.INSTANCE.getImage(getScapaJapiController().getTaskApplication(getSpecialFolderRelativePath()).toLowerCase());
		}
		catch (ScapaJapiException e)
		{
			return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_COMPONENT);
		}
	}
	
	public TEMTestComponent getTestComponent(ScapaJapiController cntrlr) throws ScapaJapiException, TEMInvalidTestException, DocumentHelperException
	{
		if (testComponent == null)
			testComponent = TEMTestComponent.constructFromTask(getLatestFileContents(cntrlr), getFileBaseName());
		
		return testComponent;
	}
	
	public boolean saveTestComponent() throws ScapaJapiException, TEMInvalidTestException, DocumentHelperException
	{
		boolean saved = false;
		
		if (testComponent != null)
		{
			// TODO implement save function for CtmTask
		}
		
		return saved;
	}
	
	public void getDirtyElements(ArrayList<CtmElement> dirtyElements)
	{
		if (isDirty())
			dirtyElements.add(this);
	}
	
	public int getHint()
	{
		return testComponent == null ? 0 : testComponent.getEditorHint();
	}
}
