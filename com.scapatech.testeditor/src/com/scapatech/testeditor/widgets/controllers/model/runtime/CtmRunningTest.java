package com.scapatech.testeditor.widgets.controllers.model.runtime;

import org.eclipse.swt.graphics.Image;

import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFile;
import com.scapatech.testeditor.widgets.controllers.model.files.CtmFolder;

public class CtmRunningTest extends CtmFile
{
	public CtmRunningTest(CtmFolder parent, String name)
	{
		super(parent, name);
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_RUN_RUNNING);
	}
}
