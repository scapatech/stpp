package com.scapatech.ui.iui.properties;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.Path;
import org.w3c.dom.Element;

import com.scapatech.ui.widgets.file.FileSelection;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.iui.properties.UITextProperty;

public class IFileProperty extends UITextProperty
{
	// TODO add support for choosing directories-only, files-only, or directories and files
	
	static ArrayList<Character> separators = new ArrayList<Character>();
	static
	{
		separators.add(new Character(','));
		separators.add(new Character(';'));
		separators.add(new Character(':'));
		separators.add(new Character(' '));
		separators.add(new Character('\t'));
		separators.add(new Character('|'));
		separators.add(new Character('/'));
		separators.add(new Character('\\'));
	}
	
	String [] extensions;
	
	public IFileProperty(String name, String value, String defaultValue, String description, String attributeName)
	{
		super(name, value, defaultValue, description, attributeName);
	}

	public IFileProperty(String name, String value, String defaultValue, String description, String attributeName, String extensions)
	{
		this(name, value, defaultValue, description, attributeName);
		
		setExtensions(extensions);
	}

	public IFileProperty(String name, String value, String defaultValue, String description, String attributeName, String [] extensions)
	{
		this(name, value, defaultValue, description, attributeName);
		
		setExtensions(extensions);
	}
	
	public void setExtensions(String [] extensions)
	{
		if (extensions != null)
			this.extensions = extensions;
	}
	
	public void setExtensions(String commaSeparatedExtensions)
	{
		if (commaSeparatedExtensions != null)
		{
			if (commaSeparatedExtensions.trim().length() > 0)
			{
				List extensionsList = new ArrayList();
				StringBuffer buffy = new StringBuffer();
				
				char [] chars = commaSeparatedExtensions.toCharArray();
				
				for (int i=0; i<chars.length; i++)
				{
					if (separators.contains(new Character(chars[i])))
					{
						String ext = buffy.toString();
						if (ext.trim().length() > 0)
							extensionsList.add(ext);
						
						buffy = new StringBuffer();
					}
					else
					{
						buffy.append(chars[i]);
						
					}
				}
				
				String ext = buffy.toString();
				if (ext.trim().length() > 0)
					extensionsList.add(ext);
				
				extensions = new String[extensionsList.size()];
				
				for (int i=0; i<extensions.length; i++)
				{
					extensions[i] = (String)extensionsList.get(i);
				}
			}
		}
	}
	
	public String [] getExtensions()
	{
		return extensions;
	}
	
	public UITextProperty clone()
	{
		IFileProperty clone = new IFileProperty(getName(), getValue(), getDefaultValue(), getDescription(), getAttributeName());
		cloneGenericProperties(clone);
		return clone;
	}
	
	
	public void persistTo(Element element)
	{
		if (!getTransient())
			element.setAttribute(getAttributeName(), presentation2Storage(getValue()));

		//element.setAttribute(getAttributeName(), getValue());
	}
	
	public void retrieveFrom(Element element)
	{
		if (!getTransient())
			setValue(storage2Presentation(DocumentHelper.getDomAttribute(element, getAttributeName(), getDefaultValue())));

		//setValue(XMLUtil.getDomAttribute(element, getAttributeName(), getDefaultValue()));
	}
	
	private String presentation2Storage(String presentation)
	{
		try
		{
			if (presentation.trim().length() == 0)
				return presentation;
			
			IFile iFile = FileSelection.string2IFile(presentation);
			
			if (iFile.getLocation() != null)	// Its a file in the workspace
				return iFile.getFullPath().toString();
			else								// Its not a file in the workspace
				return presentation;
		}
		catch (Exception e)
		{
			return presentation;
		}
	}

	private String storage2Presentation(String storage)
	{
		try
		{
			IFile f = ResourcesPlugin.getWorkspace().getRoot().getFile(new Path(storage));
	
			if (f.getLocation() != null)	// Its a file in the workspace
				return FileSelection.iFile2String(f);
			else							// Its not a file in the workspace
				return storage;
		}
		catch (Exception e)
		{
			return storage;
		}
	}
}