package com.scapatech.mediator.ThinClient;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Hashtable;
import java.util.Vector;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;

import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.document.DocumentHelperException;

public class ThinClientTaskCreator 
{
	// TASK FILE AND DOCUMENT
	// String fileName;
	//Document document;	
	
	// STRUCTURE TO HELP STORE GROUPS AND PARAMETERS
	Group [] groups;
	Parameter [] parameters;
	Hashtable parametersHash;
	Hashtable groupsHash;

	static final int GROUP_COUNT		= 7;
	static final int PARAMETER_COUNT	= 44;
	
	static final int USERS_GROUP 								= 0;
	static final int KEYSTROKES_GROUP							= 1;
	static final int FT_MACHINES_GROUP 							= 2;
	static final int FT_FILES_GROUP 							= 3;
	static final int FT_CONNECTION_GROUP 						= 4;
	static final int SCRIPT_EDITING_FILES_GROUP					= 5;
	static final int SCRIPT_EDITING_CONNECTION_GROUP			= 6;

	static final int CLIENTHANDLE_PARAMETER 					= 0;

	static final int USERNAMES_PARAMETER 						= 1;
	static final int PASSWORDS_PARAMETER 						= 2;
	static final int EXTRAKEYSTROKES_PARAMETER 					= 3;

	static final int FT_MACHINE_NAME_PARAMETER 					= 4;
	static final int FT_SDM_PARAMETER 							= 5;
	static final int FT_SUT_PARAMETER 							= 6;

	static final int FT_REMOTE_FILE_NAME_PARAMETER 				= 7;
	static final int FT_PUSH_PARAMETER 							= 8;
	static final int FT_PULL_PARAMETER 							= 9;
	static final int FT_LOCAL_FILE_NAME_PARAMETER 				= 10;

	static final int FT_PROTOCOL_PARAMETER 						= 11;
	static final int FT_PARAMETERS_FILE_PARAMETER 				= 12;
	static final int FT_SERVER_INSTALLATION_PARAMETER 			= 13;
	static final int FT_USERNAME_PARAMETER 						= 14;
	static final int FT_PASSWORD_PARAMETER 						= 15;
	static final int FT_DOMAIN_PARAMETER 						= 16;
	static final int FT_EXTRAKEYSTROKES_PARAMETER 				= 17;
	static final int FT_KEYSTROKESDELAY_PARAMETER 				= 18;
	static final int FT_USING_CLIENTOBJECT_PARAMETER 			= 19;	
	
	static final int SESSION_GENERALISATION_FILE_PARAMETER 		= 20;
	static final int USE_SESSION_GENERALISATION_FILE_PARAMETER	= 21;
	static final int CLIENTOBJECT_PARAMETER						= 22;

	static final int SCRIPT_EDITING_WORKSPACE_PATH				= 23;
	static final int SCRIPT_EDITING_SDM_PATH					= 24;
	static final int SCRIPT_EDITING_PRIMARY_PATH				= 25;
	static final int SCRIPT_EDITOR								= 26;
	static final int SCRIPT_EDITOR_DEFAULT_SDM_PATH				= 27;
	
	static final int SCRIPT_EDITING_USING_CLIENT_OBJECT			= 28;
	static final int SCRIPT_EDITING_CLIENT_OBJECT				= 29;
	static final int SCRIPT_EDITING_CONNECT_TO					= 30;
	static final int SCRIPT_EDITING_PROTOCOL					= 31;
	static final int SCRIPT_EDITING_CONNECTION_TYPE				= 32;
	static final int SCRIPT_EDITING_SERVER_INSTALLATION			= 33;
	static final int SCRIPT_EDITING_HRES						= 34;
	static final int SCRIPT_EDITING_VRES						= 35;
	static final int SCRIPT_EDITING_USER						= 36;
	static final int SCRIPT_EDITING_PASSWORD					= 37;
	static final int SCRIPT_EDITING_DOMAIN						= 38;
	static final int SCRIPT_EDITING_USING_EXTRA_KEYSTROKES		= 39;
	static final int SCRIPT_EDITING_EXTRA_KEYSTROKES			= 40;
	static final int SCRIPT_EDITING_EXTRA_KEYSTROKES_DELAY		= 41;
	static final int SCRIPT_EDITING_USING_MANUAL_CLIENT			= 42;
	static final int SCRIPT_EDITING_MANUAL_CLIENT 				= 43;

/*manualClient*/
//	static final int FT_MANUAL_CLIENT_PARAMETER 				= 44;

	// PROPERTIES EFFECTING TASK STRUCTURE, WITH DEFAULT VALUES
	boolean generalisedUsers = true;
	boolean usingKeystrokes = false;
	boolean transientLogin = true;
	boolean scapaCalls = false;
	boolean scapaLoop = false;
	boolean usingClientObject = false;
	boolean oldStyle = false;
	boolean usingManualClient = false;
	
	// THINCLIENT_STARTUP ARGUMENTS, WITH DEFAULT VALUES
	String user = "";
	String password = "";
	String extraKeystrokes = "";
	String keystrokesDelay = "10000";
	String protocolType = "ICA";
	String connectionName = "";
	String connectionType = "0";
	String domainName = "";
	String hRes = "640";
	String vRes = "480";
	String scapaPath = "c:\\program files\\scapa platform";
	String clientObjectPath = "";
	String applicationName = "";
	String manualClient = "";

	boolean generaliseUsername = true;
	boolean generalisePassword = true;
	boolean generaliseExtraKeystrokes = false;
	
	String loginDelay = "5000";

	public static final String defaultRecoverySettings = new String(
			"' ***** Session Configuration *****"
		+	"\n'Idle time allowed before session closes and reconnection attempted"
		+	"\nsessionTimeout	100000000	'default value 100000000ms (27+ hours), use 0 to disable timeout"
		+	"\n"
		+	"\n'Maximum number of attempts to reconnect to session"
		+	"\nmaxReconnect	10	'default value 10 times, use 0 to never attempt reconnect, -1 for unlimited reconnection"
		+	"\n"
//		+	"\n'Disable autoresonation (for conflict with 3rd party software)"
//		+	"\nautoresonate	DISABLE	'default value DISABLE, options ENABLE/DISABLE"
//		+	"\n"
		+	"\n'Minimum delay between session failure and session reconnection attempt"
		+	"\nreconnectDelay 	0 	'default value 0 ms"
		+	"\n"
		+	"\n'Terminate the Session Client process if session connection fails"
		+	"\nkillClientOnConnectFail	TRUE	'default value TRUE, options TRUE/FALSE"
		+	"\n"
		+	"\n'Terminate the Session Client process if session dis-connection fails"
		+	"\nkillClientOnDisconnectFail	TRUE	'default value TRUE, options TRUE/FALSE"
		+	"\n\n"
		+	"\n' ***** Script Configuration *****"
		+	"\n'Max time allowed between script launch and script calling ScapaStart, before script is shutdown"
		+	"\nscriptScapaStartTimeout	300000	'default value 300000ms (5 mins), use 0 to disable timeout"
		+	"\n"
		+	"\n'Max time allowed between script calling ScapaStart and script calling ScapaAutoBeginLoop, before script is shutdown (applies only to scripts containing a Scapa loop)"
		+	"\nscriptScapaAutoBeginLoopTimeout	300000	'default value 300000ms (5 mins), use 0 to disable timeout"
		+	"\n"
		+	"\n'Max time allowed between Scapa script calls, before script is shutdown"
		+	"\nscriptTimeout	300000	'default value 300000ms (5 mins), use 0 to disable timeout"
		+	"\n"
		+	"\n'Max time allowed for script to complete 1 'iteration', before script is shutdown"
		+	"\nscriptScapaMainLoopTimeout	100000000	'default value 100000000ms (27+ hours), use 0 to disable timeout"
		+	"\n"
		+	"\n'Max time allowed between script calling ScapaAutoBeginLoop and script calling ScapaFinish, before script is shutdown (applies only to scripts containing a Scapa loop)"
		+	"\nscriptScapaFinishTimeout	300000	'default value 300000ms (5 mins), use 0 to disable timeout"
		+	"\n"
		+	"\n'Maximum number of attempts to shutdown/recover/restart the script"
		+	"\nmaxScriptAttempt 10	'default value 10 attempts, use 0 to never restart script"
		+	"\n"
		+	"\n'Script to clear up session after main script fails"
		+	"\n'recoveryScript \"C:\\Program Files\\Scapa Platfrom\\UserFiles\\recovery.bat\"	'optional"
		+	"\n"
		+	"\n'On script timeout a screendump will be taken and saved to file"
		+	"\nscreenDumpOnTimeout	FALSE	'default value FALSE, options TRUE/FALSE"
		//+	"\n"		
		//+	"\n'Period at which metagent auto-checks for 'Test Stop' request. Performs script shutdown accordingly, thus expediting test finalisation"
		//+	"\ncheckTestStoppedPeriod	300000	'default value 300000ms (5 mins), use 0 to disable check"
		+	"\n\n"
		+	"\n' ***** Initalization Configuration *****"
		+	"\n'Time allowed for session to launch (pre login)"
		+	"\nlaunchTimeout	40000	'default value 40000ms (40 secs), use 0 to disable timeout"
		+	"\n"
		+	"\n'Time (ms) allowed before attempting to get rid of any unexpected dialogs when starting session"
		+	"\nstartupTimeout	30000	'default value 30000ms (30 secs), use 0 to disable timeout"
		+	"\n"
		+	"\n'Maximum attempts to get rid of unexpected dialogs"
		+	"\nmaxDialogAttempt 5	'default value 5 times, use 0 to disable"
		+	"\n"
		+	"\n'Keystroke to use to get rid of dialogs in session"
		+	"\nkeystroke	RETURN	'default is the return/enter key, options RETURN/ESCAPE/SPACE/NONE or single character"
		+	"\n"
		+	"\n'Pre-set sub-sequence timers in session login phase"
		+	"\ntimeSessionStartUp	FALSE	'default value FALSE, options TRUE/FALSE/VERBOSE"
		+	"\n"
		+	"\n'Validation string which must be found in connection file, otherwise Session Client will not be launched"
		+	"\nconnectionFileValidationString	\"\"	'default is the empty string, which means no connection file validation"
		+	"\n"
		+	"\n'Validation string for session client window title. Specified string must form part of session client window title"
		+	"\nsessionClientWindowTitle	\"\"	'default is the empty string, which means Scapa's default window title validation will be performed"
		+	"\n"
		+	"\n'Validation string for session client window class. Specified string must form part of session client window class"
		+	"\nsessionClientWindowClass	\"\"	'default is the empty string, which means Scapa's default window class validation will be performed (based on matching \"#32770\" or \"TSSHELLWND\" or \"WindowsForms10\")");
	
	// THINCLIENT_SETRECOVERYCONFIG ARGUMENT
	String recoveryConfigFile = defaultRecoverySettings;

	// THINCLIENT_SETSCRIPT ARGUMENTS
	String initializePath = "";
	String executablePath = "";
	String scriptPath = "";
	String [] supportFilePaths = new String[0];
	
	// SCRIPT_EDITING
	String scriptEditorPath = "";
	String scriptEditingHRes = "800";
	String scriptEditingVRes = "600";
	
	// KEEPS TRACK OF WHETHER THE transientLogin VALUE HAS BEEN CHANGED
	boolean transientLoginInitialValue;
	
	// KEEPS TRACK OF WHETHER THE scapaLoop VALUE HAS BEEN CHANGED
	boolean scapaLoopInitialValue;
	
    private String testComponentName;
    private String testCaseName;

	// CONSTRUCTOR
	public ThinClientTaskCreator()
	{
		groups = new Group[GROUP_COUNT];

		groups[USERS_GROUP] 								= new Group(USERS_GROUP,						"users");
		groups[KEYSTROKES_GROUP]							= new Group(KEYSTROKES_GROUP,					"keystrokes");
		groups[FT_MACHINES_GROUP] 							= new Group(FT_MACHINES_GROUP,					"FileTransfer_Machines");
		groups[FT_FILES_GROUP] 								= new Group(FT_FILES_GROUP,						"FileTransfer_Files");
		groups[FT_CONNECTION_GROUP] 						= new Group(FT_CONNECTION_GROUP,				"FileTransfer_Connection");
		groups[SCRIPT_EDITING_FILES_GROUP]					= new Group(SCRIPT_EDITING_FILES_GROUP,			"Script_Editing_Files");
		groups[SCRIPT_EDITING_CONNECTION_GROUP]				= new Group(SCRIPT_EDITING_CONNECTION_GROUP,	"Script_Editing_Connection");

		groupsHash = new Hashtable();
		for (int i=0; i<groups.length; i++)
		{
			groupsHash.put(groups[i].name, groups[i]);
		}

		parameters = new Parameter[PARAMETER_COUNT];		

		parameters[CLIENTHANDLE_PARAMETER] 						= new Parameter(CLIENTHANDLE_PARAMETER, 					"P0",							null,											"ThinClient_CLIENT",	true,	"out",	"");
		parameters[USERNAMES_PARAMETER] 						= new Parameter(USERNAMES_PARAMETER,						"P1",							groups[USERS_GROUP].name,						"ThinClient_USER",		false,	"in",	"");
		parameters[PASSWORDS_PARAMETER] 						= new Parameter(PASSWORDS_PARAMETER,						"P2",							groups[USERS_GROUP].name,						"ThinClient_PASSWORD",	false,	"in",	"");
		parameters[EXTRAKEYSTROKES_PARAMETER] 					= new Parameter(EXTRAKEYSTROKES_PARAMETER,					"P3",			 				groups[KEYSTROKES_GROUP].name,					"ThinClient_KEYSTROKES",false,	"in",	"");
		//parameters[KEYSTROKESDELAY_PARAMETER] 					= new Parameter(KEYSTROKESDELAY_PARAMETER,					"KeystrokesDelay", 				groups[USERS_GROUP].name,						"int",					false,	"in",	"10000");
		
		parameters[FT_MACHINE_NAME_PARAMETER] 					= new Parameter(FT_MACHINE_NAME_PARAMETER,					"FT_MachineName",				groups[FT_MACHINES_GROUP].name,					"string", 				false,	"in",	"");
		parameters[FT_SDM_PARAMETER] 							= new Parameter(FT_SDM_PARAMETER,							"FT_SDM",						groups[FT_MACHINES_GROUP].name,					"boolean",				false,	"in",	"false");
		parameters[FT_SUT_PARAMETER] 							= new Parameter(FT_SUT_PARAMETER,							"FT_SUT",						groups[FT_MACHINES_GROUP].name,					"boolean",				false,	"in",	"false");
		parameters[FT_REMOTE_FILE_NAME_PARAMETER] 				= new Parameter(FT_REMOTE_FILE_NAME_PARAMETER,				"FT_RemoteFileName",			groups[FT_FILES_GROUP].name,					"string",				false,	"in",	"");
		parameters[FT_PUSH_PARAMETER] 							= new Parameter(FT_PUSH_PARAMETER,							"FT_Push",						groups[FT_FILES_GROUP].name,					"boolean",				false,	"in",	"false");
		parameters[FT_PULL_PARAMETER] 							= new Parameter(FT_PULL_PARAMETER,							"FT_Pull",						groups[FT_FILES_GROUP].name, 					"boolean",				false,	"in",	"false");
		parameters[FT_LOCAL_FILE_NAME_PARAMETER] 				= new Parameter(FT_LOCAL_FILE_NAME_PARAMETER,				"FT_LocalFileName",				groups[FT_FILES_GROUP].name,					"string",				false,	"in",	"");
		
		parameters[FT_PROTOCOL_PARAMETER] 						= new Parameter(FT_PROTOCOL_PARAMETER,						"FT_Protocol",					groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"ICA");
		parameters[FT_PARAMETERS_FILE_PARAMETER] 				= new Parameter(FT_PARAMETERS_FILE_PARAMETER,				"FT_ParametersFile",			groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"");
		parameters[FT_SERVER_INSTALLATION_PARAMETER] 			= new Parameter(FT_SERVER_INSTALLATION_PARAMETER,			"FT_ServerInstallation",		groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"c:\\program files\\scapa platform");
		parameters[FT_USERNAME_PARAMETER] 						= new Parameter(FT_USERNAME_PARAMETER,						"FT_Username",					groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"");
		parameters[FT_PASSWORD_PARAMETER] 						= new Parameter(FT_PASSWORD_PARAMETER,						"FT_Password",					groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"");
		parameters[FT_DOMAIN_PARAMETER] 						= new Parameter(FT_DOMAIN_PARAMETER,						"FT_Domain",					groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"");
		parameters[FT_EXTRAKEYSTROKES_PARAMETER] 				= new Parameter(FT_EXTRAKEYSTROKES_PARAMETER,				"FT_ExtraKeystrokes",			groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"");
		parameters[FT_KEYSTROKESDELAY_PARAMETER] 				= new Parameter(FT_KEYSTROKESDELAY_PARAMETER,				"FT_KeystrokesDelay",			groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"10000");
/*manualClient*/
//		parameters[FT_MANUAL_CLIENT_PARAMETER] 					= new Parameter(FT_MANUAL_CLIENT_PARAMETER,					"FT_ManualClient",				groups[FT_CONNECTION_GROUP].name,				"string",				false,	"in",	"");
		parameters[FT_USING_CLIENTOBJECT_PARAMETER] 			= new Parameter(FT_USING_CLIENTOBJECT_PARAMETER,			"FT_UsingParametersFile",		groups[FT_CONNECTION_GROUP].name,				"boolean",				false,	"in",	"false");
		
		parameters[SESSION_GENERALISATION_FILE_PARAMETER] 		= new Parameter(SESSION_GENERALISATION_FILE_PARAMETER,		"LoginGeneralisationFile",		null,											"string",				false,	"in",	"");
		parameters[USE_SESSION_GENERALISATION_FILE_PARAMETER] 	= new Parameter(USE_SESSION_GENERALISATION_FILE_PARAMETER,	"UseLoginGeneralisationFile",	null,											"boolean",				false,	"in",	"false");
		parameters[CLIENTOBJECT_PARAMETER] 						= new Parameter(CLIENTOBJECT_PARAMETER,						"ParametersFile",				null,											"string",				false,	"in",	"");
		
		parameters[SCRIPT_EDITING_WORKSPACE_PATH]				= new Parameter(SCRIPT_EDITING_WORKSPACE_PATH,				"Workspace_Path",				groups[SCRIPT_EDITING_FILES_GROUP].name,		"string",				false,	"in",	"");
		parameters[SCRIPT_EDITING_SDM_PATH]						= new Parameter(SCRIPT_EDITING_SDM_PATH,					"SDM_Path",						groups[SCRIPT_EDITING_FILES_GROUP].name,		"string",				false,	"in",	"");
		parameters[SCRIPT_EDITING_PRIMARY_PATH]					= new Parameter(SCRIPT_EDITING_PRIMARY_PATH,				"Primary_Source",				groups[SCRIPT_EDITING_FILES_GROUP].name,		"boolean",				false,	"in",	"false");
		parameters[SCRIPT_EDITOR]								= new Parameter(SCRIPT_EDITOR,								"Script_Editor",				null,											"string",				false,	"in",	"");
		parameters[SCRIPT_EDITOR_DEFAULT_SDM_PATH]				= new Parameter(SCRIPT_EDITOR_DEFAULT_SDM_PATH,				"Script_Editor_Default_Path",	null,											"string",				false,	"in",	"c:\\program files\\scapa platform\\UserFiles");
		
		parameters[SCRIPT_EDITING_USING_CLIENT_OBJECT]			= new Parameter(SCRIPT_EDITING_USING_CLIENT_OBJECT,			"SDM_UsingParametersFile",		groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"boolean", 				false,	"in",	"false");
		parameters[SCRIPT_EDITING_CLIENT_OBJECT]				= new Parameter(SCRIPT_EDITING_CLIENT_OBJECT,				"SDM_ParametersFile",			groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"");
		parameters[SCRIPT_EDITING_CONNECT_TO]					= new Parameter(SCRIPT_EDITING_CONNECT_TO,					"SDM_Connect_To",				groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"");
		parameters[SCRIPT_EDITING_PROTOCOL]						= new Parameter(SCRIPT_EDITING_PROTOCOL,					"SDM_Protocol",					groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"ICA");
		parameters[SCRIPT_EDITING_CONNECTION_TYPE]				= new Parameter(SCRIPT_EDITING_CONNECTION_TYPE,				"SDM_Connection_Type",			groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"0");
		parameters[SCRIPT_EDITING_SERVER_INSTALLATION]			= new Parameter(SCRIPT_EDITING_SERVER_INSTALLATION,			"SDM_ServerInstallation",		groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"c:\\program files\\scapa platform");
		parameters[SCRIPT_EDITING_HRES]							= new Parameter(SCRIPT_EDITING_HRES,						"SDM_HRes",						groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"1024");
		parameters[SCRIPT_EDITING_VRES]							= new Parameter(SCRIPT_EDITING_VRES,						"SDM_VRes",						groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"768");
		parameters[SCRIPT_EDITING_USER]							= new Parameter(SCRIPT_EDITING_USER,						"SDM_User",						groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"");
		parameters[SCRIPT_EDITING_PASSWORD]						= new Parameter(SCRIPT_EDITING_PASSWORD,					"SDM_Password",					groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"");
		parameters[SCRIPT_EDITING_DOMAIN]						= new Parameter(SCRIPT_EDITING_DOMAIN,						"SDM_Domain",					groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"");
		parameters[SCRIPT_EDITING_USING_EXTRA_KEYSTROKES]		= new Parameter(SCRIPT_EDITING_USING_EXTRA_KEYSTROKES,		"SDM_UsingExtraKeystrokes",		groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"boolean", 				false,	"in",	"false");
		parameters[SCRIPT_EDITING_EXTRA_KEYSTROKES]				= new Parameter(SCRIPT_EDITING_EXTRA_KEYSTROKES,			"SDM_ExtraKeystrokes",			groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"");
		parameters[SCRIPT_EDITING_EXTRA_KEYSTROKES_DELAY]		= new Parameter(SCRIPT_EDITING_EXTRA_KEYSTROKES_DELAY,		"SDM_ExtraKeystrokesDelay",		groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"");
		parameters[SCRIPT_EDITING_USING_MANUAL_CLIENT]			= new Parameter(SCRIPT_EDITING_USING_MANUAL_CLIENT,			"SDM_UsingManualClient",		groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"boolean", 				false,	"in",	"false");
		parameters[SCRIPT_EDITING_MANUAL_CLIENT]				= new Parameter(SCRIPT_EDITING_MANUAL_CLIENT,				"SDM_ManualClient",				groups[SCRIPT_EDITING_CONNECTION_GROUP].name,	"string", 				false,	"in",	"");
		
		parametersHash = new Hashtable();
		for (int i=0; i<parameters.length; i++)
		{
			parametersHash.put(parameters[i].name, parameters[i]);
		}
	}
	
	
	/*
	public ThinClientTaskCreator(String fileName)
	{
		this();
		this.fileName = fileName;
	}
	*/
	
	public void setTestComponentName(String tcName)
	{
		testComponentName = tcName;
	}

	public void setTestCaseName(String tcName)
	{
		testCaseName = tcName;
	}
	
	public String getTestComponentName()
	{
		return testComponentName;
	}

	public String getTestCaseName()
	{
		return testCaseName;
	}
	
	private void resetDefaults()
	{
		generalisedUsers = true;
		usingKeystrokes = false;
		usingManualClient = false;
		transientLogin = true;
		scapaCalls = false;
		scapaLoop = false;
		usingClientObject = false;
		oldStyle = false;
		
		user = "";
		password = "";
		extraKeystrokes = "";
		manualClient = "";
		keystrokesDelay = "10000";
		protocolType = "ICA";
		connectionName = "";
		connectionType = "0";
		domainName = "";
		hRes = "640";
		vRes = "480";
		scapaPath = "c:\\program files\\scapa platform";
		clientObjectPath = "";
		applicationName = "";
		
		generaliseUsername = true;
		generalisePassword = true;
		generaliseExtraKeystrokes = false;
		
		loginDelay = "5000";

		// THINCLIENT_SETRECOVERYCONFIG ARGUMENT
		recoveryConfigFile = Utilities.stdPath("samples\\recovery.cfg");

		// THINCLIENT_SETSCRIPT ARGUMENTS
		initializePath = "";
		executablePath = "";
		scriptPath = "";
		
		supportFilePaths = new String[0];
		
		// SCRIPT_EDITING
		scriptEditorPath = "";
		scriptEditingHRes = "800";
		scriptEditingVRes = "600";
	}
	

	/**
	 *  This method creates a brand new ThinClient Task from scratch
	 */
	/*
	public void createTask() throws DocumentHelperException
	{
		// CREATE A NEW TASK DOCUMENT
		DocumentHelper helper = new DocumentHelper();
		Document document = helper.blankDocument("usecase");
		
		createTask(document);
		
		helper.storeDocument(document, fileName);
	}
	*/
	
	public void createTask(Document document)
	{
		// DOCUMENT ELEMENT
		Element docElement = document.getDocumentElement();
		
		String connectorName = "ThinClient";
		//if (protocolType.equals("none")) connectorName = "ThickClient"; //removed as no longer seperate wrapper

		// USECASE ATTRIBUTES
		//<usecase application="com.scapatech.generic.ThinClient" baseVersion="2.0" connectorVersion="2.0">
		docElement.setAttribute("application", "com.scapatech.generic." + connectorName);
		docElement.setAttribute("baseVersion", "2.0");
		docElement.setAttribute("connectorVersion", "2.0");
		
		// DECLARE SECTION
		Element declareElement = document.createElement("declare");
		docElement.appendChild(declareElement);

		// GROUPS
		for (int i=0; i<groups.length; i++)
		{
			declareElement.appendChild(groups[i].create(document));
		}

		((Parameter)parametersHash.get(parameters[CLIENTHANDLE_PARAMETER].name)).setType(connectorName + "_CLIENT");
		((Parameter)parametersHash.get(parameters[USERNAMES_PARAMETER].name)).setType(connectorName + "_USER");
		((Parameter)parametersHash.get(parameters[PASSWORDS_PARAMETER].name)).setType(connectorName + "_PASSWORD");
		((Parameter)parametersHash.get(parameters[EXTRAKEYSTROKES_PARAMETER].name)).setType(connectorName + "_KEYSTROKES");

		// PARAMETERS
		for (int i=0; i<parameters.length; i++)
		{
			declareElement.appendChild(parameters[i].create(document));
		}
			
		// EXECUTE SECTION
		Element executeElement = document.createElement("execute");
		docElement.appendChild(executeElement);							
		
		// START FLAG
		Element startElement = document.createElement("mark");
		startElement.setAttribute("type", "start");
		startElement.setAttribute("name", "default");
		
		// FINISH FLAG
		Element finishElement = document.createElement("mark");
		finishElement.setAttribute("type", "finish");
		finishElement.setAttribute("name", "default");
		
		if (transientLogin)
		{
			executeElement.appendChild(startElement);
		}
		
		// THINCLIENTSTARTUP
		Element startupCallElement = document.createElement("call");
		if (usingKeystrokes)
		{
			startupCallElement.setAttribute("procedure", connectorName + "StartupEx");
		}
		else
		{
			startupCallElement.setAttribute("procedure", connectorName + "Startup");
		}
		startupCallElement.appendChild(createParameterizedData(document, "out", parameters[CLIENTHANDLE_PARAMETER].name, null));
		startupCallElement.appendChild(createData(document, "in", protocolType));
		
		if (generaliseUsername)
			startupCallElement.appendChild(createParameterizedData(document, "in", parameters[USERNAMES_PARAMETER].name, user));
		else
			startupCallElement.appendChild(createData(document, "in", user));
		
		if (generalisePassword)
			startupCallElement.appendChild(createParameterizedData(document, "in", parameters[PASSWORDS_PARAMETER].name, password));
		else
			startupCallElement.appendChild(createData(document, "in", password));
		
		startupCallElement.appendChild(createData(document, "in", connectionName));
		startupCallElement.appendChild(createData(document, "in", connectionType));
		startupCallElement.appendChild(createData(document, "in", domainName));
		if (usingKeystrokes)
		{
			if (generaliseExtraKeystrokes)
				startupCallElement.appendChild(createParameterizedData(document, "in", parameters[EXTRAKEYSTROKES_PARAMETER].name, extraKeystrokes));
			else
				startupCallElement.appendChild(createData(document, "in", extraKeystrokes));

			//startupCallElement.appendChild(createParameterizedData(doc, "in", parameters[KEYSTROKESDELAY_PARAMETER].name, keystrokesDelay));
			startupCallElement.appendChild(createData(document, "in", keystrokesDelay));
		}
		startupCallElement.appendChild(createData(document, "in", hRes));
		startupCallElement.appendChild(createData(document, "in", vRes));
		startupCallElement.appendChild(createData(document, "in", scapaPath));
		if (usingClientObject)
		{
			startupCallElement.appendChild(createData(document, "in", clientObjectPath));
		}
		else
		{
			startupCallElement.appendChild(createData(document, "in", ""));
		}
		startupCallElement.appendChild(createData(document, "in", applicationName));
		startupCallElement.appendChild(createData(document, "in", loginDelay));
		executeElement.appendChild(startupCallElement);
		
		// THINCLIENTSETRECOVERYCONFIG  
		int index = recoveryConfigFile.indexOf("scapatools");
		if (index > 0)
			recoveryConfigFile = recoveryConfigFile.substring(0, index) + "samples\\recovery.cfg";	
		
		Element setRecoveryConfigCallElement = document.createElement("call");
		setRecoveryConfigCallElement.setAttribute("procedure", connectorName + "SetRecoveryConfig");
		setRecoveryConfigCallElement.appendChild(createParameterizedData(document, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
		setRecoveryConfigCallElement.appendChild(createData(document, "in", recoveryConfigFile));
		executeElement.appendChild(setRecoveryConfigCallElement);
		
		if (usingManualClient)
		{
			Element setManualClientCallElement = document.createElement("call");
			setManualClientCallElement.setAttribute("procedure", connectorName + "SetManualClient");
			setManualClientCallElement.appendChild(createParameterizedData(document, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
			setManualClientCallElement.appendChild(createData(document, "in", manualClient));
			executeElement.appendChild(setManualClientCallElement);
		}
		    
		// THINCLIENTSETSCRIPT
		Element setScriptCallElement = document.createElement("call");
		setScriptCallElement.setAttribute("procedure", connectorName + "SetScript");
		setScriptCallElement.appendChild(createParameterizedData(document, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
		setScriptCallElement.appendChild(createData(document, "in", executablePath));
		setScriptCallElement.appendChild(createData(document, "in", scriptPath));
		setScriptCallElement.appendChild(createData(document, "in", initializePath));
		StringBuffer supportFilesConcat = new StringBuffer();
		for (int i=0; i<supportFilePaths.length; i++)
		{
			if (i != 0)
				supportFilesConcat.append("\t");
			supportFilesConcat.append(supportFilePaths[i]);
		}
		setScriptCallElement.appendChild(createData(document, "in", supportFilesConcat.toString()));
		if (scapaCalls)
		{
			setScriptCallElement.appendChild(createData(document, "in", "0"));
		}
		else
		{
			setScriptCallElement.appendChild(createData(document, "in", "1"));
		}
		executeElement.appendChild(setScriptCallElement);
		
		// THINCLIENTINITIALIZE
		Element initializeCallElement = document.createElement("call");
		initializeCallElement.setAttribute("procedure", connectorName + "Initialize");
		initializeCallElement.appendChild(createParameterizedData(document, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
		executeElement.appendChild(initializeCallElement);
		
		// START FLAG FOR PERSISTENT LOGINS WITH NO SCAPALOOP IN SCRIPT
		if (!transientLogin && !scapaLoop)
		{		
			executeElement.appendChild(startElement);
		}
		
		// THINCLIENTSTART
		Element startCallElement = document.createElement("call");
		startCallElement.setAttribute("procedure", connectorName + "Start");
		startCallElement.appendChild(createParameterizedData(document, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
		executeElement.appendChild(startCallElement);

		// START FLAG FOR PERSISTENT LOGINS WITH SCAPA CALLS IN SCRIPT
		if (!transientLogin && scapaLoop)
		{		
			executeElement.appendChild(startElement);
		}

		// THINCLIENTLISTENER
		Element listenerCallElement = document.createElement("call");
		listenerCallElement.setAttribute("procedure", connectorName + "Listener");
		listenerCallElement.appendChild(createParameterizedData(document, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
		executeElement.appendChild(listenerCallElement);

		// FINISH FLAG FOR PERSISTENT LOGINS WITH SCAPALOOP IN SCRIPT
		if (!transientLogin && scapaLoop)
		{		
			executeElement.appendChild(finishElement);
		}

		// THINCLIENTFINISH
		Element finishCallElement = document.createElement("call");
		finishCallElement.setAttribute("procedure", connectorName + "Finish");
		finishCallElement.appendChild(createParameterizedData(document, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
		executeElement.appendChild(finishCallElement);

		// FINISH FLAG FOR PERSISTENT LOGINS WITH NO SCAPALOOP IN SCRIPT
		if (!transientLogin && !scapaLoop)
		{		
			executeElement.appendChild(finishElement);
		}

		// THINCLIENTCLEANUP
		Element cleanupCallElement = document.createElement("call");
		cleanupCallElement.setAttribute("procedure", connectorName + "Cleanup");
		cleanupCallElement.appendChild(createParameterizedData(document, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
		executeElement.appendChild(cleanupCallElement);

		if (transientLogin)
		{
			executeElement.appendChild(finishElement);
		}
	}
	
	/**
	 * This method extracts the relevant bits of data from an existing ThinClient Task into the 
	 * corresponding Task properties of this class so they can be accessed through their various
	 * getter methods.
	 */
	/*
	public void openTask() throws ThinClientTaskCreatorException, DocumentHelperException
	{
        // CREATE THE DOCUMENT
        Document document = (new DocumentHelper()).fetchDocument(fileName);
        openDocument(document);
	}
	*/
	
	public void openDocument(Document doc) throws ThinClientTaskCreatorException
	{
        // READ THE DOCUMENT ELEMENT
        Element docElement = doc.getDocumentElement();
        
        String connectorFullName = docElement.getAttribute("application");
        String connectorName = connectorFullName.substring(connectorFullName.lastIndexOf(".") + 1);
        
        Application application = null;
        try
		{
        	application = new Application(connectorFullName, true);
		}
        catch (Exception e)
		{
        	throw new ThinClientTaskCreatorException("Unable to read " + connectorFullName + " application.xml\n" + e.getMessage());
		}

		// DECLARE SECTION
		Element declareElement = (Element)doc.getElementsByTagName("declare").item(0);

		// GROUPS
		NodeList groupNodes = declareElement.getElementsByTagName("group");
		for (int i=0; i<groupNodes.getLength(); i++)
		{
			Element group = (Element)groupNodes.item(i);
			String groupName = group.getAttribute("name");
			
			if (groupName.equals(groups[USERS_GROUP].name))
			{
				Element picker = (Element)group.getFirstChild();
				Element index = (Element)picker.getFirstChild();
				
				generalisedUsers = index.getAttribute("wraps").equals("yes");
			}
		}
		
		// PARAMETERS
		NodeList parameterNodes = declareElement.getElementsByTagName("parameter");
		for (int i=0; i<parameterNodes.getLength(); i++)
		{
			Element parameterElement = (Element)parameterNodes.item(i);
			String parameterName = parameterElement.getAttribute("name");
			
			Parameter parameter = (Parameter)parametersHash.get(parameterName);

			if (parameter != null)
			{			
				parameter.open(parameterElement);
			}
		}

		// EXECUTE SECTION
		Element executeElement = (Element)doc.getElementsByTagName("execute").item(0);
		
		Node thinClientListenerCall = null;
		
		String currentThinClientCall = "";
		transientLogin = false;
		scapaCalls = false;
		scapaLoop = false;
		
		Element startMarkElement = null;
		Element finishMarkElement = null;
		Element startupCallElement = null;
		Element startupExCallElement = null;		
		Element setRecoveryConfigCallElement = null;
		Element setManualClientCallElement = null;
		Element setScriptCallElement = null;
		Element initializeCallElement = null;
		Element startCallElement = null;
		Element listenerCallElement = null;
		Element finishCallElement = null;
		Element cleanupCallElement = null;
		
		// CALLS
		NodeList children = executeElement.getChildNodes();
		for (int i=0; i<children.getLength(); i++)
		{
			Element child = (Element)children.item(i);
			
			String nodeName = child.getNodeName();
			
			if (nodeName.equals("mark"))
			{
				String markType = child.getAttribute("type");
				
				if (markType.equals("start"))
				{
					startMarkElement = child;
					if (currentThinClientCall.equals(""))
					{
						transientLogin = true;
					}
					else
					{
						if (currentThinClientCall.equals(connectorName + "Start")) scapaLoop = true;
					}
				}
				else if (markType.equals("finish"))
				{
					finishMarkElement = child;
				}
			}
			else if (nodeName.equals("call"))
			{
				String procedure = child.getAttribute("procedure");
				
				if (procedure.equals(connectorName + "Startup"))
				{
					if (startupCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_CALLS", connectorName));
					}
					if (startupExCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_START_CALL", connectorName));
					}
					
					if (!currentThinClientCall.equals(""))
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(currentThinClientCall + " "+TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_FOUND_BEFORE", connectorName));
					}
					
					startupCallElement = child;
					
					currentThinClientCall = procedure;
					usingKeystrokes = false;
	
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// PROTOCOL TYPE
								protocolType = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 2:	// USERNAMES
								user = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								parameters[USERNAMES_PARAMETER].check(data, parameterNodes);
								generaliseUsername = isDataParameterised(data);
								break;
							case 3:	// PASSWORDS
								password = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								parameters[PASSWORDS_PARAMETER].check(data, parameterNodes);
								generalisePassword = isDataParameterised(data);
								break;
							case 4:	// CONNECTION NAME
								connectionName = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);						
								break;
							case 5:	// CONNECTION TYPE
								connectionType = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 6:	// DOMAIN NAME
								domainName = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 7:	// HRES
								hRes = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 8:	// VRES
								vRes = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 9:	// SCAPAPATH
								scapaPath = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 10:	// CLIENT OBJECT PATH
								String path = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes).trim();
								if (path.equals(""))
								{
									usingClientObject = false;
									clientObjectPath = parameters[CLIENTOBJECT_PARAMETER].getSampled();
								}
								else
								{
									usingClientObject = true;
									clientObjectPath = path;
								}
								break;
							case 11:	// APPLICATION NAME
								applicationName = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 12:	// LOGIN DELAY
								loginDelay = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
						}
					}
				}
				else if (procedure.equals(connectorName + "StartupEx"))
				{
					if (startupExCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_CALLS_EX", connectorName));
					}
					if (startupCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_START_CALL", connectorName));
					}

					if (!currentThinClientCall.equals(""))
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(currentThinClientCall +" "+ TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_FOUND_BEF_EX", connectorName));
					}

					startupExCallElement = child;
					
					currentThinClientCall = procedure;
					usingKeystrokes = true;
	
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// PROTOCOL TYPE
								protocolType = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 2:	// USERNAMES
								user = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								parameters[USERNAMES_PARAMETER].check(data, parameterNodes);
								generaliseUsername = isDataParameterised(data);
								break;
							case 3:	// PASSWORDS
								password = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								parameters[PASSWORDS_PARAMETER].check(data, parameterNodes);
								generalisePassword = isDataParameterised(data);
								break;
							case 4:	// CONNECTION NAME
								connectionName = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);			
								break;
							case 5:	// CONNECTION TYPE
								connectionType = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 6:	// DOMAIN NAME
								domainName = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 7:	// EXTRA KEYSTROKES
								extraKeystrokes = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								parameters[EXTRAKEYSTROKES_PARAMETER].check(data, parameterNodes);
								generaliseExtraKeystrokes = isDataParameterised(data);
								break;
							case 8:	// KEYSTROKES DELAYS
								keystrokesDelay = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								//checkParameterisation(KEYSTROKESDELAY_PARAMETER, data, parameterNodes);
								break;
							case 9:	// HRES
								hRes = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 10:	// VRES
								vRes = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 11:	// SCAPAPATH
								scapaPath = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 12:	// CLIENT OBJECT PATH
								String path = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes).trim();
								if (path.equals(""))
								{
									usingClientObject = false;
									clientObjectPath = parameters[CLIENTOBJECT_PARAMETER].getSampled();									
								}
								else
								{
									usingClientObject = true;
									clientObjectPath = path;
								}
								break;
							case 13:	// APPLICATION NAME
								applicationName = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 14:	// LOGIN DELAY
								loginDelay = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
						}
					}
				}
				else if (procedure.equals(connectorName + "SetRecoveryConfig"))
				{
					if (setScriptCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_CONF_CALLS", connectorName));
					}
					if (!(currentThinClientCall.equals(connectorName + "Startup") || currentThinClientCall.equals(connectorName + "StartupEx")|| currentThinClientCall.equals(connectorName + "SetManualClient")))
					{
						resetDefaults();
						//throw new ThinClientTaskCreatorException(connectorName + "SetRecoveryConfig call not directly preceded by " + connectorName + "Startup call or " + connectorName + "StartupEx call in Task");
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_SET_CONFG_CALL", new String[]{connectorName, connectorName}));
					}
					
					setRecoveryConfigCallElement = child;
					
					currentThinClientCall = procedure;
					
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// RECOVERY CONFIG FILE
								recoveryConfigFile = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
						}
					}
				}
				else if (procedure.equals(connectorName + "SetManualClient"))
				{
					if (setScriptCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_CONF_CALLS", connectorName));
					}
					if (!(currentThinClientCall.equals(connectorName + "Startup") || currentThinClientCall.equals(connectorName + "StartupEx") || currentThinClientCall.equals(connectorName + "SetRecoveryConfig")))
					{
						resetDefaults();
						//throw new ThinClientTaskCreatorException(connectorName + "SetRecoveryConfig call not directly preceded by " + connectorName + "Startup call or " + connectorName + "StartupEx call in Task");
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_SET_CONFG_CALL", new String[]{connectorName, connectorName}));
					}
					
					setManualClientCallElement = child;
					
					currentThinClientCall = procedure;
					
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// Manual Client Executable
								manualClient = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
						}
					}
				}
				else if (procedure.equals(connectorName + "SetScript"))
				{
					if (setScriptCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_SET_SCRIPT", connectorName));
					}
					if (!(currentThinClientCall.equals(connectorName + "Startup") || currentThinClientCall.equals(connectorName + "StartupEx") || currentThinClientCall.equals(connectorName + "SetRecoveryConfig") || currentThinClientCall.equals(connectorName + "SetManualClient")))
					{
						resetDefaults();
						//throw new ThinClientTaskCreatorException(connectorName + "SetScript call not directly preceded by " + connectorName + "Startup call, " + connectorName + "StartupEx call, or " + connectorName + "SetRecoveryConfig call in Task");
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_SET_SCRIPT_CALL", new String[]{connectorName, connectorName, connectorName }));
					}
					
					setScriptCallElement = child;
					
					currentThinClientCall = procedure;
					
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// EXECUTABLE
								executablePath = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 2:	// SCRIPT
								scriptPath = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 3:	// INITIALIZE
								initializePath = getValueFromData(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 4:	// SUPPORT FILES
								parseSupportFiles(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
							case 5:	// SCAPA CALLS
								parseScapaCalls(procedure, application.getArgumentDescription(procedure, j), data, parameterNodes);
								break;
						}
					}
				}
				else if (procedure.equals(connectorName + "Initialize"))
				{
					if (initializeCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_INITI_CALLS", connectorName));
					}
					
					if (!currentThinClientCall.equals(connectorName + "SetScript"))
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_INIT_CALL", connectorName));
					}
					
					initializeCallElement = child;
					
					currentThinClientCall = procedure;
				}
				else if (procedure.equals(connectorName + "Start"))
				{
					if (startCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_START_CALL", connectorName));
					}
					
					if (!currentThinClientCall.equals(connectorName + "Initialize"))
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_START_CALL_DIREC", connectorName));
					}
					
					startCallElement = child;
					
					currentThinClientCall = procedure;					
				}
				else if (procedure.equals(connectorName + "Listener"))
				{
					if (listenerCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_LIST_CALL", connectorName));
					}

					if (!currentThinClientCall.equals(connectorName + "Start"))
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_LIST_CALL", connectorName));
					}

					listenerCallElement = child;
					
					oldStyle = false;
					currentThinClientCall = procedure;
					thinClientListenerCall = child;

				}
				else if (procedure.equals(connectorName + "Finish"))
				{
					if (finishCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_FINISH", connectorName));
					}
					
					finishCallElement = child;
					
					currentThinClientCall = procedure;					
				}
				else if (procedure.equals(connectorName + "Cleanup"))
				{
					if (cleanupCallElement != null)
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_MULT_CLEAN", connectorName));
					}
					
					if (!currentThinClientCall.equals(connectorName + "Finish"))
					{
						resetDefaults();
						throw new ThinClientTaskCreatorException(connectorName + TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_CLEAN_DIREC", connectorName));
					}
					
					cleanupCallElement = child;
					
					currentThinClientCall = procedure;					
				}
				else if (procedure.equals(connectorName + "BeginLoop"))
				{
					oldStyle = true;					
					currentThinClientCall = procedure;
				}
				else if (procedure.equals(connectorName + "EndLoop"))
				{
					oldStyle = true;
					currentThinClientCall = procedure;
				}
				else if (procedure.equals(connectorName + "StopLoop"))
				{
					oldStyle = true;					
					currentThinClientCall = procedure;
				}
				else if (procedure.equals(connectorName + "SendString"))
				{
					oldStyle = true;					
					currentThinClientCall = procedure;
				}
				else if (procedure.equals(connectorName + "Rendezvous"))
				{
					oldStyle = true;
					currentThinClientCall = procedure;
				}
			}
		}
		
		if (startMarkElement == null && finishMarkElement == null)
		{
			transientLogin = true;
		}
		else if (startMarkElement == null || finishMarkElement == null)
		{
			resetDefaults();
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_CANT_FIND_MARKS"));
		}
		
		if (children.getLength()>0 && thinClientListenerCall == null) oldStyle = true;
	
		if (oldStyle)
		{
			scapaCalls = true;
			scapaLoop = true;
		}
		
		transientLoginInitialValue = transientLogin;
		scapaLoopInitialValue = scapaLoop;
		
		if (startupCallElement == null && startupExCallElement == null)
		{
			resetDefaults();
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_NO_START_CALL", connectorName));
		}
		
		if (setScriptCallElement == null)
		{
			resetDefaults();
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_NO_SET_SCRIPT", connectorName));
		}
		
		if (initializeCallElement == null)
		{
			resetDefaults();
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_NO_INITI_CALL", connectorName));
		}

		if (startCallElement == null)
		{
			resetDefaults();
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_NO_START_CALL_TSK", connectorName));
		}

		if (finishCallElement == null)
		{
			resetDefaults();
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_NO_FINISH_CALL", connectorName));
		}

		if (cleanupCallElement == null)
		{
			resetDefaults();
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_NO_CLEAN_CALL", connectorName));
		}
	}
	
	/**
	 * This method inserts the Task properties of this class into the corresponding
	 * sections of the ThinClient Task and saves the Task.
	 */
	/*
	public void saveTask() throws DocumentHelperException
	{
		Document document = (new DocumentHelper()).blankDocument("usecase");
		updateDocument(document);
		(new DocumentHelper()).storeDocument(document, fileName);	
	}
	*/
	
	public void updateDocument(Document doc) throws DocumentHelperException
	{
		// READ THE DOCUMENT ELEMENT
        Element docElement = doc.getDocumentElement();
        
		String oldConnectorName = docElement.getAttribute("application");
		oldConnectorName = oldConnectorName.substring(oldConnectorName.lastIndexOf(".") + 1);
		
		String newConnectorName = "ThinClient";
		//if (protocolType.equals("None")) newConnectorName = "ThickClient";//removed as no longer seperate wrapper

        docElement.setAttribute("application", "com.scapatech.generic." + newConnectorName);

		// DECLARE SECTION
		Element declareElement = (Element)doc.getElementsByTagName("declare").item(0);

		// GROUPS
		NodeList groupNodes = declareElement.getElementsByTagName("group");

		// CHECK THAT ALL THE EXPECTED GROUPS ARE PRESENT
		for (int i=0; i<groupNodes.getLength(); i++)
		{
			Element groupElement = (Element)groupNodes.item(i);
			String groupName = groupElement.getAttribute("name");
			Group group = (Group)groupsHash.get(groupName);
			
			if (group != null)
			{
				group.found = true;
				
				if (group.id == USERS_GROUP || group.id == KEYSTROKES_GROUP)
				{
					Element newGroup = group.create(doc);
					declareElement.insertBefore(newGroup, groupElement);
					declareElement.removeChild(groupElement);
				}
			}
		}
		
		// CREATE ANY GROUPS THAT WEREN'T FOUND
		for (int i=0; i<groups.length; i++)
		{
			if (!groups[i].found)
			{
				declareElement.appendChild(groups[i].create(doc));
			}
		}
		
		((Parameter)parametersHash.get(parameters[CLIENTHANDLE_PARAMETER].name)).setType(newConnectorName + "_CLIENT");
		((Parameter)parametersHash.get(parameters[USERNAMES_PARAMETER].name)).setType(newConnectorName + "_USER");
		((Parameter)parametersHash.get(parameters[PASSWORDS_PARAMETER].name)).setType(newConnectorName + "_PASSWORD");
		((Parameter)parametersHash.get(parameters[EXTRAKEYSTROKES_PARAMETER].name)).setType(newConnectorName + "_KEYSTROKES");
		
		// PARAMETERS
		NodeList parameterNodes = declareElement.getElementsByTagName("parameter");
		
		// CHECK THAT ALL THE EXPECTED PARAMETERS ARE PRESENT		
		for (int i=0; i<parameterNodes.getLength(); i++)
		{
			Element parameterElement = (Element)parameterNodes.item(i);
			String parameterName = parameterElement.getAttribute("name");
			
			if (parameterElement.getAttribute("type").startsWith(oldConnectorName))
			{
				String type = parameterElement.getAttribute("type");
				type = newConnectorName + type.substring(oldConnectorName.length());
				
				parameterElement.setAttribute("type", type);
			}
			
			Parameter parameter = (Parameter)parametersHash.get(parameterName);
			
			if (parameter != null)
			{
				parameter.found = true;
				parameter.save(parameterElement);
			}
		}
		
		// CREATE ANY PARAMETERS THAT WEREN'T FOUND		
		for (int i=0; i<parameters.length; i++)
		{
			if (!parameters[i].found)
			{
				declareElement.appendChild(parameters[i].create(doc));
			}
		}
		
		
		// NOW WE MAY HAVE CHANGED THE PARAMETERS ELEMENTS IN THE DOM SO WE'D BETTER
		// RESET OUR parameters NodeList FOR USE LATER
		parameterNodes = declareElement.getElementsByTagName("parameter");

		// EXECUTE SECTION
		Element executeElement = (Element)doc.getElementsByTagName("execute").item(0);
		
		String currentThinClientCall = null;
		
		//boolean transientLoginOK = true;
		//boolean scapaCallsOK = true;
		
		Node startMarkNode = null;
		Node finishMarkNode = null;
		Node startupCallNode = null;
		Node setScriptCallNode = null;
		Node recoveryConfigCallNode = null;
		Node manualClientCallNode = null;
		Node startCallNode = null;
		Node listenerCallNode = null;
		Node beginLoopCallNode = null;
		Node stopLoopCallNode = null;
		Node finishCallNode = null;
		Node cleanupCallNode = null;
		Node trailingNode = null;
		
		// CALLS
		NodeList children = executeElement.getChildNodes();
		for (int i=0; i<children.getLength(); i++)
		{
			Element child = (Element)children.item(i);
			
			String nodeName = child.getNodeName();
			
			if (nodeName.equals("mark"))
			{
				String markType = child.getAttribute("type");
				
				if (markType.equals("start"))
				{
					startMarkNode = child;
				}
				else if (markType.equals("finish"))
				{
					finishMarkNode = child;
				}
			}
			else if (nodeName.equals("call"))
			{
				String procedure = child.getAttribute("procedure");
				
				if (procedure.equals(oldConnectorName + "Startup"))
				{
					child.setAttribute("procedure", newConnectorName + "Startup");
					
					startupCallNode = child;
					
					currentThinClientCall = procedure;
					
					if (usingKeystrokes)
					{
						child.setAttribute("procedure", newConnectorName + "StartupEx");
						currentThinClientCall = newConnectorName + "StartupEx";
					}
					
					Node hResNode = null;					
					
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// PROTOCOL TYPE
								setDataValue(data, protocolType, parameterNodes);
								break;
							case 2:	// USERNAME
								setDataValue(data, user, parameterNodes);
								parameteriseData(data, generaliseUsername, parameters[USERNAMES_PARAMETER]);
								break;
							case 3:	// PASSWORD
								setDataValue(data, password, parameterNodes);
								parameteriseData(data, generalisePassword, parameters[PASSWORDS_PARAMETER]);
								break;
							case 4:	// CONNECTION NAME
								setDataValue(data, connectionName, parameterNodes);
								break;
							case 5:	// CONNECTION TYPE
								setDataValue(data, connectionType, parameterNodes);
								break;
							case 6:	// DOMAIN NAME
								setDataValue(data, domainName, parameterNodes);
								break;
							case 7:	// HRES
								setDataValue(data, hRes, parameterNodes);
								hResNode = data;
								break;
							case 8:	// VRES
								setDataValue(data, vRes, parameterNodes);
								break;
							case 9:	// SCAPAPATH
								setDataValue(data, scapaPath, parameterNodes);
								break;
							case 10:	// CLIENT OBJECT PATH
								if (usingClientObject)
								{
									setDataValue(data, clientObjectPath, parameterNodes);
								}
								else
								{
									setDataValue(data, "", parameterNodes);
								}
								break;
							case 11:	// APPLICATION NAME
								setDataValue(data, applicationName, parameterNodes);
								break;
							case 12:	// LOGIN DELAY
								setDataValue(data, loginDelay, parameterNodes);
								break;
						}
					}
					
					if (usingKeystrokes)
					{
						child.insertBefore(createParameterizedData(doc, "in", parameters[EXTRAKEYSTROKES_PARAMETER].name, extraKeystrokes), hResNode);						
						//child.insertBefore(createParameterizedData(doc, "in", parameters[KEYSTROKESDELAY_PARAMETER].name, keystrokesDelay), hResNode);
						child.insertBefore(createData(doc, "in", keystrokesDelay), hResNode);
					}
				}
				else if (procedure.equals(oldConnectorName + "StartupEx"))
				{
					child.setAttribute("procedure", newConnectorName + "StartupEx");
					
					startupCallNode = child;
					
					currentThinClientCall = procedure;

					if (!usingKeystrokes)
					{
						child.setAttribute("procedure", newConnectorName + "Startup");
						currentThinClientCall = newConnectorName + "Startup";
					}						
	
					Node extraKeystrokesNode = null;
					Node keystrokesDelayNode = null;
					
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// PROTOCOL TYPE
								setDataValue(data, protocolType, parameterNodes);
								break;
							case 2:	// USERNAME
								setDataValue(data, user, parameterNodes);
								parameteriseData(data, generaliseUsername, parameters[USERNAMES_PARAMETER]);
								break;
							case 3:	// PASSWORD
								setDataValue(data, password, parameterNodes);
								parameteriseData(data, generalisePassword, parameters[PASSWORDS_PARAMETER]);
								break;
							case 4:	// CONNECTION NAME
								setDataValue(data, connectionName, parameterNodes);
								break;
							case 5:	// CONNECTION TYPE
								setDataValue(data, connectionType, parameterNodes);
								break;
							case 6:	// DOMAIN NAME
								setDataValue(data, domainName, parameterNodes);
								break;
							case 7:	// EXTRA KEYSTROKES
								if (usingKeystrokes)
								{
									setDataValue(data, extraKeystrokes, parameterNodes);
									parameteriseData(data, generaliseExtraKeystrokes, parameters[EXTRAKEYSTROKES_PARAMETER]);
								}
								else
								{
									extraKeystrokesNode = data;
								}
								break;
							case 8:	// KEYSTROKES DELAYS
								if (usingKeystrokes)
								{
									setDataValue(data, keystrokesDelay, parameterNodes);
								}
								else
								{
									keystrokesDelayNode = data;
								}
								break;
							case 9:	// HRES
								setDataValue(data, hRes, parameterNodes);
								break;
							case 10:	// VRES
								setDataValue(data, vRes, parameterNodes);
								break;
							case 11:	// SCAPAPATH
								setDataValue(data, scapaPath, parameterNodes);
								break;
							case 12:	// CLIENT OBJECT PATH
								if (usingClientObject)
								{
									setDataValue(data, clientObjectPath, parameterNodes);
								}
								else
								{
									setDataValue(data, "", parameterNodes);
								}
								break;
							case 13:	// APPLICATION NAME
								setDataValue(data, applicationName, parameterNodes);
								break;
							case 14:	// LOGIN DELAY
								setDataValue(data, loginDelay, parameterNodes);
								break;
						}
					}
					
					if (!usingKeystrokes)
					{
						child.removeChild(extraKeystrokesNode);
						child.removeChild(keystrokesDelayNode);
					}
				}
				else if (procedure.equals(oldConnectorName + "SetRecoveryConfig"))
				{
					child.setAttribute("procedure", newConnectorName + "SetRecoveryConfig");
					
					recoveryConfigCallNode = child;
					currentThinClientCall = procedure;
					
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// RECOVERY FILE/CONTENT
								setDataValue(data, recoveryConfigFile, parameterNodes);								
								break;
						}
					}
				}
				else if (procedure.equals(oldConnectorName + "SetManualClient"))
				{
					child.setAttribute("procedure", newConnectorName + "SetManualClient");
					
					manualClientCallNode = child;
					currentThinClientCall = procedure;
					
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// MANUALCLIENT
								if (usingManualClient)
								    setDataValue(data, manualClient, parameterNodes);
								else
								    setDataValue(data, "", parameterNodes);
								    
								break;
						}
					}
				}
				else if (procedure.equals(oldConnectorName + "SetScript"))
				{
					child.setAttribute("procedure", newConnectorName + "SetScript");
					
					setScriptCallNode = child;
					currentThinClientCall = procedure;
					
					NodeList datas = child.getChildNodes();
					for (int j=1; j<datas.getLength(); j++)
					{
						Element data = (Element)datas.item(j);
						
						switch(j)
						{
							case 1:	// EXECUTABLE
								setDataValue(data, executablePath, parameterNodes);								
								break;
							case 2:	// SCRIPT
								setDataValue(data, scriptPath, parameterNodes);	
								break;
							case 3:	// INITIALIZE
								setDataValue(data, initializePath, parameterNodes);
								break;
							case 4:	// SUPPORT FILES
								StringBuffer sb = new StringBuffer();
								for (int k=0; k<supportFilePaths.length; k++)
								{
									if (k>0) sb.append("\t");
									sb.append(supportFilePaths[k]);
								}
								setDataValue(data, sb.toString(), parameterNodes);
								break;
							case 5:	// SCAPA CALLS
								if (oldStyle)
								{
									setDataValue(data, "0", parameterNodes);
								}
								else
								{
									if (scapaCalls)
										setDataValue(data, "0", parameterNodes);
									else
										setDataValue(data, "1", parameterNodes);
								}
								break;
						}
					}
				}
				else if (procedure.equals(oldConnectorName + "Start"))
				{
					child.setAttribute("procedure", newConnectorName + "Start");
					startCallNode = child;
				}
				else if (procedure.equals(oldConnectorName + "Listener"))
				{
					child.setAttribute("procedure", newConnectorName + "Listener");
					listenerCallNode = child;
				}
				else if (procedure.equals(oldConnectorName + "Finish"))
				{
					child.setAttribute("procedure", newConnectorName + "Finish");
					finishCallNode = child;
				}
				else if (procedure.equals(oldConnectorName + "Cleanup"))
				{
					child.setAttribute("procedure", newConnectorName + "Cleanup");
					cleanupCallNode = child;
				}
				else if (procedure.equals(oldConnectorName + "BeginLoop"))
				{
					child.setAttribute("procedure", newConnectorName + "BeginLoop");
					beginLoopCallNode = child;
				}
				else if (procedure.equals(oldConnectorName + "StopLoop"))
				{
					child.setAttribute("procedure", newConnectorName + "StopLoop");
					stopLoopCallNode = child;
				}
				else
				{
					if (!newConnectorName.equals(oldConnectorName))
					{
						String oldProcedure = child.getAttribute("procedure");
						oldProcedure = oldProcedure.substring(oldConnectorName.length());
						
						child.setAttribute("procedure", newConnectorName + oldProcedure);
					}
					if (cleanupCallNode != null && trailingNode == null)
					{
						trailingNode = child;
					}
				}
			}
		}
		
		// HAVING BEEN THROUGH ALL THE NODES OF THE EXECUTE SECTION WE NOW
		// KNOW IF THE START AND FINISH MARKS ARE POSITIONED CORRECTLY AND WE
		// MUST REPOSITION THEM IF NECESSARY
		if (!oldStyle && (transientLogin != transientLoginInitialValue || scapaLoop != scapaLoopInitialValue))
		{
			try
			{
				if (startMarkNode == null)
				{
					startMarkNode = doc.createElement("mark");
					((Element)startMarkNode).setAttribute("type", "start");
					((Element)startMarkNode).setAttribute("name", "default");
				}
				
				try
				{
					executeElement.removeChild(startMarkNode);
				}
				catch (Throwable t){}
				
				
				if (finishMarkNode == null)
				{
					finishMarkNode = doc.createElement("mark");
					((Element)finishMarkNode).setAttribute("type", "finish");
					((Element)finishMarkNode).setAttribute("name", "default");
				}

				try
				{
					executeElement.removeChild(finishMarkNode);
				}
				catch (Throwable t){}				
				
				if (transientLogin)
				{
					executeElement.insertBefore(startMarkNode, startupCallNode);
					if (trailingNode != null)
					{
						executeElement.insertBefore(finishMarkNode, trailingNode);
					}
					else
					{
						executeElement.appendChild(finishMarkNode);
					}
				}
				else
				{
					if (scapaLoop)
					{
						executeElement.insertBefore(startMarkNode, listenerCallNode);
						executeElement.insertBefore(finishMarkNode, finishCallNode);
					}
					else
					{
						executeElement.insertBefore(startMarkNode, startCallNode);
						executeElement.insertBefore(finishMarkNode, cleanupCallNode);
					}
				}
			}
			catch (NullPointerException e)
			{
				throw new DocumentHelperException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_HELP_EXCP_FAIL_START", newConnectorName));
			}
		}
		
		// HAVING BEEN THROUGH ALL THE NODES OF THE TASK WE NOW
		// KNOW IF THE ThinClientSetRecoveryConfig CALL IS ALREADY PRESENT,
		// OR IF WE NEED TO INSERT IT
		if (recoveryConfigCallNode == null)
		{
			recoveryConfigCallNode = doc.createElement("call");
			((Element)recoveryConfigCallNode).setAttribute("procedure", newConnectorName + "SetRecoveryConfig");
			recoveryConfigCallNode.appendChild(createParameterizedData(doc, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
			recoveryConfigCallNode.appendChild(createData(doc, "in", recoveryConfigFile));
			
			executeElement.insertBefore(recoveryConfigCallNode, setScriptCallNode);
		}
		
		if (manualClientCallNode == null)
		{
		    manualClientCallNode = doc.createElement("call");
			((Element)manualClientCallNode).setAttribute("procedure", newConnectorName + "SetManualClient");
			manualClientCallNode.appendChild(createParameterizedData(doc, "in", parameters[CLIENTHANDLE_PARAMETER].name, null));
			if (usingManualClient)
			    manualClientCallNode.appendChild(createData(doc, "in", manualClient));
			else
			    manualClientCallNode.appendChild(createData(doc, "in", ""));
			
			executeElement.insertBefore(manualClientCallNode, setScriptCallNode);
		}
	}

	
	/**
	 * Creates a parameterised <data> element
	 * @param doc the Document within which the <data> is to be created.
	 * @param direction of the element ("in", "out", or "inout")
	 * @param parameterName the name of the paramter
	 * @param value the value of the element
	 * 
	 * @return the created <data> Element
	 */
	Element createParameterizedData(Document doc, String direction, String parameterName, String value)
	{
		Element dataElement = doc.createElement("data");
	
		Element directionElement = doc.createElement(direction);
		directionElement.setAttribute("parameter", parameterName);
	
		dataElement.appendChild(directionElement);
		
		if (value != null)
		{
			Text text = doc.createTextNode(value);
			directionElement.appendChild(text);
		}
		
		return dataElement;
	}
	
	/**
	 * Creates a non-parameterised <data> element
	 * @param doc the Document within which the <data> is to be created.
	 * @param direction of the element ("in", "out", or "inout")
	 * @param value the value of the element
	 * 
	 * @return the created <data> Element
	 */
	Element createData(Document doc, String direction, String value)
	{
		Element dataElement = doc.createElement("data");
	
		Element directionElement = doc.createElement(direction);
	
		Text valueText = doc.createTextNode(value);
		
		directionElement.appendChild(valueText);
		dataElement.appendChild(directionElement);

		return dataElement;
	}

	/**
	 * Determines whether <data> element is parameterised.
	 * @param data the <data> Element
	 * 
	 * @return whether the <data> Element is parameterised
	 */
	public boolean isDataParameterised(Element data)
	{
		Element directionElement = (Element)data.getFirstChild();
	
		String parameterName = directionElement.getAttribute("parameter");
		
		if (parameterName == null) return false;
		if (parameterName.trim().equals("")) return false;
		return true;
	}

	/**
	 * Gets the value from a <data> element.
	 * @param data the <data> Element
	 * @param parameters all the <parameter> Elements from the document containing the <data> Element
	 * 
	 * @return the <data> Element's value
	 */ 
	String getValueFromData(String apiName, String dataName, Element data, NodeList parameterNodes) throws ThinClientTaskCreatorException
	{
		System.out.println("getValueFromData(" + data + ")");
		
		Element directionElement = (Element)data.getFirstChild();
		
		System.out.println("Direction Element = " + directionElement);
		
		System.out.println("getValueFromData(" + data + ") childNodes size = " + directionElement.getChildNodes().getLength());
	
		// FIRST DEAL WITH THE CASE WHERE THE IN ELEMENT HAS NO CHILDREN
		if (directionElement.getChildNodes().getLength() == 0)
		{
			// IF IT HAS NO CHILDREN THEN IT MUST BE PARAMETERISED
			String parameterName = directionElement.getAttribute("parameter");
			
			System.out.println("getValueFromData(" + data + ") Parameter name = " + parameterName);

			// IF ITS NOT PARAMETERISED THEN ITS AN INVALID TASK
			if (parameterName == null)
				throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_THE_TASK_FILE", testComponentName));
			if (parameterName.equals(""))
				throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_THE_TASK_FILE", testComponentName));
			
			// NOW WE'LL FIND THE CORRESPONDING PARAMETER AND RETURN ITS SAMPLED VALUE
			for (int i=0; i<parameterNodes.getLength(); i++)
			{
				Element parameter = (Element)parameterNodes.item(i);
				
				System.out.println("getValueFromData(" + data + ") Parameter = " + parameter);
				
				if (parameter.getAttribute("name").equals(parameterName))
				{
					Element sampled = (Element)parameter.getElementsByTagName("sampled").item(0);
					 
					return ((Text)sampled.getFirstChild()).getNodeValue();
				}
			}
			
			// IF WE HAVEN'T RETURNED BY HERE THEN WE DIDN'T FIND THE CORRESPONDING PARAMETER AND THEREFORE THE TASK IS INVALID
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_TASK_FIL_INVALID", new String[]{testComponentName, parameterName}));
		}
			
		// NOW IF THE NUMBER OF CHILDREN IS NOT ONE THEN THE DATA VALUE MUST BE FRAGMENTED AND WE'LL THROW AN INFORMATIVE EXCEPTION
		if (directionElement.getChildNodes().getLength() != 1)
		{
			throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_FRAGMENTATION_ERR", new String[]{apiName, dataName}));
		}
		
		// NOW WE KNOW THERE IS ONE DATA VALUE WHICH SHOULD BE A TEXT NODE AND WE'LL RETURN ITS VALUE
		if (directionElement.getFirstChild() instanceof Text)
		{
			Text value = (Text)directionElement.getFirstChild();
			return value.getNodeValue();
		}
		else
		{			
			throw new ThinClientTaskCreatorException("No Text Node found");
		}
	}
	
	void parameteriseData(Element data, boolean parameterise, Parameter parameter)
	{
		Element directionElement = (Element)data.getFirstChild();
		
		if (isDataParameterised(data))
		{
			if (parameterise)
			{
				directionElement.setAttribute("parameter", parameter.name);
			}
			else
			{
				directionElement.removeAttribute("parameter");
			}
		}
		else
		{
			if (parameterise)
			{
				directionElement.setAttribute("parameter", parameter.name);
			}
		}
	}
	
	void setDataValue(Element data, String value, NodeList parameterNodes)
	{
		if (value != null)
		{
			Element directionElement = (Element)data.getFirstChild();
		
			// FIRST DEAL WITH THE CASE WHERE THE DATA ELEMENT HAS NO CHILDREN
			if (directionElement.getChildNodes().getLength() == 0)
			{
				// IF IT HAS NO CHILDREN THEN IT MUST BE PARAMETERISED
				String parameterName = directionElement.getAttribute("parameter");
	
				// NOW WE'LL FIND THE CORRESPONDING PARAMETER AND SET ITS SAMPLED VALUE
				for (int i=0; i<parameterNodes.getLength(); i++)
				{
					Element parameter = (Element)parameterNodes.item(i);
					
					if (parameter.getAttribute("name").equals(parameterName))
					{
						Element sampled = (Element)parameter.getElementsByTagName("sampled").item(0);
						 
						((Text)sampled.getFirstChild()).setNodeValue(value);						
					}
				}
			}
				
			// NOW WE KNOW THERE IS ONE DATA VALUE WHICH SHOULD BE A TEXT NODE AND WE'LL SET ITS VALUE
			if (directionElement.getFirstChild() instanceof Text)
			{
				Text text = (Text)directionElement.getFirstChild();
				text.setNodeValue(value);
			}
		}
	}
	
	void parseSupportFiles(String apiName, String dataName, Element data, NodeList parameters) throws ThinClientTaskCreatorException
	{
		String value = getValueFromData(apiName, dataName, data, parameters);
		
		if (value != null)
		{
			if (!value.equals(""))
			{
				Vector temp = new Vector();
				
				int index = 0;
				int startIndex = 0;
				int endIndex = value.indexOf("\t", startIndex);
				
				while (endIndex != -1)
				{
					temp.addElement(value.substring(startIndex, endIndex));
					
					index++;
					startIndex = endIndex + 1;
					endIndex = value.indexOf("\t", startIndex);
				}
				temp.addElement(value.substring(startIndex));
				
				supportFilePaths = new String[temp.size()];
				for (int i=0; i<supportFilePaths.length; i++) supportFilePaths[i] = (String)temp.elementAt(i);
			}
		}
	}
	
	void parseScapaCalls(String apiName, String dataName, Element data, NodeList parameters) throws ThinClientTaskCreatorException
	{
		String value = getValueFromData(apiName, dataName, data, parameters);
		
		if (value != null)
		{
			if (value.equals("0"))
				scapaCalls = true;
			else if (value.equals("1"))
				scapaCalls = false;
		}
	}
	
	void parseUsersFile(String file) throws IOException, ThinClientTaskCreatorException
	{
		// CREATE SOME VECTORS TO STORE THE DATA AS WE PARSE THE FILE
		Vector usernames = new Vector();
		Vector passwords = new Vector();
		Vector extraKeystrokes = new Vector();
		// Vector keystrokesDelays = new Vector();

		// CREATE A READER ON THE FILE
		BufferedReader bin = new BufferedReader(new InputStreamReader(new FileInputStream(file)));

		// READ THE FILE LINE-BY-LINE
		String s = bin.readLine();
		while (s != null) 
		{
			// CREATE SOME STRINGBUFFERS TO STORE THE DATA FOR EACH LINE OF THE FILE
			StringBuffer username = new StringBuffer();
			StringBuffer password = new StringBuffer();
			StringBuffer keystrokes = new StringBuffer();
			//StringBuffer keydelay = new StringBuffer();
			
			// READ THROUGH THE LINE CHARACTER BY CHARACTER, FILLING THE APPROPRIATE STRINGBUFFER BASED ON FINDING TAB CHARACTERS
			int spointer = 0;
			
			// USERNAME
			for (spointer = 0; spointer < s.length(); spointer++) 
			{
				char c = s.charAt(spointer);
				if (c == '\t') break;	
				username.append(c);
			}

			// PASSWORD
			for (spointer+=1 ; spointer < s.length(); spointer++) 
			{
				char c = s.charAt(spointer);
				if (c == '\t') break;	
				password.append(c);
			}

			// EXTRAKEYSTROKES
			for (spointer+=1 ; spointer < s.length(); spointer++) 
			{
				char c = s.charAt(spointer);
				if (c == '\t') break;	
				keystrokes.append(c);
			}
			
			/*
			// KEYSTROKES DELAY
			for (spointer+=1 ; spointer < s.length(); spointer++) 
			{
				char c = s.charAt(spointer);
				if (c == '\t') break;	
				keydelay.append(c);
			}
			*/

			// ADD THE ACCUMULATED DATA FROM THE LINE INTO THE VECTORS
			if (username.length() != 0 && password.length() != 0) 
			{
				usernames.addElement(username.toString());
				passwords.addElement(password.toString());
				
				if (keystrokes.length() != 0 /*&& keydelay.length() != 0*/)
				{
					extraKeystrokes.addElement(keystrokes.toString());
					//keystrokesDelays.addElement(keydelay.toString());
				}
			}
			
			// READ THE NEXT LINE OF THE FILE
			s = bin.readLine();
		}
		
		// POPULATE THE ARRAYS WITH THE VECTORS
		String [] userArray = new String[usernames.size()];
		usernames.copyInto(userArray);
		parameters[USERNAMES_PARAMETER].setVariants(userArray);
		
		String [] passwordArray = new String[passwords.size()];
		passwords.copyInto(passwordArray);
		parameters[PASSWORDS_PARAMETER].setVariants(passwordArray);

		String [] extraKeystrokesArray = new String[extraKeystrokes.size()];
		extraKeystrokes.copyInto(extraKeystrokesArray);
		parameters[EXTRAKEYSTROKES_PARAMETER].setVariants(extraKeystrokesArray);
		
		/*
		String [] keystrokesDelayArray = new String[keystrokesDelays.size()];
		keystrokesDelays.copyInto(keystrokesDelayArray);
		parameters[KEYSTROKESDELAY_PARAMETER].setVariants(keystrokesDelayArray);
		*/
	}
	
	class Group
	{
		public int id;
		public String name;
		
		public boolean found = false;
		
		public Group(int id, String name)
		{
			this.name = name;
			this.id = id;
		}
		
		public Element create(Document document)
		{
			Element element = document.createElement("group");
			element.setAttribute("name", name);
			
			if (id == USERS_GROUP)
			{
				Element picker = document.createElement("picker");
				element.appendChild(picker);
				
				Element index = document.createElement("index");
				picker.appendChild(index);

				if (generalisedUsers)
				{
					index.setAttribute("wraps", "yes");
				}
				else
				{
					index.setAttribute("wraps", "no");
				}
			}
			else if (id == KEYSTROKES_GROUP)
			{
				if (usingKeystrokes)
				{
					Element picker = document.createElement("picker");
					element.appendChild(picker);
				
					Element index = document.createElement("index");
					picker.appendChild(index);
	
					if (generalisedUsers)
					{
						index.setAttribute("wraps", "yes");
					}
					else
					{
						index.setAttribute("wraps", "no");
					}
				}
			}				
			
			return element;
		}
		
		/*
		public void save(Element element)
		{
			if (id == USERS_GROUP)
			{
				Element picker = (Element)element.getFirstChild();
				
				if (picker == null)
				{
					picker = doc.createElement("picker");
					element.appendChild(picker);
				}
				
				Element index = (Element)picker.getFirstChild();
				
				if (index == null)
				{
					index = doc.createElement("index");
					picker.appendChild(index);
				}

				if (generalisedUsers)
				{
					index.setAttribute("wraps", "yes");
				}
				else
				{
					index.setAttribute("wraps", "no");
				}
			}
			else if (id == KEYSTROKES_GROUP)
			{
				Element picker = (Element)element.getFirstChild();
				
				if (picker == null)
				{
					picker = doc.createElement("picker");
					element.appendChild(picker);
				}
				
				Element firstChild = (Element)picker.getFirstChild();
				
				if (firstChild == null)
				{
					if (usingKeystrokes)
					{
						firstChild = doc.createElement("index");
						picker.appendChild(firstChild);
						
						if (generalisedUsers)
						{
							firstChild.setAttribute("wraps", "yes");
						}
						else
						{
							firstChild.setAttribute("wraps", "no");
						}
					}
					else
					{
						firstChild = doc.createElement("none");
						picker.appendChild(firstChild);
					}						
				}
				else
				{
					
				}
			}
			
		}
		*/
	}
	
	class Parameter
	{
		public int id;
		public String name;
		public String group;
		public String type;
		public boolean variable;
		public String intent;
		
		public boolean found = false;
		
		String sampled;
		Vector variants;
		
		public Parameter(int id, String name, String group, String type, boolean variable, String intent, String sampled)
		{
			this.id = id;
			this.name = name;
			this.group = group;
			this.type = type;
			this.variable = variable;
			this.intent = intent;
			
			this.sampled = sampled;
			variants = new Vector();
		}
		
		public Element create(Document doc)
		{
			// CREATE PARAMETER ELEMENT
			Element element = doc.createElement("parameter");
			element.setAttribute("name", name);
			if (variable)
			{
				element.setAttribute("variable", "yes");
			}
			else
			{
				element.setAttribute("variable", "no");	
			}
			element.setAttribute("type", type);
			if (group != null)
			{
				element.setAttribute("group", group);
			}
	
			// CREATE SAMPLED ELEMENT
			Element sampledElement = doc.createElement("sampled");
			sampledElement.setAttribute("intent", intent);
			Text sampledText = doc.createTextNode(sampled);
			sampledElement.appendChild(sampledText);
			element.appendChild(sampledElement);
			
			// CREATE VARIANT ELEMENTS
			for (int i=0; i<variants.size(); i++)
			{
				Element variantElement = doc.createElement("variant");
				Text variantText = doc.createTextNode((String)variants.elementAt(i));
				variantElement.appendChild(variantText);
				element.appendChild(variantElement);
			}

			return element;
		}
		
		public void open(Element element)
		{
			String newName = element.getAttribute("name");
			if (!name.equals(newName))
			{
				parametersHash.remove(this);
				parametersHash.put(newName, this);
			}
				
			name = newName;
			variable =  element.getAttribute("variable").equals("yes");
			type = element.getAttribute("type");
			group = element.getAttribute("group");			
			
			NodeList sampledNodes = element.getElementsByTagName("sampled");
			
			if (sampledNodes.getLength() != 0)
			{
				Element sampledElement = (Element)sampledNodes.item(0);
				
				intent = sampledElement.getAttribute("intent");
				
				NodeList textNodes = sampledElement.getChildNodes();
				
				if (textNodes.getLength() != 0)
				{
					Node firstChild = textNodes.item(0);
					
					if (firstChild instanceof Text)
					{
						sampled = ((Text)firstChild).getNodeValue();
					}
				}
			}
				 
			variants.clear();
			
			NodeList variantNodes = element.getElementsByTagName("variant");
			
			for (int i=0; i<variantNodes.getLength(); i++)
			{
				Element variantElement = (Element)variantNodes.item(i);

				NodeList textNodes = variantElement.getChildNodes();
				
				if (textNodes.getLength() != 0)
				{
					Node firstChild = textNodes.item(0);
					
					if (firstChild instanceof Text)
					{
						variants.addElement(((Text)firstChild).getNodeValue());
					}
				}
			}
		}
		
		public void save(Element element)
		{
			// REPLACE THE SAMPLED VALUE		
			if (sampled != null)
			{
				Element sampledElement = (Element)element.getElementsByTagName("sampled").item(0);
				NodeList sampledChildren = sampledElement.getChildNodes();
				if (sampledChildren.getLength() == 1)
				{
					Text text = (Text)sampledChildren.item(0);
					text.setNodeValue(sampled);
				}
			}
			
			// REMOVE THE OLD VARIANTS
			while (element.getElementsByTagName("variant").getLength() > 0)
			{
				element.removeChild(element.getLastChild());
			}
			
			// ADD THE NEW VARIANTS
			for (int i=0; i<variants.size(); i++)
			{
				Element variant = element.getOwnerDocument().createElement("variant");
				Text value = element.getOwnerDocument().createTextNode((String)variants.elementAt(i));
				variant.appendChild(value);
				element.appendChild(variant);
			}
		}
		
		public void check(Element data, NodeList parameterNodes) throws ThinClientTaskCreatorException
		{
			Element directionElement = (Element)data.getFirstChild();
			
			String parameterName = directionElement.getAttribute("parameter");
			
			if (parameterName == null){}
			else if (parameterName.trim().equals(""))
			{
				// The data element is not parameterised - what do we do ???
				
				// Nothing it seems
			}
			else
			{
				if (!parameterName.equals(name))
				{
					Element parameterElement = null;
					
					for (int i=0; i<parameterNodes.getLength(); i++)
					{
						Element parameter = (Element)parameterNodes.item(i);
						
						if (parameter.getAttribute("name").equals(parameterName))
						{
							parameterElement = parameter;
							break;
						}
					}
					
					if (parameterElement == null)
					{
						throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_TASK_FIL_PARAM", testComponentName));
					}
					open(parameterElement);
				}
			}
		}
		
		public String [] getVariants()
		{
			String [] variantsArray = new String[variants.size()];
			variants.copyInto(variantsArray);
			return variantsArray;
		}
		
		public void setVariants(String [] variantsArray)
		{
			variants.clear();
			
			for (int i=0; i<variantsArray.length; i++)
			{
				variants.addElement(variantsArray[i]);
			}
		}
		
		public String getSampled()
		{
			return sampled;
		}
		
		public void setSampled(String sampled)
		{
			this.sampled = sampled;
		}
		
		public void setType(String type)
		{
			this.type = type;
		}
	}
	
	// SETTERS AND GETTERS USED BY ScriptConfigurationDialog

	// GENERALISED USERS (BOOLEAN)
	public boolean isGeneralisedUsers(){return generalisedUsers;}
	public void setGeneralisedUsers(boolean b){generalisedUsers = b;}
	
	// USING KEYSTROKES (BOOLEAN)
	public boolean isUsingKeystrokes(){return usingKeystrokes;}
	public void setUsingKeystrokes(boolean b){usingKeystrokes = b;}

	// USING MANUAL CLIENT (BOOLEAN)
	public boolean isUsingManualClient(){return usingManualClient;}
	public void setUsingManualClient(boolean b){usingManualClient = b;}

	//  MANUAL CLIENT (BOOLEAN)
	public String getManualClient(){return manualClient;}
	public void setManualClient(String manualClient){this.manualClient = manualClient;}

	// TRANSIENT LOGIN (BOOLEAN)
	public boolean isTransientLogin(){return transientLogin;}
	public void setTransientLogin(boolean b){transientLogin = b;}

	// SCAPA CALLS (BOOLEAN)
	public boolean isScapaCalls(){return scapaCalls;}
	public void setScapaCalls(boolean b){scapaCalls = b;}

	// SCAPA LOOP (BOOLEAN)
	public boolean isScapaLoop(){return scapaLoop;}
	public void setScapaLoop(boolean b){scapaLoop = b;}

	// USING CLIENT OBJECT (BOOLEAN)
	public boolean isUsingClientObject(){return usingClientObject;}
	public void setUsingClientObject(boolean b){usingClientObject = b;}

	// IS OLD_STYLE TASK (BOOLEAN)
	public boolean isOldStyle(){return oldStyle;}

	public boolean isUsernameGeneralised(){return generaliseUsername;}
	public void setUsernameGeneralised(boolean b){generaliseUsername = b;}

	public boolean isPasswordGeneralised(){return generalisePassword;}
	public void setPasswordGeneralised(boolean b){generalisePassword = b;}

	public boolean isExtraKeystrokesGeneralised(){return generaliseExtraKeystrokes;}
	public void setExtraKeystrokesGeneralised(boolean b){generaliseExtraKeystrokes = b;}

	/*
	// GENERALISED USERS (STRING ARRAY)
	public String [] getUserArray(){return parameters[USERNAMES_PARAMETER].getVariants();}
	public void setUserArray(String [] userArray){parameters[USERNAMES_PARAMETER].setVariants(userArray);}

	// GENERALISED PASSWORDS (STRING ARRAY)
	public String [] getPasswordArray(){return parameters[PASSWORDS_PARAMETER].getVariants();}
	public void setPasswordArray(String [] passwordArray){parameters[PASSWORDS_PARAMETER].setVariants(passwordArray);}
	
	// GENERALISED EXTRAKEYSTROKES (STRING ARRAY)
	public String [] getExtraKeystrokesArray(){return parameters[EXTRAKEYSTROKES_PARAMETER].getVariants();}
	public void setExtraKeystrokesArray(String [] extraKeystrokesArray){parameters[EXTRAKEYSTROKES_PARAMETER].setVariants(extraKeystrokesArray);}

	// GENERALISED KEYSTROKES DELAYS (STRING ARRAY)
	public String [] getKeystrokesDelayArray(){return parameters[KEYSTROKESDELAY_PARAMETER].getVariants();}
	public void setKeystrokesDelayArray(String [] keystrokesDelayArray){parameters[KEYSTROKESDELAY_PARAMETER].setVariants(keystrokesDelayArray);}
	*/




	// USER (STRING)
	public String getUser(){return user;}
	public void setUser(String user)
	{
		this.user = user;
		parameters[USERNAMES_PARAMETER].setSampled(user);
	}
	
	// PASSWORD (STRING)
	public String getPassword(){return password;}
	public void setPassword(String password)
	{
		this.password = password;
		parameters[PASSWORDS_PARAMETER].setSampled(password);
	}

	// EXTRAKEYSTROKES (STRING)
	public String getExtraKeystrokes(){return extraKeystrokes;}
	public void setExtraKeystrokes(String extraKeystrokes)
	{
		this.extraKeystrokes = extraKeystrokes;
		parameters[EXTRAKEYSTROKES_PARAMETER].setSampled(extraKeystrokes);
	}
	
	// KEYSTROKES DELAY (STRING)
	public String getKeystrokesDelay(){return keystrokesDelay;}
	public void setKeystrokesDelay(String keystrokesDelay){this.keystrokesDelay = keystrokesDelay;}
	
	// PROTOCOL (STRING)
	public String getProtocolType()
	{
		if (protocolType.equals("RDP") || protocolType.equals("ICA"))
			return protocolType;
		else if (protocolType.equals("FAT") || protocolType.equals("none"))
			return "none";
		else
			return "MAN";
	}
	
	public void setProtocolType(String protocolType){this.protocolType = protocolType;}
			
	// CONNECTION NAME (STRING)
	public String getConnectionName(){return connectionName;}
	public void setConnectionName(String connectionName){this.connectionName = connectionName;}

	// CONNECTION TYPE (STRING)
	public String getConnectionType(){return connectionType;}
	public void setConnectionType(String connectionType){this.connectionType = connectionType;}

	// DOMAIN NAME (STRING)
	public String getDomainName(){return domainName;}
	public void setDomainName(String domainName){this.domainName = domainName;}

	// HORIZONTAL RESOLUTION (STRING)
	public String getHRes(){return hRes;}
	public void setHRes(String hRes){this.hRes = hRes;}

	// VERTICAL RESOLUTION (STRING)
	public String getVRes(){return vRes;}
	public void setVRes(String vRes){this.vRes = vRes;}

	// SCAPA PATH (STRING)
	public String getScapaPath(){return scapaPath;}
	public void setScapaPath(String scapaPath){this.scapaPath = scapaPath;}
	
	// CLIENT OBJECT PATH (STRING)
	public String getClientObjectPath(){return clientObjectPath;}
	public void setClientObjectPath(String clientObjectPath)
	{
		this.clientObjectPath = clientObjectPath;
		parameters[CLIENTOBJECT_PARAMETER].setSampled(clientObjectPath);
	}

	// APPLICATION NAME (STRING)
	public String getApplicationName(){return applicationName;}
	public void setApplicationName(String applicationName){this.applicationName = applicationName;}

	// LOGIN DELAY (STRING)
	public String getLoginDelay(){return loginDelay;}
	public void setLoginDelay(String loginDelay){this.loginDelay = loginDelay;}


	// RECOVERY CONFIG FILE (STRING)
	public String getRecoveryConfigFile(){return recoveryConfigFile;}
	public void setRecoveryConfigFile(String recoveryConfigFile){this.recoveryConfigFile = recoveryConfigFile;}


	// INITIALIZATION FILE PATH (STRING)
	public String getInitializePath(){return initializePath;}
	public void setInitializePath(String initializePath){this.initializePath = initializePath;}
	
	// EXECUTABLE FILE PATH (STRING)
	public String getExecutablePath(){return executablePath;}
	public void setExecutablePath(String executablePath){this.executablePath = executablePath;}
	
	// SCRIPT FILE PATH (STRING)
	public String getScriptPath(){return scriptPath;}
	public void setScriptPath(String scriptPath){this.scriptPath = scriptPath;}

	// SUPPORT FILE PATHS (STRING ARRAY)
	public String [] getSupportFilePaths(){return supportFilePaths;}
	public void setSupportFilePaths(String [] supportFilePaths)
	{
		this.supportFilePaths = new String[supportFilePaths.length];
		for (int i=0; i<supportFilePaths.length; i++) this.supportFilePaths[i] = supportFilePaths[i];
	}



	// SESSION GENERALISATION FILE (USERS.TXT)
	public String getSessionGeneralisationFile(){return parameters[SESSION_GENERALISATION_FILE_PARAMETER].getSampled();}
	public void setSessionGeneralisationFile(String sessionGeneralisationFile) throws ThinClientTaskCreatorException
	{
		parameters[SESSION_GENERALISATION_FILE_PARAMETER].setSampled(sessionGeneralisationFile);		

		if ((new Boolean(parameters[USE_SESSION_GENERALISATION_FILE_PARAMETER].getSampled())).booleanValue())
		{
			try
			{
				parseUsersFile(sessionGeneralisationFile);
			}
			catch (IOException e)
			{
				throw new ThinClientTaskCreatorException(TestEditorPlugin.getString("THIN_CLI_TASK_CREA_EXCP_CANT_PARSE_LOG", sessionGeneralisationFile)+" " + e.getMessage());
			}
		}
	}

	// USING SESSION GENERALISATON FILE (BOOLEAN)
	public boolean isUsingSessionGeneralisationFile(){return new Boolean(parameters[USE_SESSION_GENERALISATION_FILE_PARAMETER].getSampled()).booleanValue();}
	public void setUsingSessionGeneralisationFile(boolean b){parameters[USE_SESSION_GENERALISATION_FILE_PARAMETER].setSampled(new Boolean(b).toString());}

	// FILE TRANSFER MACHINES (STRING ARRAY)
	public String [] getRuntimeUsernames(){return parameters[USERNAMES_PARAMETER].getVariants();}
	public void setRuntimeUsernames(String [] usernames){parameters[USERNAMES_PARAMETER].setVariants(usernames);}

	public String [] getRuntimePasswords(){return parameters[PASSWORDS_PARAMETER].getVariants();}
	public void setRuntimePasswords(String [] passwords){parameters[PASSWORDS_PARAMETER].setVariants(passwords);}
	
	public String [] getRuntimeExtraKeystrokes(){return parameters[EXTRAKEYSTROKES_PARAMETER].getVariants();}
	public void setRuntimeExtraKeystrokes(String [] extraKeystrokes){parameters[EXTRAKEYSTROKES_PARAMETER].setVariants(extraKeystrokes);}

	// FILE TRANSFER MACHINES (STRING ARRAY)
	public String [] getFileTransferMachinesArray(){return parameters[FT_MACHINE_NAME_PARAMETER].getVariants();}
	public void setFileTransferMachinesArray(String [] fileTransferMachinesArray){parameters[FT_MACHINE_NAME_PARAMETER].setVariants(fileTransferMachinesArray);}
		
	// FILE TRANSFER SDMs(STRING ARRAY)
	public String [] getFileTransferSDMArray(){return parameters[FT_SDM_PARAMETER].getVariants();}
	public void setFileTransferSDMArray(String [] fileTransferSDMArray){parameters[FT_SDM_PARAMETER].setVariants(fileTransferSDMArray);}

	// FILE TRANSFER SUTs(STRING ARRAY)
	public String [] getFileTransferSUTArray(){return parameters[FT_SUT_PARAMETER].getVariants();}
	public void setFileTransferSUTArray(String [] fileTransferSUTArray){parameters[FT_SUT_PARAMETER].setVariants(fileTransferSUTArray);}




	// FILE TRANSFER REMOTE FILE NAMES (STRING ARRAY)
	public String [] getFileTransferRemoteFileNameArray(){return parameters[FT_REMOTE_FILE_NAME_PARAMETER].getVariants();}
	public void setFileTransferRemoteFileNameArray(String [] fileTransferRemoteFileNameArray){parameters[FT_REMOTE_FILE_NAME_PARAMETER].setVariants(fileTransferRemoteFileNameArray);}

	// FILE TRANSFER LOCAL FILE NAMES (STRING ARRAY)
	public String [] getFileTransferLocalFileNameArray(){return parameters[FT_LOCAL_FILE_NAME_PARAMETER].getVariants();}
	public void setFileTransferLocalFileNameArray(String [] fileTransferLocalFileNameArray){parameters[FT_LOCAL_FILE_NAME_PARAMETER].setVariants(fileTransferLocalFileNameArray);}

	// FILE TRANSFER PUSH (STRING ARRAY)
	public String [] getFileTransferPushArray(){return parameters[FT_PUSH_PARAMETER].getVariants();}
	public void setFileTransferPushArray(String [] fileTransferPushArray){parameters[FT_PUSH_PARAMETER].setVariants(fileTransferPushArray);}

	// FILE TRANSFER PULL (STRING ARRAY)
	public String [] getFileTransferPullArray(){return parameters[FT_PULL_PARAMETER].getVariants();}
	public void setFileTransferPullArray(String [] fileTransferPullArray){parameters[FT_PULL_PARAMETER].setVariants(fileTransferPullArray);}




	// FILE TRANSFER PROTOCOL (STRING)
	public String getFileTransferProtocol(){return parameters[FT_PROTOCOL_PARAMETER].getSampled();}
	public void setFileTransferProtocol(String fileTransferProtocol){parameters[FT_PROTOCOL_PARAMETER].setSampled(fileTransferProtocol);}

	// FILE TRANSFER PARAMETERS FILE (STRING)
	public String getFileTransferParametersFile(){return parameters[FT_PARAMETERS_FILE_PARAMETER].getSampled();}
	public void setFileTransferParametersFile(String fileTransferParametersFile){parameters[FT_PARAMETERS_FILE_PARAMETER].setSampled(fileTransferParametersFile);}

	// FILE TRANSFER SERVER INSTALLATION (STRING)
	public String getFileTransferServerInstallation(){return parameters[FT_SERVER_INSTALLATION_PARAMETER].getSampled();}
	public void setFileTransferServerInstallation(String fileTransferServerInstallation){parameters[FT_SERVER_INSTALLATION_PARAMETER].setSampled(fileTransferServerInstallation);}
	
	// FILE TRANSFER USERNAME (STRING)
	public String getFileTransferUsername(){return parameters[FT_USERNAME_PARAMETER].getSampled();}
	public void setFileTransferUsername(String fileTransferUsername){parameters[FT_USERNAME_PARAMETER].setSampled(fileTransferUsername);}

	// FILE TRANSFER PASSWORD (STRING)
	public String getFileTransferPassword(){return parameters[FT_PASSWORD_PARAMETER].getSampled();}
	public void setFileTransferPassword(String fileTransferPassword){parameters[FT_PASSWORD_PARAMETER].setSampled(fileTransferPassword);}

	// FILE TRANSFER DOMAIN (STRING)
	public String getFileTransferDomain(){return parameters[FT_DOMAIN_PARAMETER].getSampled();}
	public void setFileTransferDomain(String fileTransferDomain){parameters[FT_DOMAIN_PARAMETER].setSampled(fileTransferDomain);}

	// FILE TRANSFER EXTRA KEYSTROKES (STRING)
	public String getFileTransferExtraKeystrokes(){return parameters[FT_EXTRAKEYSTROKES_PARAMETER].getSampled();}
	public void setFileTransferExtraKeystrokes(String fileTransferExtraKeystrokes){parameters[FT_EXTRAKEYSTROKES_PARAMETER].setSampled(fileTransferExtraKeystrokes);}
	
	// FILE TRANSFER KEYSTROKES DELAY (STRING)
	public String getFileTransferKeystrokesDelay(){return parameters[FT_KEYSTROKESDELAY_PARAMETER].getSampled();}
	public void setFileTransferKeystrokesDelay(String fileTransferKeystrokesDelay){parameters[FT_KEYSTROKESDELAY_PARAMETER].setSampled(fileTransferKeystrokesDelay);}
	
	// FILE TRANSFER USING PARAMETERS FILE (BOOLEAN)
	public boolean isFileTransferUsingParametersFile(){return new Boolean(parameters[FT_USING_CLIENTOBJECT_PARAMETER].getSampled()).booleanValue();}
	public void setFileTransferUsingParametersFile(boolean b){parameters[FT_USING_CLIENTOBJECT_PARAMETER].setSampled(new Boolean(b).toString());}
	
	/*/ FILE TRANSFER MANUAL CLIENT
	public String getFileTransferManualClient(){return parameters[FT_MANUAL_CLIENT_PARAMETER].getSampled();}
	public void setFileTransferManualClient(String fileTransferManualClient){parameters[FT_MANUAL_CLIENT_PARAMETER].setSampled(fileTransferManualClient);}
	*/

	// SDM USING CLIENT OBJECT (BOOLEAN)
	public boolean isSDMUsingClientObject(){return new Boolean(parameters[SCRIPT_EDITING_USING_CLIENT_OBJECT].getSampled()).booleanValue();}
	public void setSDMUsingClientObject(boolean b){parameters[SCRIPT_EDITING_USING_CLIENT_OBJECT].setSampled(new Boolean(b).toString());}

	// SDM CLIENT OBJECT PATH (STRING)
	public String getSDMClientObjectPath(){return parameters[SCRIPT_EDITING_CLIENT_OBJECT].getSampled();}
	public void setSDMClientObjectPath(String clientObjectPath){parameters[SCRIPT_EDITING_CLIENT_OBJECT].setSampled(clientObjectPath);}
	
	// SDM CONNECT TO (STRING)
	public String getSDMConnectTo(){return parameters[SCRIPT_EDITING_CONNECT_TO].getSampled();}
	public void setSDMConnectTo(String connectTo){parameters[SCRIPT_EDITING_CONNECT_TO].setSampled(connectTo);}

	// SDM PROTOCOL (STRING)
	public String getSDMProtocol(){return parameters[SCRIPT_EDITING_PROTOCOL].getSampled();}
	public void setSDMProtocol(String protocol){parameters[SCRIPT_EDITING_PROTOCOL].setSampled(protocol);}

	// SDM CONNECTION TYPE (STRING)
	public String getSDMConnectionType(){return parameters[SCRIPT_EDITING_CONNECTION_TYPE].getSampled();}
	public void setSDMConnectionType(String type){parameters[SCRIPT_EDITING_CONNECTION_TYPE].setSampled(type);}

	// SDM SERVER INSTALLATION (STRING)
	public String getSDMServerInstallation(){return parameters[SCRIPT_EDITING_SERVER_INSTALLATION].getSampled();}
	public void setSDMServerInstallation(String dir){parameters[SCRIPT_EDITING_SERVER_INSTALLATION].setSampled(dir);}
	
	// SDM HORIZONTAL RESOLUTION (STRING)
	public String getSDMHRes(){return parameters[SCRIPT_EDITING_HRES].getSampled();}
	public void setSDMHRes(String hres){parameters[SCRIPT_EDITING_HRES].setSampled(hres);}

	// SDM VERTICAL RESOLUTION (STRING)
	public String getSDMVRes(){return parameters[SCRIPT_EDITING_VRES].getSampled();}
	public void setSDMVRes(String vres){parameters[SCRIPT_EDITING_VRES].setSampled(vres);}

	// SDM USERNAME (STRING)
	public String getSDMUsername(){return parameters[SCRIPT_EDITING_USER].getSampled();}
	public void setSDMUsername(String username){parameters[SCRIPT_EDITING_USER].setSampled(username);}

	// SDM PASSWORD (STRING)
	public String getSDMPassword(){return parameters[SCRIPT_EDITING_PASSWORD].getSampled();}
	public void setSDMPassword(String password){parameters[SCRIPT_EDITING_PASSWORD].setSampled(password);}

	// SDM DOMAIN (STRING)
	public String getSDMDomain(){return parameters[SCRIPT_EDITING_DOMAIN].getSampled();}
	public void setSDMDomain(String domain){parameters[SCRIPT_EDITING_DOMAIN].setSampled(domain);}
	
	// SDM USING EXTRA KEYSTROKES (BOOLEAN)
	public boolean isSDMUsingExtraKeystrokes(){return new Boolean(parameters[SCRIPT_EDITING_USING_EXTRA_KEYSTROKES].getSampled()).booleanValue();}
	public void setSDMUsingExtraKeystrokes(boolean b){parameters[SCRIPT_EDITING_USING_EXTRA_KEYSTROKES].setSampled(new Boolean(b).toString());}

	// SDM EXTRA KEYSTROKES (STRING)
	public String getSDMExtraKeystrokes(){return parameters[SCRIPT_EDITING_EXTRA_KEYSTROKES].getSampled();}
	public void setSDMExtraKeystrokes(String extraKeystrokes){parameters[SCRIPT_EDITING_EXTRA_KEYSTROKES].setSampled(extraKeystrokes);}
	
	// SDM KEYSTROKES DELAY (STRING)
	public String getSDMKeystrokesDelay(){return parameters[SCRIPT_EDITING_EXTRA_KEYSTROKES_DELAY].getSampled();}
	public void setSDMKeystrokesDelay(String keystrokesDelay){parameters[SCRIPT_EDITING_EXTRA_KEYSTROKES_DELAY].setSampled(keystrokesDelay);}
	
	// SDM USING MANUAL CLIENT (BOOLEAN)
	public boolean isUsingSDMManualClient(){return new Boolean(parameters[SCRIPT_EDITING_USING_MANUAL_CLIENT].getSampled()).booleanValue();}
	public void setUsingSDMManualClient(boolean b){parameters[SCRIPT_EDITING_USING_MANUAL_CLIENT].setSampled(new Boolean(b).toString());}

	// SDM MANUAL CLIENT (STRING)
	public String getSDMManualClient(){return parameters[SCRIPT_EDITING_MANUAL_CLIENT].getSampled();}
	public void setSDMManualClient(String sdmManualClient){parameters[SCRIPT_EDITING_MANUAL_CLIENT].setSampled(sdmManualClient);}

	// SDM FILES - WORKSPACE PATH (STRING ARRAY)
	public String [] getSDMWorkspacePathsArray(){return parameters[SCRIPT_EDITING_WORKSPACE_PATH].getVariants();}
	public void setSDMWorkspacePathsArray(String [] scriptEditingWorkspacePathsArray){parameters[SCRIPT_EDITING_WORKSPACE_PATH].setVariants(scriptEditingWorkspacePathsArray);}

	// SDM FILES - SDM PATH (STRING ARRAY)
	public String [] getSDMSDMPathsArray(){return parameters[SCRIPT_EDITING_SDM_PATH].getVariants();}
	public void setSDMSDMPathsArray(String [] scriptEditingSDMPathsArray){parameters[SCRIPT_EDITING_SDM_PATH].setVariants(scriptEditingSDMPathsArray);}

	// SDM FILES - PRIMARY PATHS (STRING ARRAY)
	public String [] getSDMPrimaryPaths(){return parameters[SCRIPT_EDITING_PRIMARY_PATH].getVariants();}
	public void setSDMPrimaryPaths(String [] scriptEditingPrimaryPathsArray){parameters[SCRIPT_EDITING_PRIMARY_PATH].setVariants(scriptEditingPrimaryPathsArray);}
	
	// SCRIPT EDITOR PATH (STRING)
	public String getSDMScriptEditorPath(){return parameters[SCRIPT_EDITOR].getSampled();}
	public void setSDMScriptEditorPath(String scriptEditorPath){parameters[SCRIPT_EDITOR].setSampled(scriptEditorPath);}
	
	// SCRIPT EDITOR PATH (STRING)
	public String getSDMScriptEditorDefaultPath(){return parameters[SCRIPT_EDITOR_DEFAULT_SDM_PATH].getSampled();}
	public void setSDMScriptEditorDefaultPath(String path){parameters[SCRIPT_EDITOR_DEFAULT_SDM_PATH].setSampled(path);}
}

