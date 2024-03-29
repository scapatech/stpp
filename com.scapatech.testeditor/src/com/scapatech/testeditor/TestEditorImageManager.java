package com.scapatech.testeditor;

import java.io.File;
import java.io.IOException;

import org.eclipse.core.runtime.FileLocator;
import org.eclipse.core.runtime.Platform;
import org.eclipse.ui.plugin.AbstractUIPlugin;

import com.scapatech.ui.widgets.plugin.BaseImageManager;

public class TestEditorImageManager extends BaseImageManager
{
	public static final TestEditorImageManager INSTANCE = new TestEditorImageManager();
	
	public static final String FOLDER_CORE		= "core";
	public static final String FOLDER_DIAGRAMS	= "diagrams";
	
	public static final String IMG_SCAPA_TECHNOLOGIES_LOGO 	= "scapa_technologies_logo.gif";
	public static final String IMG_LOGO						= "logo_red.gif";
	
	public static final String IMG_LASSIE	= "lassie.gif";
	public static final String IMG_JP		= "jp.gif";
	
	public static final String IMG_WEB_32		= "web_32.png";
	public static final String IMG_VDI_32		= "vdi_32.png";
	public static final String IMG_API_32		= "api_32.png";
	public static final String IMG_JAVA_32		= "java_32.png";
	public static final String IMG_SCRIPT_32	= "script_32.png";
	public static final String IMG_SCRIPT		= "script.png";
	public static final String IMG_SCRIPT2		= "script2.png";
	
	public static final String IMG_MSRDP_32			= "msrdp_32.png";
	public static final String IMG_CITRIX_32		= "citrix_32.png";
	public static final String IMG_VMWARE_32		= "vmware_32.png";
	public static final String IMG_BMC_32			= "bmc_32.png";
	public static final String IMG_SCAPA_32			= "logo_red_32.png";
	
	public static final String IMG_SCAPA_RED	= "logo_red.gif";
	public static final String IMG_SCAPA_BLUE	= "logo_blue.gif";
	public static final String IMG_SCAPA_GREY	= "logo_grey.gif";

	public static final String IMG_SYSTEM		= "system.png";
	public static final String IMG_WIN_HOST		= "windows_host.png";
	public static final String IMG_WIN_INSTANCE	= "windows_instance.png";
	public static final String IMG_WIN_OBJECT	= "windows_object.png";
	
	public static final String IMG_FOLDER			= "folder.png";
	public static final String IMG_FOLDER_RUNNING	= "folder_running.png";
	public static final String IMG_FOLDER_WARNING	= "folder_warning.png";
	public static final String IMG_FOLDER_ERROR		= "folder_error.png";
	public static final String IMG_FOLDER_ADD		= "folder_add.png";
	
	public static final String IMG_FOLDER_GREEN				= "folder_green.png";
	public static final String IMG_FOLDER_GREEN_RUNNING		= "folder_green_running.png";
	public static final String IMG_FOLDER_GREY				= "folder_grey.png";
	public static final String IMG_FOLDER_GREY_RUNNING		= "folder_grey_running.png";
	public static final String IMG_FOLDER_BLUE				= "folder_blue.png";
	public static final String IMG_FOLDER_BLUE_RUNNING		= "folder_blue_running.png";
	
	public static final String IMG_IMPORT		= "import.gif";
	public static final String IMG_EXPORT		= "export.gif";
	public static final String IMG_RELOAD		= "reload.gif";
	public static final String IMG_REFRESH		= "refresh.png";
	public static final String IMG_LINK			= "link.gif";
	public static final String IMG_LOCK_OPEN	= "lock_open.png";
	public static final String IMG_LOCK_CLOSED	= "lock_closed.png";
	public static final String IMG_KEY			= "key.png";
	public static final String IMG_LOCK_OPEN_RT		= "lock_open_rt.png";
	public static final String IMG_LOCK_CLOSED_RT	= "lock_closed_rt.png";


	public static final String IMG_PWDFILE_OPEN		= "pwdfileunlocked.png";
	public static final String IMG_PWDFILE_CLOSED	= "pwdfilelocked.png";
	
	
	public static final String IMG_DATABASE			= "database.png";
	public static final String IMG_FILE				= "file.gif";
	public static final String IMG_XML				= "xml.gif";
	public static final String IMG_CUT				= "cut.gif";
	public static final String IMG_COPY				= "copy.gif";
	public static final String IMG_PASTE			= "paste.gif";
	public static final String IMG_DUPLICATE		= "duplicate.gif";
	public static final String IMG_REMOVE			= "remove.gif";
	public static final String IMG_REMOVE_OUTLINE	= "remove_outline.gif";
	public static final String IMG_ADD				= "plus.gif";
	public static final String IMG_UP				= "arrow_up.gif";
	public static final String IMG_DOWN				= "arrow_down.gif";
	public static final String IMG_INSERT			= "insert.gif";
	public static final String IMG_SEARCH			= "search.gif";
	public static final String IMG_EDIT				= "edit.gif";
	public static final String IMG_BROWSE			= "browse.gif";
	public static final String IMG_SQUARE			= "square.gif";
	public static final String IMG_REMOTE_BROWSE	= "remote_browse.gif";

	public static final String IMG_RADIO_ON		= "radio_on.gif";
	public static final String IMG_RADIO_OFF	= "radio_off.gif";
	public static final String IMG_CHECK_ON		= "check_on.gif";
	public static final String IMG_CHECK_OFF	= "check_off.gif";
	public static final String IMG_TICK			= "tick.gif";
	public static final String IMG_CROSS		= "cross.gif";
	public static final String IMG_LOCK			= "lock.gif";
	
	public static final String IMG_INVALID		= "invalid.gif";
	public static final String IMG_VALID		= "valid.gif";
	public static final String IMG_UNKNOWN		= "unknown.gif";
	public static final String IMG_INFO			= "info.png";

	public static final String IMG_GRAPH			= "graph.gif";
	public static final String IMG_TABLE			= "table.gif";
	public static final String IMG_FILTER			= "filter.png";
	public static final String IMG_ITERATION		= "iteration.png";
	public static final String IMG_ITERATION_FAIL	= "iteration_failed.png";
	public static final String IMG_AGENT			= "agent.gif";
	public static final String IMG_AGENT_ITERATION	= "agent_iteration.png";
	
	public static final String IMG_PROJECT					= "project.png";
	public static final String IMG_PROJECT_RUNNING			= "project_running.png";
	public static final String IMG_TESTS_FOLDER				= "tests_folder.png";
	public static final String IMG_WORKFLOWS_FOLDER			= "workflows_folder.png";
	public static final String IMG_SCENARIOS_FOLDER			= "scenarios_folder.png";
	public static final String IMG_RUNS_FOLDER				= "runs_folder.png";
	public static final String IMG_TEST						= "test.png";
	public static final String IMG_SNAPSHOT					= "snapshot.png";
	public static final String IMG_SNAPSHOT_RUNNING			= "snapshot_running.png";
	public static final String IMG_WORKFLOW					= "workflow.png";
	public static final String IMG_WORKFLOW_ADD				= "workflow_add.png";
	public static final String IMG_WORKFLOW_ERROR			= "workflow_error.png";
	public static final String IMG_WORKFLOW_WARNING			= "workflow_warning.png";
	public static final String IMG_SCENARIO					= "scenario.png";
	public static final String IMG_COMPONENT_PLACEHOLDER 	= "component_placeholder.png";
	public static final String IMG_LEGACY_SNAPSHOT			= "snapshot_legacy.png";
	public static final String IMG_RESULTSDB				= "resultsdb.png";
	public static final String IMG_RESULTSDB_RUNNING		= "resultsdb_running.png";
	
	public static final String IMG_COMPONENT			= "component.png";
	public static final String IMG_COMPONENT_WARNING	= "component_warning.png";
	public static final String IMG_COMPONENT_ERROR	= "component_error.png";
	public static final String IMG_MACRO				= "macro.gif";
	
	public static final String IMG_DECLARE		= "declarations.png";
	public static final String IMG_EXECUTE		= "procedures.png";
	public static final String IMG_INITIALISE	= "initialise.png";
	public static final String IMG_LOOP			= "main_loop.png";
	public static final String IMG_FINALISE		= "finalise.png";

	public static final String IMG_API				= "api.png";
	public static final String IMG_API_MAINLOOP		= "api_mainloop.png";
	public static final String IMG_API_INITIALISE	= "api_initialise.png";
	public static final String IMG_API_FINALISE		= "api_finalise.png";
	public static final String IMG_API_FAIL			= "api_fail.png";
	public static final String IMG_API_ADD			= "api_add.png";
	public static final String IMG_API_INSERT		= "api_insert.png";
	public static final String IMG_API_WARNING		= "api_warning.png";
	public static final String IMG_API_ERROR		= "api_error.png";
	
	public static final String IMG_TEXT				= "text.gif";
	public static final String IMG_CPP				= "cpp.png";
	public static final String IMG_CPP_WARNING		= "cpp_warning.png";
	public static final String IMG_CPP_ERROR		= "cpp_error.png";
	
	public static final String IMG_GROUP			= "group.png";
	public static final String IMG_ADD_GROUP		= "group_add.png";
	public static final String IMG_PARAMETER		= "parameter.png";
	public static final String IMG_ADD_PARAMETER	= "parameter_add.png";
	
	public static final String IMG_MARK			= "mark.gif";
	public static final String IMG_MARK_START	= "markStart.gif";
	public static final String IMG_MARK_FINISH	= "markFinish.gif";
	public static final String IMG_PRIORITY		= "priority.png";
	
	public static final String IMG_CONCURRENCY			= "concurrency.png";
	public static final String IMG_THROUGHPUT			= "throughput.png";
	public static final String IMG_START_CONCURRENCY	= "concurrency_starting.png";
	public static final String IMG_FINISH_CONCURRENCY	= "concurrency_finishing.png";
	public static final String IMG_START_THROUGHPUT		= "throughput_starting.png";
	public static final String IMG_FINISH_THROUGHPUT	= "throughput_finishing.png";
	public static final String IMG_INDICATORS			= "indicators.png";

	public static final String IMG_ADD_SEGMENT						= "segment_add.png";
	public static final String IMG_START_SEGMENT					= "segment_start.png";
	public static final String IMG_SEGMENT_TEST_CLOSED				= "segment_test_closed.png";
	public static final String IMG_SEGMENT_TEST_OPEN				= "segment_test_open.png";
	public static final String IMG_SEGMENT_COMPONENT_CLOSED			= "segment_component_closed.png";
	public static final String IMG_SEGMENT_COMPONENT_OPEN			= "segment_component_open.png";
	public static final String IMG_SEGMENT_TEST_CUSTOM_CLOSED		= "segment_test_custom_closed.png";
	public static final String IMG_SEGMENT_TEST_CUSTOM_OPEN			= "segment_test_custom_open.png";
	public static final String IMG_SEGMENT_COMPONENT_CUSTOM_CLOSED	= "segment_component_custom_closed.png";
	public static final String IMG_SEGMENT_COMPONENT_CUSTOM_OPEN	= "segment_component_custom_open.png";
	
	public static final String IMG_TIMER				= "timer.png";
	public static final String IMG_TIMER_ADD			= "timer_add.png";
	public static final String IMG_START_TIMER			= "timer_start.png";
	public static final String IMG_STOP_TIMER			= "timer_stop.png";
	public static final String IMG_START_TIMER_OFF		= "subsequence_start.png";
	public static final String IMG_STOP_TIMER_OFF		= "subsequence_stop.png";
	public static final String IMG_TIMERS_GENERATE		= "timers_generate.png";
	public static final String IMG_TIMER_DELETE			= "timer_delete.png";
	public static final String IMG_TIMER_COMPONENT		= "timer_component.png";
	public static final String IMG_TIMER_INITIALISE		= "timer_initialise.png";
	public static final String IMG_TIMER_FINALISE		= "timer_finalise.png";
	public static final String IMG_TIMER_MAINLOOP		= "timer_mainloop.png";
	public static final String IMG_TIMER_SET			= "timer_set.png";
	public static final String IMG_TIMER_SCRIPT			= "timer_script.png";
	public static final String IMG_TIMER_SETSCRIPT		= "timer_setscript.png";
	
	public static final String IMG_SUBSEQUENCE			= "subsequence.png";
	public static final String IMG_SUBSEQUENCE_ADD		= "subsequence_add.png";
	
	public static final String IMG_SLEEP					= "sleep.png";
	public static final String IMG_SLEEP_ADD				= "sleep_add.png";
	public static final String IMG_SLEEP_INSERT				= "sleep_insert.png";
	public static final String IMG_SLEEP_DELETE				= "sleep_delete.png";
	public static final String IMG_SLEEP_PARAMETERISED		= "sleep_parameterised.png";
	public static final String IMG_SLEEP_MERGE				= "sleep_merge.png";
	public static final String IMG_SLEEPS_RECREATE			= "sleeps_recreate.png";
	public static final String IMG_SLEEP_VARIANTS_GENERATE	= "sleep_variants_generate.png";
	
	public static final String IMG_SAMPLED				= "parameter_sampled.png";
	public static final String IMG_VARIANT				= "parameter_variant.png";
	public static final String IMG_ADD_VARIANT			= "parameter_variant_add.png";
	public static final String IMG_IMPORT_VARIANT		= "parameter_variant_import.png";
	public static final String IMG_EXPORT_VARIANT		= "parameter_variant_export.png";
	public static final String IMG_VARIANT_UNGROUPED	= "parameter_variant_ungrouped.png";
	
	public static final String IMG_IN						= "in.gif";
	public static final String IMG_IN_SAMPLED				= "in_sampled.gif";
	public static final String IMG_IN_PARAMETERISED			= "in_parameterised.gif";
	public static final String IMG_OUT						= "out.gif";
	public static final String IMG_OUT_SAMPLED				= "out_sampled.gif";	
	public static final String IMG_OUT_PARAMETERISED		= "out_parameterised.gif";
	public static final String IMG_INOUT					= "inout.gif";		
	public static final String IMG_INOUT_SAMPLED			= "inout_sampled.gif";
	public static final String IMG_INOUT_PARAMETERISED		= "inout_parameterised.gif";
	public static final String IMG_INOUT_IN_SAMPLED			= "inout_insampled.gif";
	public static final String IMG_INOUT_IN_PARAMETERISED	= "inout_inparameterised.gif";
	public static final String IMG_INOUT_OUT_SAMPLED		= "inout_outsampled.gif";
	public static final String IMG_INOUT_OUT_PARAMETERISED	= "inout_outparameterised.gif";
	public static final String IMG_INSTRING					= "instring.gif";
	public static final String IMG_INSTRING_SAMPLED			= "instring_sampled.gif";
	public static final String IMG_INSTRING_PARAMETERISED	= "instring_parameterised.gif";
	public static final String IMG_COMPLEX					= "instring_complex.gif";

	public static final String IMG_IN_EXTRA							= "in_extra.gif";
	public static final String IMG_IN_EXTRA_ADD						= "in_extra_add.png";
	public static final String IMG_IN_SAMPLED_EXTRA					= "in_sampled_extra.gif";
	public static final String IMG_IN_PARAMETERISED_EXTRA			= "in_parameterised_extra.gif";
	public static final String IMG_OUT_EXTRA						= "out_extra.gif";
	public static final String IMG_OUT_SAMPLED_EXTRA				= "out_sampled_extra.gif";
	public static final String IMG_OUT_PARAMETERISED_EXTRA			= "out_parameterised_extra.gif";
	public static final String IMG_INOUT_EXTRA						= "inout_extra.gif";		
	public static final String IMG_INOUT_SAMPLED_EXTRA				= "inout_sampled_extra.gif";
	public static final String IMG_INOUT_PARAMETERISED_EXTRA		= "inout_parameterised_extra.gif";
	public static final String IMG_INOUT_IN_SAMPLED_EXTRA			= "inout_insampled_extra.gif";
	public static final String IMG_INOUT_IN_PARAMETERISED_EXTRA		= "inout_inparameterised_extra.gif";
	public static final String IMG_INOUT_OUT_SAMPLED_EXTRA			= "inout_outsampled_extra.gif";
	public static final String IMG_INOUT_OUT_PARAMETERISED_EXTRA	= "inout_outparameterised_extra.gif";
	public static final String IMG_INSTRING_EXTRA					= "instring_extra.gif";
	public static final String IMG_INSTRING_SAMPLED_EXTRA			= "instring_sampled_extra.gif";
	public static final String IMG_INSTRING_PARAMETERISED_EXTRA		= "instring_parameterised_extra.gif";
	public static final String IMG_COMPLEX_EXTRA					= "instring_complex_extra.gif";
	
	public static final String IMG_DISTRIBUTION			= "hosts_distribution.gif";
	public static final String IMG_HOST					= "host.gif";
	public static final String IMG_HOST_RUNNING			= "host_running.png";
	public static final String IMG_HOST_INVALID			= "host_invalid.gif";
	public static final String IMG_HOSTS				= "hosts.gif";
	public static final String IMG_INSTANCEHOST			= "host_instance.gif";
	public static final String IMG_MACHINEHOST			= "host_machine.gif";
	
	public static final String IMG_CLUSTERS				= "clusters.gif";
	public static final String IMG_CLUSTER				= "cluster.gif";
	public static final String IMG_ALL_HOSTS_CLUSTER	= "cluster_allhosts.gif";
	public static final String IMG_CLUSTER_ALLOC_MNGR	= "cluster_alloc_mngr.gif";
	
	public static final String IMG_INVOKER_CONFIG			= "invoker_config.gif";
	public static final String IMG_EQUIVALENCE				= "equivalence.gif";
	public static final String IMG_TASKSPLIT				= "tasksplit.gif";
	public static final String IMG_RESTORE					= "restore.gif";
	
	public static final String IMG_PAUSE	= "pause.gif";
	public static final String IMG_STOP		= "stop.gif";
	
	public static final String IMG_RUN_COMPLETED	= "run_completed.png";
	public static final String IMG_RUN_RUNNING		= "run_running.png";
	public static final String IMG_RUN_INITIALISING	= "run_initialising.png";
	public static final String IMG_RUN_FINALISING	= "run_finalising.png";
	public static final String IMG_RUN_STOPPED		= "run_stopped.png";
	public static final String IMG_RUN_ABORTED		= "run_aborted.png";
	public static final String IMG_RUN_ASSEMBLING	= "run_assembling.png";
	public static final String IMG_RUN_CREATED		= "run_created.png";
	public static final String IMG_RUN_DEATH		= "run_death.png";
	public static final String IMG_RUN_FAILED		= "run_failed.png";
	public static final String IMG_RUN_DISCONNECTED	= "run_disconnected.png";
	
	public static final String IMG_RUN_COMPLETED_RUNNING	= "run_completed_running.png";
	public static final String IMG_RUN_RUNNING_RUNNING		= "run_running_running.png";
	public static final String IMG_RUN_INITIALISING_RUNNING	= "run_initialising_running.png";
	public static final String IMG_RUN_FINALISING_RUNNING	= "run_finalising_running.png";
	public static final String IMG_RUN_STOPPED_RUNNING		= "run_stopped_running.png";
	public static final String IMG_RUN_ABORTED_RUNNING		= "run_aborted_running.png";
	public static final String IMG_RUN_ASSEMBLING_RUNNING	= "run_assembling_running.png";
	public static final String IMG_RUN_CREATED_RUNNING		= "run_created_running.png";
	public static final String IMG_RUN_DEATH_RUNNING		= "run_death_running.png";
	public static final String IMG_RUN_FAILED_RUNNING		= "run_failed_running.png";
	public static final String IMG_RUN_DISCONNECTED_RUNNING	= "run_disconnected_running.png";

	public static final String IMG_STPPDB 		= "stppdb.gif";
	public static final String IMG_STPPDB_LIVE	= "stppdb_live.gif";
	
	/**
	 * @see org.eclipse.hyades.ui.util.ImageManager#addImages()
	 */
	protected void addImages()
	{
	    add(FOLDER_CORE, IMG_SCAPA_TECHNOLOGIES_LOGO);
		
		add(FOLDER_CORE, IMG_SCAPA_RED);
		add(FOLDER_CORE, IMG_SCAPA_BLUE);
		add(FOLDER_CORE, IMG_SCAPA_GREY);

		add(FOLDER_CORE, IMG_COMPONENT);
		add(FOLDER_CORE, IMG_COMPONENT_WARNING);
		add(FOLDER_CORE, IMG_COMPONENT_ERROR);
		
		add(FOLDER_CORE, IMG_DECLARE);
		add(FOLDER_CORE, IMG_EXECUTE);

		add(FOLDER_CORE, IMG_API);
		add(FOLDER_CORE, IMG_API_INITIALISE);
		add(FOLDER_CORE, IMG_API_MAINLOOP);
		add(FOLDER_CORE, IMG_API_FINALISE);
		add(FOLDER_CORE, IMG_FOLDER);
		add(FOLDER_CORE, IMG_FOLDER_RUNNING);
		add(FOLDER_CORE, IMG_FOLDER_WARNING);
		add(FOLDER_CORE, IMG_FOLDER_ERROR);
		add(FOLDER_CORE, IMG_FOLDER_ADD);
		add(FOLDER_CORE, IMG_FOLDER_GREEN);
		add(FOLDER_CORE, IMG_FOLDER_GREEN_RUNNING);
		add(FOLDER_CORE, IMG_FOLDER_GREY);
		add(FOLDER_CORE, IMG_FOLDER_GREY_RUNNING);
		add(FOLDER_CORE, IMG_FOLDER_BLUE);
		add(FOLDER_CORE, IMG_FOLDER_BLUE_RUNNING);
		add(FOLDER_CORE, IMG_DATABASE);
		add(FOLDER_CORE, IMG_RESULTSDB);
		add(FOLDER_CORE, IMG_RESULTSDB_RUNNING);
		add(FOLDER_CORE, IMG_API_FAIL);
		add(FOLDER_CORE, IMG_TEXT);
		add(FOLDER_CORE, IMG_CPP);
		add(FOLDER_CORE, IMG_CPP_WARNING);
		add(FOLDER_CORE, IMG_CPP_ERROR);
		add(FOLDER_CORE, IMG_API_ADD);
		add(FOLDER_CORE, IMG_API_INSERT);
		add(FOLDER_CORE, IMG_API_WARNING);
		add(FOLDER_CORE, IMG_API_ERROR);
		add(FOLDER_CORE, IMG_GROUP);
		add(FOLDER_CORE, IMG_ADD_GROUP);
		add(FOLDER_CORE, IMG_PARAMETER);
		add(FOLDER_CORE, IMG_ADD_PARAMETER);
		add(FOLDER_CORE, IMG_MARK);
		add(FOLDER_CORE, IMG_MARK_START);
		add(FOLDER_CORE, IMG_MARK_FINISH);
		add(FOLDER_CORE, IMG_PRIORITY);
		add(FOLDER_CORE, IMG_SYSTEM);
		add(FOLDER_CORE, IMG_WIN_HOST);
		add(FOLDER_CORE, IMG_WIN_OBJECT);
		add(FOLDER_CORE, IMG_WIN_INSTANCE);
		
		add(FOLDER_CORE, IMG_CONCURRENCY);
		add(FOLDER_CORE, IMG_THROUGHPUT);
		add(FOLDER_CORE, IMG_INDICATORS);

		add(FOLDER_CORE, IMG_START_CONCURRENCY);
		add(FOLDER_CORE, IMG_FINISH_CONCURRENCY);
		add(FOLDER_CORE, IMG_START_THROUGHPUT);
		add(FOLDER_CORE, IMG_FINISH_THROUGHPUT);
		
		add(FOLDER_CORE, IMG_SEGMENT_TEST_CLOSED);
		add(FOLDER_CORE, IMG_SEGMENT_TEST_OPEN);
		add(FOLDER_CORE, IMG_SEGMENT_COMPONENT_CLOSED);
		add(FOLDER_CORE, IMG_SEGMENT_COMPONENT_OPEN);
		
		add(FOLDER_CORE, IMG_SEGMENT_TEST_CUSTOM_CLOSED);
		add(FOLDER_CORE, IMG_SEGMENT_TEST_CUSTOM_OPEN);
		add(FOLDER_CORE, IMG_SEGMENT_COMPONENT_CUSTOM_CLOSED);
		add(FOLDER_CORE, IMG_SEGMENT_COMPONENT_CUSTOM_OPEN);
		add(FOLDER_CORE, IMG_ADD_SEGMENT);
		add(FOLDER_CORE, IMG_START_SEGMENT);

		add(FOLDER_CORE, IMG_TIMER);
		add(FOLDER_CORE, IMG_TIMER_ADD);
		add(FOLDER_CORE, IMG_START_TIMER);
		add(FOLDER_CORE, IMG_STOP_TIMER);
		add(FOLDER_CORE, IMG_START_TIMER_OFF);
		add(FOLDER_CORE, IMG_STOP_TIMER_OFF);
		add(FOLDER_CORE, IMG_TIMERS_GENERATE);
		add(FOLDER_CORE, IMG_TIMER_DELETE);
		add(FOLDER_CORE, IMG_TIMER_COMPONENT);
		add(FOLDER_CORE, IMG_TIMER_INITIALISE);
		add(FOLDER_CORE, IMG_TIMER_MAINLOOP);
		add(FOLDER_CORE, IMG_TIMER_FINALISE);
		add(FOLDER_CORE, IMG_TIMER_SCRIPT);
		add(FOLDER_CORE, IMG_TIMER_SET);
		add(FOLDER_CORE, IMG_TIMER_SETSCRIPT);
		
		add(FOLDER_CORE, IMG_SUBSEQUENCE);
		add(FOLDER_CORE, IMG_SUBSEQUENCE_ADD);
		
		add(FOLDER_CORE, IMG_SLEEP);
		add(FOLDER_CORE, IMG_SLEEP_ADD);
		add(FOLDER_CORE, IMG_SLEEP_INSERT);
		add(FOLDER_CORE, IMG_SLEEP_DELETE);
		add(FOLDER_CORE, IMG_SLEEP_PARAMETERISED);
		add(FOLDER_CORE, IMG_SLEEP_MERGE);
		add(FOLDER_CORE, IMG_SLEEPS_RECREATE);
		add(FOLDER_CORE, IMG_SLEEP_VARIANTS_GENERATE);
		
		add(FOLDER_CORE, IMG_SAMPLED);
		add(FOLDER_CORE, IMG_VARIANT);
		add(FOLDER_CORE, IMG_ADD_VARIANT);
		add(FOLDER_CORE, IMG_IMPORT_VARIANT);
		add(FOLDER_CORE, IMG_EXPORT_VARIANT);
		add(FOLDER_CORE, IMG_VARIANT_UNGROUPED);
	
		add(FOLDER_CORE, IMG_IN);
		add(FOLDER_CORE, IMG_IN_SAMPLED);
		add(FOLDER_CORE, IMG_IN_PARAMETERISED);
		add(FOLDER_CORE, IMG_OUT);
		add(FOLDER_CORE, IMG_OUT_SAMPLED);
		add(FOLDER_CORE, IMG_OUT_PARAMETERISED);
		add(FOLDER_CORE, IMG_INOUT);		
		add(FOLDER_CORE, IMG_INOUT_SAMPLED);
		add(FOLDER_CORE, IMG_INOUT_PARAMETERISED);
		add(FOLDER_CORE, IMG_INOUT_IN_SAMPLED);
		add(FOLDER_CORE, IMG_INOUT_IN_PARAMETERISED);
		add(FOLDER_CORE, IMG_INOUT_OUT_SAMPLED);
		add(FOLDER_CORE, IMG_INOUT_OUT_PARAMETERISED);
		add(FOLDER_CORE, IMG_INSTRING);
		add(FOLDER_CORE, IMG_INSTRING_SAMPLED);
		add(FOLDER_CORE, IMG_INSTRING_PARAMETERISED);
		add(FOLDER_CORE, IMG_COMPLEX);
		
		add(FOLDER_CORE, IMG_IN_EXTRA);
		add(FOLDER_CORE, IMG_IN_EXTRA_ADD);
		add(FOLDER_CORE, IMG_IN_SAMPLED_EXTRA);
		add(FOLDER_CORE, IMG_IN_PARAMETERISED_EXTRA);
		add(FOLDER_CORE, IMG_OUT_EXTRA);
		add(FOLDER_CORE, IMG_OUT_SAMPLED_EXTRA);
		add(FOLDER_CORE, IMG_OUT_PARAMETERISED_EXTRA);
		add(FOLDER_CORE, IMG_INOUT_EXTRA);		
		add(FOLDER_CORE, IMG_INOUT_SAMPLED_EXTRA);
		add(FOLDER_CORE, IMG_INOUT_PARAMETERISED_EXTRA);
		add(FOLDER_CORE, IMG_INOUT_IN_SAMPLED_EXTRA);
		add(FOLDER_CORE, IMG_INOUT_IN_PARAMETERISED_EXTRA);
		add(FOLDER_CORE, IMG_INOUT_OUT_SAMPLED_EXTRA);
		add(FOLDER_CORE, IMG_INOUT_OUT_PARAMETERISED_EXTRA);
		add(FOLDER_CORE, IMG_INSTRING_EXTRA);
		add(FOLDER_CORE, IMG_INSTRING_SAMPLED_EXTRA);
		add(FOLDER_CORE, IMG_INSTRING_PARAMETERISED_EXTRA);
		add(FOLDER_CORE, IMG_COMPLEX_EXTRA);
		
		add(FOLDER_CORE, IMG_IMPORT);
		add(FOLDER_CORE, IMG_EXPORT);
		add(FOLDER_CORE, IMG_RELOAD);
		add(FOLDER_CORE, IMG_REFRESH);
		add(FOLDER_CORE, IMG_LINK);
		add(FOLDER_CORE, IMG_LOCK_OPEN);
		add(FOLDER_CORE, IMG_LOCK_CLOSED);
		add(FOLDER_CORE, IMG_KEY);
		add(FOLDER_CORE, IMG_LOCK_OPEN_RT);
		add(FOLDER_CORE, IMG_LOCK_CLOSED_RT);
		
		add(FOLDER_CORE, IMG_PWDFILE_OPEN);
		add(FOLDER_CORE, IMG_PWDFILE_CLOSED);

		add(FOLDER_CORE, IMG_FILE);
		add(FOLDER_CORE, IMG_CUT);
		add(FOLDER_CORE, IMG_COPY);
		add(FOLDER_CORE, IMG_PASTE);
		add(FOLDER_CORE, IMG_DUPLICATE);
		add(FOLDER_CORE, IMG_REMOVE);
		add(FOLDER_CORE, IMG_REMOVE_OUTLINE);
		add(FOLDER_CORE, IMG_ADD);
		add(FOLDER_CORE, IMG_UP);
		add(FOLDER_CORE, IMG_DOWN);		
		add(FOLDER_CORE, IMG_INSERT);
		add(FOLDER_CORE, IMG_SEARCH);
		add(FOLDER_CORE, IMG_EDIT);
		add(FOLDER_CORE, IMG_BROWSE);
		add(FOLDER_CORE, IMG_SQUARE);
		add(FOLDER_CORE, IMG_REMOTE_BROWSE);

		add(FOLDER_CORE, IMG_INITIALISE);
		add(FOLDER_CORE, IMG_LOOP);
		add(FOLDER_CORE, IMG_FINALISE);

		add(FOLDER_CORE, IMG_DISTRIBUTION);
		add(FOLDER_CORE, IMG_HOST);
		add(FOLDER_CORE, IMG_HOST_RUNNING);
		add(FOLDER_CORE, IMG_HOST_INVALID);
		add(FOLDER_CORE, IMG_HOSTS);
		add(FOLDER_CORE, IMG_INSTANCEHOST);
		add(FOLDER_CORE, IMG_MACHINEHOST);
		add(FOLDER_CORE, IMG_CLUSTERS);
		add(FOLDER_CORE, IMG_CLUSTER);
		add(FOLDER_CORE, IMG_ALL_HOSTS_CLUSTER);		
		add(FOLDER_CORE, IMG_CLUSTER_ALLOC_MNGR);
		
		add(FOLDER_CORE, IMG_PAUSE);
		add(FOLDER_CORE, IMG_STOP);

		add(FOLDER_CORE, IMG_XML);
		add(FOLDER_CORE, IMG_LASSIE);
		
		add(FOLDER_CORE, IMG_EQUIVALENCE);
		add(FOLDER_CORE, IMG_TASKSPLIT);
		add(FOLDER_CORE, IMG_RESTORE);
		
		
		add(FOLDER_CORE, IMG_MACRO);
		add(FOLDER_CORE, IMG_TABLE);
		add(FOLDER_CORE, IMG_GRAPH);
		
	
		add(FOLDER_CORE, IMG_VALID);
		add(FOLDER_CORE, IMG_INVALID);
		add(FOLDER_CORE, IMG_UNKNOWN);
		add(FOLDER_CORE, IMG_INFO);
		
		
		add(FOLDER_CORE, IMG_LOGO);
		
		add(FOLDER_CORE, IMG_INVOKER_CONFIG);	

		
		
		add(FOLDER_CORE, IMG_JP);
		
		add(FOLDER_CORE, IMG_RADIO_ON);	
		add(FOLDER_CORE, IMG_RADIO_OFF);	

		add(FOLDER_CORE, IMG_CHECK_ON);	
		add(FOLDER_CORE, IMG_CHECK_OFF);	

		add(FOLDER_CORE, IMG_TICK);	
		add(FOLDER_CORE, IMG_CROSS);	

		add(FOLDER_CORE, IMG_LOCK);	
		
		add(FOLDER_CORE, IMG_LEGACY_SNAPSHOT);
		
		add(FOLDER_CORE, IMG_WEB_32);
		add(FOLDER_CORE, IMG_VDI_32);
		add(FOLDER_CORE, IMG_API_32);
		add(FOLDER_CORE, IMG_JAVA_32);
		add(FOLDER_CORE, IMG_SCRIPT_32);
		add(FOLDER_CORE, IMG_SCRIPT);
		add(FOLDER_CORE, IMG_SCRIPT2);
		
		add(FOLDER_CORE, IMG_MSRDP_32);
		add(FOLDER_CORE, IMG_CITRIX_32);
		add(FOLDER_CORE, IMG_VMWARE_32);
		add(FOLDER_CORE, IMG_BMC_32);
		add(FOLDER_CORE, IMG_SCAPA_32);
		
		add(FOLDER_CORE, IMG_PROJECT);
		add(FOLDER_CORE, IMG_PROJECT_RUNNING);
		add(FOLDER_CORE, IMG_TESTS_FOLDER);
		add(FOLDER_CORE, IMG_WORKFLOWS_FOLDER);
		add(FOLDER_CORE, IMG_SCENARIOS_FOLDER);
		add(FOLDER_CORE, IMG_RUNS_FOLDER);
		add(FOLDER_CORE, IMG_TEST);
		add(FOLDER_CORE, IMG_SNAPSHOT);
		add(FOLDER_CORE, IMG_SNAPSHOT_RUNNING);
		add(FOLDER_CORE, IMG_WORKFLOW);
		add(FOLDER_CORE, IMG_WORKFLOW_ADD);
		add(FOLDER_CORE, IMG_WORKFLOW_ERROR);
		add(FOLDER_CORE, IMG_WORKFLOW_WARNING);
		add(FOLDER_CORE, IMG_SCENARIO);
		add(FOLDER_CORE, IMG_LEGACY_SNAPSHOT);
		add(FOLDER_CORE, IMG_FILTER);
		add(FOLDER_CORE, IMG_ITERATION);
		add(FOLDER_CORE, IMG_ITERATION_FAIL);
		add(FOLDER_CORE, IMG_AGENT);
		add(FOLDER_CORE, IMG_AGENT_ITERATION);
		add(FOLDER_CORE, IMG_COMPONENT_PLACEHOLDER);
		
		add(FOLDER_CORE, IMG_RUN_COMPLETED);
		add(FOLDER_CORE, IMG_RUN_RUNNING);
		add(FOLDER_CORE, IMG_RUN_INITIALISING);
		add(FOLDER_CORE, IMG_RUN_FINALISING);
		add(FOLDER_CORE, IMG_RUN_STOPPED);
		add(FOLDER_CORE, IMG_RUN_ABORTED);
		add(FOLDER_CORE, IMG_RUN_ASSEMBLING);
		add(FOLDER_CORE, IMG_RUN_CREATED);
		add(FOLDER_CORE, IMG_RUN_DEATH);
		add(FOLDER_CORE, IMG_RUN_FAILED);
		add(FOLDER_CORE, IMG_RUN_DISCONNECTED);
		
		add(FOLDER_CORE, IMG_RUN_COMPLETED_RUNNING);
		add(FOLDER_CORE, IMG_RUN_RUNNING_RUNNING);
		add(FOLDER_CORE, IMG_RUN_INITIALISING_RUNNING);
		add(FOLDER_CORE, IMG_RUN_FINALISING_RUNNING);
		add(FOLDER_CORE, IMG_RUN_STOPPED_RUNNING);
		add(FOLDER_CORE, IMG_RUN_ABORTED_RUNNING);
		add(FOLDER_CORE, IMG_RUN_ASSEMBLING_RUNNING);
		add(FOLDER_CORE, IMG_RUN_CREATED_RUNNING);
		add(FOLDER_CORE, IMG_RUN_DEATH_RUNNING);
		add(FOLDER_CORE, IMG_RUN_FAILED_RUNNING);
		add(FOLDER_CORE, IMG_RUN_DISCONNECTED_RUNNING);

		add(FOLDER_CORE, IMG_STPPDB);
		add(FOLDER_CORE, IMG_STPPDB_LIVE);
	}
	
	void addApplicationImages()
	{
		try
		{
			String [] applications = new File(FileLocator.getBundleFile(Platform.getBundle(TestEditorPlugin.getPluginId())).getPath() + "\\applications").list();
			
			if (applications != null )
				for (int i = 0; i < applications.length; i++)
				{
					try
					{
						imageRegistry.put(applications[i], AbstractUIPlugin.imageDescriptorFromPlugin(pluginID, "applications/" + applications[i] + "/application.png"));
					}
					catch (Exception e)
					{
						imageRegistry.put(applications[i], AbstractUIPlugin.imageDescriptorFromPlugin(pluginID, basePrefix + FOLDER_CORE + "/" + IMG_COMPONENT));
					}
				}
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}
	
	public String getHelpProviderIconPath(String imageId)
	{
		return getHelpProviderIconPath(FOLDER_CORE, imageId);
	}
	
	public String getHelpProviderIconPath(String folderId, String imageId)
	{
		return "icons/full/" + folderId + "/" + imageId;
	}

}

