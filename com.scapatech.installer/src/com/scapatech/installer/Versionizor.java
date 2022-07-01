package com.scapatech.installer;

import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.FileLogger;

/**
 * The STPP version number is hard-coded in many Scapa source files.
 * This class overwrites the hard-coded version number is all those files.
 * 
 * @author NeilS
 *
 */
public class Versionizor
{
	public static final String NAME = Versionizor.class.getSimpleName();
	
	//static final String CORE = "com.scapatech.hyades.core";
	//static final String LOADER = "com.scapatech.hyades.loader";
	//static final String HELP = "com.scapatech.help";
	static final String ENGINE = "com.scapatech.engine";
	static final String SDOM = "com.scapatech.sdom";
	static final String SGI = "com.scapatech.sgi";
	static final String CONSOLE = "com.scapatech.console";
	static final String TESTBENCH = "com.scapatech.testbench";
	static final String TESTEDITOR = "com.scapatech.testeditor";
	static final String CONTROLLER = "com.scapatech.controller";
	static final String UI = "com.scapatech.ui";
	static final String UTILS = "com.scapatech.utils";
	//static final String DC = "com.scapatech.datacollection";
	//static final String DC_UI = "com.scapatech.datacollection.ui";
	//static final String EMF_CBE = "com.scapatech.emf.cbe";
	//static final String EMF_FILEPAGER = "com.scapatech.emf.filepager";
	//static final String LOGGING_REMEDY = "com.scapatech.logging.remedy";
	static final String PRODUCT = "com.scapatech.product";
	//static final String REPORTING = "com.scapatech.reporting";
	
	String SCAPA_DEV = Utilities.getEnvironmentVariable("SCAPA_DEV", null);
	
	FileLogger logger;
	
	String version 	= "1.1.0";
	String build	= "1";
	
	public static void main(String[] args)
	{
		new Versionizor(args);
	}
	
	public Versionizor(String [] args)
	{
		Utilities.setStdPath(Utilities.getEnvironmentVariable(Utilities.SCAPA_ROOT_ENVAR, null));
		
		logger = new FileLogger(NAME);
		
		for (int i=0; i<args.length; i++)
		{
			if (args[i].equalsIgnoreCase("-version") || args[i].equalsIgnoreCase("-v"))
				version = args[++i];
			else if (args[i].equalsIgnoreCase("-build") || args[i].equalsIgnoreCase("-b"))
				build = args[++i];
			else if (args[i].equalsIgnoreCase("-loglevel") || args[i].equalsIgnoreCase("-l"))
				logger.setLogLevel(Integer.parseInt(args[++i]));
		}

		if (SCAPA_DEV != null)
		{
			try
			{
				System.out.println("Started...");
				
				//modifyPluginVersions("\\com.scapatech.BirtExporter\\src\\main.java", new String[]{UTILS}, new String[]{"_"});
				
				modifyPluginVersions("\\com.scapatech.console\\eclipse\\configuration\\org.eclipse.equinox.simpleconfigurator\\bundles.info", new String[]{ENGINE, SDOM, CONSOLE, TESTEDITOR, CONTROLLER, UI, UTILS}, new String[]{",", "_"});
				
				modifyPluginVersions("\\com.scapatech.testbench\\eclipse\\configuration\\org.eclipse.equinox.simpleconfigurator\\bundles.info", new String[]{ENGINE, SDOM, TESTBENCH, TESTEDITOR, CONTROLLER, UI, UTILS}, new String[]{",", "_"});
				
				modifyPluginVersions("\\com.scapatech.hyades.core\\runtime\\ScapaController.service", new String[]{ENGINE, SDOM, TESTEDITOR, CONTROLLER, UTILS}, new String[]{"_"});
				
				modifyPluginVersions("\\com.scapatech.hyades.core\\runtime\\ScapaScheduler.service", new String[]{UTILS}, new String[]{"_"});
				
				//modifyPluginVersions("\\com.scapatech.product\\eclipse\\configuration\\org.eclipse.equinox.simpleconfigurator\\bundles.info", new String[]{DC, DC_UI, EMF_CBE, EMF_FILEPAGER, ENGINE, HELP, CORE, LOADER, LOGGING_REMEDY, PRODUCT, REPORTING, SDOM, SGI, TESTEDITOR, CONTROLLER, UI, UTILS}, new String[]{",", "_"});
				
				//modifyVersion("/com.scapatech.product/eclipse/feature/feature.properties");
				//modifyVersion("/com.scapatech.product/eclipse/.eclipseextension");
				//modifyVersion("/com.scapatech.product/eclipse/.eclipseproduct");
				
				modifyUtilities("\\com.scapatech.utils\\java\\com\\scapatech\\utils\\Utilities.java");
				
				// The plugin manifest files (MANIFEST.MF) are where eclipse plugins declare their version number, as well as their dependencies on other plugins (and their versions).
				//modifyManifest("/com.scapatech.help/META-INF/MANIFEST.MF", null);
				//modifyManifest("/com.scapatech.emf.filepager/META-INF/MANIFEST.MF", null);
				//modifyManifest("/com.scapatech.emf.cbe/META-INF/MANIFEST.MF", new String[]{EMF_FILEPAGER});
				//modifyManifest("/com.scapatech.hyades.loader/META-INF/MANIFEST.MF", null);
				//modifyManifest("/com.scapatech.logging.remedy/META-INF/MANIFEST.MF", null);
				modifyManifest("/com.scapatech.sdom/META-INF/MANIFEST.MF", null);
				modifyManifest("/com.scapatech.utils/META-INF/MANIFEST.MF", new String[]{SDOM});
				//modifyManifest("/com.scapatech.datacollection/META-INF/MANIFEST.MF", new String[]{UTILS});
				//modifyManifest("/com.scapatech.datacollection.ui/META-INF/MANIFEST.MF", new String[]{DC, UTILS, EMF_FILEPAGER});
				modifyManifest("/com.scapatech.sgi/META-INF/MANIFEST.MF", new String[]{UTILS});
				modifyManifest("/com.scapatech.engine/META-INF/MANIFEST.MF", new String[]{UTILS});
				modifyManifest("/com.scapatech.controller/META-INF/MANIFEST.MF", new String[]{ENGINE, UTILS, SDOM});
				modifyManifest("/com.scapatech.ui/META-INF/MANIFEST.MF", new String[]{CONTROLLER, UTILS});
				modifyManifest("/com.scapatech.testeditor/META-INF/MANIFEST.MF", new String[]{UTILS, UI, SDOM, ENGINE, CONTROLLER});
			//	modifyManifest("/com.scapatech.reporting/META-INF/MANIFEST.MF", new String[]{UTILS});
				//modifyManifest("/com.scapatech.hyades.core/META-INF/MANIFEST.MF", new String[]{UTILS, SDOM, DC, ENGINE, LOADER, REPORTING, SGI, EMF_FILEPAGER, DC_UI, UI, TESTEDITOR, CONTROLLER});
				modifyManifest("/com.scapatech.console/META-INF/MANIFEST.MF", new String[]{UI, TESTEDITOR, UTILS, CONTROLLER});
				modifyManifest("/com.scapatech.testbench/META-INF/MANIFEST.MF", new String[]{UI, TESTEDITOR, UTILS, CONTROLLER});
				
				System.out.println("Finished!");
			}
			catch (Throwable t)
			{
				System.out.println(".failed - see log file '" + logger.getFile().getPath() + "'");
				logger.error(NAME, "Something went wrong!", t);
			}
		}
		
		logger.close();
	}
	
	String replace(String path, String source, String pattern, String replacement, boolean replaceAll)
	{
		Matcher matcher = Pattern.compile(pattern).matcher(source);
		
		if (matcher.find())
		{
			source = replaceAll ? matcher.replaceAll(replacement) : matcher.replaceFirst(replacement);
			System.out.print(".");
		}
		else
		{
			System.out.print("E");
			logger.error(NAME, "Failed to match '" + pattern + "' in file '" + path + "'");
		}

		return source;
	}
	
	void modifyPluginVersions(String path, String [] plugins, String [] separators) throws Throwable
	{
		System.out.print("Modifying plugins in '" + (path = SCAPA_DEV + path) + "'.");
		
		File file = new File(path);
		
		String contents = Utilities.readFile(file).toString();
		
		for (int i=0; i<plugins.length; i++)
			for (int j=0; j<separators.length; j++)
				contents = replace(path, contents, plugins[i] + separators[j] + "\\d\\.\\d\\.\\d", plugins[i] + separators[j] + version, true);
		
		Utilities.stringToFile(file, contents);
		
		System.out.println(".Done");
	}
	
	void modifyVersion(String path) throws Throwable
	{
		System.out.print("Modifying version in '" + (path = SCAPA_DEV + path) + "'.");
		
		File file = new File(path);
		
		String  contents = Utilities.readFile(file).toString();
		
		contents = replace(path, contents, "version=\\d\\.\\d\\.\\d", "version=" + version, false);
		
		Utilities.stringToFile(file, contents);
		
		System.out.println(".Done");
	}
	
	void modifyUtilities(String path) throws Throwable
	{
		System.out.print("Modifying SCAPA_VER in '" + (path = SCAPA_DEV + path) + "'.");

		File file = new File(path);
		
		String  contents = Utilities.readFile(file).toString();
		
		contents = replace(path, contents, "SCAPA_VER = \"\\d\\.\\d\\.\\d\"", "SCAPA_VER = \"" + version + "\"", false);
		
		Utilities.stringToFile(file, contents);
		
		System.out.println(".Done");
	}
	
	void modifyManifest(String path, String [] plugins) throws Throwable
	{
		System.out.print("Modifying manifest '" + (path = SCAPA_DEV + path) + "'.");
		
		File file = new File(path);
		
		String  contents = Utilities.readFile(file).toString();
		
		contents = replace(path, contents, "Bundle-Version: \\d\\.\\d\\.\\d", "Bundle-Version: " + version, false);
		
		if (plugins != null)
			for (int i=0; i<plugins.length; i++)
				contents = replace(path, contents, plugins[i] + ";bundle-version=\"\\d\\.\\d\\.\\d\"", plugins[i] + ";bundle-version=\"" + version + "\"", true);

		Utilities.stringToFile(file, contents);
		
		System.out.println(".Done");
	}
	
	/*
	void modifyManifestJar(String path, String [] plugins) throws Throwable
	{
		System.out.print("Modifying manifest-only jar '" + (path = SCAPA_DEV + path) + "'.");
		
		File file = new File(path);
		
		String  contents = Utilities.readFile(file).toString();
		
		GZIPInputStream gin = new GZIPInputStream(new ByteArrayInputStream(contents.getBytes()));
        int gz = -1;
        StringBuilder newSB = new StringBuilder();
 
        while((gz=gin.read()) != -1){
        	newSB.append((char)gz);
        }
 
        gin.close();
        
        contents = newSB.toString();
		
		//contents = replace(path, contents, "Bundle-Version: \\d\\.\\d\\.\\d", "Bundle-Version: " + version, false);

		
	}
	*/
}
