package com.scapatech.controller;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.Hashtable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.scapatech.controller.dataservice.stppdb.FileSTPPDB;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponentsContainerTest;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.japi.ScapaJapiException;
import com.scapatech.japi.ScapaJapiTestController;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.logger.Logger;

public class SCWorkspace
{
    static Hashtable<Integer, ScapaJapiTestController> testControllersCache = new Hashtable<Integer, ScapaJapiTestController>();
    
	public static boolean processRequest(String methodDesc, SCConnection conn, short request) throws IOException, SCException
	{
		boolean handled = false;
		
		if ((handled = request == SCProtocol.SC__GET_WORKSPACE || !(request < SCProtocol.SC_WS__CREATE_FOLDER || request > SCProtocol.SC_WS__GET_FILE_LAST_MODIFIED_TIME)))
		{
			methodDesc += "::" + SCWorkspace.class.getSimpleName();
		
			switch (request)
			{
				case SCProtocol.SC__GET_WORKSPACE:
				{
					String ws = conn.controller.getWorkspace();
					conn.controller.logString(methodDesc, Logger.INFO, "Workspace", ws);
					SCController.returnString(conn.out, ws);
				}
				break;
					
				case SCProtocol.SC_WS__CREATE_FOLDER:
					createFolder(methodDesc, conn.controller, SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
				
				case SCProtocol.SC_WS__DELETE_FOLDER:
				{
					String folderPath = SCController.receiveString(conn.in);
					try
					{
						if (deleteFolder(methodDesc, conn.controller, folderPath))
							SCController.writeSuccess(conn.out);
						else
							SCController.writeFailure(conn.out, SCProtocol.ENVIRONMENT_ERR, "Folder Delete Failed - Possibly another application has a lock on the folder or its contents");
					}
					catch (Exception e)
					{
						String excmsg = e.getMessage();
						if (excmsg == null)
							excmsg = "";
						SCController.writeFailure(conn.out, SCProtocol.ENVIRONMENT_ERR, "Unexpected " + e.getClass().getName() + " attempting to delete folder (" + folderPath + "). " + excmsg);
					}
				}
				break;
				
				case SCProtocol.SC_WS__GET_FOLDERS:
					SCController.returnString(conn.out, getFolders(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.SC_WS__GET_PROJECT_FOLDERS:
					SCController.returnString(conn.out, getProjectFolders(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
	
				case SCProtocol.SC_WS__GET_PROJECT_FILES:
					SCController.returnString(conn.out, getProjectFiles(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.SC_WS__GET_TASK_FOLDERS:
					SCController.returnString(conn.out, getTaskFolders(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
	
				case SCProtocol.SC_WS__GET_TASK_FILES:
					SCController.returnString(conn.out, getTaskFiles(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.SC_WS__GET_TASK:
					SCController.returnString(conn.out, getTask(methodDesc, conn.controller, SCController.receiveString(conn.in), false));
					break;
	
				case SCProtocol.SC_WS__GET_TASK_TEMPLATISED:
					SCController.returnString(conn.out, getTask(methodDesc, conn.controller, SCController.receiveString(conn.in), true));
					break;
				
				case SCProtocol.SC_WS__GET_TASK_APPLICATION:
					SCController.returnString(conn.out, getTaskApplication(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
				
				case SCProtocol.SC_WS__GET_RUNNINGTEST_FOLDERS:
					SCController.returnString(conn.out, getRunningTestsFolders(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
	
				case SCProtocol.SC_WS__GET_RUNNINGTEST_FILES:
					SCController.returnString(conn.out, getRunningTests(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
	
				case SCProtocol.SC_WS__GET_RESULTS_FOLDERS:
					SCController.returnString(conn.out, getResultsFolders(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
	
				case SCProtocol.SC_WS__GET_RESULTS_FILES:
					SCController.returnString(conn.out, getResults(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;
	
				case SCProtocol.SC_WS__DELETE_RESULTS_FILE:
					deleteResult(methodDesc, conn.controller, SCController.receiveString(conn.in));
					SCController.writeSuccess(conn.out);
					break;
					
				case SCProtocol.SC_WS__GET_FILE_LAST_MODIFIED_TIME:
					SCController.returnLong(conn.out, getFileLastModifiedTime(methodDesc, conn.controller, SCController.receiveString(conn.in)));
					break;

				default:
					handled = false;
			}
		}
		
		return handled;
	}
	
    private static String getFolders(String methodDesc, SCController controller, String folder)
    {
    	return getFolders(methodDesc, controller, new File(controller.getWorkspace() + "\\" + (folder==null||folder.length()==0?"":("\\" + folder))), null, true);
    }
    
    private static String getProjectFolders(String methodDesc, SCController controller, String folder)
    {
    	return getFolders(methodDesc, controller, new File(controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + (folder==null||folder.length()==0?"":("\\" + folder))), SCController.PROJECT_FILE_EXTENSION, false);
    }
    
    private static String getProjectFiles(String methodDesc, SCController controller, String projectFolder)
    {
    	return getFiles(methodDesc, controller, new File(controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY + (projectFolder==null||projectFolder.length()==0?"":("\\" + projectFolder))), SCController.PROJECT_FILE_EXTENSION);
    }
    
    private static String getRunningTestsFolders(String methodDesc, SCController controller, String folder)
    {
    	return getFolders(methodDesc, controller, new File(controller.getWorkspace() + "\\" + SCController.RUNNING_TESTS_DIRECTORY + (folder==null||folder.length()==0?"":("\\" + folder))), SCController.RUNTIME_FILE_EXTENSION, false);
    }

    private static String getRunningTests(String methodDesc, SCController controller, String folder)
    {
    	return getFiles(methodDesc, controller, new File(controller.getWorkspace() + "\\" + SCController.RUNNING_TESTS_DIRECTORY + (folder==null||folder.length()==0?"":("\\" + folder))), SCController.RUNTIME_FILE_EXTENSION);
    }
    
    private static String getResultsFolders(String methodDesc, SCController controller, String folder)
    {
    	return getFolders(methodDesc, controller, new File(controller.getWorkspace() + "\\" + SCController.RESULTS_DIRECTORY + (folder==null||folder.length()==0?"":("\\" + folder))), SCController.RESULTS_FILE_EXTENSION, false);
    }

    private static String getResults(String methodDesc, SCController controller, String folder)
    {
    	return getFiles(methodDesc, controller, new File(controller.getWorkspace() + "\\" + SCController.RESULTS_DIRECTORY + (folder==null||folder.length()==0?"":("\\" + folder))), SCController.RESULTS_FILE_EXTENSION);
    }
    
    private static String getTaskFolders(String methodDesc, SCController controller, String folder)
    {
    	return getFolders(methodDesc, controller, new File(controller.getWorkspace() + "\\" + SCController.TASKS_DIRECTORY + (folder==null||folder.length()==0?"":("\\" + folder))), SCController.TASK_FILE_EXTENSION, false);
    }

    private static String getTaskFiles(String methodDesc, SCController controller, String folder)
    {
    	return getFiles(methodDesc, controller, new File(controller.getWorkspace() + "\\" + SCController.TASKS_DIRECTORY + (folder==null||folder.length()==0?"":("\\" + folder))), SCController.TASK_FILE_EXTENSION);
    }
    
    private static String getTask(String methodDesc, SCController controller, String path, boolean templatised)
    {
    	methodDesc += ".getTask('" + path + "', templatised=" + templatised + ")";
    	
    	if (templatised)
    	{
	    	File f = new File(controller.getWorkspace() + "\\" + SCController.TASKS_DIRECTORY + (path==null||path.length()==0?"":("\\" + path)));
	    	
	    	String name = f.getName();
	    	if (name.indexOf(".") > 0)
	    		name = name.substring(0, name.lastIndexOf("."));
	    	
	    	TEMTestComponentsContainerTest tmpTest = new TEMTestComponentsContainerTest();
	    	TEMTestComponent testComponent = new TEMTestComponent(tmpTest);
	    	tmpTest.addChild(testComponent);
	
	    	try
	    	{
	    		testComponent.setName(name);
	    		testComponent.setDomElement(new DocumentHelper().fetchScapaDocFromXMLContainer(f.getPath(), false).getDocumentElement());
	    	
	    		TEMTestComponent template = testComponent.extractTemplate();
	    		
	    		String task = new DocumentHelper().convertDocumentToStringNoDTD(template.getDomElement().getOwnerDocument());
	    		
	    		controller.logTruncatedString(methodDesc, Logger.INFO, "Task", task);
	    		
	    		return task;
	    	}
	    	catch (Exception e)
	    	{
	    		e.printStackTrace();
	    	}
    	}
    	else
    		return getFileContents(new File(controller.getWorkspace() + "\\" + SCController.TASKS_DIRECTORY + (path==null||path.length()==0?"":("\\" + path))));
    	
    	return ""; 
    }
    
    private static String getTaskApplication(String methodDesc, SCController controller, String path)
    {
    	String result = null;
    	
    	try
    	{
    		BufferedReader reader = new BufferedReader(new FileReader(new File(controller.getWorkspace() + "\\" + SCController.TASKS_DIRECTORY + (path==null||path.length()==0?"":("\\" + path)))));
    		
    		result = getTaskApplication(methodDesc, controller.getLogger(), reader);
    		
    		reader.close();
    	}
    	catch (Exception e)
    	{
    		e.printStackTrace();
    	}
    	
    	return result == null ? "" : result;
    }
    
    public static String getTaskApplicationFromString(String methodDesc, Logger logger, String taskXML)
    {
    	String result = null;
    	
    	try
    	{
    		BufferedReader reader = new BufferedReader(new StringReader(taskXML));
    		
    		result = getTaskApplication(methodDesc, logger, reader);
    		
    		reader.close();
    	}
    	catch (Exception e)
    	{
    		e.printStackTrace();
    	}
    	
    	return result == null ? "" : result;
    }
    
    private static String getTaskApplication(String methodDesc, Logger logger, BufferedReader reader) throws IOException
    {
		String result = null;
    	String line = null;
		int count = 0;
		
		while ((line = reader.readLine()) != null && count++<10 && result == null)
		{
			if (line.length() > 23 && line.indexOf("usecase") > 0)
			{
				String regex = "application=\\\"(.*?)\\\"";
				
				Matcher matcher = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(line);
				
				if (matcher.find() && matcher.group(1) != null)
					result = matcher.group(1);
			}
		}
		
		logger.log(methodDesc + ".getTaskApplication", "Application:['" + result + "']");
		
		return result;
    }
    
    private static void deleteResult(String methodDesc, SCController controller, String resultID)
    {
		File f = new File(controller.getWorkspace() + "\\" + SCController.RESULTS_DIRECTORY + "\\" + resultID + (resultID.endsWith("." + SCController.RESULTS_FILE_EXTENSION) ? "" : ("." + SCController.RESULTS_FILE_EXTENSION)));
    	f.delete();
    	
    	controller.getLogger().log(methodDesc + ".deleteResult('" + resultID + "')", "Deleted file '" + f.getPath() + "'");
    }
    
    private static long getFileLastModifiedTime(String methodDesc, SCController controller, String file)
    {
    	long t = 0L;
    	File f = new File(controller.getWorkspace() + "\\" + (file==null||file.length()==0?"":("\\" + file)));
    	if (f != null)
    		t = f.lastModified();
    	
    	controller.getLogger().log(methodDesc + ".getFileLastModifiedTime('" + file + "')", "Last-Modified:[" + t + "]");
    	
    	return t;
    }
   
    /*
     * Deletes the 'running-test' files from the running-tests-directory if, for each, there is no TestController listening on the port number stored in the running-test file. 
     */
    static void cleanRunningTests(SCController controller)
    {
		File [] runningTests = new File(controller.getWorkspace() + "\\" + SCController.RUNNING_TESTS_DIRECTORY).listFiles(new FileExtensionFilter(SCController.RUNTIME_FILE_EXTENSION));
		
		if (runningTests.length > 0)
		{
			ScapaJapiController scapaJapiController = null;
			
			try
			{
				scapaJapiController = controller.scapi.controllerConnect("localhost", controller.getPort());
				ScapaJapiTestController scapaJapiTestController = null;
				Integer port;
				boolean running = false;
				
				for (int i=0; i<runningTests.length; i++)
				{
					running = false;
					
					if ((port = new Integer(controller.getTestControllerPort(runningTests[i]))) > 0)
					{
						try
						{
							if ((scapaJapiTestController = testControllersCache.get(port)) == null)
							{
								scapaJapiTestController = scapaJapiController.testControllerConnect(port.intValue());
								testControllersCache.put(port, scapaJapiTestController);
								running = true;
							}
							else if (!(running = scapaJapiTestController.getRunning(false)))
								scapaJapiTestController.disconnect();
						}
						catch (ScapaJapiException e){}
					}
					
					if (!running)
					{
						testControllersCache.remove(port);
						
						try{runningTests[i].delete();}catch(Exception e) {}
					}
				}
			}
			catch (Exception e)
			{
				e.printStackTrace();
			}
			
			if (scapaJapiController != null)
				try {scapaJapiController.disconnect();}catch(Throwable ignore) {}
		}
    }
    
    /*
     * Cleans up any snapshots (results-databases) in the projects directories, if there are currently no connections to the snapshot.
     * Cleaning up simply involves opening the snapshot database (in writeable mode) and then immediately closing it again. This should clean up any dangling write-ahead-logs associated with the snapshot database. 
     */
    public static void cleanSnapshots(SCController controller)
    {
       	boolean doIt = true;
    	
       	if (doIt)
    	{
	    	String methodDesc = SCWorkspace.class.getSimpleName() + ".cleanSnapshots";
	    	
	    	File [] projects = new File(controller.getWorkspace() + "\\" + SCController.PROJECTS_DIRECTORY).listFiles();	// Get a list of all the project directories
	    	
	    	if (projects != null)
	    	{
		    	for (int i=0; i<projects.length; i++)
		    	{
		    		if (projects[i].isDirectory())
		    		{
		    			for (int j=0; j<3; j++) // Loop round thrice, handling .rdb files on first iteration, .snp files on second, and .tdb files on third.
		    			{
			    			File [] snapshots = projects[i].listFiles(new FileExtensionFilter(j == 0 ? SCController.RESULTSDB_FILE_EXTENSION : (j == 1 ? SCController.SNAPSHOT_FILE_EXTENSION : SCController.TEST_STPPDB_FILE_EXTENSION)));
			    			
			    			for (int k=0; k<snapshots.length; k++)
			    			{
			    				if (new File(snapshots[k].getPath() + "-shm").exists() || new File(snapshots[k].getPath() + "-wal").exists())	// Check if the Sqlite write-ahead-log files exist 
			    				{
			    					if (!controller.resultsDatabases.isConnected(methodDesc, snapshots[k]))	// Check there are no existing connections
			    					{
				    					if (controller.resultsDatabases.isExpired(methodDesc, snapshots[k]))	// Check the connection is expired (un-used for it's max-dormancy period)
				    					{
				    						try
											{
												FileSTPPDB stppdb = new FileSTPPDB(methodDesc, snapshots[k], controller.getLogger(), false, false); // Open the snapshot database (writeable)
												stppdb.finalise(methodDesc);																		// Then close it again
											}
											catch (SCException ignore)
											{
												controller.logger.warning(methodDesc, "Failed to clean Snapshot database", ignore);
												//ignore.printStackTrace();
											}
				    					}
			    					}
			    				}
			    			}
		    			}
		    		}
		    	}
	    	}
    	}
    }

    private static String getFiles(String methodDesc, SCController controller, File folder, FilenameFilter filter)
    {
		String [] results = folder.list(filter);
		
		StringBuffer result = new StringBuffer();
		
		if (results != null)
			for (int i=0; i<results.length; i++)
				result.append(((i == 0) ? "" : ",") + results[i]);
    	
		String files = result.toString();
		
		controller.logString(methodDesc + ".getFiles('" + folder + "')", Logger.INFO, "Files", files);
		
		return files;
    }

    private static String getFolders(String methodDesc, SCController controller, File folder, String extension, boolean includeEmpties)
    {
    	StringBuffer result = new StringBuffer();
    	
    	File [] subFolders = folder.listFiles(new FolderFilter());
		
		if (subFolders != null)
			for (int i=0; i<subFolders.length; i++)
				if (includeEmpties || (extension==null || extension.trim().equals("")) || containsFiles(methodDesc, controller, subFolders[i], new FileExtensionFilter(extension)))
					result.append(((result.length() == 0) ? "" : ",") + subFolders[i].getName());
    	
		String folders = result.toString();

		controller.logString(methodDesc + ".getFolders('" + folder + "', ext=" + (extension == null ? "*" : extension) + ", includeEmptyFolders=" + includeEmpties + ")", Logger.INFO, "Folders", folders);
    	
		return folders;
    }
    
    private static String getFiles(String methodDesc, SCController controller, File folder, String extension)
    {
    	return getFiles(methodDesc, controller, folder, new FileExtensionFilter(extension));
    }
    
    private static String getFileContents(File file)
    {
    	try
    	{
    		int len = (int)file.length();
    		byte [] b = new byte[len];
    		
    		InputStream fileStream = new FileInputStream(file);
    		fileStream.read(b);
    		fileStream.close();
    		
    		return new String(b);
    	}
    	catch (Exception e)
    	{
    		return "";
    	}
    }
    
    private static void createFolder(String methodDesc, SCController controller, String path) throws SCException
    {
    	if (path != null && path.length() > 0)
    	{
    		String fullPath = controller.getWorkspace() + "\\" + path;
    		
    		try
    		{
	    		new File(fullPath).mkdirs();
	    		
	    		controller.getLogger().log(methodDesc + ".createFolder('" + path + "')", "Created new folder '" + fullPath + "'");
    		}
    		catch (Exception e)
    		{
    			throw new SCException(SCProtocol.ENVIRONMENT_ERR, "Create Folder '" + path + "' Failed", e);
    		}
    	}
    }
    
    public static boolean deleteFolder(String methodDesc, SCController controller, String path)
    {
    	boolean deleted = false;
    	if (path == null || path.length() == 0)
    		deleted = true;
    	else
    	{
    		String fullPath = controller.getWorkspace() + "\\" + path;
    		
    		deleted = Utilities.deleteFile(new File(fullPath));
    		
    		controller.getLogger().log(methodDesc + ".deleteFolder('" + path + "')", "Deleted folder '" + fullPath + "'");
    	}
    	return deleted;
    }
    
    private static long getFileLastModified(File file)
    {
    	return file.lastModified();
    }

    
    private static boolean containsFiles(String methodDesc, SCController controller, File folder, FilenameFilter filter)
    {
    	boolean containsFiles = false;
    	
    	if (getFiles(methodDesc, controller, folder, filter).length() > 0)
    		containsFiles = true;
    	else
    	{
    		File [] subFolders = folder.listFiles(new FolderFilter());
    		
    		for (int i=0; i<subFolders.length && !containsFiles; i++)
    			containsFiles = containsFiles(methodDesc, controller, subFolders[i], filter);
    	}
    	
    	return containsFiles;
    }
    
    static class FolderFilter implements FileFilter
    {
		public boolean accept(File arg0) 
		{
			return arg0.isDirectory();
		}
    }
}
