package com.scapatech.actions.ThinClient.model;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.actions.ThinClient.model.properties.AbsentCallTaskProperty;
import com.scapatech.actions.ThinClient.model.properties.ConnectionFileProperty2;
import com.scapatech.actions.ThinClient.model.properties.ConnectionTypeTaskProperty;
import com.scapatech.actions.ThinClient.model.properties.LoopedScriptTaskProperty;
import com.scapatech.actions.ThinClient.model.properties.MaskableDataBigTextProperty;
import com.scapatech.actions.ThinClient.model.properties.MaskableDataEnumerationProperty;
import com.scapatech.actions.ThinClient.model.properties.MaskableDataTextProperty;
import com.scapatech.actions.ThinClient.model.properties.PSTaskProperty;
import com.scapatech.actions.ThinClient.model.properties.RCBigTextProperty;
import com.scapatech.actions.ThinClient.model.properties.RCCheckProperty;
import com.scapatech.actions.ThinClient.model.properties.RCEnumerationProperty;
import com.scapatech.actions.ThinClient.model.properties.RCIntegerProperty;
import com.scapatech.actions.ThinClient.model.properties.RCMillisecondsProperty;
import com.scapatech.actions.ThinClient.model.properties.RCTaskProperty;
import com.scapatech.actions.ThinClient.model.properties.RCTextProperty;
import com.scapatech.actions.ThinClient.model.properties.UEKTaskProperty;
import com.scapatech.actions.ThinClient.taskui.ThinClientTaskUI;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameterChild;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteChild;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMIntent;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMStringFragment;
import com.scapatech.generic.ThinClient.ThinClientHelp;
import com.scapatech.japi.ScapaJapiController;
import com.scapatech.testeditor.TestEditorPlugin;
import com.scapatech.testeditor.models.dirtiable.IDirtiable;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataBigTextProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataCheckNumericProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataCheckProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataEnumerationProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataIntegerProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataMillisecondsProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.DataTextProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.ITaskProperty;
import com.scapatech.testeditor.models.testcomponent.taskproperties.TaskProperty;
import com.scapatech.utils.application.Application;
import com.scapatech.utils.application.Category;
import com.scapatech.utils.iui.element.UIElementAdapter;
import com.scapatech.utils.iui.properties.IUIProperty;
import com.scapatech.utils.iui.properties.UICheckProperty;
import com.scapatech.utils.iui.properties.UIEnumerationItem;
import com.scapatech.utils.iui.properties.UIEnumerationProperty;

public class ThinClientTask extends UIElementAdapter
{
	public static final int SECTIONS = 7;
	
	public static final int LOGIN_SECTION = 0;
	public static final int CLIENT_SECTION = 1;	
	public static final int SESSION_STARTUP_SECTION = 2;
	public static final int SESSION_RECOVERY_SECTION = 3;
	public static final int SCRIPT_LAUNCH_SECTION = 4;
	public static final int SCRIPT_RECOVERY_SECTION = 5;
	public static final int ADVANCED_SECTION = 6;
	
	public static final String [] SECTION_NAMES = new String[SECTIONS];
	
	static
	{
		SECTION_NAMES[LOGIN_SECTION] = "Login";
		SECTION_NAMES[CLIENT_SECTION] = "Client";
		SECTION_NAMES[SESSION_STARTUP_SECTION] = "Session Startup";
		SECTION_NAMES[SESSION_RECOVERY_SECTION] = "Session Recovery";
		SECTION_NAMES[SCRIPT_LAUNCH_SECTION] = "Script Launch";
		SECTION_NAMES[SCRIPT_RECOVERY_SECTION] = "Script Recovery";
		SECTION_NAMES[ADVANCED_SECTION] = "Advanced";
	}
	
	public static final String STARTUP_CALL			= "ThinClientStartup";
	public static final String STARTUPEX_CALL		= "ThinClientStartupEx";	
	public static final String LOGGING_CALL			= "ThinClientLogging";
	public static final String WEBSERVER_CALL		= "ThinClientSetWebServer";
	public static final String WEBHOMEDIR_CALL		= "ThinClientSetWebServerHomeDir";
	public static final String RECOVERY_CALL		= "ThinClientSetRecoveryConfig";
	public static final String PRECONNECT_CALL		= "ThinClientSetPreConnectionCmd";
	public static final String MANUAL_CALL			= "ThinClientSetManualClient";
	public static final String SCRIPT_CALL			= "ThinClientSetScript";
	public static final String SCRIPTLIST_CALL		= "ThinClientSetScriptList";
	public static final String INITIALIZE_CALL		= "ThinClientInitialize";
	public static final String SESSIONSTART_CALL	= "ThinClientStartSession";
	public static final String START_CALL			= "ThinClientStart";
	public static final String LISTENER_CALL		= "ThinClientListener";
	public static final String FINISH_CALL			= "ThinClientFinish";
	public static final String SESSIONFINISH_CALL	= "ThinClientFinishSession";	
	public static final String CLEANUP_CALL			= "ThinClientCleanup";

	public static final String VDI_STDPROP = "VDI";
	public static final String PERSISTENT_SESSION_STDPROP = "PS";
	
	public static final String LOGLEVEL_STDPROP = "LogLevel";
	public static final String LOG_FPU_STDPROP = "LogFilePerUser";
	
	public static final String CONNECTION_FILE_STDPROP = "ConnectionFile";
	public static final String PROTOCOL_STDPROP = "Protocol";
	public static final String SESSION_TIMEOUT_STDPROP = "SessionTimeout";
	public static final String SCAPA_SERVER_STDPROP = "Server";
	public static final String WEB_SERVER_STDPROP = "WebServer";
	public static final String WEB_HOMEDIR_STDPROP = "WebHomeDir";
	public static final String SCAPA_SERVER_TYPE_STDPROP = "ServerType";
	public static final String DOMAIN_STDPROP = "Domain";
	public static final String APPLICATION_STDPROP = "Application";
	public static final String LOGIN_DELAY_STDPROP = "LoginDelay";
	public static final String USERNAME_STDPROP = "Username";
	public static final String PASSWORD_STDPROP = "Password";

	public static final String USE_EXTRA_KEYSTROKES_STDPROP = "UseExtraKeystrokes";
	public static final String EXTRA_KEYSTROKES_STDPROP = "ExtraKeystrokes";
	public static final String EXTRA_KEYSTROKES_DELAY_STDPROP = "ExtraKeystrokesDelay";
	
	public static final String HRES_STDPROP = "HRes";
	public static final String VRES_STDPROP = "VRes";
	
	public static final String PRECONNECT_STDPROP = "ClientPreLaunchCommand";
	public static final String PRECONNECT_DELAY_STDPROP = "ClientPreLaunchDelay";
	public static final String MANUAL_STDPROP = "ClientLaunchCommand";
	
	public static final String SESSION_INITIALISATION_STDPROP = "SessionInitialisation";
	public static final String SESSION_FINALISATION_STDPROP = "SessionFinalisation";
	
	public static final String SCRIPT_EXECUTABLE_STDPROP = "ScriptExecutable";
	public static final String SCRIPT_ARGUMENTS_STDPROP = "ScriptArguments";
	public static final String SCRIPT_GENERALISATION_STDPROP = "ScriptGeneralisation";
	public static final String SCRIPT_INSTRUMENTED_STDPROP = "ScriptInstrumented";
	public static final String SCRIPT_LOOPED_STDPROP = "ScriptLooped";
	
	public static final String RECOVERY_FILE_STDPROP = "RecoveryConfig";
	
	public static final String SESSION_TIMEOUT_RCPROP					=	"SessionTimeout";
	public static final String MAX_RECONNECT_RCPROP						=	"MaxReconnect";	
	public static final String SESSION_RECONNECTABLE_RCPROP				=	"SessionReconnectable";
	public static final String SESSION_ON_DEMAND_RCPROP					=	"SessionOnDemand";
	public static final String METAGENT_PORT_RCPROP						=	"MetagentPort";
	public static final String SCRIPT_TIMEOUT_RCPROP					=	"ScriptTimeout";
	public static final String SCRIPT_SCAPASTART_TIMEOUT_RCPROP			=	"ScriptScapaStartTimeout";
	public static final String SCRIPT_SCAPAAUTOBEGINLOOP_TIMEOUT_RCPROP =	"ScriptScapaAutoBeginLoopTimeout";
	public static final String SCRIPT_SCAPAFINISH_TIMEOUT_RCPROP 		=	"ScriptScapaFinishTimeout";
	public static final String SCRIPT_SCAPAMAINLOOP_TIMEOUT_RCPROP 		=	"ScriptScapaMainLoopTimeout";
	public static final String SCRIPT_SHUTDOWN_TIMEOUT_RCPROP 			=	"ScriptShutdownTimeout";
	public static final String SCRIPT_CHECK_TEST_STOPPED_PERIOD_RCPROP	=	"CheckTestStoppedPeriod";
	public static final String SCRIPT_RECOVERY_COMMAND_TIMEOUT			=	"ScriptRecoveryCommandTimeout";
	public static final String MAX_SCRIPT_ATTEMPT_RCPROP 				=	"MaxScriptAttempt";
	public static final String RECOVERY_SCRIPT_RCPROP 					=	"RecoveryScript";
	public static final String SCREEN_DUMP_ON_TIMEOUT_RCPROP	 		=	"ScreenDumpOnTimeout";
	public static final String KILL_CLIENT_ON_CONNECT_FAIL_RCPROP 		=	"KillClientOnConnectFail";
	public static final String KILL_CLIENT_ON_DISCONNECT_FAIL_RCPROP	=	"KillClientOnDisconnectFail";
	public static final String INIT_TIMEOUT_RCPROP 						=	"InitTimeout";
	public static final String FINI_TIMEOUT_RCPROP 						=	"FiniTimeout";
	public static final String FRAMEWORK_TIMEOUT_RCPROP					=	"FrameworkTimeout";
	public static final String STARTUP_TIMEOUT_RCPROP			 		=	"StartupTimeout";
	public static final String PRE_CONNECTION_CMD_TIMEOUT_RCPROP		=	"PreConnectionCmdTimeout";
	public static final String MAX_DIALOG_ATTEMPT_RCPROP		 		=	"MaxDialogAttempt";
	public static final String STARTUP_KEYSTROKE_RCPROP			 		=	"Keystroke";
	public static final String TIME_SESSION_STARTUP_RCPROP		 		=	"TimeSessionStartup";
	public static final String TEST_TIMEOUT_RCPROP				 		=	"TestTimeout";
	public static final String FINAlIZE_TIMEOUT_RCPROP			 		=	"FinalizeTimeout";
	public static final String AUTORESONATE_RCPROP				 		=	"AutoResonate";
	public static final String LAUNCH_TIMEOUT_RCPROP			 		=	"LaunchTimeout";
	public static final String RECONNECT_DELAY_RCPROP			 		=	"ReconnectDelay";
	public static final String CONNECTION_FILE_VALIDATION_STRING_RCPROP	=	"ConnectionFileValidationString";
	public static final String SESSION_CLIENT_WINDOW_CLASS_RCPROP		=	"SessionClientWindowClass";
	public static final String SESSION_CLIENT_WINDOW_TITLE_RCPROP		=	"SessionClientWindowTitle";
	public static final String SERVER_HOST_FINDER_PORT_RCPROP			=	"ServerHostFinderPort";
	public static final String SESSION_VALIDATION_WINDOW_CLASS_RCPROP	=	"SessionValidationWindowClass";
	public static final String SESSION_VALIDATION_WINDOW_TITLE_RCPROP	=	"SessionValidationWindowTitle";
	public static final String SESSION_VALIDATION_WINDOW_PROCESS_RCPROP	=	"SessionValidationWindowProcess";
	public static final String SESSION_VALIDATION_WINDOW_TIMEOUT_RCPROP =	"SessionValidationWindowTimeout";
	public static final String SESSION_CLIENT_LAUNCH_SYNCH_MODE_RCPROP	=	"SessionClientLaunchSynchMode";
	

	
	public static final String WEB_PROVIDER_RCPROP 						= 	"WebProvider";
	public static final String PRELAUNCHTOOL_RETRIES_RCPROP				= 	"PreLaunchToolInternalRetries";
	public static final String PRELAUNCHTOOL_RETRYDELAY_RCPROP			= 	"PreLaunchToolInternalRetryDelay";

	
	public static final String AUTOQUOTE_SCRIPT_EXECUTABLE_RCPROP		=	"AutoQuoteScriptExecutable";
	public static final String AUTOQUOTE_SCRIPT_ARGUMENTS_RCPROP		=	"AutoQuoteScriptArguments";
	public static final String AUTOQUOTE_INITIALISATION_CMD_RCPROP		=	"AutoQuoteInitializationCmd";
	public static final String AUTOQUOTE_FINALISATION_CMD_RCPROP		=	"AutoQuoteFinalizationCmd";
	public static final String AUTOQUOTE_RECOVERY_CMD_RCPROP			=	"AutoQuoteRecoveryCmd";
	
	static final String DEFGRP = "users";
	public static final String VDI_CUSTOM_GROUP = "VDI_Customisations";
	public static final String THINCLIENT_PASSWORD = "ThinClient_PASSWORD";

	static ArrayList<String>thinClientProcedureNames = new ArrayList<String>();
	static
	{
		thinClientProcedureNames.add(STARTUP_CALL);
		thinClientProcedureNames.add(STARTUPEX_CALL);
		thinClientProcedureNames.add(LOGGING_CALL);
		thinClientProcedureNames.add(WEBSERVER_CALL);
		thinClientProcedureNames.add(WEBHOMEDIR_CALL);
		thinClientProcedureNames.add(RECOVERY_CALL);
		thinClientProcedureNames.add(PRECONNECT_CALL);
		thinClientProcedureNames.add(MANUAL_CALL);
		thinClientProcedureNames.add(SCRIPT_CALL);
		thinClientProcedureNames.add(SCRIPTLIST_CALL);
		thinClientProcedureNames.add(INITIALIZE_CALL);
		thinClientProcedureNames.add(SESSIONSTART_CALL);
		thinClientProcedureNames.add(START_CALL);
		thinClientProcedureNames.add(LISTENER_CALL);
		thinClientProcedureNames.add(FINISH_CALL);
		thinClientProcedureNames.add(SESSIONFINISH_CALL);
		thinClientProcedureNames.add(CLEANUP_CALL);
	}
	
	public static final String SCRIPTLIST_DELIM = "__SCAPA_CMDLIST_DELIM__";
	
	TEMTestComponent task;
	
	ScapaJapiController cntrlr;
	
	IDirtiable dirtiable;

	int editorHint;
	
	Properties [] taskProperties = new Properties[SECTIONS];
	
	Hashtable<String, TEMApiCall> calls;
	
	String startClientCall = STARTUP_CALL;			// First we create a Scapa ThinClient client.
	String startSessionCall = SESSIONSTART_CALL;	// Within the client lifespan we start a VDI session. 
	String startScriptCall = SCRIPTLIST_CALL;		// Within the VDI session we run a script.
	
	Hashtable<TEMApiCall, ArrayList<TEMExecuteChild>> unhandledPreceders;
	Hashtable<TEMApiCall, ArrayList<TEMExecuteChild>> unhandledFollowers;
	
	Exception recoveryConfigErrorException;
	
	String extraKeystrokesCache = "";
	String extraKeystrokesDelayCache = "0";
	TEMParameter extraKeystrokesParameterCache = null;
	TEMParameter extraKeystrokesDelayParameterCache = null;
	
	String defaultVDI = "MRD";
	
	public ThinClientTask(TEMTestComponent task, ScapaJapiController cntrlr) throws TEMInvalidTestException
	{
		this.task = task;
		
		initialise(cntrlr);
	}
	
	public ThinClientTask(TEMTestComponent task, int editorHint, ScapaJapiController cntrlr) throws TEMInvalidTestException
	{
		this.task = task;
		
		this.editorHint = editorHint;
		
		initialise(cntrlr);
	}

	public ThinClientTask(String vdi, String name, ScapaJapiController cntrlr) throws TEMInvalidTestException
	{
		this.defaultVDI = vdi;
		
		this.task = TEMTestComponent.emptyTask(ThinClientHelp.THINCLIENT, name);
		
		initialise(cntrlr);
	}
	
	public ScapaJapiController getController()
	{
		return cntrlr;
	}

	public void initialise(ScapaJapiController cntrlr) throws TEMInvalidTestException
	{
		this.cntrlr = cntrlr;
		
		boolean emptyTask = false;
		
		calls = new Hashtable<String, TEMApiCall>();
		
		unhandledPreceders = new Hashtable<TEMApiCall, ArrayList<TEMExecuteChild>>();
		unhandledFollowers = new Hashtable<TEMApiCall, ArrayList<TEMExecuteChild>>();
		
		if (task.isEmpty())
		{
			createTask();
			emptyTask = true;
		}
		else
			openTask();
		
		initialiseProperties();
		
		if (emptyTask)
			mask(false);
	}
	
	void initialiseProperties() throws TEMInvalidTestException
	{
		recoveryConfigErrorException = null;
		
		boolean loopedScript = false;
		boolean instrumentedScript = false;
		
		getUIProperties().clear();
		for (int i=0; i<SECTIONS; i++)
			taskProperties[i] = new Properties();
		
		getUIProperties().add(new VDIS("", 0, 0, "", VDI_STDPROP,	new TaskProperty(getData(calls.get(startClientCall), 1), null, null, null, new String[]{"PR"}, true, null), editorHint));
		getUIProperties().add(new DataCheckProperty("", false, false, "", PERSISTENT_SESSION_STDPROP, new PSTaskProperty(this)));
		getUIProperties().add(new DataCheckNumericProperty("", false, false, "", SCRIPT_INSTRUMENTED_STDPROP, new AbsentCallTaskProperty(this, startScriptCall, startScriptCall.equals(SCRIPT_CALL) ? 5 : 4, DEFGRP, "P_ScriptInstrumented", "int", null, true, null), true));
		getUIProperties().add(new DataCheckProperty("", false, false, "", SCRIPT_LOOPED_STDPROP, new LoopedScriptTaskProperty(this)));
		
		loopedScript = getLoopedScript();

		if (loopedScript && !((UICheckProperty)getUIProperty(SCRIPT_INSTRUMENTED_STDPROP)).getValue())
			((UICheckProperty)getUIProperty(SCRIPT_INSTRUMENTED_STDPROP)).setValue(true);
		
		instrumentedScript = ((UICheckProperty)getUIProperty(SCRIPT_INSTRUMENTED_STDPROP)).getValue();
	
		Properties recoveryProperties = readRecoveryConfigProperties();
		
		ArrayList<IUIProperty> tmp = null;
		
		tmp = taskProperties[LOGIN_SECTION].getUIProperties();
		tmp.add(new DataTextProperty("", "", "", "", SCAPA_SERVER_STDPROP, new TaskProperty(getData(calls.get(startClientCall), 4), DEFGRP, "P_Server", "string", new String[]{"SRV"}, false, null)));
		tmp.add(new DataTextProperty("", "", "", "", DOMAIN_STDPROP, new TaskProperty(getData(calls.get(startClientCall), 6), DEFGRP, "P_Domain", "string", new String[]{"DOM"}, false, null)));
		tmp.add(new DataTextProperty("", "", "", "", WEB_SERVER_STDPROP, new AbsentCallTaskProperty(this, WEBSERVER_CALL, 1, DEFGRP, "P_WebServer", "string", new String[]{}, false, null)));
		tmp.add(new MaskableDataTextProperty("", "", "", "", WEB_HOMEDIR_STDPROP, new AbsentCallTaskProperty(this, WEBHOMEDIR_CALL, 1, DEFGRP, "P_WebHomePath", "string", new String[]{}, false, null)));
		if (recoveryConfigOk())
			tmp.add(recoveryProperties.getUIProperty(WEB_PROVIDER_RCPROP));
		tmp.add(new MaskableDataEnumerationProperty("", 0, 0, "", SCAPA_SERVER_TYPE_STDPROP, new UIEnumerationItem[]{new UIEnumerationItem("Desktop", "0"), new UIEnumerationItem("Published Application", "1")}, new ConnectionTypeTaskProperty(this, getData(calls.get(startClientCall), 5), DEFGRP, "P_ConnectionType", "int")));
		tmp.add(new DataTextProperty("", "", "", "", APPLICATION_STDPROP, new TaskProperty(getData(calls.get(startClientCall), getUseExtraKeystrokes() ? 13 : 11), DEFGRP, "P_Application", "string", null, false, null)));
		tmp.add(new DataTextProperty("", "", "", "", USERNAME_STDPROP, new TaskProperty(getData(calls.get(startClientCall), 2), DEFGRP, "P_Username", "string", new String[]{"USR"}, false, null)));
		tmp.add(new DataTextProperty("", "", "", "", PASSWORD_STDPROP, new TaskProperty(getData(calls.get(startClientCall), 3), DEFGRP, "P_Password", "string", new String[]{"PWD"}, false, null)));
		((DataTextProperty)getUIProperty(PASSWORD_STDPROP)).setSecure(true);
		tmp.add(new DataIntegerProperty("", 640, 640, "", HRES_STDPROP, new TaskProperty(getData(calls.get(startClientCall), getUseExtraKeystrokes() ? 9 : 7), DEFGRP, "P_HRes", "int", new String[]{"HRES"}, false, null)));
		tmp.add(new DataIntegerProperty("", 480, 480, "", VRES_STDPROP, new TaskProperty(getData(calls.get(startClientCall), getUseExtraKeystrokes() ? 10 : 8), DEFGRP, "P_VRes", "int", new String[]{"VRES"}, false, null)));
		if (recoveryConfigOk())
		{
			tmp.add(recoveryProperties.getUIProperty(METAGENT_PORT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(TIME_SESSION_STARTUP_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(CONNECTION_FILE_VALIDATION_STRING_RCPROP));
		}
		tmp.add(new ConnectionFileProperty2("", "", "", "", CONNECTION_FILE_STDPROP, new TaskProperty(getData(calls.get(startClientCall), getUseExtraKeystrokes() ? 12 : 10), DEFGRP, "ParametersFile", "string", new String[]{"Connection File", "CF"}, true, null)));
		

		
		
		tmp = taskProperties[CLIENT_SECTION].getUIProperties();
		
		UIEnumerationItem [] debugOptions = new UIEnumerationItem[]{new UIEnumerationItem("Error", "0"), new UIEnumerationItem("Warning", "1"), new UIEnumerationItem("Info", "2"), new UIEnumerationItem("Verbose", "3"), new UIEnumerationItem("Debug", "4")};
		tmp.add(new DataEnumerationProperty("", 1, 1, "", LOGLEVEL_STDPROP, debugOptions, new AbsentCallTaskProperty(this, LOGGING_CALL, 1, DEFGRP, "P_LogLevel", "int", null, false, null)));
		tmp.add(new DataCheckNumericProperty("", false, false, "", LOG_FPU_STDPROP, new AbsentCallTaskProperty(this, LOGGING_CALL, 3, DEFGRP, "P_LogFilePerUser", "int", null, false, null)));
		
		tmp.add(new MaskableDataBigTextProperty("", "", "", "", PRECONNECT_STDPROP, new AbsentCallTaskProperty(this, PRECONNECT_CALL, 1, DEFGRP, "P_PreConnectionCmd", "string", null, true, null)));
		tmp.add(new MaskableDataBigTextProperty("", "", "", "", MANUAL_STDPROP, new AbsentCallTaskProperty(this, MANUAL_CALL, 1, DEFGRP, "P_ManualClientCmd", "string", null, true, null)));
		if (getUIProperty(MANUAL_STDPROP).getValueAsString().length() > 0)
			((VDIS)getUIProperty(VDI_STDPROP)).legacy();

		if (recoveryConfigOk())
		{
			tmp.add(recoveryProperties.getUIProperty(PRE_CONNECTION_CMD_TIMEOUT_RCPROP));
			
			tmp.add(recoveryProperties.getUIProperty(PRELAUNCHTOOL_RETRIES_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(PRELAUNCHTOOL_RETRYDELAY_RCPROP));
		}
			
		tmp.add(new DataMillisecondsProperty("", 0, 0, "", PRECONNECT_DELAY_STDPROP, new AbsentCallTaskProperty(this, PRECONNECT_CALL, 2, DEFGRP, "P_PreConnectionDelay", "int", null, false, null)));	
		if (recoveryConfigOk())
		{
			tmp.add(recoveryProperties.getUIProperty(LAUNCH_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(FINAlIZE_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(KILL_CLIENT_ON_CONNECT_FAIL_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(KILL_CLIENT_ON_DISCONNECT_FAIL_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SESSION_CLIENT_WINDOW_TITLE_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SESSION_CLIENT_WINDOW_CLASS_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SESSION_CLIENT_LAUNCH_SYNCH_MODE_RCPROP));
		}
		

		tmp = taskProperties[SESSION_STARTUP_SECTION].getUIProperties();
		tmp.add(new DataCheckProperty("", false, false, "", USE_EXTRA_KEYSTROKES_STDPROP, new UEKTaskProperty(this)));		
		if (getUseExtraKeystrokes())
		{
			tmp.add(new DataTextProperty("", "", "", "", EXTRA_KEYSTROKES_STDPROP, new TaskProperty(getData(calls.get(startClientCall), 7), DEFGRP, getPName(EXTRA_KEYSTROKES_STDPROP), "string", null, false, null)));
			tmp.add(new DataMillisecondsProperty("", 0, 0, "", EXTRA_KEYSTROKES_DELAY_STDPROP, new TaskProperty(getData(calls.get(startClientCall), 8), DEFGRP, getPName(EXTRA_KEYSTROKES_DELAY_STDPROP), "int", null, false, null)));			
		}
		if (recoveryConfigOk())
		{
			tmp.add(recoveryProperties.getUIProperty(MAX_DIALOG_ATTEMPT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(STARTUP_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(STARTUP_KEYSTROKE_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SERVER_HOST_FINDER_PORT_RCPROP));
		}
		tmp.add(new DataMillisecondsProperty("", 1000, 1000, "", LOGIN_DELAY_STDPROP, new TaskProperty(getData(calls.get(startClientCall), getUseExtraKeystrokes() ? 14 : 12), DEFGRP, "P_LoginDelay", "int", null, false, null)));		
		if (recoveryConfigOk())
		{
			tmp.add(recoveryProperties.getUIProperty(SESSION_VALIDATION_WINDOW_TITLE_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SESSION_VALIDATION_WINDOW_CLASS_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SESSION_VALIDATION_WINDOW_PROCESS_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SESSION_VALIDATION_WINDOW_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(INIT_TIMEOUT_RCPROP));
		}
		if (startScriptCall.equals(SCRIPT_CALL))
			tmp.add(new DataBigTextProperty("", "", "", "", SESSION_INITIALISATION_STDPROP, new AbsentCallTaskProperty(this, startScriptCall, 3, DEFGRP, "P_ScriptInitialisation", "string", null, true, (RCCheckProperty)recoveryProperties.getUIProperty(AUTOQUOTE_INITIALISATION_CMD_RCPROP))));
		else if (startSessionCall.equals(SESSIONSTART_CALL))
			tmp.add(new DataBigTextProperty("", "", "", "", SESSION_INITIALISATION_STDPROP, new AbsentCallTaskProperty(this, startSessionCall, 1, DEFGRP, "P_ScriptInitialisation", "string", null, true, (RCCheckProperty)recoveryProperties.getUIProperty(AUTOQUOTE_INITIALISATION_CMD_RCPROP))));

		
		tmp = taskProperties[SESSION_RECOVERY_SECTION].getUIProperties();
		if (recoveryConfigOk())
		{
			tmp.add(recoveryProperties.getUIProperty(SESSION_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(FRAMEWORK_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(MAX_RECONNECT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(RECONNECT_DELAY_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SESSION_RECONNECTABLE_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(TEST_TIMEOUT_RCPROP));
			
			if (startSessionCall.equals(SESSIONSTART_CALL))
				tmp.add(recoveryProperties.getUIProperty(FINI_TIMEOUT_RCPROP));
		}
		if (startSessionCall.equals(SESSIONSTART_CALL))
			tmp.add(new DataBigTextProperty("", "", "", "", SESSION_FINALISATION_STDPROP, new AbsentCallTaskProperty(this, startSessionCall, 2, DEFGRP, "P_ScriptFinalisation", "string", null, true, (RCCheckProperty)recoveryProperties.getUIProperty(AUTOQUOTE_FINALISATION_CMD_RCPROP))));

		
		
		tmp = taskProperties[SCRIPT_LAUNCH_SECTION].getUIProperties();
		if (startScriptCall.equals(SCRIPT_CALL))
		{
			tmp.add(new DataBigTextProperty("", "", "", "", SCRIPT_EXECUTABLE_STDPROP, new AbsentCallTaskProperty(this, startScriptCall, 1, DEFGRP, "P_ScriptExecutable", "string", null, true, (RCCheckProperty)recoveryProperties.getUIProperty(AUTOQUOTE_SCRIPT_EXECUTABLE_RCPROP))));
			tmp.add(new DataBigTextProperty("", "", "", "", SCRIPT_ARGUMENTS_STDPROP, new AbsentCallTaskProperty(this, startScriptCall, 2, DEFGRP, "P_ScriptCompiled", "string", null, true, (RCCheckProperty)recoveryProperties.getUIProperty(AUTOQUOTE_SCRIPT_ARGUMENTS_RCPROP))));
			tmp.add(new DataBigTextProperty("", "", "", "", SCRIPT_GENERALISATION_STDPROP, new AbsentCallTaskProperty(this, startScriptCall, 4, DEFGRP, "P_ScriptGeneralisation", "string", null, true, null)));
		}
		else
		{
			tmp.add(new DataBigTextProperty("", "", "", "", SCRIPT_EXECUTABLE_STDPROP, new AbsentCallTaskProperty(this, startScriptCall, 1, DEFGRP, "P_ScriptExecutable", "string", null, true, null)));
			tmp.add(new DataBigTextProperty("", "", "", "", SCRIPT_GENERALISATION_STDPROP, new AbsentCallTaskProperty(this, startScriptCall, 2, DEFGRP, "P_ScriptGeneralisation", "string", null, true, null)));
		}
		
		
		tmp = taskProperties[SCRIPT_RECOVERY_SECTION].getUIProperties();
		if (recoveryConfigOk())
		{
			tmp.add(recoveryProperties.getUIProperty(SCRIPT_SCAPASTART_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SCRIPT_SCAPAAUTOBEGINLOOP_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SCRIPT_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SCRIPT_SCAPAMAINLOOP_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SCRIPT_SCAPAFINISH_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SCRIPT_SHUTDOWN_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(MAX_SCRIPT_ATTEMPT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SCREEN_DUMP_ON_TIMEOUT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(RECOVERY_SCRIPT_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SCRIPT_CHECK_TEST_STOPPED_PERIOD_RCPROP));
			tmp.add(recoveryProperties.getUIProperty(SCRIPT_RECOVERY_COMMAND_TIMEOUT));
		}
		
		mask(true);
		
		setDirtiableOnProperties();
	}
	
	class Properties extends UIElementAdapter{}
	
	Properties readRecoveryConfigProperties() throws TEMInvalidTestException
	{
		Properties recoveryProperties = new Properties();
		
		ArrayList<IUIProperty> props = recoveryProperties.getUIProperties();
		
		TEMData recoveryConfigData = getData(calls.get(RECOVERY_CALL), 1);
		
		try
		{
			props.add(new RCMillisecondsProperty("", 300000, 300000, "", PRE_CONNECTION_CMD_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(PRE_CONNECTION_CMD_TIMEOUT_RCPROP), "int", null, false, null)));
	
			props.add(new RCMillisecondsProperty("", 60000, 60000, "", LAUNCH_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(LAUNCH_TIMEOUT_RCPROP), "int", null, false, null)));
		
			props.add(new RCMillisecondsProperty("", 30000, 30000, "", STARTUP_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(STARTUP_TIMEOUT_RCPROP), "int", null, false, null)));
			props.add(new RCIntegerProperty("", 5, 5, "", MAX_DIALOG_ATTEMPT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(MAX_DIALOG_ATTEMPT_RCPROP), "int", null, false, null)));
			props.add(new RCTextProperty("", "RETURN", "RETURN", "", STARTUP_KEYSTROKE_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(STARTUP_KEYSTROKE_RCPROP), "string", null, false, null)));
			props.add(new RCMillisecondsProperty("", 300000, 300000, "", INIT_TIMEOUT_RCPROP,	new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(INIT_TIMEOUT_RCPROP), "int", null, false, null)));
			props.add(new RCMillisecondsProperty("", 300000, 300000, "", FINI_TIMEOUT_RCPROP,	new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(FINI_TIMEOUT_RCPROP), "int", null, false, null)));
		
			props.add(new RCEnumerationProperty("", 0, 0, "", TIME_SESSION_STARTUP_RCPROP, new UIEnumerationItem[]{new UIEnumerationItem("TRUE", "TRUE"), new UIEnumerationItem("FALSE", "FALSE"),new UIEnumerationItem("VERBOSE", "VERBOSE")}, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(TIME_SESSION_STARTUP_RCPROP), "string", null, false, null)));		
			props.add(new RCIntegerProperty("", 53135, 53135, "", METAGENT_PORT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(METAGENT_PORT_RCPROP), "int", null, false, null)));
			
			props.add(new RCMillisecondsProperty("", 36000000, 36000000, "", SESSION_TIMEOUT_RCPROP,	new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_TIMEOUT_RCPROP), "int", new String[]{"Session Timeout", "ST"}, false, null)));
			props.add(new RCMillisecondsProperty("", 60000, 60000, "", FINAlIZE_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(FINAlIZE_TIMEOUT_RCPROP), "int", null, false, null)));
		
			props.add(new RCCheckProperty("", true, true, "", KILL_CLIENT_ON_CONNECT_FAIL_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(KILL_CLIENT_ON_CONNECT_FAIL_RCPROP), "string", null, false, null)));		
			props.add(new RCCheckProperty("", true, true, "", KILL_CLIENT_ON_DISCONNECT_FAIL_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(KILL_CLIENT_ON_DISCONNECT_FAIL_RCPROP), "string", null, false, null)));

			props.add(new RCIntegerProperty("", 10, 10, "", MAX_RECONNECT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(MAX_RECONNECT_RCPROP), "int", null, false, null)));
			props.add(new RCMillisecondsProperty("", 0, 0, "", RECONNECT_DELAY_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(RECONNECT_DELAY_RCPROP), "int", null, false, null)));
			props.add(new RCCheckProperty("", false, false, "", SESSION_RECONNECTABLE_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_RECONNECTABLE_RCPROP), "string", null, false, null)));
			props.add(new RCMillisecondsProperty("", 0, 0, "", TEST_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(TEST_TIMEOUT_RCPROP), "int", null, false, null)));
		
			props.add(new RCMillisecondsProperty("", 60000, 60000, "", SCRIPT_SCAPASTART_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCRIPT_SCAPASTART_TIMEOUT_RCPROP), "int", null, false, null)));
			props.add(new RCMillisecondsProperty("", 60000, 60000, "", SCRIPT_SCAPAAUTOBEGINLOOP_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCRIPT_SCAPAAUTOBEGINLOOP_TIMEOUT_RCPROP), "int", null, false, null)));
			props.add(new RCMillisecondsProperty("", 60000, 60000, "", SCRIPT_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCRIPT_TIMEOUT_RCPROP), "int", null, false, null)));
			props.add(new RCMillisecondsProperty("", 600000, 600000, "", SCRIPT_SCAPAMAINLOOP_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCRIPT_SCAPAMAINLOOP_TIMEOUT_RCPROP), "int", null, false, null)));
			props.add(new RCMillisecondsProperty("", 60000, 60000, "", SCRIPT_SCAPAFINISH_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCRIPT_SCAPAFINISH_TIMEOUT_RCPROP), "int", null, false, null)));
			props.add(new RCMillisecondsProperty("", 60000, 60000, "", SCRIPT_SHUTDOWN_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCRIPT_SHUTDOWN_TIMEOUT_RCPROP), "int", null, false, null)));
			
			props.add(new RCIntegerProperty("", 10, 10, "", MAX_SCRIPT_ATTEMPT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(MAX_SCRIPT_ATTEMPT_RCPROP), "int", null, false, null)));
			props.add(new RCCheckProperty("", false, false, "", SCREEN_DUMP_ON_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCREEN_DUMP_ON_TIMEOUT_RCPROP), "string", null, false, null)));
			
			RCCheckProperty recoveryCommandAutoQuoteControl = new RCCheckProperty("Auto-Quote Script Failure Recovery Command", true, true, "If true, the Script Failure Recovery Command string will be enclosed in double-quotes before being used as any part of a command-line", AUTOQUOTE_RECOVERY_CMD_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(AUTOQUOTE_RECOVERY_CMD_RCPROP), "string", null, true, null));
			props.add(new RCBigTextProperty("", "", "", "", RECOVERY_SCRIPT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(RECOVERY_SCRIPT_RCPROP), "string", null, true, recoveryCommandAutoQuoteControl)));
			props.add(new RCMillisecondsProperty("", 300000, 300000, "", SCRIPT_RECOVERY_COMMAND_TIMEOUT, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCRIPT_RECOVERY_COMMAND_TIMEOUT), "int", null, false, null)));
			
			props.add(new RCTextProperty("", "", "", "", CONNECTION_FILE_VALIDATION_STRING_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(CONNECTION_FILE_VALIDATION_STRING_RCPROP), "string", null, false, null)));
			props.add(new RCTextProperty("", "", "", "", SESSION_CLIENT_WINDOW_TITLE_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_CLIENT_WINDOW_TITLE_RCPROP), "string", null, false, null)));
			props.add(new RCTextProperty("", "", "", "", SESSION_CLIENT_WINDOW_CLASS_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_CLIENT_WINDOW_CLASS_RCPROP), "string", null, false, null)));
			props.add(new RCMillisecondsProperty("", 10000, 10000, "", FRAMEWORK_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(FRAMEWORK_TIMEOUT_RCPROP), "int", null, false, null)));

			props.add(new RCMillisecondsProperty("", 300000, 300000, "", SCRIPT_CHECK_TEST_STOPPED_PERIOD_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SCRIPT_CHECK_TEST_STOPPED_PERIOD_RCPROP), "int", null, false, null)));
			//props.add(new RCCheckProperty("", false, false, "", AUTORESONATE_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(AUTORESONATE_RCPROP), "string", null)));
			
			props.add(new RCIntegerProperty("", 0, 0, "", SERVER_HOST_FINDER_PORT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SERVER_HOST_FINDER_PORT_RCPROP), "int", null, false, null)));
			
			props.add(new RCTextProperty("", "", "", "", SESSION_VALIDATION_WINDOW_TITLE_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_VALIDATION_WINDOW_TITLE_RCPROP), "string", null, false, null)));
			props.add(new RCTextProperty("", "", "", "", SESSION_VALIDATION_WINDOW_CLASS_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_VALIDATION_WINDOW_CLASS_RCPROP), "string", null, false, null)));
			props.add(new RCTextProperty("", "", "", "", SESSION_VALIDATION_WINDOW_PROCESS_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_VALIDATION_WINDOW_PROCESS_RCPROP), "string", null, false, null)));
			props.add(new RCMillisecondsProperty("", 60000, 60000, "", SESSION_VALIDATION_WINDOW_TIMEOUT_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_VALIDATION_WINDOW_TIMEOUT_RCPROP), "int", null, false, null)));
			
			props.add(new RCCheckProperty("Auto-Quote Session Initialisation Command", true, true, "If true, the Session Initialisation Command string will be enclosed in double-quotes before being used as any part of a command-line", AUTOQUOTE_INITIALISATION_CMD_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(AUTOQUOTE_INITIALISATION_CMD_RCPROP), "string", null, true, null)));
			props.add(new RCCheckProperty("Auto-Quote Session Finalisation Command", true, true, "If true, the Session Finalisation Command string will be enclosed in double-quotes before being used as any part of a command-line", AUTOQUOTE_FINALISATION_CMD_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(AUTOQUOTE_FINALISATION_CMD_RCPROP), "string", null, true, null)));
			props.add(new RCCheckProperty("Auto-Quote Script Executable", true, true, "If true, the Script Executable string will be enclosed in double-quotes before being used as any part of a command-line", AUTOQUOTE_SCRIPT_EXECUTABLE_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(AUTOQUOTE_SCRIPT_EXECUTABLE_RCPROP), "string", null, true, null)));
			props.add(new RCCheckProperty("Auto-Quote Script Arguments", true, true, "If true, the Script Arguments string will be enclosed in double-quotes before being used as any part of a command-line", AUTOQUOTE_SCRIPT_ARGUMENTS_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(AUTOQUOTE_SCRIPT_ARGUMENTS_RCPROP), "string", null, true, null)));
			
			props.add(new RCEnumerationProperty("", 0, 0, "", WEB_PROVIDER_RCPROP, new UIEnumerationItem[]{new UIEnumerationItem("IIS", "IIS"), new UIEnumerationItem("Apache", "Apache")}, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(WEB_PROVIDER_RCPROP), "string", null, false, null)));
			
			props.add(new RCIntegerProperty("", 3, 3, "", PRELAUNCHTOOL_RETRIES_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(PRELAUNCHTOOL_RETRIES_RCPROP), "int", null, false, null)));
			props.add(new RCMillisecondsProperty("", 2000, 2000, "", PRELAUNCHTOOL_RETRYDELAY_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(PRELAUNCHTOOL_RETRYDELAY_RCPROP), "int", null, false, null)));

			//props.add(new RCTextProperty("", "", "", "", WEB_HOMEPAGE_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(WEB_HOMEPAGE_RCPROP), "string", null, false, null)));
			//props.add(new MaskableDataTextProperty("", "", "", "", WEB_HOMEPAGE_RCPROP, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(WEB_HOMEPAGE_RCPROP), "string", null, false, null)));
			
			props.add(new RCEnumerationProperty("", 0, 0, "", SESSION_CLIENT_LAUNCH_SYNCH_MODE_RCPROP, new UIEnumerationItem[]{new UIEnumerationItem("DEFAULT", "DEFAULT"), new UIEnumerationItem("ENVIRONMENT_ONLY", "ENVIRONMENT_ONLY"),new UIEnumerationItem("LOGIN_STORM", "LOGIN_STORM")}, new RCTaskProperty(recoveryConfigData, DEFGRP, getPName(SESSION_CLIENT_LAUNCH_SYNCH_MODE_RCPROP), "string", null, false, null)));
		}
		catch (Exception e)
		{
			System.out.println("ThinClient Dialog - Unexpected exception occured while parsing 'Recovery Configuration File' value in ThinClient TestComponent");
			e.printStackTrace();
			
			recoveryConfigErrorException = e;
			taskProperties[ADVANCED_SECTION].getUIProperties().add(new DataBigTextProperty("", "", "", "", RECOVERY_FILE_STDPROP, new TaskProperty(recoveryConfigData, null, null, null, null, false, null)));			
		}
		
		return recoveryProperties;
	}
	
	public IUIProperty getUIProperty(String id)
	{
		IUIProperty result = super.getUIProperty(id);
		
		if (result == null)
			result = taskProperties[getSection(id)].getUIProperty(id);
		
		return result;
	}
	
	public void setDirtiable(IDirtiable dirtiable)
	{
		this.dirtiable = dirtiable;
		
		setDirtiableOnProperties();
	}
	
	public void setDirtiableOnProperties()
	{
		for (int i=0; i<getUIProperties().size(); i++)
			try
			{
				((ITaskProperty)getUIProperties().get(i)).getTaskProperty().setDirtiable(dirtiable);
			}
			catch (Exception e){}

		for (int i=0; i<SECTIONS; i++)
			for (int j=0; j<getProperties(i).size(); j++)
				try
				{
					((ITaskProperty)getProperties(i).get(j)).getTaskProperty().setDirtiable(dirtiable);
				}
				catch (Exception e){}
	}
	
	public void markDirty()
	{
		if (dirtiable != null)
			dirtiable.markDirty();
	}
	
	boolean openTask() throws TEMInvalidTestException
	{
		ArrayList executeKids = task.getExecute().getAllChildren();
		
		TEMParameter thinClientHandleParameter = null;
		
		ArrayList<TEMExecuteChild> unhandled = new ArrayList<TEMExecuteChild>();
		
		TEMExecuteSection currentSection = null;
		
		TEMApiCall lastHandledCall = null;
		
		for (int i=0; i<executeKids.size(); i++)
		{
			boolean handled = false;
			
			TEMExecuteChild kid = (TEMExecuteChild)executeKids.get(i);
			
			boolean newSection = currentSection == null || currentSection != kid.getParent(); 
			currentSection = (TEMExecuteSection)kid.getParent();
			
			if (newSection && unhandled.size() > 0 && lastHandledCall != null)
			{
				ArrayList<TEMExecuteChild> tmp = new ArrayList<TEMExecuteChild>();
				tmp.addAll(unhandled);
				
				unhandledFollowers.put(lastHandledCall, tmp);
				
				unhandled = new ArrayList<TEMExecuteChild>();
			}
			
			if (kid instanceof TEMApiCall)
			{
				TEMApiCall call = (TEMApiCall)kid;
				String name = call.getProcedure();
				
				if (thinClientProcedureNames.contains(name))
				{
					if (calls.get(name) == null)
					{
						TEMParameter thinClientHandle = ((TEMData)call.getDatas().get(0)).getParameter();
						
						if (thinClientHandle != null)
						{
							if (calls.size() == 0)
							{
								if (name.equals(STARTUP_CALL) || name.equals(STARTUPEX_CALL))
									thinClientHandleParameter = thinClientHandle;
								else
									throw new TEMInvalidTestException("ThinClient call sequence starts with '" + call + "', but should start with '" + STARTUP_CALL + "' or '" + STARTUPEX_CALL + "' call.");
							}
							else if (thinClientHandle != thinClientHandleParameter)
								throw new TEMInvalidTestException("ThinClient call '" + name + "' does not have its '" + task.getConnector().getArgumentDescription(name, 0) + "' argument parameterised with the same parameter as the corresponding '" + task.getConnector().getArgumentDescription(startClientCall, 0) + "' argument in call '" + startClientCall + "'.");

							sequenceCheck(call);
							
							calls.put(call.getProcedure(), call);
							
							if (name.equals(STARTUP_CALL) || name.equals(STARTUPEX_CALL))
								startClientCall = call.getProcedure();
							
							if (name.equals(SCRIPT_CALL) || name.equals(SCRIPTLIST_CALL))
								startScriptCall = call.getProcedure();
							
							if (name.equals(INITIALIZE_CALL) || name.equals(SESSIONSTART_CALL))
								startSessionCall = call.getProcedure();

							handled = true;
							lastHandledCall = call;
							
							if (unhandled.size() > 0)
							{
								ArrayList<TEMExecuteChild> tmp = new ArrayList<TEMExecuteChild>();
								tmp.addAll(unhandled);
								
								unhandledPreceders.put(call, tmp);
								
								unhandled = new ArrayList<TEMExecuteChild>();
							}
						}
						else
							throw new TEMInvalidTestException("ThinClient call '" + name + "' does not have its '" + task.getConnector().getArgumentDescription(name, 0) + "' argument parameterised.");
					}
					else
						throw new TEMInvalidTestException("Found multiple '" + name + "' calls in ThinClient call sequence.");
				}
			}
			
			if (!handled)
				unhandled.add(kid);
		}
		
		if (unhandled.size() > 0 && lastHandledCall != null)
		{
			ArrayList<TEMExecuteChild> tmp = new ArrayList<TEMExecuteChild>();
			tmp.addAll(unhandled);
			
			unhandledFollowers.put(lastHandledCall, tmp);
		}
		
		finalTaskCheck();
		
		return true;
	}
	
	void sequenceCheck(TEMApiCall call) throws TEMInvalidTestException
	{
		String name = call.getProcedure();
		
		if (name.equals(STARTUP_CALL) || name.equals(STARTUPEX_CALL))
		{
			if (calls.size() > 0)
				throw new TEMInvalidTestException("ThinClient call sequence must start with '" + STARTUP_CALL + "' or '" + STARTUPEX_CALL + "'.");
		}
		else
		{
			requires(name, startClientCall);
			
			if (name.equals(CLEANUP_CALL))
			{
				initialises(call, startClientCall);
			}
			else
			{
				invalidatedBy(name, CLEANUP_CALL);

				if (name.equals(LOGGING_CALL) || name.equals(WEBHOMEDIR_CALL) || name.equals(WEBSERVER_CALL) || name.equals(RECOVERY_CALL) || name.equals(PRECONNECT_CALL) || name.equals(MANUAL_CALL))
				{
					cohabits(call, startClientCall);
					
					invalidatedBy(name, startSessionCall);

					//invalidatedBy(name, SCRIPT_CALL);
				}
				else if (name.equals(SCRIPT_CALL) || name.equals(SCRIPTLIST_CALL))
				{
					//cohabits(call, startupCall);
					
					//invalidatedBy(name, INITIALIZE_CALL);
					
					invalidatedBy(name, START_CALL);
				}
				else if (name.equals(INITIALIZE_CALL) || name.equals(SESSIONSTART_CALL))
				{
					//cohabits(call, startupCall);
					
					invalidatedBy(name, START_CALL);
				}
				else if (name.equals(SESSIONFINISH_CALL))
				{
					initialises(call, startSessionCall);
				}
				else
				{
					if (name.equals(START_CALL))
					{
						requires(name, startSessionCall);
					}
					else
					{
						requires(name, START_CALL);
						
						if (name.equals(FINISH_CALL))
						{
							initialises(call, START_CALL);
						}
						else
						{
							invalidatedBy(name, FINISH_CALL);
						}
					}
				}
			}
		}
	}
	
	void requires(String call, String required) throws TEMInvalidTestException
	{
		if (calls.get(required) == null)
			throw new TEMInvalidTestException("ThinClient call '" + call + "' must be preceded by a '" + required + "' call.");
	}
	
	void invalidatedBy(String call, String invalidator) throws TEMInvalidTestException
	{
		if (calls.get(invalidator) != null)
			throw new TEMInvalidTestException("ThinClient call '" + call + "' cannot follow a '" + invalidator + "' call.");
	}
	
	void cohabits(TEMApiCall call, String cohabitor) throws TEMInvalidTestException
	{
		requires(call.getProcedure(), cohabitor);
		
		if (call.getParent() != calls.get(cohabitor).getParent())
			throw new TEMInvalidTestException("ThinClient call '" + call.getProcedure() + "' must be in the same test section (initialisation, main-loop, or finalisation) as its assocated '" + cohabitor + "' call.");
	}

	void initialises(TEMApiCall call, String initialisor) throws TEMInvalidTestException
	{
		try
		{
			cohabits(call, initialisor);
		}
		catch(TEMInvalidTestException e)
		{
			if (!(call.getParent() == call.getExecute().getSections()[TEMExecute.FINALISE] && calls.get(initialisor).getParent() == call.getExecute().getSections()[TEMExecute.INITIALISE]))
			{
				if (call.getParent() == call.getExecute().getSections()[TEMExecute.FINALISE])
					throw new TEMInvalidTestException("ThinClient call '" + initialisor + "' must be in the initialisation section of the test if its associated '" + call.getProcedure() + "' call is in the finalisation section.");
				else
					throw new TEMInvalidTestException("ThinClient call '" + call.getProcedure() + "' must be in the finalisation section of the test if its associated '" + initialisor + "' call is in the initalisation section.");
			}
				
		}
	}
	
	void finalTaskCheck() throws TEMInvalidTestException
	{
		String [] requiredCalls = new String[]{startClientCall, startScriptCall, startSessionCall, START_CALL, LISTENER_CALL, FINISH_CALL, CLEANUP_CALL};
		
		for (int i=0; i<requiredCalls.length; i++)
			if (calls.get(requiredCalls[i]) == null)
				throw new TEMInvalidTestException("The ThinClient TestComponent must contain a '" + requiredCalls[i] + "' call.");
		
		if (getLoopedScript())
		{
			if (getScriptCallName().equals(SCRIPTLIST_CALL))
			{
				String script = getData(SCRIPTLIST_CALL, 1).getIn().getValue();
				
				if (script.length() > 0)
				{
					if (script.split(";").length > 1)
						throw new TEMInvalidTestException("The ThinClient TestComponent is configured to expect a Scapa Loop within the (necessarily singular) script. This is incompatible with the multiple scripts specified in the '" + getScriptCallName() + "' call.");
				}
			}
		}
	}
	
	void createTask() throws TEMInvalidTestException
	{
		task.clear();
		
		TEMDeclareSection declare = task.getDeclare();
		TEMExecuteSection ini = task.getExecute().getSections()[TEMExecute.INITIALISE];
		TEMExecuteSection exe = task.getExecute().getSections()[TEMExecute.EXECUTE];
		TEMExecuteSection fin = task.getExecute().getSections()[TEMExecute.FINALISE];
		
		TEMParameter thinClientHandle = new TEMParameter(declare, "P_ThinClient", "ThinClient_CLIENT", "AFABCAFE");
		thinClientHandle.setVariable(true);
		thinClientHandle.setSampledIntent(TEMSampled.OUT);
		declare.addParameter(thinClientHandle);
		
		TEMGroup usersGroup = new TEMGroup(declare, "users");
		declare.addGroup(usersGroup);
		usersGroup.setPicker(TEMGroup.INDEX);
		
		TEMParameter users = new TEMParameter(usersGroup, getPName(USERNAME_STDPROP), "ThinClient_USER", "");
		usersGroup.addParameter(users);
		
		startClientCall = STARTUP_CALL;
		startScriptCall = SCRIPTLIST_CALL;
		startSessionCall = SESSIONSTART_CALL;
		
		calls.put(startClientCall, createCall(ini, startClientCall, thinClientHandle));
		ArrayList args = calls.get(startClientCall).getDatas();
		((TEMData)args.get(1)).getIn().setValue(defaultVDI);
		((TEMData)args.get(2)).setParameter(users);
		((TEMData)args.get(5)).getIn().setValue("0");
		((TEMData)args.get(7)).getIn().setValue("640");
		((TEMData)args.get(8)).getIn().setValue("480");
		((TEMData)args.get(12)).getIn().setValue("0");
		
		calls.put(LOGGING_CALL, createCall(ini, LOGGING_CALL, thinClientHandle));
		args = calls.get(LOGGING_CALL).getDatas();
		((TEMData)args.get(1)).getIn().setValue("1");
		((TEMData)args.get(2)).getIn().setValue("-1");
		((TEMData)args.get(3)).getIn().setValue("0");
		((TEMData)args.get(4)).getIn().setValue("0");
		((TEMData)args.get(5)).getIn().setValue("0");
		((TEMData)args.get(6)).getIn().setValue("0");
		((TEMData)args.get(7)).getIn().setValue("0");
		((TEMData)args.get(8)).getIn().setValue("0");
		((TEMData)args.get(9)).getIn().setValue("0");
		((TEMData)args.get(10)).getIn().setValue("0");
		((TEMData)args.get(11)).getIn().setValue("0");
		
		calls.put(RECOVERY_CALL, createCall(ini, RECOVERY_CALL, thinClientHandle));

		calls.put(startScriptCall, createCall(ini, startScriptCall, thinClientHandle));
		if (startScriptCall.equals(SCRIPT_CALL))
			((TEMData)calls.get(startScriptCall).getDatas().get(5)).getIn().setValue("1");
		else
		{
			((TEMData)calls.get(startScriptCall).getDatas().get(3)).getIn().setValue("0");
			((TEMData)calls.get(startScriptCall).getDatas().get(4)).getIn().setValue("1");
		}
		calls.put(startSessionCall, createCall(ini, startSessionCall, thinClientHandle));
		calls.put(START_CALL, createCall(ini, START_CALL, thinClientHandle));
		calls.put(LISTENER_CALL, createCall(exe, LISTENER_CALL, thinClientHandle));
		calls.put(FINISH_CALL, createCall(fin, FINISH_CALL, thinClientHandle));
		if (startSessionCall.equals(SESSIONSTART_CALL))
			calls.put(SESSIONFINISH_CALL, createCall(fin, SESSIONFINISH_CALL, thinClientHandle));
		calls.put(CLEANUP_CALL, createCall(fin, CLEANUP_CALL, thinClientHandle));
	}
	
	TEMApiCall createCall(TEMExecuteSection parent, String name, TEMParameter thinClientHandle) throws TEMInvalidTestException
	{
		TEMApiCall call = new TEMApiCall(parent, name);
		parent.addChild(call);
		((TEMData)call.getDatas().get(0)).setParameter(thinClientHandle);
		
		return call;
	}
	
	TEMData getData(TEMApiCall call, int arg)
	{
		return (TEMData)call.getDatas().get(arg);
	}
	
	String getPName(String stdProperty)
	{
		return "P_" + stdProperty;
	}
	
	public TEMApiCall getCall(String callName)
	{
		return calls.get(callName);
	}
	
	public TEMData getData(String callName, int arg)
	{
		TEMApiCall call = getCall(callName);
		
		if (call != null)
			return getData(call, arg);
		
		return null;
	}
	
	public void createCall(String callName)
	{
		TEMApiCall followingCall = null;

		if (callName == MANUAL_CALL)
		{
			followingCall = getCall(startScriptCall);
		}
		else if (callName == PRECONNECT_CALL)
		{
			followingCall = getCall(MANUAL_CALL);
			if (followingCall == null)
				followingCall = getCall(startScriptCall);
		}
		else if (callName == RECOVERY_CALL)
		{
			followingCall = getCall(PRECONNECT_CALL);
			if (followingCall == null)
				followingCall = getCall(MANUAL_CALL);
			if (followingCall == null)
				followingCall = getCall(startScriptCall);
		}
		else if (callName == WEBSERVER_CALL || callName == WEBHOMEDIR_CALL || callName == LOGGING_CALL)
		{
			followingCall = getCall(RECOVERY_CALL);
			if (followingCall == null)
				followingCall = getCall(PRECONNECT_CALL);
			if (followingCall == null)
				followingCall = getCall(MANUAL_CALL);
			if (followingCall == null)
				followingCall = getCall(startScriptCall);
		}
		else if (callName == SESSIONFINISH_CALL)
		{
			followingCall = getCall(CLEANUP_CALL);
		}
		
		if (followingCall == null)
			followingCall = getCall(startSessionCall);
		
		if (followingCall != null)
		{
			try
			{
				TEMApiCall call = new TEMApiCall(followingCall.getParent(), callName);
				((TEMExecuteSection)followingCall.getParent()).insertChild(call, followingCall);
				
				ArrayList args = call.getDatas();
				
				((TEMData)args.get(0)).setParameter(getData(startClientCall, 0).getParameter());
				
				for (int i=1; i<args.size(); i++)
				{
					TEMIntent in = ((TEMData)args.get(i)).getIn();
					
					if (in != null)
					{
						String type = ((TEMData)args.get(i)).getType(); 
	
						if (type.equalsIgnoreCase("int") || call.getConnector().getComplexBaseType(type).equalsIgnoreCase("int"))
							in.setValue("0");
					}
				}
								
				calls.put(callName, call);
			}
			catch (TEMInvalidTestException e){e.printStackTrace();}
		}
	}
	
	public TEMTestComponent getTC()
	{
		return task;
	}
	
	public boolean isReadOnly()
	{
		return task.isReadOnly();
	}
	
	public String [] getVDINames()
	{
		return ((VDIS)getUIProperty(VDI_STDPROP)).getOptionStrings();
		
		/*
		if (editorHint <= 0 || editorHint > 8)
		{
			return ((VDIS)getUIProperty(VDI_STDPROP)).getOptionStrings();
		}
		else
		{
			
			VDIS vdis = (VDIS)getUIProperty(VDI_STDPROP);
			
			int taskVdiIndex = getVDI();
			
			ArrayList<String> names = new ArrayList<String>();
				
			UIEnumerationItem [] all = ((VDIS)getUIProperty(VDI_STDPROP)).getOptions();
			
			String itemId;
	
			for (int i=0; i<all.length; i++)
			{
				itemId = all[i].getAttributeValue();
				
				if (taskVdiIndex == vdis.getOptionIndex(itemId))
				{
					names.add(all[i].getName());
				}
				else if (itemId.equalsIgnoreCase("mrd"))
				{
					if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_ONLY || editorHint == HINT_VDI_MRD)
						names.add(all[i].getName());
				}
				else if (itemId.equalsIgnoreCase("xap"))
				{
					if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_ONLY || editorHint == HINT_VDI_XAP)
						names.add(all[i].getName());
				}
				else if (itemId.equalsIgnoreCase("xdt"))
				{
					if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_ONLY || editorHint == HINT_VDI_XDT)
						names.add(all[i].getName());
				}
				else if (itemId.equalsIgnoreCase("hzn"))
				{
					if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_ONLY || editorHint == HINT_VDI_HZN)
						names.add(all[i].getName());
				}
				else if (itemId.equalsIgnoreCase("none"))
				{
					if (editorHint == HINT_VDI_MIN || editorHint == HINT_VDI_THICK)
						names.add(all[i].getName());
				}
				else if (itemId.equalsIgnoreCase("man"))
				{
					if (editorHint == HINT_VDI_CUST)
						names.add(all[i].getName());
				}
			}
	
			return names.toArray(new String[names.size()]);
		}
		*/
	}
	
	public int getVDI()
	{
		return ((VDIS)getUIProperty(VDI_STDPROP)).getValue();
	}
	
	public void setVDI(int index) throws TEMInvalidTestException
	{
		int oldValue = getVDI();
		
		((VDIS)getUIProperty(VDI_STDPROP)).setValue(index);
		
		try
		{
			mask(false);
		}
		catch (TEMInvalidTestException e)
		{
			((VDIS)getUIProperty(VDI_STDPROP)).setValue(oldValue);
			
			throw(e);
		}
	}
	
	public ArrayList<IUIProperty> getProperties(int section)
	{
		return taskProperties[section].getUIProperties();
	}
	
	public boolean recoveryConfigOk()
	{
		return getRecoveryConfigErrorException() == null;
	}
	
	public Exception getRecoveryConfigErrorException()
	{
		return recoveryConfigErrorException;
	}
	
	public void mask(boolean initial) throws TEMInvalidTestException
	{
		if (!initial)
		{
			for (int i=1; i<getUIProperties().size(); i++)
				((VDIS)getUIProperty(VDI_STDPROP)).check((ITaskProperty)getUIProperty(i));
			
			for (int i=0; i<SECTIONS; i++)
				((VDIS)getUIProperty(VDI_STDPROP)).check(getProperties(i));
		}
		
		unmask();
		
		for (int i=1; i<getUIProperties().size(); i++)
			((VDIS)getUIProperty(VDI_STDPROP)).mask((ITaskProperty)getUIProperty(i), initial);
		
		for (int i=0; i<SECTIONS; i++)
			((VDIS)getUIProperty(VDI_STDPROP)).mask(getProperties(i), initial);
		
		setConnectionType(initial);
		
		setThickClient(initial);
		
		getUIProperty(LOGLEVEL_STDPROP).setName("Log Level");
		getUIProperty(LOG_FPU_STDPROP).setName("Log File Per User");
	}
	
	void unmaskProperty(IUIProperty uiProperty)
	{
		boolean described = false;
		
		if (uiProperty instanceof ITaskProperty)
		{
			TaskProperty taskProperty = ((ITaskProperty)uiProperty).getTaskProperty();
			
			TEMData taskData = taskProperty.getData();
			
			if (taskData == null || uiProperty.getAttributeName().equals(SCRIPT_INSTRUMENTED_STDPROP))
			{
				String id = "CONCEPT_com.scapatech.generic.ThinClient_gui_props_" + uiProperty.getAttributeName() + "_NAME";
				String tmp = TestEditorPlugin.getString(id);
				
				if (!tmp.equals(id))
				{
					uiProperty.setName(tmp);
					id = "CONCEPT_com.scapatech.generic.ThinClient_gui_props_" + uiProperty.getAttributeName() + "_INTRODUCTION";
					
					tmp = TestEditorPlugin.getString(id);
					
					if (!tmp.equals(id))
						uiProperty.setDescription(tmp);
					
					described = true;
				}
			}
			else if (taskData != null)
			{
				try
				{
					Application connector = taskData.getConnector();
					
					if (connector != null)
					{
						if (taskProperty instanceof AbsentCallTaskProperty)
						{
							// Describe the ThinClient GUI property from its corresponding api call argument in the application.xml (despite the fact that the api call doesn't actually exist in the Task)
							
							String [] describes = connector.getProcedureArgDescribes(((AbsentCallTaskProperty)taskProperty).getProcedureName(), ((AbsentCallTaskProperty)taskProperty).getArgIndex());
							
							if (describes.length > 0 && !describes[0].equals(""))
							{
								uiProperty.setName(describes[0]);
								
								if (describes.length > 1 && !describes[1].equals(""))
									uiProperty.setDescription(describes[1]);
								
								described = true;
							}
						}
						else if (taskProperty instanceof RCTaskProperty)
						{
							// Describe the ThinClient GUI property from its corresponding recovery-configuration property in the application.xml
							
							Category propCat = connector.getRootCategory().getCategory("thinclientRecConfProp_" + uiProperty.getAttributeName());
							
							if (propCat != null)
							{
								uiProperty.setName(TestEditorPlugin.getString("CONCEPT_com.scapatech.generic.ThinClient_gui_props_" + uiProperty.getAttributeName() + "_NAME"));
								uiProperty.setDescription(propCat.getDescription());
								
								described = true;
							}
						}
						else
						{
							if (taskData.getParent() != null && taskData.getParent() instanceof TEMApiCall)
							{
								TEMApiCall api = (TEMApiCall)taskData.getParent();
								int argIndex = api.getDatas().indexOf(taskData);
								
								if (argIndex >= 0)
								{
									// Describe the ThinClient GUI property from its corresponding api call argument in the application.xml
									
									String procedureName = api.getProcedure();
									
									// First; a naughty little hack for ThinClientStartupEx - to use the same arg names and descriptions as from ThinClientStartup (apart from the 2 extra-keytrokes args).
									if (procedureName.equals(STARTUPEX_CALL))
									{
										if (argIndex < 7 || argIndex > 8)
										{
											procedureName = STARTUP_CALL;
											
											if (argIndex > 8)
												argIndex -=2;
										}
									}
									
									String [] describes = connector.getProcedureArgDescribes(procedureName, argIndex);
									
									if (describes.length > 0 && !describes[0].equals(""))
									{
										uiProperty.setName(describes[0]);
										
										if (describes.length > 1 && !describes[1].equals(""))
											uiProperty.setDescription(describes[1]);
										
										described = true;
									}
								}
							}
						}
					}
				}
				catch (TEMInvalidTestException e)
				{
					e.printStackTrace();
				}
			}
		}

		if (!described)
		{
			uiProperty.setName(TestEditorPlugin.getString("CONCEPT_com.scapatech.generic.ThinClient_gui_props_" + uiProperty.getAttributeName() + "_NAME"));
			uiProperty.setDescription(TestEditorPlugin.getString("CONCEPT_com.scapatech.generic.ThinClient_gui_props_" + uiProperty.getAttributeName() + "_INTRODUCTION"));
		}
		
		uiProperty.setVisible(true);
	}
	
	void unmask()
	{
		for (int i=0; i<getUIProperties().size(); i++)
			unmaskProperty(getUIProperty(i));
		
		for (int i=0; i<SECTIONS; i++)
			for (int j=0; j<getProperties(i).size(); j++)
				unmaskProperty((IUIProperty)getProperties(i).get(j));
	}
	
	public UIElementAdapter getMasks()
	{
		TEMData sessionTypeArg = getData(getStartupCallName(), 1);
		return sessionTypeArg != null ? VDIS.getMasks(sessionTypeArg.getIn().getVariantValue()) : null;
	}
	
	/*
	 * 	<category id="thinclientRecoveryConfigProps" name="Recovery Configuration Properties" parent="thinclientClient">
	 *	</category>
	 */	
	void printProps(ArrayList <IUIProperty> prps)
	{
		StringBuffer buf = new StringBuffer();
		
		for (int i=0; i<prps.size(); i++)
		{
			IUIProperty p = prps.get(i);
			
			buf.append("\n\n<category id=\"thinclientRecConfProp_" + p.getAttributeName() + "\" name=\"" + p.getAttributeName() + "\" parent=\"thinclientRecoveryConfigProps\">");
			
			//buf.append(p.getAttributeName() + " '" + p.getName() + "' (" + p.getDescription() + ")\n");
			
			String providerDescriptionId = "CONCEPT_com.scapatech.generic.ThinClient_gui_props_" + p.getAttributeName() + "_DESCRIPTION";
			
			String helpObjectId = providerDescriptionId;
			String helpObject = TestEditorPlugin.getString(helpObjectId);
			
			int j=1;
			while(!helpObject.equals(helpObjectId))
			{
				buf.append("\n\t<describe>" + helpObject + "</describe>");

				//helpObjects.add(new HelpObject(HelpObject.STRING_TYPE, helpObject));
				
				helpObjectId = providerDescriptionId + "_" + j++;
				
				helpObject = TestEditorPlugin.getString(helpObjectId);
			}
			buf.append("\n</category>");
		}
		
		System.out.println(buf.toString());
	}
	
	public void setConnectionType(boolean initial)
	{
		// Update mask for 'Connect-To' argument
		VDIS vdis = (VDIS)getUIProperty(VDI_STDPROP);
		
		if (vdis.getValue() == vdis.getOptionIndex("ICA"))
		{
			boolean desktopSession = ((UIEnumerationProperty)getUIProperty(SCAPA_SERVER_TYPE_STDPROP)).getValue() == 0;
			
			vdis.getVDI("ICA").getMasks().getUIProperty(SCAPA_SERVER_STDPROP).setName(desktopSession ? "Citrix Server" : "Published Application");
			
			vdis.getVDI("ICA").maskUIProperty(getUIProperty(SCAPA_SERVER_STDPROP), initial);
		}
	}
	
	public void setThickClient(boolean initial)
	{
		// As of build 68, thickclient mode has been replaced, under the hood, by self-test-mode. So, we no longer enforce
		// persistent sessions for thickclient mode (even though the 'Session' is really just a local metagent process).
		/*
		VDIS vdis = (VDIS)getUIProperty(VDI_STDPROP);
		
		if (vdis.getValue() == vdis.getOptionIndex("none"))
			((UICheckProperty)getUIProperty(PERSISTENT_SESSION_STDPROP)).setValue(true);
		*/
	}
	
	public boolean getPersistentSession()
	{
		try
		{
			return calls.get(startSessionCall).getParent() == getTC().getExecute().getSections()[TEMExecute.INITIALISE];
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
		
		return false;
	}
	
	public void setPersistentSession(boolean persistent)
	{
		try
		{
			TEMApiCall mover;
			
			TEMExecuteSection sourceSection; 
			TEMExecuteSection targetSection;
			TEMExecuteSection currentSection;
			
			String [] movers = new String[]{startClientCall, LOGGING_CALL, WEBSERVER_CALL, WEBHOMEDIR_CALL, RECOVERY_CALL, PRECONNECT_CALL, MANUAL_CALL, startScriptCall, startSessionCall, SESSIONFINISH_CALL, CLEANUP_CALL};
			
			if (persistent != getPersistentSession())
			{
				removeUnhandledCalls();
				
				for (int i=0; i<movers.length; i++)
				{
					mover = calls.get(movers[i]);
					
					if (mover != null)
					{
						boolean isCleanupCall = mover.getProcedure().equals(CLEANUP_CALL);
						boolean isFinalizeCall = mover.getProcedure().equals(SESSIONFINISH_CALL);
						
						sourceSection = getTC().getExecute().getSections()[persistent ? TEMExecute.EXECUTE : ((isCleanupCall||isFinalizeCall) ? TEMExecute.FINALISE : TEMExecute.INITIALISE)]; 
						targetSection = getTC().getExecute().getSections()[persistent ? ((isCleanupCall||isFinalizeCall) ? TEMExecute.FINALISE : TEMExecute.INITIALISE) : TEMExecute.EXECUTE];

						currentSection = (TEMExecuteSection)mover.getParent();
						
						if (sourceSection == currentSection)
						{
							currentSection.removeChild(mover);
							
							if (persistent)
							{
								if (isFinalizeCall)
								{
									if (targetSection.getChildren().length > 0)
										targetSection.insertChild(mover, (TEMExecuteChild)targetSection.getChildren()[0]);
									else
										targetSection.addChild(mover);
								}
								else
								{
									if (isCleanupCall)
									{
										if (calls.get(SESSIONFINISH_CALL) != null)
										{
											targetSection.insertChildAfter(mover, calls.get(SESSIONFINISH_CALL));
										}
										else
										{
											if (targetSection.getChildren().length > 0)
												targetSection.insertChild(mover, (TEMExecuteChild)targetSection.getChildren()[0]);
											else
												targetSection.addChild(mover);
										}
									}
									else
										targetSection.addChild(mover);
								}

								/*
								if (isCleanupCall)
								{
									if (targetSection.getChildren().length > 0)
										targetSection.insertChild(mover, (ExecuteChild)targetSection.getChildren()[0]);
									else
										targetSection.addChild(mover);
								}
								else
									targetSection.addChild(mover);
								*/
							}
							else
							{
								if (isFinalizeCall)
								{
									targetSection.insertChildAfter(mover, calls.get(FINISH_CALL));
								}
								else
								{
									if (isCleanupCall)
									{
										if (calls.get(SESSIONFINISH_CALL) != null)
											targetSection.insertChildAfter(mover, calls.get(SESSIONFINISH_CALL));
										else
											targetSection.insertChildAfter(mover, calls.get(FINISH_CALL));
									}
									else
										targetSection.insertChild(mover, calls.get(START_CALL));
								}
							}
							
							mover.setParent(targetSection);
						}
					}
				}
				
				addUnhandledCalls();
			}
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
	}
	
	public boolean getIsScriptList()
	{
		boolean isScriptList = false;
		
		if (getScriptCallName().equals(SCRIPTLIST_CALL))
		{
			String script = ((DataTextProperty)getUIProperty(SCRIPT_EXECUTABLE_STDPROP)).getValue();
			
			if (script.length() > 0)
				isScriptList = script.split(SCRIPTLIST_DELIM).length > 1;
		}
		
		return isScriptList;
	}
	
	public boolean getLoopedScript()
	{
		try
		{
			return calls.get(START_CALL).getParent() == getTC().getExecute().getSections()[TEMExecute.INITIALISE];
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
		
		return false;
	}
	
	public void setLoopedScript(boolean looped)
	{
		if (looped)
		{
			setPersistentSession(true);
			((UICheckProperty)getUIProperty(SCRIPT_INSTRUMENTED_STDPROP)).setValue(true);
		}
		
		try
		{
			TEMApiCall mover;
			TEMExecuteSection sourceSection; 
			TEMExecuteSection targetSection;
			TEMExecuteSection currentSection;
			
			String [] movers = new String[]{START_CALL, FINISH_CALL};
			
			if (looped != getLoopedScript())
			{
				removeUnhandledCalls();
				
				for (int i=0; i<movers.length; i++)
				{
					mover = calls.get(movers[i]);
					
					if (mover != null)
					{
						sourceSection = getTC().getExecute().getSections()[looped ? TEMExecute.EXECUTE : (movers[i].equals(FINISH_CALL) ? TEMExecute.FINALISE : TEMExecute.INITIALISE)]; 
						targetSection = getTC().getExecute().getSections()[looped ? (movers[i].equals(FINISH_CALL) ? TEMExecute.FINALISE : TEMExecute.INITIALISE) : TEMExecute.EXECUTE];

						currentSection = (TEMExecuteSection)mover.getParent();
						
						if (sourceSection == currentSection)
						{
							currentSection.removeChild(mover);
							
							if (looped)
							{
								if (movers[i].equals(FINISH_CALL))
								{
									if (targetSection.getChildren().length > 0)
										targetSection.insertChild(mover, (TEMExecuteChild)targetSection.getChildren()[0]);
									else
										targetSection.addChild(mover);
								}
								else
									targetSection.addChild(mover);
							}
							else
							{
								if (movers[i].equals(FINISH_CALL))
									targetSection.insertChildAfter(mover, calls.get(LISTENER_CALL));
								else
									targetSection.insertChild(mover, calls.get(LISTENER_CALL));
							}
							
							mover.setParent(targetSection);
						}
					}
				}
				
				addUnhandledCalls();
			}
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
	}
	
	void moveUnhandledCalls(TEMApiCall mover)
	{
		ArrayList<TEMExecuteChild> preceders = unhandledPreceders.get(mover);
		if (preceders != null)
			for (int j=0; j<preceders.size(); j++)
			{
				TEMExecuteChild preceder = preceders.get(j);
				
				((TEMExecuteSection)preceder.getParent()).removeChild(preceder);
				
				((TEMExecuteSection)mover.getParent()).insertChild(preceder, mover);
				
				preceder.setParent(mover.getParent());
			}
		
		
		ArrayList<TEMExecuteChild> followers = unhandledFollowers.get(mover);
		if (followers != null)
			for (int j=followers.size() - 1; j>=0; j--)
			{
				TEMExecuteChild follower = followers.get(j);
				
				((TEMExecuteSection)follower.getParent()).removeChild(follower);
				
				((TEMExecuteSection)mover.getParent()).insertChildAfter(follower, mover);
				
				follower.setParent(mover.getParent());
			}
	}
	
	void removeUnhandledCalls()
	{
		Enumeration<TEMApiCall> e = calls.elements();
		while (e.hasMoreElements())
		{
			TEMApiCall mover = e.nextElement();
			
			ArrayList<TEMExecuteChild> preceders = unhandledPreceders.get(mover);
			if (preceders != null)
				for (int j=0; j<preceders.size(); j++)
				{
					TEMExecuteChild preceder = preceders.get(j);
					((TEMExecuteSection)preceder.getParent()).removeChild(preceder);
				}
			
			
			ArrayList<TEMExecuteChild> followers = unhandledFollowers.get(mover);
			if (followers != null)
				for (int j=followers.size() - 1; j>=0; j--)
				{
					TEMExecuteChild follower = followers.get(j);
					((TEMExecuteSection)follower.getParent()).removeChild(follower);
				}
		}
	}
	
	void addUnhandledCalls()
	{
		Enumeration<TEMApiCall> e = calls.elements();
		while (e.hasMoreElements())
		{
			TEMApiCall mover = e.nextElement();
			
			ArrayList<TEMExecuteChild> preceders = unhandledPreceders.get(mover);
			if (preceders != null)
				for (int j=0; j<preceders.size(); j++)
				{
					TEMExecuteChild preceder = preceders.get(j);
					
					((TEMExecuteSection)mover.getParent()).insertChild(preceder, mover);
					
					preceder.setParent(mover.getParent());
				}
			
			
			ArrayList<TEMExecuteChild> followers = unhandledFollowers.get(mover);
			if (followers != null)
				for (int j=followers.size() - 1; j>=0; j--)
				{
					TEMExecuteChild follower = followers.get(j);
					
					((TEMExecuteSection)mover.getParent()).insertChildAfter(follower, mover);
					
					follower.setParent(mover.getParent());
				}
		}
	}

	public boolean getUseExtraKeystrokes()
	{
		return getStartupCallName().equals(STARTUPEX_CALL);
	}
	
	public void setUseExtraKeystrokes(boolean uek)
	{
		try
		{
			if (uek != getUseExtraKeystrokes())
			{
				String newName = getStartupCallName().equals(STARTUP_CALL) ? STARTUPEX_CALL : STARTUP_CALL;
				
				TEMApiCall oldCall = calls.get(getStartupCallName());
				TEMExecuteSection parent = (TEMExecuteSection)oldCall.getParent();
				
				TEMApiCall newCall = new TEMApiCall(parent, newName);
				((TEMData)newCall.getDatas().get(0)).setParameter(getData(oldCall, 0).getParameter());
				
				calls.put(newName, newCall);
	
				ArrayList newArgs = newCall.getDatas();
				ArrayList oldArgs = oldCall.getDatas();
				
				int newIndex=1;
				int oldIndex=1;
				
				for (newIndex=1; newIndex<newArgs.size(); newIndex++)
				{
					if (newIndex < 7)
						oldIndex=newIndex;
					else
					{
						if (newIndex == 7)
						{
							if (newArgs.size() > oldArgs.size())
							{
								((TEMData)newArgs.get(newIndex)).getIn().setValue(extraKeystrokesCache);
								((TEMData)newArgs.get(newIndex++)).getIn().setParameter(extraKeystrokesParameterCache);
								
								((TEMData)newArgs.get(newIndex)).getIn().setValue(extraKeystrokesDelayCache);
								((TEMData)newArgs.get(newIndex++)).getIn().setParameter(extraKeystrokesDelayParameterCache);
							}
							else
							{
								extraKeystrokesCache = ((TEMData)oldArgs.get(++oldIndex)).getIn().getValue();
								extraKeystrokesParameterCache = ((TEMData)oldArgs.get(oldIndex)).getIn().getParameter();
								
								extraKeystrokesDelayCache = ((TEMData)oldArgs.get(++oldIndex)).getIn().getValue();
								extraKeystrokesDelayParameterCache = ((TEMData)oldArgs.get(oldIndex)).getIn().getParameter();
							}
						}

						oldIndex++;
					}
					
					((TEMData)newArgs.get(newIndex)).getIn().setValue(((TEMData)oldArgs.get(oldIndex)).getIn().getValue());
					((TEMData)newArgs.get(newIndex)).getIn().setParameter(((TEMData)oldArgs.get(oldIndex)).getIn().getParameter());
				}
				
				ArrayList<TEMExecuteChild> unhandled = unhandledPreceders.get(oldCall);
				
				if (unhandled != null)
				{
					unhandledPreceders.remove(oldCall);
					unhandledPreceders.put(newCall, unhandled);
				}
				
				unhandled = unhandledFollowers.get(oldCall);
				
				if (unhandled != null)
				{
					unhandledFollowers.remove(oldCall);
					unhandledFollowers.put(newCall, unhandled);
				}
				
				parent.insertChild(newCall, oldCall);
				parent.removeChild(oldCall);

				startClientCall = newCall.getProcedure();
				
				initialiseProperties();
			}
		}
		catch (TEMInvalidTestException e){e.printStackTrace();}
	}
	
	public String getStartupCallName()
	{
		return startClientCall;
	}
	
	public String getScriptCallName()
	{
		return startScriptCall;
	}
	
	public String getInitializeCallName()
	{
		return startSessionCall;
	}

	public ArrayList<IUIProperty> getVisibleProperties()
	{
		ArrayList<IUIProperty> visibleProps = new ArrayList<IUIProperty>();
		
		for (int i=0; i<getUIProperties().size(); i++)
			if (getUIProperty(i).getVisible())
				visibleProps.add(getUIProperty(i));
		
		for (int i=0; i<SECTIONS; i++)
			for (int j=0; j<getProperties(i).size(); j++)
				if ((getProperties(i).get(j)).getVisible())
					visibleProps.add(getProperties(i).get(j));
		
		return visibleProps;
	}
	public ArrayList<IUIProperty> getParameterisedProperties(TEMGroup group)
	{
		return getProperties(group, true);
	}
	
	public ArrayList<IUIProperty> getProperties(TEMGroup group, boolean parameterised)
	{
		ArrayList<IUIProperty> parameterisedProps = new ArrayList<IUIProperty>();
		
		ArrayList<IUIProperty> visibleProps = getVisibleProperties();
		
		for (int i=0; i<visibleProps.size(); i++)
		{
			TEMParameter p = ((ITaskProperty)visibleProps.get(i)).getTaskProperty().getParameter();
			
			boolean satisfied = false;
			
			if (p == null)
			{
				satisfied = !parameterised;
			}
			else
			{
				satisfied = parameterised && (group == null || p.getGroup() == group);
			}
			
			if (satisfied)
				parameterisedProps.add(visibleProps.get(i));
		}
		
		((VDIS)getUIProperty(VDI_STDPROP)).mask(parameterisedProps, true);
		
		return parameterisedProps;
	}
	
	public ArrayList<IUIProperty> getUngroupedProperties()
	{
		ArrayList<IUIProperty> unGroupedProps = new ArrayList<IUIProperty>();
		
		ArrayList<IUIProperty> visibleProps = getVisibleProperties();
		
		for (int i=0; i<visibleProps.size(); i++)
		{
			TEMParameter p = ((ITaskProperty)visibleProps.get(i)).getTaskProperty().getParameter();
			
			if (p != null && p.getGroup() == null)
				unGroupedProps.add(visibleProps.get(i));
		}
		
		((VDIS)getUIProperty(VDI_STDPROP)).mask(unGroupedProps, true);
		
		return unGroupedProps;
		
	}
	
	public ArrayList<TEMParameter> getParameters(TEMGroup group)
	{
		ArrayList<IUIProperty> parameterised = getParameterisedProperties(group);
		
		ArrayList<TEMParameter> parameters = new ArrayList<TEMParameter>();
		
		for (int i=0; i<parameterised.size(); i++)
			parameters.add(((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter());
		
		return parameters;
	}
	
	public ArrayList<IUIProperty> getFragmentedProperties()
	{
		ArrayList<IUIProperty> fragmentedProps = new ArrayList<IUIProperty>();
		
		ArrayList<IUIProperty> visibleProps = getVisibleProperties();
		
		for (int i=0; i<visibleProps.size(); i++)
			if (((ITaskProperty)visibleProps.get(i)).getTaskProperty().isFragmented())
				fragmentedProps.add(visibleProps.get(i));
		
		((VDIS)getUIProperty(VDI_STDPROP)).mask(fragmentedProps, true);
		
		return fragmentedProps;
	}
	
	public int getMaxVariantCount(TEMGroup group, boolean includeFragmented)
	{
		ArrayList<IUIProperty> parameterised = getParameterisedProperties(group);
		
		int max = 0;
		for (int i=0; i<parameterised.size(); i++)
			if (((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter().getVariants().size() > max)
				max = ((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter().getVariants().size();
		
		if (includeFragmented)
		{
			ArrayList<IUIProperty> fragmented = getFragmentedProperties();
			
			for (int i=0; i<fragmented.size(); i++)
			{
				ArrayList fragments = ((ITaskProperty)fragmented.get(i)).getTaskProperty().getData().getIn().getStringFragments();
				
				for (int j=0; j<fragments.size(); j++)
				{
					TEMParameter p = ((TEMStringFragment)fragments.get(j)).getParameter();
					
					if (p != null)
						if (p.getVariants().size() > max)
							max = p.getVariants().size();
				}
			}
		}
		
		return max;
	}
	
	public ArrayList<TEMGroup> getGroups()
	{
		ArrayList<TEMGroup> groups = new ArrayList<TEMGroup>();
		
		ArrayList<IUIProperty> parameterised = getParameterisedProperties(null);
		
		for (int i=0; i<parameterised.size(); i++)
		{
			TEMGroup g = ((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter().getGroup();
			
			if (g != null && !groups.contains(g))
				groups.add(g);
		}
		
		return groups;
	}
	
	public void addVariant(Object groupOrUIProperty)
	{
		ArrayList<IUIProperty> parameterised = new ArrayList<IUIProperty>();
		
		if (groupOrUIProperty instanceof TEMGroup)
		{
			squareParameters((TEMGroup)groupOrUIProperty, -1);
		
			parameterised = getParameterisedProperties((TEMGroup)groupOrUIProperty);
		}
		else
			parameterised.add((IUIProperty)groupOrUIProperty);
		
		for (int i=0; i<parameterised.size(); i++)
		{
			TEMParameter p = ((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter();
			
			if (p != null)
				p.addEmptyVariants(1);
		}
		
		markDirty();
	}
	
	public void insertVariant(Object groupOrUIProperty, int index)
	{
		ArrayList<IUIProperty> parameterised = new ArrayList<IUIProperty>();
		
		if (groupOrUIProperty instanceof TEMGroup)
		{
			squareParameters((TEMGroup)groupOrUIProperty, index);
		
			parameterised = getParameterisedProperties((TEMGroup)groupOrUIProperty);
		}
		else
			parameterised.add((IUIProperty)groupOrUIProperty);

		for (int i=0; i<parameterised.size(); i++)
		{
			TEMParameter p = ((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter();
			
			if (p != null)
				p.insertEmptyVariant(index);
		}
		
		markDirty();
	}

	public void removeVariant(Object groupOrUIProperty, int[] indices)
	{
		ArrayList<IUIProperty> parameterised = new ArrayList<IUIProperty>();
		
		if (groupOrUIProperty instanceof TEMGroup)
		{
			squareParameters((TEMGroup)groupOrUIProperty, -1);
		
			parameterised = getParameterisedProperties((TEMGroup)groupOrUIProperty);
		}
		else
			parameterised.add((IUIProperty)groupOrUIProperty);

		for (int i=0; i<parameterised.size(); i++)
		{
			ArrayList existing = ((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter().getVariants();
			ArrayList<TEMParameterChild> removees = new ArrayList<TEMParameterChild>();
			
			for (int j=0; j<indices.length; j++)
				if (indices[j] < existing.size())
					removees.add((TEMParameterChild)existing.get(indices[j]));
			
			existing.removeAll(removees);
			
			((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter().resetVariantIndices(1);
		}
		
		markDirty();
	}
	
	public void squareParameters(TEMGroup group, int max)
	{
		boolean dirty = false;
		
		if (max < 0)
			max = getMaxVariantCount(group, false);
		
		ArrayList<IUIProperty> parameterised = getParameterisedProperties(group);
		
		for (int i=0; i<parameterised.size(); i++)
		{
			TEMParameter p = ((ITaskProperty)parameterised.get(i)).getTaskProperty().getParameter();
			
			if (p != null && p.getVariants().size() < max)
			{
				p.addEmptyVariants(max - p.getVariants().size());
				
				dirty = true;
			}
		}
		
		if (dirty)
			markDirty();
	}
	
	static class PropName
	{
		public String name;
		public String desc;
		
		public PropName(String name, String desc)
		{
			this.name = name;
			this.desc = desc;
		}
	}
	
	public ArrayList<IUIProperty> getParameterisableProperties()
	{
		ArrayList<String> hiddenPropNames = new ArrayList<String>();
		
		hiddenPropNames.add(VDI_STDPROP);
		hiddenPropNames.add(PERSISTENT_SESSION_STDPROP);
		hiddenPropNames.add(PROTOCOL_STDPROP);
		hiddenPropNames.add(USE_EXTRA_KEYSTROKES_STDPROP);
		hiddenPropNames.add(SCRIPT_INSTRUMENTED_STDPROP);
		hiddenPropNames.add(SCRIPT_LOOPED_STDPROP);
		
		ArrayList<IUIProperty> parameterisableProps = new ArrayList<IUIProperty>();
		
		ArrayList<IUIProperty> nonParameterisedProps = getProperties(null, false);
		
		for (int i=0; i<nonParameterisedProps.size(); i++)
		{
			String propName = nonParameterisedProps.get(i).getAttributeName();
			
			if (!hiddenPropNames.contains(propName))
				parameterisableProps.add(nonParameterisedProps.get(i));
		}
		
		return parameterisableProps;
	}
	
	public int getSection(String propertyName)
	{
		int section = ADVANCED_SECTION;
		
		for (int i=0; i<SECTIONS; i++)
			for (int j=0; j<getProperties(i).size(); j++)
				if (getProperties(i).get(j).getAttributeName().equals(propertyName))
					return i;
		
		return section;		
	}
}
