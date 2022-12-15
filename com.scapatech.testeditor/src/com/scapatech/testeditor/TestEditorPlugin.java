/**********************************************************************
 * Copyright (c) 2003 Hyades project.
 * All rights reserved.   This program and the accompanying materials
 * are made available under the terms of the Common Public License v0.5
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/cpl-v05.html
 * 
 * Contributors: 
 * IBM - Initial API and implementation
 **********************************************************************/

package com.scapatech.testeditor;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.util.ResourceBundle;

import org.eclipse.core.runtime.IProduct;
import org.eclipse.core.runtime.Platform;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.commands.ICommandService;
import org.eclipse.ui.plugin.AbstractUIPlugin;
import org.osgi.framework.BundleContext;

import com.scapatech.controller.testeditmodel.TEMUseageException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.testeditor.models.dirtiable.IEditorFrame;
import com.scapatech.testeditor.properties.HTTPPropertyManager;
import com.scapatech.testeditor.properties.WebPropertyManager;
import com.scapatech.testeditor.widgets.controllers.model.CtmController;
import com.scapatech.ui.widgets.Debugger;
import com.scapatech.ui.widgets.dialogs.PwdDialog;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.FileLogger;

/**
 * The main plugin class.
 */
public class TestEditorPlugin extends AbstractUIPlugin
{
	public static Debugger DBG = new Debugger("com.scapatech.testeditor");
	
	public static final String SCAPA_TESTSUITE_DESC = "com.scapatech.hyades.testsuite";
	public static final String SCAPA_TESTCASE_DESC = "com.scapatech.hyades.testcase";
	
	public static TestEditorImageManager img = TestEditorImageManager.INSTANCE;
	
	public static FileLogger debugger;
	
	private static TestEditorPlugin plugin;
	private ResourceBundle resourceBundle;
	
	boolean showScapaPAPI = false;
	
	static RGB SCAPA_DISABLED_BACKGROUND_RGB = new RGB(245,245,250); // light blueish grey
	
	public static Color SCAPA_ENABLED_BACKGROUND;
	public static Color SCAPA_DISABLED_BACKGROUND;
	
	public void start(BundleContext context) throws Exception 
	{
		super.start(context);
		
		String logFileName = null;
		
		IProduct product = Platform.getProduct();
		if (product != null)
		{
			String tmp = product.getName();
			
			if (tmp != null && !tmp.equals(""))
				logFileName = tmp;
		}
		
		if (logFileName == null)
			logFileName = getPluginId();
		
		logFileName = Utilities.removeSpaces(logFileName);

		debugger = new FileLogger(logFileName);
		//debugger.setLogLevel(Logger.DEBUG);
		
		if (DBG.check("stdout2file"))
		{
			try
			{
				System.setOut(new PrintStream(new FileOutputStream(new FileLogger(logFileName + "_StdOut").getFile(), true)));
				System.setErr(new PrintStream(new FileOutputStream(new FileLogger(logFileName + "_StdErr").getFile(), true)));
			}
			catch (Exception e)
			{
				logError(getClass().getSimpleName() + ".start", "Unexpected exception redirecting StdOut and StdErr streams to file", e);
			}
		}

		
		String[] args = Platform.getCommandLineArgs();
		for (int i=0; i<args.length && !showScapaPAPI; i++)
			showScapaPAPI = args[i].equalsIgnoreCase("-showScapaPAPI");
		
		Utilities.setStdPath(Utilities.getEnvironmentVariable(Utilities.SCAPA_ROOT_ENVAR, null));
		
		populatePreferenceStore();
		
		img.addApplicationImages();
		
		SCAPA_ENABLED_BACKGROUND = Display.getDefault().getSystemColor(SWT.COLOR_LIST_BACKGROUND);
		SCAPA_DISABLED_BACKGROUND = new Color(Display.getDefault(), SCAPA_DISABLED_BACKGROUND_RGB);
		//SCAPA_DISABLED_BACKGROUND = SCAPA_ENABLED_BACKGROUND;
	}
	
	public void stop(BundleContext context) throws Exception
	{
		debugger.close();
		
		SCAPA_DISABLED_BACKGROUND.dispose();
		
		super.stop(context);
	}

	/**
	 * The constructor.
	 */
	public TestEditorPlugin()
	{
		super();
		
		plugin = this;

		DBG.setPlugin(this);
		
		try 
		{
			img.initialize("icons/full/",this,"com.scapatech.testeditor");
			img.addImages();
		}
		catch (Exception e) 
		{
			logError(getClass().getSimpleName() + "::Constructor", "Unexpected exception while initialising image manager", e);
		}
	}
	
	/**
	 * Returns the shared instance.
	 */
	public static TestEditorPlugin getDefault()
	{
		return plugin;
	}

	/**
	 * 
	 * @return plugin id
	 */
	public static String getPluginId() 
	{
		return getDefault().getBundle().getSymbolicName();
	}
	
	public boolean showScapaPAPI()
	{
		return showScapaPAPI;
	}
	
	/**
	 * Returns the plugin's resource bundle,
	 */
	public ResourceBundle getResourceBundle() 
	{
		if (resourceBundle == null) 
			resourceBundle = Platform.getResourceBundle(getBundle());

		return resourceBundle;
	}
	
	/**
	 * 
	 * @param key property key
	 * @return the string associated woth this key
	 */
	public static String getString(String key) 
	{
		try
		{
			if (getDefault().resourceBundle == null) {
				getDefault().resourceBundle = Platform.getResourceBundle(getDefault().getBundle());
			}
			return getDefault().resourceBundle.getString(key);
		}
		catch (Exception e)
		{
			debugger.debug(getDefault().getClass().getSimpleName() + ".getString(" + key + ")", "String localisation failed");
			return key;
		}
	}
	
	/**
	 * Returns the string value associate to a given key.  The key is passed to
	 * each resource bundle in the order they are retrieve by the 
	 * {@link #iterator()} method.
	 * 
	 * <p>The <code>arg</code> string defined replaces the %1 
	 * variable defined in the file's values.
	 * 
	 * <p>Example: If the value associated to the key <code>"a"</code> is 
	 * <code>"%0 %1 %2 %3 %4"</code> and arg is <code>"v1"</code>,
	 * the return of this method is <code>"%0 v1  %2 %3 %4"</code>.
	 * 
	 * @param key
	 * @param arg
	 * @return String
	 * @throws java.util.MissingResourceException if the key is not in the file
	 * @throws NullPointerException if key is null
	 */
	public static String getString(String key, String arg)
	{
		return getString(key,new String[]{arg});
	}	
	
	/**
	 * Returns the string value associate to a given key.  The key is passed to
	 * each resource bundle in the order they are retrieve by the 
	 * {@link #iterator()} method.
	 * 
	 * <p>The strings defined in <code>args</code> replaces the %n (where n>=1) 
	 * variables defined in the file's values.
	 * 
	 * <p>Example: If the value associated to the key <code>"a"</code> is 
	 * <code>"%0 %1 %2 %3 %4"</code> and args is <code>{"v1", null, "v3"}</code>,
	 * the return of this method is <code>"%0 v1  v3 %4"</code>.
	 * 
	 * @param key
	 * @param args
	 * @return String
	 * @throws java.util.MissingResourceException if the key is not in the file
	 * @throws NullPointerException if key is null
	 */
	public static String getString(String key, String[] args)
	{
		try
		{
			if (getDefault().resourceBundle == null) {
				getDefault().resourceBundle = Platform.getResourceBundle(getDefault().getBundle());
			}
			return replaceString(getDefault().resourceBundle.getString(key),args);
		}
		catch (Exception e)
		{
			logWarning(getDefault().getClass().getSimpleName() + "::getString(" + key + ")", "String localisation failed");
			return key;
		}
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
			while (n != -1) {
				sb.replace(n,n+searchlen,args[i]);
				n = indexOf(sb,search,n);
			}
		}
		
		return sb.toString();
	}
	
	public static int indexOf(StringBuffer in, String str, int fromIndex)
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
	
	public void populatePreferenceStore() throws FileNotFoundException, IOException
	{
		String methodDesc = getClass().getSimpleName() + "::populatePreferenceStore()";
		
		try
		{
			//set oracle forms default values.
			getPreferenceStore().setDefault("ORACLE_FORMS_CAPTURE_PORT", "19191");
			getPreferenceStore().setDefault("ORACLE_FORMS_CONNECT_MODE", "socket");
			getPreferenceStore().setDefault("ORACLE_FORMS_DEBUG_CAPTURE_TO_FILE", false);
			String default_in_dir = Utilities.stdPath("applications\\com.scapatech.oracle.forms\\debug\\capture");
			getPreferenceStore().setDefault("ORACLE_FORMS_DEBUG_FILE_URI_CAPTURE", default_in_dir != null ? default_in_dir : "");
			getPreferenceStore().setDefault("ORACLE_FORMS_DEBUG_CAPTURE_TO_REMOTE", false);
			getPreferenceStore().setDefault("ORACLE_FORMS_DEBUG_CAPTURE_HOST_CM", "127.0.0.1");
			getPreferenceStore().setDefault("ORACLE_FORMS_DEBUG_CAPTURE_PORT_CM", "6661");
			getPreferenceStore().setDefault("ORACLE_FORMS_DEBUG_CAPTURE_HOST_SM", "127.0.0.1");
			getPreferenceStore().setDefault("ORACLE_FORMS_DEBUG_CAPTURE_PORT_SM", "6662");
			getPreferenceStore().setDefault("ORACLE_FORMS_DEBUG_CAPTURE_TO_SCREEN", false);
		}
		catch (Exception e)
		{
			logError(methodDesc, "Unexpected exception initialising Oracle-Forms Preferences", e);
		}
		
		
		try
		{
			//the HTTP values will default to whatever is set in the "http_1_1.properties" file.
			//only need to map the boolean values here and in the HTTP "PropertyManager".
			HTTPPropertyManager prop_manager = new HTTPPropertyManager(Utilities.stdPath("applications\\com.scapatech.generic.http_1_1\\http_1_1.properties"));
			
			for(int a = 0; a < HTTPPropertyManager.keys.length; a++)
			{
				String key = HTTPPropertyManager.keys[a];
				String value = prop_manager.getPropertyFromFile(((key.equals("SSL"))) ? "REPLAY" : "CAPTURE", key);
				if (value == null) value = "";
				
				//System.out.println("http key: ["+key+"] val: ["+value+"]");
				
				if (key.equals(HTTPPropertyManager.DEBUG) || key.equals(HTTPPropertyManager.DEBUG_ERRORS)|| key.equals(HTTPPropertyManager.DEBUG_PROPERTIES) || key.equals(HTTPPropertyManager.CLIENT_AUTHENTICATION)
					|| key.equalsIgnoreCase(HTTPPropertyManager.DEBUG_CAPTURE_TO_FILE) || key.equalsIgnoreCase(HTTPPropertyManager.DEBUG_IMAGES) || key.equalsIgnoreCase(HTTPPropertyManager.LEGACY_API))
				{
					//System.out.println("settingDefault...[" + key + "] [" + value + "]");
					getPreferenceStore().setDefault(key, (value.equals("ON"))?(true):(false));
				}
				else 
				{
					//System.out.println("settingDefault...[" + key + "] [" + value + "]");
					getPreferenceStore().setDefault(key, value);
				}
			}
			
			for(int a = 0; a < HTTPPropertyManager.advancedKeys.length; a++)
			{
				String adkey = HTTPPropertyManager.advancedKeys[a];
				String value = prop_manager.getPropertyFromFile(((adkey.equals("SSL"))) ? "REPLAY" : "CAPTURE", adkey);
				if (value == null) value = "";
				
				//System.out.println("http key: ["+adkey+"] val: ["+value+"]");
				
				if (adkey.equals(HTTPPropertyManager.DEBUG) || adkey.equals(HTTPPropertyManager.DEBUG_ERRORS)|| adkey.equals(HTTPPropertyManager.DEBUG_PROPERTIES) || adkey.equals(HTTPPropertyManager.CLIENT_AUTHENTICATION)
						|| adkey.equalsIgnoreCase(HTTPPropertyManager.DEBUG_CAPTURE_TO_FILE) || adkey.equalsIgnoreCase(HTTPPropertyManager.DEBUG_IMAGES) || adkey.equalsIgnoreCase(HTTPPropertyManager.LEGACY_API))
				{
					getPreferenceStore().setDefault(adkey, (value.equals("ON"))?(true):(false));
				}
				else 
				{
					//System.out.println("settingDefault...[" + adkey + "] [" + value + "]");
					if (value == null) value = "";
					getPreferenceStore().setDefault(adkey, value);
				}
			}
		}
		catch (Exception e)
		{
			logError(methodDesc, "Unexpected exception initialising HTTP Preferences", e);
		}
		
		

		try
		{
			// The Web values will default to whatever is set in the "web.properties" file.
			// Only need to map the boolean values here and in the "WebPropertyManager".
			WebPropertyManager armt_prop_manager = new WebPropertyManager(Utilities.stdPath("applications\\com.scapatech.generic.web\\web.properties"));
			
			for(int a = 0; a < WebPropertyManager.keys.length; a++)
			{
				String key = WebPropertyManager.keys[a];
				String value = armt_prop_manager.getPropertyFromFile(((key.equals(WebPropertyManager.SSL))) ? WebPropertyManager.REPLAY : WebPropertyManager.CAPTURE, key);
				if (value == null) value = "";
				
				//System.out.println("arsmt key: ["+key+"] val: ["+value+"]");
				
				if (key.equals(WebPropertyManager.GUNZIP_RESPONSES) || key.equals(WebPropertyManager.DEBUG) || key.equals(WebPropertyManager.DEBUG_ERRORS)|| key.equals(WebPropertyManager.DEBUG_PROPERTIES) || key.equals(WebPropertyManager.CLIENT_AUTHENTICATION) || key.equalsIgnoreCase(WebPropertyManager.DEBUG_CAPTURE_TO_FILE) || key.equalsIgnoreCase(WebPropertyManager.DEBUG_IMAGES) || key.equalsIgnoreCase(WebPropertyManager.BACKCHANNEL_API) || key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_GETS) || key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_POSTS) || key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_COOKIES) || key.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_MINIMAL))
				{
					//System.out.println("settingDefault...[" + key + "] [" + value + "]");
					getPreferenceStore().setDefault(key, (value.equals("ON"))?(true):(false));
				}
				else 
				{
					//System.out.println("settingDefault...[" + key + "] [" + value + "]");
					getPreferenceStore().setDefault(key, value);
				}
			}
			
			for(int a = 0; a < WebPropertyManager.advancedKeys.length; a++)
			{
				String adkey = WebPropertyManager.advancedKeys[a];
				String value = armt_prop_manager.getPropertyFromFile(((adkey.equals(WebPropertyManager.SSL))) ? WebPropertyManager.REPLAY : WebPropertyManager.CAPTURE, adkey);
				if (value == null)
					value = "";
				
				//System.out.println("arsmt key: ["+adkey+"] val: ["+value+"]");
				
				if (adkey.equals(WebPropertyManager.DEBUG) || adkey.equals(WebPropertyManager.DEBUG_ERRORS)|| adkey.equals(WebPropertyManager.DEBUG_PROPERTIES) || adkey.equals(WebPropertyManager.CLIENT_AUTHENTICATION) || adkey.equalsIgnoreCase(WebPropertyManager.DEBUG_CAPTURE_TO_FILE) || adkey.equalsIgnoreCase(WebPropertyManager.DEBUG_IMAGES) || adkey.equalsIgnoreCase(WebPropertyManager.BACKCHANNEL_API) || adkey.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_GETS) || adkey.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_POSTS) || adkey.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_COOKIES) || adkey.equalsIgnoreCase(WebPropertyManager.AUTO_URLENCODE_MINIMAL))
				{
					getPreferenceStore().setDefault(adkey, (value.equals("ON"))?(true):(false));
				}
				else 
				{
					//System.out.println("settingDefault...[" + adkey + "] [" + value + "]");
					if (value == null)
						value = "";
					getPreferenceStore().setDefault(adkey, value);
				}
			}
		}
		catch (Exception e)
		{
			logError(methodDesc, "Unexpected exception initialising Web Preferences", e);
		}
	}
	
	public static void disposeObject(Object o) throws Exception 
	{
		Class c = o.getClass();

		Exception error = null;
							
		while (c != null) 
		{				
			try 
			{
				Method o_dispose = c.getDeclaredMethod("dispose",new Class[]{});
				o_dispose.setAccessible(true);
				o_dispose.invoke(o,new Object[]{});
				error = null;
				break;
			}
			catch (Exception e) 
			{ 
				error = e;
			}

			c = c.getSuperclass();
		}
		
		if (error != null)
			throw error;
	}
	
    public static void logInfo(String method, String msg)
    {
    	DBG.log(method, msg);
    }

    public static void logWarning(String method, String msg)
    {
    	DBG.warning(method, msg);
    }

    public static void logError(String method, String msg, Throwable t)
    {
    	DBG.error(method, msg, t);
    }
    
	/*
	 * Updates the Frame (main window) title, and enables/disables its standard
	 * menu-items and toolbar buttons, wrt the current selection.
	 */
    public static void updateFrame(String selectionType, String selectionDesc)
	{
    	// Update title
		String titleText = Platform.getProduct().getName();
		
		if (selectionDesc != null && !selectionDesc.trim().equals(""))
			titleText = selectionDesc + " - " + titleText;
		
		if (selectionType != null && !selectionType.trim().equals(""))
			titleText = selectionType + " - " + titleText;
		
		IWorkbenchWindow win = PlatformUI.getWorkbench().getActiveWorkbenchWindow();
		
		win.getShell().setText(titleText);
		
		/*
		// Refresh actions
		ICommandService cs = (ICommandService)win.getService(ICommandService.class);
		
		if (cs != null)
		{
			cs.refreshElements("com.scapatech.testeditor.commands.controllers", null);
			cs.refreshElements("org.eclipse.ui.file.save", null);
			cs.refreshElements("org.eclipse.ui.file.saveAs", null);
			cs.refreshElements("org.eclipse.ui.file.saveAll", null);
			//cs.refreshElements("org.eclipse.ui.edit.cut", null);
			//cs.refreshElements("org.eclipse.ui.edit.copy", null);
			//cs.refreshElements("org.eclipse.ui.edit.paste", null);
			//cs.refreshElements("org.eclipse.ui.edit.delete", null);
			cs.refreshElements("com.scapatech.console.commands.delete", null);
			cs.refreshElements("com.scapatech.console.commands.rename", null);
			cs.refreshElements("com.scapatech.console.commands.describe", null);
			cs.refreshElements("com.scapatech.console.commands.move", null);
			cs.refreshElements("com.scapatech.console.commands.setType", null);
			cs.refreshElements("com.scapatech.console.commands.setHint", null);
			cs.refreshElements("com.scapatech.console.commands.info", null);
			cs.refreshElements("com.scapatech.console.commands.viewMinTree", null);
			cs.refreshElements("com.scapatech.console.commands.viewTree", null);
			cs.refreshElements("com.scapatech.console.commands.zoom", null);
			
			cs.refreshElements("com.scapatech.console.commands.viewProjects", null);
			cs.refreshElements("com.scapatech.console.commands.viewCusTemplates", null);
			cs.refreshElements("com.scapatech.console.commands.viewResults", null);
			
			//cs.refreshElements("com.scapatech.console.commands.find", null);
			//cs.refreshElements("com.scapatech.console.commands.import", null);
			//cs.refreshElements("com.scapatech.console.commands.export", null);
			cs.refreshElements("com.scapatech.console.commands.newController", null);
			cs.refreshElements("com.scapatech.console.commands.newFolder", null);
			cs.refreshElements("com.scapatech.console.commands.newProject", null);
			cs.refreshElements("com.scapatech.console.commands.newTest", null);
			//cs.refreshElements("com.scapatech.console.commands.newWorkflow", null);
			//cs.refreshElements("com.scapatech.console.commands.newScenario", null);
			cs.refreshElements("com.scapatech.console.commands.newTask", null);
			cs.refreshElements("com.scapatech.console.commands.newTemplate", null);
			cs.refreshElements("com.scapatech.console.commands.newResultsDb", null);
			cs.refreshElements("com.scapatech.console.commands.importProject", null);
			cs.refreshElements("com.scapatech.console.commands.runTest", null);
			cs.refreshElements("com.scapatech.console.commands.stopTest", null);
			cs.refreshElements("com.scapatech.console.commands.abortTest", null);
			
			cs.refreshElements("com.scapatech.console.commands.vacuum", null);
			cs.refreshElements("com.scapatech.console.commands.upgrade", null);
			
			cs.refreshElements("com.scapatech.console.commands.enabEditCrypt", null);
			cs.refreshElements("com.scapatech.console.commands.enabExeCrypt", null);
			cs.refreshElements("com.scapatech.console.commands.mngKeys", null);
			cs.refreshElements("com.scapatech.console.commands.changePwd", null);
			cs.refreshElements("com.scapatech.console.commands.debug", null);
		}
		*/
	}
    
    public static String cryptBlock(ScapaJapiController cntrlr, TEMTestComponent usecase)
    {
		String msg = null;	// Returning null indicates that encryption is available
		
		if (usecase != null)
		{
			String key = usecase.getEncryptor();
	
			if (!Utilities.isBlank(key))
			{
				if (cntrlr != null)
				{
					try
					{
						int ss = cntrlr.getSecurityStatus(false);
						
						if (ss == 2)
						{
							try
							{
								cntrlr.getKeyDescription(key);
							}
							catch (ScapaJapiException e)
							{
								if (e.getType() == ScapaJapiException.ERRTYPE_USEAGE)
									msg = "Component's Encryption Key not found on Controller";
								else
									msg = "Unexpected problem searching for Component's Encryption Key on Controller (" + e.getMessage() + ")";
							}
						}
						else
							msg = "Editor-Cryptography is unavailable (currently DISABLED) for this Scapa Console.";
					}
					catch (ScapaJapiException e)
					{
						msg = "Unexpected problem querying Controller's security status (" + e.getMessage() + ")";
					}
				}
				else
					msg = "No Controller connection is available for this Component";
			}
			else
				msg = "No Encryption Key is specified in this Component";
		}
		else
			msg = "No Component specified";
		
		return msg;
    }
    
	public static String crypt(String input, ScapaJapiController cntrlr, TEMTestComponent usecase, boolean encrypt) throws TEMUseageException
	{
		if (usecase != null)
		{
			String key = usecase.getEncryptor();
			
			if (!Utilities.isBlank(key))
			{
				if (cntrlr != null)
				{
					try
					{
						if (cntrlr.getSecurityStatus(false) == 2)
							return encrypt ? cntrlr.encrypt(key, input) : cntrlr.decrypt(key, input);
						else
							throw new TEMUseageException("Editor-Cryptography is unavailable (currently DISABLED) for this Scapa Console.");
					}
					catch (ScapaJapiException e)
					{
						throw new TEMUseageException("Cryptography failed - " + e.getMessage());
					}
				}
				else
					throw new TEMUseageException("Component is not currently being managed by a Scapa Controller.");
			}
			else
				throw new TEMUseageException("Component has no Encryption Key set.");
		}
		else
			throw new TEMUseageException("No Component object found.");
	}
	
	public static boolean unlockController(Shell shell, IEditorFrame editorFrame, ScapaJapiController cntrlr, boolean forTestControllers) throws ScapaJapiException
	{
		int secSts = 0;
		
		while ((secSts = cntrlr.getSecurityStatus(forTestControllers)) != 2)
		{
			String title = getString(forTestControllers ? "COMMAND_ENABLE_RT_CRYPTO_NAME" : "COMMAND_ENABLE_EDIT_CRYPTO_NAME");
			
			String info = "Unlock Controller - " + cntrlr.getHost() + ":" + cntrlr.getPort() + (secSts == 0 ? "\n\n" + getString("SECSTS_INIT_DESC") : "");
			
			PwdDialog pwdDialog = new PwdDialog(shell, title, info, "Controller Password", secSts == 0);
			pwdDialog.open();
			
			if (pwdDialog.getReturnCode() == InputDialog.OK)
			{
				try
				{
					cntrlr.unlock(forTestControllers, pwdDialog.getPwd());
					
					try{editorFrame.updateFrame(null, null);}catch(Exception ignore){}
					
					if (forTestControllers)
						MessageDialog.openInformation(shell, title, "Runtime-Cryptography is now " + (cntrlr.getSecurityStatus(forTestControllers) == 2 ? "ENABLED" : "DISABLED") + " for runtime-decryption by Test-Controllers.");
					else
						MessageDialog.openInformation(shell, title, "Editor-Cryptography is now " + (cntrlr.getSecurityStatus(forTestControllers) == 2 ? "ENABLED" : "DISABLED") + " for this Scapa Console.");
				}
				catch (ScapaJapiException ex)
				{
					MessageDialog.openError(shell, title, "Controller unlock failed.\n\n" + ex.getMessage());
				}
			}
			else
				break;
		}
	
		return secSts == 2;
	}
}
