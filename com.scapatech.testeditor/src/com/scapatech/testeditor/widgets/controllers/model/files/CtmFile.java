package com.scapatech.testeditor.widgets.controllers.model.files;

import org.eclipse.swt.graphics.Image;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.TestEditorImageManager;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.widgets.controllers.model.element.CtmElement;
import com.scapatech.utils.Utilities;

public class CtmFile extends CtmElement implements IDirtiable
{
	static final String UI_PREFERENCES = "ui_preferences";
	
	boolean dirty = false;
	
	public CtmFile(CtmFolder parent, String name)
	{
		super(parent, name);
	}
	
	public CtmFolder getParentCtmFolder()
	{
		return (CtmFolder)getParent();
	}
	
	public Image getImage()
	{
		return TestEditorImageManager.INSTANCE.getImage(TestEditorImageManager.IMG_SCAPA_RED);
	}
	
	public String getTypeLabel()
	{
		return "File";
	}
	
	public String getTreeLabel()
	{
		return (isDirty() ? "*":"") + super.getTreeLabel();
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
	
	public final String getLatestFileContents(ScapaJapiController cntrlr) throws ScapaJapiException
	{
		return getCTMRootFolder().getScapaJapiControllerFileContent(cntrlr, getSpecialFolderRelativePath());
	}
	
	public String getFileBaseName()
	{
		String baseName = getName();
		int dotIndex = baseName.lastIndexOf(".");
		if (dotIndex > 0)
			baseName = baseName.substring(0, dotIndex);
		return baseName;
	}
	
	public String getFileExtension()
	{
		String extension = getName();
		int dotIndex = extension.lastIndexOf(".");
		if (dotIndex > 0 && dotIndex < (extension.length() - 1))
			extension = extension.substring(dotIndex + 1);
		else
			extension = null;
		
		return extension;
	}
	
	public String getUniqueSettingsId()
	{
		return Utilities.fileSafeName(getCtmController().getID()) + "\\" + getControllerWorkspaceRelativePath();
	}
}
