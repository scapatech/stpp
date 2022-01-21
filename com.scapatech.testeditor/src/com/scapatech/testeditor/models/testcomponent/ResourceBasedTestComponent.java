package com.scapatech.testeditor.models.testcomponent;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.IPath;
import org.eclipse.core.runtime.Path;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class ResourceBasedTestComponent extends TEMTestComponent
{
	protected Path filePath;
	
	public ResourceBasedTestComponent(TEMElement parent) 
	{
		super(parent);
	}
	
	public IPath getFilePath()
	{
		return filePath;
	}
	
	public void setFilePath(Path filePath)
	{
		 this.filePath = filePath;
	}
	
	protected IPath getFileBackupPath()
	{
		if (getFilePath() != null)
		{
			IPath path = getFilePath();
			
			String base = "." + path.lastSegment() + "~";
	
			path = path.removeLastSegments(1);
			
			return path.append(base);
		}
		return null;
	}
	
	protected void backup() throws FileNotFoundException, IOException
	{
		if (getFilePath() != null)
		{
			File source = new File(ResourcesPlugin.getWorkspace().getRoot().getLocation() + getFilePath().toString());
			File target = new File(ResourcesPlugin.getWorkspace().getRoot().getLocation() + getFileBackupPath().toString());
			
			if (target.exists())
			{
				target.delete();
				target.createNewFile();
			}
	
			FileReader reader = new FileReader(source);
			FileWriter writer = new FileWriter(target);
	
			int c = reader.read();
			while (c != -1)
			{
				writer.write(c);
				c = reader.read();
			}
			
			reader.close();
			writer.close();
		}
	}
	
	public void save() throws TEMInvalidTestException, DocumentHelperException
	{
		String methodDesc = getClass().getSimpleName() + "::save()";

		if (getFilePath() != null)
		{
			try
			{
				backup();
	
				(new DocumentHelper()).storeDocument(getDomElement().getOwnerDocument(), ResourcesPlugin.getWorkspace().getRoot().getLocation() + getFilePath().toString());
				
				backup();
			}
			catch (FileNotFoundException e)
			{
				TestEditorPlugin.logError(methodDesc, "Save Failed", e);
			}
			catch (IOException e)
			{
				TestEditorPlugin.logError(methodDesc, "Save Failed", e);
			}
		}
		else
			throw new TEMInvalidTestException(methodDesc + " - file path is not set");
	}
	
	public void restore() throws TEMInvalidTestException, DocumentHelperException
	{
		if ((new File(ResourcesPlugin.getWorkspace().getRoot().getLocation() + getFileBackupPath().toString())).exists())
			setDomElement(((new DocumentHelper()).fetchScapaDocFromXMLContainer(ResourcesPlugin.getWorkspace().getRoot().getLocation() + getFileBackupPath().toString(), true)).getDocumentElement());
		else
			throw new TEMInvalidTestException("Backup file not found");
	}

	public void refreshFromFile() throws TEMInvalidTestException, DocumentHelperException
	{
		if ((new File(ResourcesPlugin.getWorkspace().getRoot().getLocation() + getFilePath().toString())).exists())
			setDomElement(((new DocumentHelper()).fetchScapaDocFromXMLContainer(ResourcesPlugin.getWorkspace().getRoot().getLocation() + getFilePath().toString(), true)).getDocumentElement());
		else
			throw new TEMInvalidTestException("TestComponent '" + name + "' is based on the file '" + getFilePath() + "' which cannot be found.");
	}
	
	public String getUniqueID()
	{
		return Utilities.cleanForSea(getFilePath().toOSString());
	}
}
