package com.scapatech.controller.testeditmodel.testcase;

import com.scapatech.controller.testeditmodel.TEMElement;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.search.TEMSearcher;
import com.scapatech.controller.testeditmodel.testcase.distribution.TEMDistribution;
import com.scapatech.controller.testeditmodel.testcase.distribution.hosts.TEMHosts;

public abstract class TEMTestCaseElement extends TEMElement
{
	public static final String DOM_TEST_NAME								= "test";
	public static final String DOM_MACRO_NAME								= "macro";
	public static final String DOM_STATE_NAME								= "state";
	public static final String DOM_CONFIGURATION_NAME						= "configuration";
	public static final String DOM_SEQUENCECONFIGURATION_NAME				= "sequence_configuration";
	public static final String DOM_ACTION_LAUNCH_CONFIG_NAME				= "launch_config";
	public static final String DOM_ACTION_RUN_TESTCASE_NAME					= "run_testcase";
	public static final String DOM_ACTION_CONTROLLABLE_LAUNCH_CONFIG_NAME	= "controllable_launch_config";
	public static final String DOM_ACTION_STOP_DATA_COLLECTOR_NAME			= "stop_controllable_launch_config";
	public static final String DOM_ACTION_SET_FREQUENCY_NAME				= "set_frequency_data_collector";
	public static final String DOM_ACTION_AGENT_TEMPLATE_NAME				= "agent_template_action";
	public static final String DOM_ACTION_AGENT_ALERT_NAME					= "agent_alert_action";
	public static final String DOM_ACTION_AGENT_VISUALISE_NAME				= "agent_visualise_action";
	public static final String DOM_ACTION_AGENT_INTERLEAVE_NAME				= "agent_interleave_action";
	public static final String DOM_ACTION_AGENT_INTERLEAVE_EXTRA_NAME		= "agent_interleave_extra";
	public static final String DOM_ACTION_TEMPLATE_FILE						= "template_file";
	public static final String DOM_ACTION_REMOVE_ALL_PROFILES_NAME			= "remove_all_profiles";
	public static final String DOM_ACTION_REMOVE_ALL_MARKERS_NAME			= "remove_all_markers";
	public static final String DOM_ACTION_CREATE_MARKER_NAME				= "create_marker";
	public static final String DOM_ACTION_SCAPA_REPORT_NAME					= "scapa_report";
	public static final String DOM_ACTION_FOGLIGHT_NAME						= "foglight";
	public static final String DOM_ACTION_DB_EXPORT_NAME					= "database_export";
	public static final String DOM_ACTION_BIRT_REPORT_NAME					= "birt_report";
	public static final String DOM_ACTION_DC_INIT_NAME						= "init_data_collector_action";
	public static final String DOM_ACTION_KILL_SCAPA_NAME					= "kill_scapa";
	public static final String DOM_ACTION_NAME								= "action";
	public static final String DOM_ACTIONS_NAME								= "actions";
	public static final String DOM_SEQUENCES_NAME							= "sequences";
	public static final String DOM_SEQUENCE_NAME							= "sequence";
	public static final String DOM_DISTRIBUTION_NAME						= "distribution";
	public static final String DOM_HOSTS_NAME								= "hosts";	
	public static final String DOM_HOST_NAME								= "host";
	public static final String DOM_CLUSTERS_NAME							= "clusters";
	public static final String DOM_CLUSTER_NAME								= "cluster";
	public static final String DOM_CLUSTER_ALLOCATION_MANAGER				= "cluster_allocation_manager";
	public static final String DOM_CLUSTER_ALLOCATION						= "cluster_allocation";
	public static final String DOM_HOSTNAME_NAME							= "hostname";
	public static final String DOM_ALERTS_NAME								= "alerts";
	public static final String DOM_ALERT_NAME								= "alert";
	public static final String DOM_ALERT_TRIGGER_ACTION_NAME				= "alert_trigger_action";
	public static final String DOM_ALERT_RESET_ACTION_NAME					= "alert_reset_action";
	public static final String DOM_ALERT_ACTION_PROPERTY_NAME				= "alert_action_property";
	
	// Control Variables
	public static final int DRIVING_MODE = 0;
	public static final int CONCURRENCY = 1;
	public static final int THROUGHPUT_SEC = 2;
	public static final int THROUGHPUT_MIN = 3;
	public static final int THROUGHPUT_HOUR = 4;
	public static final int WAIT_TIME = 5;
	public static final int AUTO_RAMP = 6;
	public static final int USER_RAMP = 7;
	public static final int AUTORESONATE = 8;
	public static final int LATENCY = 9;
	public static final int BANDWIDTH = 10;
	public static final int WAIT_MULTIPLIER = 11;
	
	// Presentation names (should be internationalised)
	public static final String DRIVING_MODE_DESC			= "Drive Mode";
	public static final String DRIVING_CONCURRENCY_DESC		= "Driving Concurrency";
	public static final String DRIVING_THROUGHPUT_SEC_DESC	= "Driving Throughput (users/sec)";
	public static final String DRIVING_THROUGHPUT_MIN_DESC	= "Driving Throughput (users/min)";
	public static final String DRIVING_THROUGHPUT_HOUR_DESC	= "Driving Throughput (users/hour)";
	public static final String WAIT_TIME_DESC				= "Wait Time";
	public static final String RAMP_AUTO_DESC				= "Concurrency Ramp Period (Automatic)";
	public static final String RAMP_USER_DESC				= "Concurrency Ramp Period (User-defined)";
	public static final String AUTORESONATE_DESC			= "Autoresonation";
	public static final String LATENCY_DESC					= "Latency (ms)";
	public static final String BANDWIDTH_DESC				= "Bandwidth Throttling (ms)";
	public static final String SCRIPT_WAIT_MULTIPLIER_DESC	= "Wait-Multiplier for Script";

	public static final String CONCURRENCY_MODE_DESC	= "Drive by Concurrency";
	public static final String THROUGHPUT_MODE_DESC		= "Drive by Throughput";
	
	public static final String AUTO_RAMPING_DESC	= "Auto Ramping";
	public static final String USER_RAMPING_DESC	= "User Ramping";
	
	
	
	public static final String [] types = new String[]{	"drivingMode",
														"concurrency",
														"throughput_sec",
														"throughput_min",
														"throughput_hour",
														"waitTime",
														"autoRamp",
														"userRamp",
														"autoresonate",
														"latency",
														"bandwidth",
														"wait_multiplier"};
	
	public static final String [] typeDescriptions = new String[]{	DRIVING_MODE_DESC,
																	DRIVING_CONCURRENCY_DESC,
																	DRIVING_THROUGHPUT_SEC_DESC,
																	DRIVING_THROUGHPUT_MIN_DESC,
																	DRIVING_THROUGHPUT_HOUR_DESC,
																	WAIT_TIME_DESC,
																	RAMP_AUTO_DESC,
																	RAMP_USER_DESC,
																	AUTORESONATE_DESC,
																	LATENCY_DESC,
																	BANDWIDTH_DESC,
																	SCRIPT_WAIT_MULTIPLIER_DESC};

	public static final double [] defaultValues = new double[]{0.0, 0.0, 0.0, 0.0, 0.0, 1000.0, 0.5, 1000.0, 0.0, 0.0, 0.0, 1.0};
	
	public static final int CONCURRENCY_MODE = 0;
	public static final int THROUGHPUT_MODE = 1;
	public static final String [] drivingMetrics = new String[]{"concurrency", "throughput"};																	
	public static final String [] drivingMetricDescriptions = new String[]{	CONCURRENCY_MODE_DESC, THROUGHPUT_MODE_DESC};
																  
	public static final int AUTO_RAMP_MODE = 0;
	public static final int USER_RAMP_MODE = 1;
	public static final String [] rampModes = new String[]{"auto", "user"};																	
	public static final String [] rampModeDescriptions = new String[]{	AUTO_RAMPING_DESC, USER_RAMPING_DESC};

	public TEMTestCaseElement()
	{
		super();
	}

	public TEMTestCaseElement(TEMElement parent)
	{
		super(parent);
	}

	public TEMTestCasesContainerTest getTest()
	{
		return ((TEMTestCaseElement)parent).getTest();
	}
	
	public TEMTestCase getMacro() throws TEMInvalidTestException
	{
		if (parent == null)
			throw new TEMInvalidTestException(getElementNotFoundMessage(TEMTestCase.class.getSimpleName()));
		
		return ((TEMTestCaseElement)parent).getMacro();
	}
	
	public TEMDistribution getDistribution() throws TEMInvalidTestException
	{
		if (parent == null)
			throw new TEMInvalidTestException(getElementNotFoundMessage(TEMDistribution.class.getSimpleName()));
		return ((TEMTestCaseElement)parent).getDistribution();
	}

	/*
	public Alerts getAlerts() throws InvalidTestSuiteException
	{
		if (parent == null)
			throw new InvalidTestSuiteException(getElementNotFoundMessage(Alerts.class.getSimpleName()));

		return ((MacroElement)parent).getAlerts();
	}
	*/

	public TEMHosts getHosts() throws TEMInvalidTestException
	{
		return getDistribution().getHosts();
	}
	
	public void search(TEMSearcher searcher)
	{
	}
}