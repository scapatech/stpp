package com.scapatech.testbench;

import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.resource.ImageDescriptor;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

import com.scapatech.testbench.model.ITestbenchProvider;
import com.scapatech.testbench.model.TestbenchFileProvider;

/**
 * The activator class controls the plug-in life cycle
 */
public class TestbenchPlugin extends AbstractUIPlugin
{
	public static final String PLUGIN_ID = "com.scapatech.testbench"; //$NON-NLS-1$

	private static TestbenchPlugin plugin;
	
	private ResourceBundle resourceBundle;
	
	public static TestbenchImageManager imageManager = TestbenchImageManager.INSTANCE;
	
	TestbenchFileProvider provider;
	
	public TestbenchPlugin() 
	{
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

	public static TestbenchPlugin getDefault() 
	{
		return plugin;
	}

	public static ImageDescriptor getImageDescriptor(String path) 
	{
		return imageDescriptorFromPlugin(PLUGIN_ID, path);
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
	
	public TestbenchFileProvider getProvider()
	{
		return provider;
	}

	public void setProvider(TestbenchFileProvider provider)
	{
		this.provider = provider;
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
	}
	
	public static String getString(String key, String arg)
	{
		getDefault().loadResourceBundle();
		return getString(key, new String[]{arg});
	}
	
	public static String getString(String key, String[] args)
	{
		getDefault().loadResourceBundle();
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
	
}
