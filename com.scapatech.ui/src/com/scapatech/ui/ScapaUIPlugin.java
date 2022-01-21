/*******************************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited.
 *
 * Contributors:
 *    Neil Sanderson - initial API and implementation
 *******************************************************************************/
package com.scapatech.ui;

import java.beans.PropertyChangeSupport;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.resource.ImageRegistry;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

import com.scapatech.ui.iui.model.adapter.OrchestrationCache;
import com.scapatech.ui.widgets.Debugger;

public class ScapaUIPlugin extends AbstractUIPlugin
{
	public static final String ID = "com.scapatech.ui";
	
	public static final String [] BENCHMARK_FILE_EXTENSIONS = new String []{"test"};
	
	public static Debugger DBG = new Debugger(ID);
	
	private static ScapaUIPlugin plugin;
	private ResourceBundle resourceBundle;	
	public static ScapaUIImageManager imageManager = ScapaUIImageManager.INSTANCE;
	
	OrchestrationCache choreographyCache;
	
	public ScapaUIPlugin() 
	{
		if (plugin == null)
			plugin = this;
		
		imageManager.initialize("icons/full/", this, ID);
	}
	
	public ImageRegistry createImageRegistry()
	{
		//imageManager.initialize("icons/full/", this, ID);
		return super.createImageRegistry();
	}
	
	public static String getPluginId()
	{
		return ID;
	}
	
	public static ScapaUIPlugin getDefault() 
	{
		return plugin;
	}
	
	public void start(BundleContext context) throws Exception 
	{
		super.start(context);
		plugin = this;
	}

	public void stop(BundleContext context) throws Exception 
	{
		plugin = null;
		super.stop(context);
	}

	public ResourceBundle getResourceBundle() 
	{
		return resourceBundle;
	}
	
	private void loadResourceBundle() 
	{
		if (resourceBundle == null)
			resourceBundle = Platform.getResourceBundle(getBundle());
	}
	
	public static boolean isValidBenchmarkFileExtension(String ext)
	{
		for (int i=0; i<BENCHMARK_FILE_EXTENSIONS.length; i++)
			if (ext.equalsIgnoreCase(BENCHMARK_FILE_EXTENSIONS[i]))
				return true;
		return false;
	}
	
	public OrchestrationCache getChoreographyCache()
	{
		if (choreographyCache == null)
			choreographyCache = new OrchestrationCache();
		
		return choreographyCache;
	}
	
	public static String getString(String key) 
	{
		getDefault().loadResourceBundle();
		try
		{
			String ret = getDefault().resourceBundle.getString(key);
			if (ret == null) return key;
			return ret;
		}
		catch (NullPointerException e)
		{
			return key;
		}
		catch (MissingResourceException e)
		{
			return key;
		}
		catch (Throwable t)
		{
			return key;
		}
	}
	
	public static String getString(String key, String arg)
	{
		getDefault().loadResourceBundle();
		return getString(key, new String[]{arg});
	}
	
	public static String getString(String key, String[] args)
	{
		getDefault().loadResourceBundle();
		
		Object o1 = getDefault();
		Object o2 = getDefault().resourceBundle;

		return replaceString(getDefault().resourceBundle.getString(key),args);
	}
	
	private static String replaceString(String key, String[] args) 
	{
		StringBuffer sb = new StringBuffer(key);

		for (int i = 0; i < args.length; i++) 
		{
			if (args[i] == null) continue;

			String search = "%"+(i+1);
			int searchlen = search.length();

			int n = indexOf(sb,search,0);	
			while (n != -1) 
			{
				sb.replace(n,n+searchlen,args[i]);
				n = indexOf(sb,search,n);
			}
		}
		
		return sb.toString();
	}
	
	private static int indexOf(StringBuffer in, String str, int fromIndex)
	{
		if(in == null)
			return -1;
		
		if(str == null)
			str = "";
			
		int lengthIn = in.length();
		int lengthStr = str.length();

		if(lengthIn < lengthStr)
			return -1;

		if(fromIndex > lengthIn)
		{
			if (lengthIn == 0 && fromIndex == 0 && lengthStr == 0)
				return 0;
			return -1;
		}
		
		if(fromIndex < 0)
			fromIndex = 0;
			
		if(lengthStr == 0)
			return fromIndex;
			
		int strPos = 0;
		for(int i=fromIndex; i<lengthIn; i++)
		{
			if(in.charAt(i) == str.charAt(strPos))
			{
				strPos++;
				if(strPos == lengthStr)
					return i-lengthStr+1;
			}
			else
				strPos = 0;	
		}
		
		return -1;
	}
	
	public static void fireModelChangeEvent(PropertyChangeSupport pcsDelegate, String id, Object oldValue, Object newValue)
	{
		Display.getDefault().syncExec(new EventFirer(pcsDelegate, id, oldValue, newValue));
	}
	
	static class EventFirer implements Runnable
	{
		PropertyChangeSupport pcsDelegate;
		String id;
		Object oldVal, newVal;
		
		public EventFirer(PropertyChangeSupport pcsDelegate, String id, Object oldVal, Object newVal)
		{
			this.pcsDelegate = pcsDelegate;
			this.id = id;
			this.oldVal = oldVal;
			this.newVal = newVal;
		}
		
		public void run()
		{
			pcsDelegate.firePropertyChange(id, oldVal, newVal);
		}
	}
}