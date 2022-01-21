/**********************************************************************
 * Copyright (c) 2005 Scapa Technologies Limited and others
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Contributors: 
 * Scapa Technologies Limited - Initial API and implementation
 **********************************************************************/

package com.scapatech.ui.widgets;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.StringTokenizer;

import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.MultiStatus;
import org.eclipse.core.runtime.Platform;
import org.eclipse.core.runtime.Status;
import org.eclipse.jface.dialogs.ErrorDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.graphics.DeviceData;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.plugin.AbstractUIPlugin;

import com.scapatech.ui.ScapaUIPlugin;
import com.scapatech.ui.widgets.dialogs.TextMessageDialog;
import com.scapatech.utils.logger.FileLogger;
import com.scapatech.utils.logger.Logger;

public class Debugger implements Logger
{
	AbstractUIPlugin plugin = null;
	public String plugin_name = "";
	
	public boolean PRINT_ERROR = true;		// Print error messages
	public boolean PRINT_WARNING = false;	// Print warning messages
	public boolean PRINT_INFO = false;		// Print information messages
	public boolean PRINT_VERBOSE = false;	// Print verbose messages
	public boolean PRINT_DEBUG = false;		// Print debug messages
	
	public boolean SHOW_THREAD = true;
	public boolean SHOW_CLASS = true;
	
	public boolean ALL_TO_STDOUT = false;	// Log everything to standard out
	public boolean ALL_TO_STDERR = false;	// Log everything to standard err
	
	public boolean PRINT_STACKTRACE = true;		// Print the stack trace if it is given
	public boolean GENERATE_STACKTRACE = false;	// Generate a stack trace for all warnings and errors
	
	HashMap specials = new HashMap();
	private HashMap mark_map = new HashMap();	
	
	private static Object timers_lock = new Object();
	private static HashMap timers = new HashMap();

	Logger logger;
	
	public Debugger(String name)
	{
		this(null, name);
	}
	
	public Debugger(AbstractUIPlugin plugin, String plugin_name)
	{
		String special_debug_info = System.getProperty("SPECIAL_DEBUG_INFO");
		addSpecials(special_debug_info);	

		String special_debug = System.getProperty("SPECIAL_DEBUG");
		addSpecials(special_debug);	

		String special_debug_all = System.getProperty("SPECIAL_DEBUG_ALL");
		if (special_debug_all != null) 
		{
			special_debug_info = special_debug_all;
			special_debug = special_debug_all;	
		}

		this.plugin = plugin;
		this.plugin_name = plugin_name;
		
		boolean DEBUG = Boolean.parseBoolean(Platform.getDebugOption(plugin_name + "/debug"));
		
		if (DEBUG)
		{
			PRINT_ERROR 	= Boolean.parseBoolean(Platform.getDebugOption(plugin_name + "/debug/error"));
			PRINT_WARNING 	= Boolean.parseBoolean(Platform.getDebugOption(plugin_name + "/debug/warning"));
			PRINT_INFO 		= Boolean.parseBoolean(Platform.getDebugOption(plugin_name + "/debug/info"));
			PRINT_VERBOSE 	= Boolean.parseBoolean(Platform.getDebugOption(plugin_name + "/debug/verbose"));
			PRINT_DEBUG 	= Boolean.parseBoolean(Platform.getDebugOption(plugin_name + "/debug/debug"));
			
			if (PRINT_DEBUG)
				PRINT_VERBOSE = true;
			
			if (PRINT_VERBOSE)
				PRINT_INFO = true;
			
			if (PRINT_INFO)
				PRINT_WARNING = true;
				
			if (PRINT_WARNING)
				PRINT_ERROR = true;
			
			SHOW_CLASS 		= Boolean.parseBoolean(Platform.getDebugOption(plugin_name + "/debug/showclass"));
			SHOW_THREAD 	= Boolean.parseBoolean(Platform.getDebugOption(plugin_name + "/debug/showthread"));
		}
		
		if (special_debug_info != null)
		{
			PRINT_INFO = true;	
			PRINT_WARNING = true;
			PRINT_ERROR = true;	
		}

		if (special_debug != null) 
		{
			PRINT_WARNING = true;
			PRINT_ERROR = true;	
		}
		
		if (DEBUG && Boolean.parseBoolean(Platform.getDebugOption(plugin_name+"/debug/debug2logger")))
		{
			// Re-direct DBG logging calls to the newer Logger interface (with a FileLogger implementation)

			int logLevel = getLogLevel();

			setLogger(new FileLogger("UI_" + plugin_name));
			
			setLogLevel(logLevel);
		}
	}
	
	public void setLogger(Logger l)
	{
		logger = l;
	}
	
	public Logger getLogger()
	{
		return logger;
	}

	private void addSpecials(String s)
	{
		if (s != null)
		{
			StringTokenizer tok = new StringTokenizer(s,",");
		
			while (tok.hasMoreTokens())
			{
				String token = tok.nextToken();
				specials.put(token, new Boolean(true));	
			}
		}
	}


	public void setPlugin(AbstractUIPlugin plugin) 
	{
		this.plugin = plugin;
		// logVisibleError(new Throwable("DEBUGGER GENERATED TEST ERROR - no dialog"),"THIS ALSO IS A TEST ERROR",false);
		// logVisibleError(new Throwable("DEBUGGER GENERATED TEST ERROR - with dialog"),"THIS IS A TEST ERROR",true);
	}
	
	public boolean check(String debug_option) 
	{
		//check if we are showing all specials
		String special_debug = System.getProperty("SPECIAL_DEBUG_ALL");

		if (special_debug != null) 
			return true;	

		//check if this particular special has been turned on
		if (specials.get(debug_option) != null)
			return true;

		String debug = Platform.getDebugOption(plugin_name+"/debug/"+debug_option);
		if (debug != null)
			return debug.equalsIgnoreCase("true");	

		return false;
	}

	private void logStdOut (String message) 
	{
		if (ALL_TO_STDERR)
			System.err.print(message);
		else
			System.out.print(message);
	}

	private void logStdErr (String message)
	{
		if (ALL_TO_STDOUT)
			System.out.print(message);
		else
			System.err.print(message);
	}

	/**
	 * Print some text - this method is used for timing
	 * @param textToPrint the text to print
	 */
	public void mark( String textToPrint ) 
	{
		if (PRINT_INFO) 
		{
			String caller = "";
			if (SHOW_CLASS)
				caller = getCallerStackTrace();
			String thread = "";
			if (SHOW_THREAD)
				thread = Thread.currentThread().getName()+"/"+Thread.currentThread().hashCode();
			
			long tmp = 0;
			try 
			{
				long now = System.currentTimeMillis();
				Long mark = (Long) mark_map.get(thread);
				if (mark == null)
					mark = new Long(System.currentTimeMillis());
				
				tmp = now - mark.longValue();
				mark_map.put(thread, new Long(now));
			}
			catch (Exception e) {}
			
			String message = "M:("+thread+"):("+tmp+"ms):"+caller+":"+textToPrint+"\n";
			
			logStdOut(message);
		}
	}

	private String contextualise(String type, String msg, Throwable t)
	{
		String caller = SHOW_CLASS ? getCallerStackTrace() : "";
		String thread = SHOW_THREAD ? Thread.currentThread().getName()+"/"+Thread.currentThread().hashCode() : "";
		String message = type + ":(" + thread + "):" + caller + " - " + msg + "\n";
		message = message + (PRINT_STACKTRACE && t != null ? getStackTrace(t) : "");
		
		return message;
	}

	/**
	 * Print something at the information level
	 * @param textToPrint the text to print
	 * @param t the Throwable (Exception) to print the stacktrace of
	 */
	public void info(String textToPrint, Throwable t) 
	{
		if (getLogger() == null)
		{
			if (PRINT_INFO)
				logStdOut(contextualise("I", textToPrint, t));
		}
		else
		{
			if (t == null)
			{
				if (PRINT_INFO)
					getLogger().log(null, textToPrint);
			}
			else
			{
				if (PRINT_WARNING)
					getLogger().warning(null, textToPrint, t);
			}
		}
	}

	/**
	 * Print something at the information level
	 * @param textToPrint the text to print
	 */
	public void info(String textToPrint)
	{
		if (PRINT_INFO)
		{
			if (getLogger() == null)
				logStdOut(contextualise("I", textToPrint, null));
			else
				getLogger().log(null, textToPrint);
		}
	}

	/**
	 * Print some text as a warning
	 * @param textToPrint the text to print
	 * @param t the Throwable (Exception) which pertains to this warning
	 */
	public void warning(String textToPrint, Throwable t) 
	{
		if (PRINT_WARNING)
		{
			if (getLogger() == null)
				logStdOut(contextualise("W", textToPrint, t));
			else
				getLogger().warning(null, textToPrint, t);
		}
	}
	
	/**
	 * Print some text as a warning
	 * @param textToPrint the text to print
	 */
	public void warning(String textToPrint) 
	{
		if (PRINT_WARNING)
		{
			if (getLogger() == null)
				logStdOut(contextualise("W", textToPrint, null));
			else
				getLogger().warning(null, textToPrint);
		}
	}

	/**
	 * Print some text as an error
	 * @param textToPrint the text to print
	 * @param t the Throwable (Exception) which pertains to this error
	 */
	public void error(String textToPrint, Throwable t) 
	{
		if (PRINT_ERROR)
		{
			if (getLogger() == null)
				logStdOut(contextualise("E", textToPrint, t));
			else
				getLogger().error(null, textToPrint, t);
		}
	}

	/**
	 * Print some text as an error
	 * @param textToPrint the text to print
	 */
	public void error(String textToPrint) 
	{
		if (PRINT_ERROR)
		{
			if (getLogger() == null)
				logStdOut(contextualise("E", textToPrint, null));
			else
				getLogger().error(null, textToPrint);
		}
	}

	/**
	 * log an error to the hyades PDE error log - the user will be able to see this but their workflow will not
	 * be disrupted by a dialog
	 * @param t
	 */
	public void logVisibleError(Throwable t) 
	{
		logVisibleError(t, t == null ? "Error" : (t.getClass().getSimpleName() + (t.getMessage() == null ? "" : ("(" +  t.getMessage() + ")"))), false);
	}
	
	/**
	 * log an error to the hyades PDE error log and optionally show a dialog
	 * @param t the exception to log
	 * @param error_msg the error message to log (may be null but it is recommended that it is not)
	 * @param show_dialog whether to show a dialog to the user
	 */
	public void logVisibleError(Throwable t, String error_msg, boolean show_dialog) 
	{
		error(error_msg, t);
		
		if (plugin != null)
		{
			String plugin_id = plugin_name;
			if (plugin != null)
				plugin_id = plugin.getBundle().getSymbolicName();

			String throwable_str = t.toString();
			
			Status status = new Status(IStatus.ERROR, plugin_id, IStatus.OK, throwable_str, t);
			if (error_msg != null)
				status = new Status(IStatus.ERROR, plugin_id, IStatus.OK, error_msg, t);
			
			if (plugin != null)
				plugin.getLog().log(status);
			
			if (show_dialog) 
			{
				MultiStatus mstatus = new MultiStatus(plugin_id, IStatus.ERROR, throwable_str, t);

				String bundleName = "Bundle Name";
				String bundleLocation = "Bundle Location";
				String bundleBundle = "Bundle";
				String bundleID = "Bundle ID";
				
				try 
				{
					bundleName = ScapaUIPlugin.getString("BUNDLE_NAME");
					bundleBundle = ScapaUIPlugin.getString("BUNDLE");
					bundleLocation = ScapaUIPlugin.getString("BUNDLE_LOCATION");
					bundleID = ScapaUIPlugin.getString("BUNDLE_ID");
				}
				catch (Throwable x){} 
				
				StringBuffer sb = new StringBuffer();
				sb.append(bundleName+" ..........").append(plugin_id).append("\n");
				if (plugin != null) 
				{
					sb.append(bundleLocation+" ..........").append(plugin.getBundle().getLocation()).append("\n");
					sb.append(bundleID+" ..........").append(plugin.getBundle().getBundleId()).append("\n");
					sb.append(bundleBundle+" ..........").append(plugin.getBundle().toString()).append("\n");
				}
				sb.append(getStackTrace(t));
		
				buildStatus(mstatus,sb.toString());		

				Display display = null;
				try 
				{
					display = plugin.getWorkbench().getActiveWorkbenchWindow().getShell().getDisplay();
				}
				catch (Exception e) {}
				
				if (display == null)
					display = Display.getCurrent();
				
				if (display == null)
					display = Display.getDefault();
				
				display.syncExec(new DialogShower(mstatus,error_msg,throwable_str));
			}
		}
	}
	
	class DialogShower implements Runnable 
	{
		MultiStatus mstatus;
		String error_msg;
		String throwable_str;
		
		public DialogShower(MultiStatus mstatus, String error_msg, String throwable_str) 
		{
			this.mstatus = mstatus;
			this.error_msg = error_msg;
			this.throwable_str = throwable_str;
		}
		
		public void run() 
		{
			try 
			{
				IWorkbenchWindow def_window = plugin.getWorkbench().getActiveWorkbenchWindow();
			
				if (def_window == null)
					def_window = plugin.getWorkbench().getWorkbenchWindows()[0];

				DialogOpener dialog = new DialogOpener();
				dialog.shell = def_window.getShell();
				dialog.status = mstatus;

				if (error_msg != null)
					dialog.throwable_str = error_msg;
				else
					dialog.throwable_str = throwable_str;

				try 
				{
					dialog.msg = ScapaUIPlugin.getString("ERROR_IN")+" "+plugin_name;
				}
				catch (Throwable t) {}
				
				dialog.shell.getDisplay().asyncExec(dialog);

			}
			catch (Throwable x) 
			{
				error("Unexpected exception trying to display error dialog", x);
			} 
		}
	}
	
	public void buildStatus(MultiStatus mstatus, String s) {
	
		s = s.replace('\t',' ');

		StringTokenizer stok = new StringTokenizer(s,"\n");
		while (stok.hasMoreTokens())
		{
			String tok = stok.nextToken();
			tok.replace('\r',' ');
			tok.replace('\n',' ');
			Status status = new Status(mstatus.getCode(),mstatus.getPlugin(),mstatus.getSeverity(),tok,mstatus.getException());
			mstatus.add(status);
		}
	}

	/**
  	 * Get the line of the stack trace pertaining to the object calling this Debug method
	 */
	private String getCallerStackTrace()
	{
		Throwable t = new Throwable();
	
		return(getLineOfStackTrace(t, getStackTrace(t), 4));
	}

	/**
  	 * Get a specific line of a stack trace without the "   at " and the newline after it
	 */
	private String getLineOfStackTrace( Throwable t, String stackTrace, int lineNumber )
	{
		try 
		{
			int beginIndex = 0;
			int endIndex = 0;
	
			String cname = t.getClass().getName();
	
			//jump one line down from the last occurrence of the exception class
			int lastindex = stackTrace.lastIndexOf(cname);
			if (lastindex == -1) {
				lastindex = 0;	
			} else {
				lastindex += cname.length();	
			}
	
			//find string based on newline chars
			int index = lastindex;
			for (int i = 0; i < lineNumber; i++) {
				beginIndex = index+5; // get rid of the "    at "
				index = stackTrace.indexOf("\n",index+1);
				endIndex = index-1;  // get rid of the newline
			}//end for
	
			if (beginIndex < 0) beginIndex = 0;
			if (endIndex > stackTrace.length()) endIndex = stackTrace.length();
			
			return stackTrace.substring( beginIndex, endIndex );
		} 
		catch (Exception e) 
		{
			return "error";
		}
	}

	/**
	 * Returns a stack trace for the Throwable (Exception)
	 * @param t the Throwable (Exception) to get the stack trace for
	 * @return a string representation of a stack trace for the Throwable
	 */
	public String getStackTrace(Throwable t) 
	{
		ByteArrayOutputStream os = new ByteArrayOutputStream();
		PrintStream ps = new PrintStream(os);   // printing destination
		t.printStackTrace(ps);
		return os.toString();
	}

	
	/**
	 * Returns a stack trace for the Throwable (Exception)
	 * @param t the Throwable (Exception) to get the stack trace for
	 * @return a string representation of a stack trace for the Throwable
	 */
	public String getStackTrace() 
	{
		Throwable t= new Throwable("DEBUGGER GENERATED STACKTRACE");
		ByteArrayOutputStream os = new ByteArrayOutputStream();
		PrintStream ps = new PrintStream(os);   // printing destination
		t.printStackTrace(ps);
		return os.toString();
	}

	class DialogOpener implements Runnable 
	{
		Shell shell;
		String msg;
		String throwable_str;
		Status status;
		
		public void run() 
		{
			ErrorDialog.openError(shell, msg, throwable_str, status);
		}	
	}

	public static void startAccumulator(String timer) {
		
		synchronized(timers_lock) {
			HashMap thread_timers = (HashMap)timers.get(Thread.currentThread());
			if (thread_timers == null) {
				thread_timers = new HashMap();	
			}
			thread_timers.put("ACC:"+timer,new Long(System.currentTimeMillis()));	
			timers.put(Thread.currentThread(),thread_timers);
		}
	}
	public static void resetAccumulator(String timer) {
		synchronized(timers_lock) {
			HashMap thread_timers = (HashMap)timers.get(Thread.currentThread());
			if (thread_timers == null) {
				return;
			}
			thread_timers.put("ACC_TOT:"+timer,new Long(0));
		}		
	}
	public static String getAccumulator(String timer) {
		synchronized(timers_lock) {
			HashMap thread_timers = (HashMap)timers.get(Thread.currentThread());
			if (thread_timers == null) {
				return "ACCUMULATOR NOT FOUND";
			}
			Long t = (Long)thread_timers.get("ACC_TOT:"+timer);

			if (t != null) {
				return timer+":"+t;
			} else {
				return "ACCUMULATOR NOT FOUND";	
			}	
		}		
	}
	public static String finishAccumulator(String timer) {
		synchronized(timers_lock) {
			HashMap thread_timers = (HashMap)timers.get(Thread.currentThread());
			if (thread_timers == null) {
				return "ACCUMULATOR NOT FOUND";
			}
	
			Long t = (Long)thread_timers.get("ACC:"+timer);
			long add = System.currentTimeMillis()-t.longValue();

			Long total = (Long)thread_timers.get("ACC_TOT:"+timer);
			if (total != null) {
				add += total.longValue();
			}
			
			thread_timers.put("ACC_TOT:"+timer,new Long(add));
			
			if (t != null) {
				return timer+":"+add;
			} else {
				return "ACCUMULATOR NOT FOUND";	
			}	
		}
	}

	public static void startTimer(String timer) {
		
		synchronized(timers_lock) {
			HashMap thread_timers = (HashMap)timers.get(Thread.currentThread());
			if (thread_timers == null) {
				thread_timers = new HashMap();	
			}
			thread_timers.put("TIM:"+timer,new Long(System.currentTimeMillis()));	
			timers.put(Thread.currentThread(),thread_timers);
		}
	}
	public static String finishTimer(String timer) {

		synchronized(timers_lock) {
			HashMap thread_timers = (HashMap)timers.get(Thread.currentThread());
			if (thread_timers == null) {
				return "TIMER NOT FOUND";
			}
	
			Long t = (Long)thread_timers.get("TIM:"+timer);
			if (t != null) {
				return timer+":"+(System.currentTimeMillis()-t.longValue());
			} else {
				return "TIMER NOT FOUND";	
			}	
		}
	}

	private String format(String context, String msg)
	{
		boolean noContext = context == null || context.length() == 0;
		boolean noMsg = msg == null || msg.length() == 0;
		
		return (noContext ? "" : context) + (noContext || noMsg ? "" : " - ") + (noMsg ? "" : msg);
	}
	
	public void log(String methodDescription, String msg)
	{
		info(format(methodDescription, msg));
	}

	public void error(String methodDescription, String msg)
	{
		error(format(methodDescription, msg));
	}

	public void error(String methodDescription, String msg, Throwable t)
	{
		error(format(methodDescription, msg), t);
	}

	public void warning(String methodDescription, String msg)
	{
		warning(format(methodDescription, msg));
	}

	public void warning(String methodDescription, String msg, Throwable t)
	{
		warning(format(methodDescription, msg), t);
	}

	public void verbose(String methodDescription, String msg)
	{
		info(format(methodDescription, msg));
	}

	public void verbose(String methodDescription, String msg, Throwable t)
	{
		warning(format(methodDescription, msg), t);
	}

	public void debug(String methodDescription, String msg)
	{
		info(format(methodDescription, msg));
	}

	public void debug(String methodDescription, String msg, Throwable t)
	{
		warning(format(methodDescription, msg), t);
	}

	public void setLogLevel(int logLevel)
	{
		if (getLogger() != null)
			getLogger().setLogLevel(logLevel);
		
		PRINT_ERROR = logLevel >= Logger.ERROR;
		PRINT_WARNING = logLevel >= Logger.WARNING;
		PRINT_INFO = logLevel >= Logger.INFO;
		PRINT_VERBOSE = logLevel >= Logger.VERBOSE;
		PRINT_DEBUG = logLevel >= Logger.DEBUG;
		
	}

	public int getLogLevel()
	{
		if (getLogger() != null)
			return getLogger().getLogLevel();
		
		if (PRINT_DEBUG)
			return Logger.DEBUG;
		else if (PRINT_VERBOSE)
			return Logger.VERBOSE;
		else if (PRINT_INFO)
			return Logger.INFO;
		else if (PRINT_WARNING)
			return Logger.WARNING;
		else
			return Logger.ERROR;
	}
	
	public void tlog(String methodDescription, String msg, int type)
	{
		if (type == Logger.ERROR)
			error(methodDescription, msg);
		else if (type == Logger.WARNING)
			warning(methodDescription, msg);
		else if (type == Logger.INFO)
			log(methodDescription, msg);
		else if (type == Logger.VERBOSE)
			verbose(methodDescription, msg);
		else if (type == Logger.DEBUG)
			debug(methodDescription, msg);
		else if (type < 0)
			info(format(methodDescription, msg));
	}
	
	public void flog(String methodDescription, String msg)
	{
		getLogger().flog(methodDescription, msg);
	}
	
	public static void showErrorDialog(Shell shell, String title, String msg, Throwable t)
	{
		new TextMessageDialog(shell, 3, title, msg, t, "DebuggerDialog").open();
	}
	
	public static void showWarningDialog(Shell shell, String title, String msg, Throwable t)
	{
		new TextMessageDialog(shell, 2, title, msg, t, "DebuggerDialog").open();
	}
	
	ArrayList <Object> cachedObjects = new ArrayList<Object>();
	
	//Object [] oldObjects = new Object [0];
	//Error [] oldErrors = new Error [0];
	//Object [] objects = new Object [0];
	//Error [] errors = new Error [0];

	/*
	 * Displays a report on the number of objects/handles currently in the JVM.
	 * 
	 * Useful when looking for image/gc/color/cursor handle leaks.
	 */
	public void reportObjects()
	{
		DeviceData info = PlatformUI.getWorkbench().getDisplay().getDeviceData ();
		if (info.tracking)
		{
			// ******************************************************************************************************
			// NB
			//
			// You won't make it here unless the workbench DeviceData has been initialised via the default mechanism.
			// This will be prevented if your main plugin class (e.g. ScapaUIPlugin) is calling...
			//
			// 		imageManager.initialize("icons/full/", this, ID);
			//
			// in its constructor. Instead you'll need to move this function call into an implementation of
			// createImageRegistry(). This might cause certain images to be missing, e.g. the check box images
			// used to represent boolean values in Treebles.
			//
			// ******************************************************************************************************
			
			System.out.println("Objects: " + info.objects.length);
			
			ArrayList<Object> added = new ArrayList<Object>();
			
			for (int i=0; i<info.objects.length; i++)
				if (cachedObjects.contains(info.objects[i]))
					cachedObjects.remove(info.objects[i]);
				else
					added.add(info.objects[i]);

			System.out.println("New: " + added.size());
			for (int i=0; i<added.size(); i++)
				System.out.println(objectName(added.get(i)));

			System.out.println("-----------------------------------------------------");

			System.out.println("Del: " + cachedObjects.size());
			for (int i=0; i<cachedObjects.size(); i++)
				System.out.println(objectName(cachedObjects.get(i)));

			cachedObjects.clear();
			
			for (int i=0; i<info.objects.length; i++)
				cachedObjects.add(info.objects[i]);
			

			
			/*
			Hashtable<String, Integer> objectCounts = new Hashtable<String, Integer>();
			
			for (int i=0; i<info.objects.length; i++)
			{
				String name = objectName(info.objects[i]);
				
				if (name.startsWith("Color"))
				{
					Integer count = objectCounts.get(name);
				
					objectCounts.put(name, new Integer(count == null ? 1 : (count.intValue() + 1)));
				}
			}
			
			System.out.println("Unique: " + objectCounts.size());
			
			Enumeration<String> names = objectCounts.keys();
			
			while(names.hasMoreElements())
			{
				String name = names.nextElement();
				int count = objectCounts.get(name).intValue();
				
				if (count > 1)
					System.out.println(name + " - " + count);
			}
			*/

			/*
			Object [] newObjects = info.objects;
			Error [] newErrors = info.errors;
			Object [] diffObjects = new Object [newObjects.length];
			Error [] diffErrors = new Error [newErrors.length];
			int count = 0;
			for (int i=0; i<newObjects.length; i++) {
				int index = 0;
				while (index < oldObjects.length) {
					if (newObjects [i] == oldObjects [index]) break;
					index++;
				}
				if (index == oldObjects.length) {
					diffObjects [count] = newObjects [i];
					diffErrors [count] = newErrors [i];
					count++;
				}
			}
			objects = new Object [count];
			errors = new Error [count];
			System.arraycopy (diffObjects, 0, objects, 0, count);
			System.arraycopy (diffErrors, 0, errors, 0, count);
			
			for (int i=0; i<objects.length; i++) 
			{
				System.out.println(objectName (objects [i]));
			}
			*/
			System.out.println("=====================================================");
		}
	
	}
	
	String objectName (Object object)
	{
		String string = object.toString () + " " + object.getClass().getName();
		//int index = string.lastIndexOf ('.');
		//if (index == -1) return string;
		//return string.substring (index + 1, string.length ());
		return string;
	}
}
