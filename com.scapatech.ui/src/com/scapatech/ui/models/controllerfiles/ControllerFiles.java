package com.scapatech.ui.models.controllerfiles;

import java.util.Hashtable;

import org.eclipse.swt.graphics.Image;

import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;

public abstract class ControllerFiles extends ControllerFolder
{
	ScapaJapiController controller;
	
	protected transient Hashtable <String,String> lastFolders = new Hashtable<String,String>();
	protected transient Hashtable <String,String> lastFiles = new Hashtable<String,String>();
	
	public ControllerFiles(ScapaJapiController controller)
	{
		this(controller, "Controller Files");
	}
	
	public ControllerFiles(ScapaJapiController controller, String name)
	{
		super(null, name);
		this.controller = controller;
	}
	
	public ScapaJapiController getController()
	{
		return controller;
	}
	
	public ControllerFiles getControllerFiles()
	{
		return this;
	}
	
	protected String getPath(String path)
	{
		return path;
	}
	
	public final String [] getFolders(String folder)
	{
		String [] result = new String[0];
		
		try
		{
			String folders = lastFolders.get(folder);
			
			if (folders == null)
			{
				folders = getControllerFolders(folder);
				lastFolders.put(folder, folders);
			}
			
			if (folders != null && folders.length() > 0)
				result = folders.split(",");
		}
		catch (ScapaJapiException e)
		{
			e.printStackTrace();
		}
		
		return result;
	}
	
	
	public final String [] getFiles(String folder)
	{
		String [] result = new String[0];
		
		try
		{
			String files = lastFiles.get(folder);
			
			if (files == null)
			{
				files = getControllerFiles(folder);
				lastFiles.put(folder, files);
			}
						
			if (files != null && files.length() > 0)
				result = files.split(",");
		}
		catch (ScapaJapiException e)
		{
			e.printStackTrace();
		}
		
		return result;
	}
	
	public final String getFileContents(String path)
	{
		String result = "";
		try
		{
			result = getControllerFile(path);
		}
		catch (ScapaJapiException e)
		{
			e.printStackTrace();
		}
		return result;
	}
	
	public boolean hasChanged(String path, boolean fullScan) throws ScapaJapiException
	{
		boolean changed = false;
	
		String currentFiles = lastFiles.get(path);
		String currentFolders = lastFolders.get(path);
		String latestFiles = getControllerFiles(path);
		String latestFolders = getControllerFolders(path);
		
		if (currentFolders == null || !currentFolders.equals(latestFolders))
		{
			changed = true;
			lastFolders.remove(path);
			lastFolders.put(path, latestFolders);
		}

		if (currentFiles == null || !currentFiles.equals(latestFiles))
		{
			changed = true;
			lastFiles.remove(path);
			lastFiles.put(path, latestFiles);
		}
		
		if (!changed || fullScan)
		{
			String [] subFolders = getFolders(path);
			
			for (int i=0; i<subFolders.length && (!changed || fullScan); i++)
				if (hasChanged((path == null || path.trim().length() == 0 ? "" : path + "\\") + subFolders[i], fullScan) && !changed)
					changed = true;
		}
		
		return changed;
	}
	
	public abstract String getControllerFolders(String folder) throws ScapaJapiException;
	
	public abstract String getControllerFiles(String folder) throws ScapaJapiException;
	
	public abstract String getControllerFile(String path) throws ScapaJapiException;
	
	public abstract Image getFileImage();
}
