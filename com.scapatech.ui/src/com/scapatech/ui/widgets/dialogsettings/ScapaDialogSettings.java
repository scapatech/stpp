package com.scapatech.ui.widgets.dialogsettings;

import java.io.File;
import java.io.IOException;

import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.dialogs.DialogSettings;
import org.eclipse.jface.dialogs.IDialogSettings;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.utils.Utilities;

public class ScapaDialogSettings
{
	protected String uniqueId;
	protected IDialogSettingsProvider provider;
	
	public ScapaDialogSettings(IDialogSettingsProvider provider, String uniqueId)
	{
		this.provider = provider;
		this.uniqueId = uniqueId;
	}
	
	protected IDialogSettingsProvider getProvider()
	{
		return provider;
	}
	
	protected String getUniqueId()
	{
		return uniqueId == null ? getProvider().getClass().getSimpleName() : uniqueId;
	}

	protected String getDialogSettingsFileName()
	{
		try
		{
			return Platform.getStateLocation(ScapaUIPlugin.getDefault().getBundle()).append(getUniqueId() + ".xml").toOSString();
		}
		catch (Exception e){}
		return "";
	}
	
	protected String getDialogSettingsSectionName()
	{
		String id = getUniqueId();
		
		int lastSeparatorIndex = id.lastIndexOf("\\");
		
		return lastSeparatorIndex >= 0 && lastSeparatorIndex < (id.length() - 1) ? id.substring(lastSeparatorIndex + 1) : id;
	}
	
	public boolean settingsFileExists()
	{
		return new File(getDialogSettingsFileName()).exists();
	}
	
	public void open()
	{
		try
		{
			IDialogSettings settings = new DialogSettings(getDialogSettingsSectionName());
			try
			{
				settings.load(getDialogSettingsFileName());
			}
			catch (IOException e){}
			provider.putDialogSettings(settings);
		}
		catch (Exception e)
		{
			e.printStackTrace();
			//ScapaUIPlugin.DBG.logVisibleInfo(e, getDialogSettingsFileName() + " " + ScapaUIPlugin.getString("PROBLEM"), false);
		}
	}
	
	public void save()
	{
		try
		{
			IDialogSettings settings = new DialogSettings(getDialogSettingsSectionName());

			String path = getDialogSettingsFileName();
			
			try
			{
				settings.load(path);
			}
			catch (IOException e){}

			provider.getDialogSettings(settings);
			
			File f = new File(path);
			if (!f.getParentFile().exists())
				Utilities.stringToFile(f, "");	//f.getParentFile().mkdirs();
				
			settings.save(path);
		}
		catch (Throwable t)
		{
			ScapaUIPlugin.DBG.warning(getDialogSettingsFileName() + " " + ScapaUIPlugin.getString("ERROR"), t);			
		}
	}
	
	public static String get(IDialogSettings settings, String key, String defaultValue)
	{
		try
		{
			if (settings != null)
			{
				String result = settings.get(key);
				return result == null ? defaultValue : result;
			}
		}
		catch (Exception e){}
		
		return defaultValue;
	}

	public static int getInt(IDialogSettings settings, String key, int defaultValue)
	{
		try
		{
			if (settings != null && settings.get(key) != null)			
				return settings.getInt(key);
		}
		catch (Exception e){}
		
		return defaultValue;
	}
	
	public static long getLong(IDialogSettings settings, String key, long defaultValue)
	{
		try
		{
			if (settings != null && settings.get(key) != null)			
				return settings.getLong(key);
		}
		catch (Exception e){}
		
		return defaultValue;
	}
	
	public static boolean getBoolean(IDialogSettings settings, String key, boolean defaultValue)
	{
		try
		{
			if (settings != null && settings.get(key) != null)
				return settings.getBoolean(key);
		}
		catch (Exception e){}
		
		return defaultValue;
	}
	
	public static double getDouble(IDialogSettings settings, String key, double defaultValue)
	{
		try
		{
			if (settings != null && settings.get(key) != null)			
				return settings.getDouble(key);
		}
		catch (Exception e){}
		
		return defaultValue;
	}
}
