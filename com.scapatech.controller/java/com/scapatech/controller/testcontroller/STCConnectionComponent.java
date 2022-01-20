package com.scapatech.controller.testcontroller;

import java.io.IOException;

import com.scapatech.controller.SCController;
import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.STPPDB;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testruntimemodel.EventCoordinator;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.controller.testruntimemodel.macros.Macro;
import com.scapatech.controller.testruntimemodel.timers.SSTimer;
import com.scapatech.engine.connector.EngineConnector;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.utils.document.DocumentHelper;
import com.scapatech.utils.document.DocumentHelperException;

public class STCConnectionComponent extends STCConnectionDomainHandler
{
	private static String indent = "  ";
	private static String indentindent = indent + indent;
	private static String indentindentindent = indent + indent + indent;
	
    private static final String CONCURRENCY = "Concurrency";
    private static final String ITERATIONS = "Iterations";
    private static final String RESPONSE_TIME = "Response-Time";
    private static final String RESPONSE_WAIT = "Response-Wait";
    private static final String RESPONSE_FAILS = "Response-Fails";
    
	public STCConnectionComponent(STCConnection connection)
	{
		super(connection);
	}
	
	public boolean processClientRequest(String methodDesc, short requestId) throws IOException, SCException
	{
		boolean handled = false;
		
		if ((handled = !(requestId < SCProtocol.CMP__SET_DRIVING_PERIOD || requestId > SCProtocol.CMP__AWAIT_MEASUREMENT)))
		{
			methodDesc += "::" + getClass().getSimpleName();
			
			switch (requestId)
			{
				case SCProtocol.CMP__SET_DRIVING_PERIOD:
					setDrivingMetricValue(methodDesc, Macro.CONTROL_PERIOD, "Driving-Period", SCController.receiveString(in()), in().readInt());
					SCController.writeSuccess(out());
					break;

				case SCProtocol.CMP__SET_DRIVING_CONCURRENCY:
					setDrivingMetricValue(methodDesc, Macro.CONTROL_CONCURRENCY, "Driving-Concurrency", SCController.receiveString(in()), in().readInt());
					SCController.writeSuccess(out());
					break;

				case SCProtocol.CMP__SET_SIMULATED_WAIT_TIME:
					setDrivingMetricValue(methodDesc, Macro.THINK, "Simulated-Wait-Time", SCController.receiveString(in()), in().readInt());
					SCController.writeSuccess(out());
					break;

				case SCProtocol.CMP__SET_CONCURRENCY_RAMP_PERIOD:
					setDrivingMetricValue(methodDesc, Macro.USER_RAMP, "User-Ramping-Period", SCController.receiveString(in()), in().readInt());
					SCController.writeSuccess(out());
					break;

				case SCProtocol.CMP__SET_CONCURRENCY_RAMP_MULTIPLIER:
				{
					String testComponentName = SCController.receiveString(in());
					float mult = SCController.receiveFloat(in());
					
					setDrivingMetricValue(methodDesc, Macro.AUTO_RAMP, "Auto-Ramping-Multiplier", testComponentName, (int)(mult * 1000));
					SCController.writeSuccess(out());
				}
				break;

				case SCProtocol.CMP__SET_SCRIPT_WAIT_MULTIPLIER:
					setDrivingMetricValue(methodDesc, Macro.WAIT_MULT, "Script-WaitTime-Multiplier", SCController.receiveString(in()), (int)(SCController.receiveFloat(in()) * 1000));
					SCController.writeSuccess(out());
					break;
					
				case SCProtocol.CMP__SET_DRIVE_BY_CONCURRENCY:
					setDrivingMetricValue(methodDesc, Macro.MODE, "Drive-Mode", SCController.receiveString(in()), in().readInt());
					SCController.writeSuccess(out());
					break;
				
				case SCProtocol.CMP__SET_AUTO_RAMP:
					setDrivingMetricValue(methodDesc, Macro.RAMP, "Ramp-Mode", SCController.receiveString(in()), in().readInt());
					SCController.writeSuccess(out());
					break;
					
				case SCProtocol.CMP__START_SEGMENT:
					startStopSegment(methodDesc, true, SCController.receiveString(in()), SCController.receiveString(in()));
					SCController.writeSuccess(out());
					break;
				
				case SCProtocol.CMP__FINISH_SEGMENT:
					startStopSegment(methodDesc, false, SCController.receiveString(in()), SCController.receiveString(in()));
					SCController.writeSuccess(out());
					break;

				case SCProtocol.CMP__GET_DRIVING_PERIOD:
					SCController.returnInt(out(), getDrivingMetricValue(methodDesc, Macro.CONTROL_PERIOD, "Driving-Period", SCController.receiveString(in())));
					break;

				case SCProtocol.CMP__GET_DRIVING_CONCURRENCY:
					SCController.returnInt(out(), getDrivingMetricValue(methodDesc, Macro.CONTROL_CONCURRENCY, "Driving-Concurrency", SCController.receiveString(in())));
					break;

				case SCProtocol.CMP__GET_SIMULATED_WAIT_TIME:
					SCController.returnInt(out(), getDrivingMetricValue(methodDesc, Macro.THINK, "Simulated-Wait-Time", SCController.receiveString(in())));
					break;

				case SCProtocol.CMP__GET_CONCURRENCY_RAMP_PERIOD:
					SCController.returnInt(out(), getDrivingMetricValue(methodDesc, Macro.USER_RAMP, "User-Ramping-Period", SCController.receiveString(in())));
					break;

				case SCProtocol.CMP__GET_CONCURRENCY_RAMP_MULTIPLIER:
					SCController.returnFloat(out(), (float)((double)getDrivingMetricValue(methodDesc, Macro.AUTO_RAMP, "Auto-Ramping-Multiplier", SCController.receiveString(in())) / 1000.0));
					break;

				case SCProtocol.CMP__GET_SCRIPT_WAIT_MULTIPLIER:
					SCController.returnFloat(out(), (float)((double)getDrivingMetricValue(methodDesc, Macro.WAIT_MULT, "Script-Wait-Multiplier", SCController.receiveString(in())) / 1000.0));
					break;
					
				case SCProtocol.CMP__GET_DRIVE_BY_CONCURRENCY:
					SCController.returnInt(out(), getDrivingMetricValue(methodDesc, Macro.MODE, "Drive-Mode", SCController.receiveString(in())));
					break;
					
				case SCProtocol.CMP__GET_AUTO_RAMP:
					SCController.returnInt(out(), getDrivingMetricValue(methodDesc, Macro.RAMP, "Ramp-Mode", SCController.receiveString(in())));
					break;

				case SCProtocol.CMP__GET_INITIALISE_SUCCESS_COUNT:
				case SCProtocol.CMP__GET_FINALISE_SUCCESS_COUNT:
					SCController.returnInt(out(), getFinitialiseSuccessCount(methodDesc, requestId == SCProtocol.CMP__GET_INITIALISE_SUCCESS_COUNT, SCController.receiveString(in())));
					break;
					
				case SCProtocol.CMP__GET_CONNECTOR:
				{
					String modalityName = SCController.receiveString(in());
					
					String connector = getModality(methodDesc, modalityName).getEnvironment();
					
					logger().log(methodDesc, "TestComponent:[" + modalityName + "], Connector:[" + connector + "]");
					
					SCController.returnString(out(), connector);
				}
				break;
				
				case SCProtocol.CMP__CONFIG_TASKEDIT_SET_VARIANTS:
				{
					String modalityName = SCController.receiveString(in());
					String parameterName = SCController.receiveString(in());
					String variantsList = SCController.receiveString(in());
					String separator = SCController.receiveString(in());
					
					eventCoordinator().isTestCreated();	    					

					String[] variants = ScapaJapi.string2StringArray(variantsList, separator);
					
					Modality modality = getModality(methodDesc, modalityName);
					
					try
					{
						TEMTestComponent component = TEMTestComponent.constructFromTask(modality.getBehaviour(), modalityName);
						
						TEMParameter parameter = component.getDeclare().getParameter(parameterName);
						
						if (parameter != null)
						{
							parameter.clearVariants();
							
							for (int i=0; i<variants.length; i++)
								parameter.addVariant(new TEMVariant(parameter, variants[i]));
							
							modality.setBehaviour(new DocumentHelper().convertDocumentToStringNoDTD(component.getDomElement().getOwnerDocument()));
							
							logger().log(methodDesc, "TestComponent configured (TaskEdit) - Variants updated - TestComponent:[" + modalityName + "], Parameter:[" + parameterName + "], Variants:[" + variantsList + "]");
						}
						else
							logger().warning(methodDesc, "TestComponent configuration (TaskEdit) failed - Variants update failed - Parameter not found - TestComponent:[" + modalityName + "], Parameter:[" + parameterName + "], Variants:[" + variantsList + "]");
						
						SCController.writeSuccess(out());
					}
					catch (DocumentHelperException e)
					{
						throw new SCException(SCProtocol.INTERNAL_ERR, "Behaviour is not valid XML", e);
					}
					catch (TEMInvalidTestException e)
					{
						throw new SCException(SCProtocol.INTERNAL_ERR, "Behaviour is not a valid Task", e);
					}
				}
				break;

				case SCProtocol.CMP__CONFIGURE_POPULATION_SIZE:
	    		case SCProtocol.CMP__CONFIGURE_POPULATION_EXTRA:
	    		case SCProtocol.CMP__CONFIGURE_SIMULATED_WAIT_TIME:
	    		case SCProtocol.CMP__CONFIGURE_USER_RAMP:
	    		case SCProtocol.CMP__CONFIGURE_AUTO_RAMP:
	    		case SCProtocol.CMP__CONFIGURE_TASK_SEQ_PICKER:
	    			setConfigurationMetricValue(methodDesc, requestId, SCController.receiveString(in()), in().readInt());
	    			SCController.writeSuccess(out());
	    			break;

	    		case SCProtocol.CMP__CONFIGURE_DRIVE_BY_CONCURRENCY:
	    		case SCProtocol.CMP__CONFIGURE_DRIVE_BY_THROUGHPUT:
	    			setConfigurationDriveMode(methodDesc, requestId == SCProtocol.CMP__CONFIGURE_DRIVE_BY_CONCURRENCY ? Modality.NUMBER_MODE : Modality.PERIOD_MODE, SCController.receiveString(in()));
					SCController.writeSuccess(out());
	    			break;
	    		
	    		case SCProtocol.CMP__CONFIG_GET_POPULATION_SIZE:
	    		case SCProtocol.CMP__CONFIG_GET_POPULATION_EXTRA:
	    		case SCProtocol.CMP__CONFIG_GET_SIMULATED_WAIT_TIME:
	    		case SCProtocol.CMP__CONFIG_GET_IS_AUTO_RAMP:
	    		case SCProtocol.CMP__CONFIG_GET_USER_RAMP_WAIT:
	    		case SCProtocol.CMP__CONFIG_GET_AUTO_RAMP_MULTIPLIER:
	    		case SCProtocol.CMP__CONFIG_GET_TASK_SEQ_PICKER:
	    			SCController.returnInt(out(), testComponentConfigurationQuery(methodDesc, requestId, SCController.receiveString(in())));
	    			break;
	    			
	    		case SCProtocol.CMP__GET_LATEST_CONCURRENCY:
	    			SCController.returnInt(out(), getLatestTimerMetric(methodDesc, SCController.receiveString(in()), SCController.receiveString(in()), CONCURRENCY));
	    			break;

	    		case SCProtocol.CMP__GET_LATEST_ITERATIONS:
	    			SCController.returnInt(out(), getLatestTimerMetric(methodDesc, SCController.receiveString(in()), SCController.receiveString(in()), ITERATIONS));
	    			break;

	    		case SCProtocol.CMP__GET_LATEST_RESPONSE_TIMESTAMP:
	    			SCController.returnLong(out(), getLatestTimerTimeStamp(methodDesc, SCController.receiveString(in()), SCController.receiveString(in())));
	    			break;

	    		case SCProtocol.CMP__GET_LATEST_RESPONSE_TIME:
	    			SCController.returnInt(out(), getLatestTimerMetric(methodDesc, SCController.receiveString(in()), SCController.receiveString(in()), RESPONSE_TIME));
	    			break;
	    			
	    		case SCProtocol.CMP__GET_LATEST_RESPONSE_WAIT:
	    			SCController.returnInt(out(), getLatestTimerMetric(methodDesc, SCController.receiveString(in()), SCController.receiveString(in()), RESPONSE_WAIT));
	    			break;
	    		
	    		case SCProtocol.CMP__GET_LATEST_RESPONSE_FAILS:
	    			SCController.returnInt(out(), getLatestTimerMetric(methodDesc, SCController.receiveString(in()), SCController.receiveString(in()), RESPONSE_FAILS));
	    			break;
	    			
	    		case SCProtocol.CMP__GET_MEASUREMENT:
	    			SCController.returnString(out(), "" + takeRuntimeMeasurement(methodDesc, SCController.receiveString(in()), SCController.receiveString(in()), SCController.receiveString(in()), SCController.receiveString(in()), SCController.receiveString(in()), in().readInt(), in().readInt()!=0));
	    			break;
	    			
	    		case SCProtocol.CMP__AWAIT_MEASUREMENT:
	    			awaitRuntimeMeasurement(methodDesc, SCController.receiveString(in()), SCController.receiveString(in()), SCController.receiveString(in()), SCController.receiveString(in()), SCController.receiveString(in()), in().readInt(), in().readInt()!=0, Float.valueOf(SCController.receiveString(in())), in().readInt()!=0, in().readInt());
	    			SCController.writeSuccess(out());
	    			break;
	    		
				default:
					handled = false;
			}
		}
		
		return handled;
	}
	
	private Modality getModality(String methodDesc, String name) throws SCException
	{
		Modality modality = null;

		if (name.length() > 0)
		{
			if ((modality = test().getModality(name)) == null)
				throw new SCException(SCProtocol.USEAGE_ERR, "TestComponent '" + name + "' not found!");
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Supplied TestComponent name is empty!");
		
		return modality;
	}
	
    public void setDrivingMetricValue(String methodDesc, int macroControlId, String metricName, String modalityName, int requestedValue) throws SCException
    {
    	eventCoordinator().canUpdateTest();
		
		if (macroControlId == Macro.MODE)
			requestedValue = requestedValue == 0 ? Modality.PERIOD_MODE : Modality.NUMBER_MODE;

		getModality(methodDesc, modalityName).macroControl(methodDesc, macroControlId, requestedValue);
    }
    
    public int getDrivingMetricValue(String methodDesc, int metricId, String metricName, String modalityName) throws SCException
    {
    	eventCoordinator().canUpdateTest();
		
		Modality modality = getModality(methodDesc, modalityName);
		
		int value = modality.getDrivingMetricValue(metricId);
		
		if (value >= 0)
		{
			if (metricId == Macro.MODE)
				value = value == Modality.PERIOD_MODE ? 0 : 1;

			logger().log(methodDesc, "TestComponent Runtime-Control-Metric Retrieved - TestComponent:[" + modalityName + "], " + metricName + ":[" + value + "]");
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Unrecognised metric identifier: " + metricId);
		
		return value;
    }
    
    public int getLatestTimerMetric(String methodDesc, String modalityName, String timerName, String metricCode) throws SCException
    {
    	eventCoordinator().canUpdateTest();
    	
    	int result = 0;
    	
    	Modality modality = getModality(methodDesc, modalityName);
    	
    	SSTimer timer = null;
    	
    	String units = "";
    	
    	if (timerName != null && !timerName.equals("") && !timerName.equals("Total"))
    		if ((timer = modality.getTimerManager().getTimer(timerName)) == null)
    			throw new SCException(SCProtocol.USEAGE_ERR, "No such Timer '" + timerName + "'");
    	
    	if (metricCode.equals(CONCURRENCY))
			result = timer == null ? modality.getActiveTasks() : timer.activeTasks;
		else if (metricCode.equals(ITERATIONS))
			result = (int)(timer == null ? modality.getRunCount() : timer.runCount);
		else
		{
			int lastResponseTime = timer == null ? modality.getLatestResponseTime() : timer.latestResponseTime;
			
			if (lastResponseTime >= 0)
			{
				if (metricCode.equals(RESPONSE_TIME))
				{
					result = lastResponseTime;
					units = "ms";
				}
				else if (metricCode.equals(RESPONSE_WAIT))
				{
					result = timer == null ? modality.getLatestWaitTime() : timer.latestWaitTime;
					units = "ms";
				}
				else if (metricCode.equals(RESPONSE_FAILS))
					result = timer == null ? modality.getLatestFailsCount() : timer.latestFailsCount;    		
				else
					throw new SCException(SCProtocol.USEAGE_ERR, "Unrecognised metric '" + metricCode + "'");
			}
			else
				throw new SCException(SCProtocol.DATA_ERR, "No latest-response data available - No test-users have yet completed an iteration" + timer == null ? "" : (" of Timer '" + timerName + "'"));
		}
    	
    	if (timer == null)
    		logger().log(methodDesc, "TestComponent:[" + modalityName + "] - Latest " + metricCode + ":[" + result + units + "]");
    	else
    		logger().log(methodDesc, "TestComponent:[" + modalityName + "], Timer:[" + timerName + "] - Latest " + metricCode + ":[" + result + units + "]");
    	
    	return result;
    }
    
    public long getLatestTimerTimeStamp(String methodDesc, String modalityName, String timerName) throws SCException
    {
    	eventCoordinator().canUpdateTest();
    	
    	long timeStamp = 0;
    	
    	Modality modality = getModality(methodDesc, modalityName);
    	
    	SSTimer timer = null;
    	
    	if (timerName != null && !timerName.equals("") && !timerName.equals("Total"))
    		if ((timer = modality.getTimerManager().getTimer(timerName)) == null)
    			throw new SCException(SCProtocol.USEAGE_ERR, "No such Timer '" + timerName + "'");
    	
    	int lastResponseTime = timer == null ? modality.getLatestResponseTime() : timer.latestResponseTime;
    	
    	if (lastResponseTime >= 0)
    		timeStamp = timer == null ? modality.getLatestResponseTimeStamp() : timer.latestTimeStamp;
		else
			throw new SCException(SCProtocol.DATA_ERR, "No latest-response data available - No test-users have yet completed an iteration" + timer == null ? "" : (" of Timer '" + timerName + "'"));

    	if (timer == null)
    		logger().log(methodDesc, "TestComponent:[" + modalityName + "] - Latest Response-TimeStamp:[" + timeStamp + "ms]");
    	else
    		logger().log(methodDesc, "TestComponent:[" + modalityName + "], Timer:[" + timerName + "] - Latest Response-TimeStamp:[" + timeStamp + "ms]");

    	return timeStamp;
    }

    public int getFinitialiseSuccessCount(String methodDesc, boolean initialisation, String modalityName) throws SCException
    {
    	eventCoordinator().isTestRunning();
    	
		Modality modality = getModality(methodDesc, modalityName);
		
		String metricName = (initialisation ? "Initialise" : "Finalise") + "-Success-Count";
		
		int value = test().isInExecuteStage() ? modality.getInitialiseSuccessCount() : modality.getFinitialiseSuccessCount();
		
		logger().log(methodDesc, "TestComponent " + metricName + " Retrieved - TestComponent:[" + modalityName + "], " + metricName + ":[" + value + "]");
		
		return value;
    }

    public void setConfigurationMetricValue(String methodDesc, int configurationVariable, String modalityName, int value) throws SCException
    {
		eventCoordinator().isTestCreated();	    					

		Modality modality = getModality(methodDesc, modalityName);
		
		String variableName = "<unset>";
			
		switch (configurationVariable)
		{
    		case SCProtocol.CMP__CONFIGURE_POPULATION_SIZE:
    			variableName = "Population-Size";
    			if (value > 0)
    				modality.setCount(value);
    			else
    				throw new SCException(SCProtocol.USEAGE_ERR, "Population size must be greater than zero - TestComponent '" + modalityName + "' population size remains unchanged at " + modality.getCount());
    			break;
    		
    		case SCProtocol.CMP__CONFIGURE_POPULATION_EXTRA:
    			variableName = "Population-Extra-Users";
    			modality.setCountExtra(value);
    			break;

    		case SCProtocol.CMP__CONFIGURE_SIMULATED_WAIT_TIME:
    			variableName = "Simulated-Wait-Time";
    			modality.setThinkTime(methodDesc, value);
    			break;

    		case SCProtocol.CMP__CONFIGURE_USER_RAMP:
    			variableName = "User-Ramping-Period";
    			modality.getRamper().setAutoRamp(methodDesc, false);
    			modality.getRamper().setUserRampPeriod(methodDesc, value);
    			break;

    		case SCProtocol.CMP__CONFIGURE_AUTO_RAMP:
    			variableName = "Auto-Ramping-Multiplier";
    			modality.getRamper().setAutoRamp(methodDesc, true);
    			modality.getRamper().setAutoRampMultiplier(methodDesc, value);
    			break;

    		case SCProtocol.CMP__CONFIGURE_TASK_SEQ_PICKER:
    			variableName = "Task-Sequential-Picker";
    			modality.setTaskSeqPicker(value);
    			break;

    		default:
    			throw new SCException(SCProtocol.USEAGE_ERR, "Unrecognised configuration variable ID:[" + configurationVariable + "]");
		}
		
		logger().log(methodDesc, "TestComponent configured - Configuration-Metric Updated - TestComponent:[" + modalityName + "], " + variableName + ":[" + value + "]");
    }
    
    public void setConfigurationDriveMode(String methodDesc, int drivingMode, String modalityName) throws SCException
    {
		eventCoordinator().isTestCreated();
		
		getModality(methodDesc, modalityName).setDriveMode(methodDesc, drivingMode);
    }
    
    public int testComponentConfigurationQuery(String methodDesc, int configurationVariable, String modalityName) throws SCException
    {
		int value = 0;
		
    	eventCoordinator().isTestCreated();	    					

    	Modality modality = getModality(methodDesc, modalityName);
			
		String variableName = "<unset>";

		switch (configurationVariable)
		{
    		case SCProtocol.CMP__CONFIG_GET_POPULATION_SIZE:
    			variableName = "Population-Size";
    			value = modality.getCount();
    			break;

    		case SCProtocol.CMP__CONFIG_GET_POPULATION_EXTRA:
    			variableName = "Population-Extra-Users";
    			value = modality.getCountExtra();
    			break;

    		case SCProtocol.CMP__CONFIG_GET_SIMULATED_WAIT_TIME:
    			variableName = "Simulated-Wait-Time";
    			value = modality.getThinkTime();
    			break;

    		case SCProtocol.CMP__CONFIG_GET_IS_AUTO_RAMP:
    			variableName = "Is-Auto-Ramping";
    			value = modality.getRamper().getAutoRamp() ? 1 : 0;
    			break;

    		case SCProtocol.CMP__CONFIG_GET_USER_RAMP_WAIT:
    			variableName = "User-Ramping-Period";
    			value = modality.getRamper().getUserRampPeriod();
    			break;

    		case SCProtocol.CMP__CONFIG_GET_AUTO_RAMP_MULTIPLIER:
    			variableName = "Auto-Ramping-Multiplier";
    			value = modality.getRamper().getAutoRampMultiplier();
    			break;

    		case SCProtocol.CMP__CONFIG_GET_TASK_SEQ_PICKER:
    			variableName = "Task-Sequential-Picker";
    			value = modality.getTaskSeqPicker();
    			break;

    		default:
    			throw new SCException(SCProtocol.USEAGE_ERR, "Unrecognised configuration variable ID:[" + configurationVariable + "]");
		}
		
		logger().log(methodDesc, "TestComponent Configuration-Metric Retrieved - TestComponent:[" + modalityName + "], " + variableName + ":[" + value + "]");
		
		return value;
    }
    
    public void startStopSegment(String methodDesc, boolean start, String modalityName, String segmentName) throws SCException
    {
		if (segmentName.length() > 0)
		{
			eventCoordinator().canUpdateTest();

			Modality modality = getModality(methodDesc, modalityName);
				
			if (modality != null)
			{
				STCTest test = test();
				
				String type = STPPDB.SEGMENT_TYPE_MANUAL;
				int priority = STPPDB.SEGMENT_PRIORITY_MANUAL;
				int runId = test.stppdbHarness.getRunId();
				int componentId = modality.getStppdbHarness().getStppdbComponentId();
				long timestamp = test.estimatedEngineTime();
				int runCount = (int)modality.getRunCount();
				int failCount = modality.getMainLoopFailsCount();
				
				if (start)
				{
					if (!test.isSegmentStarted(segmentName, type, componentId))
					{
						test.startSegment(methodDesc, segmentName, type, priority, 1, 1, runId, componentId, timestamp, runCount, failCount);
						
						engineConnector().injectUserMessage(logger(), EngineConnector.SEGMENT_START_CARRIER_MESSAGE, timestamp, EventCoordinator.constructSegmentCarrierString(segmentName, type, priority, componentId, runCount, failCount));
	
						logger().log(methodDesc, "TestComponent '" + modalityName + "' - Segment '" + segmentName + "' started");
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "A Segment named '" + segmentName + "' is already started for TestComponent '" + modalityName + "'");
				}
				else
				{
					if (test.isSegmentStarted(segmentName, type, componentId))
					{
						test.finishSegment(methodDesc, segmentName, type, priority, runId, componentId, timestamp, runCount, failCount);
						
						engineConnector().injectUserMessage(logger(), EngineConnector.SEGMENT_FINISH_CARRIER_MESSAGE, timestamp, EventCoordinator.constructSegmentCarrierString(segmentName, type, priority, componentId, runCount, failCount));

						logger().log(methodDesc, "TestComponent '" + modalityName + "' - Segment '" + segmentName + "' finished");
					}
					else
						throw new SCException(SCProtocol.USEAGE_ERR, "No Segment named '" + segmentName + "' is currently started for TestComponent '" + modalityName + "'");
				}
			}
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Segment name is empty");
    }
    
    public float takeRuntimeMeasurement_OLD(String methodDesc, String modalityName, String timerName, String metric, String aggregation, String windowType, int windowSize, boolean enforceWindow) throws SCException
    {
    	float measurement = 0;
    	
    	eventCoordinator().canUpdateTest();

    	if (metric.length() > 0)
		{
			Modality modality = getModality(methodDesc, modalityName);
			
			boolean noWindow = aggregation == null || aggregation.equals("") || windowSize == 0;
			boolean timeBased = windowType.equalsIgnoreCase("time");
			boolean eventBased = windowType.equalsIgnoreCase("event");
			
			if (timeBased || eventBased)
			{
				int timerId = 0;
				int maxFinishTime = 0;
				int minFinishTime = 0;
				int timingsCount = 0;
				
				STCTest test = test();
				
				StringBuffer sql = new StringBuffer();
	
				sql.append("SELECT\n");
				sql.append("\tTimerId");
				if (!noWindow)
				{
					if (timeBased)
					{
						sql.append(",\n");
						sql.append("\tMAX(FinishTime) AS MaxFinishTime,\n");
						sql.append("\tMIN(FinishTime) AS MinFinishTime\n");
					}
					else if (eventBased)
					{
						sql.append(",\n");
						sql.append("\tCOUNT(TimingId) AS TimingsCount\n");
					}
				}
				else
					sql.append("\n");
				sql.append("FROM\n");
				sql.append("\tTimings\n");
				sql.append("\tJOIN Timers USING (TimerId)\n");
				sql.append("\tJOIN Sections USING (SectionId)\n");
				sql.append("\tJOIN SectionTypesLookup USING (SectionTypeId)\n");
				sql.append("\tJOIN Components USING (ComponentId)\n");
				sql.append("\tJOIN Runs USING (RunId)\n");
				sql.append("WHERE\n");
				sql.append("\tRuns.RunId=" + test.stppdbHarness.getRunId() + "\n");
				sql.append("\tAND\n");
				sql.append("\tComponents.ComponentId=" + modality.getStppdbHarness().getStppdbComponentId() + "\n");
				sql.append("\tAND\n");
				sql.append("\tTimers.Name='" + (timerName.equals("") ? "Total" : timerName) + "'\n");
				sql.append("\tAND\n");
				sql.append("\tSectionTypesLookup.Name='Main Loop'");
				
				int queryId = test.stppdbHarness.createQuery(methodDesc, sql.toString());
				
				if (queryId > 0)
				{
					if (test.stppdbHarness.getQueryRowCount(methodDesc, queryId) > 0)
					{
						if((timerId = test.stppdbHarness.getQueryCellAsIntWithDefault(methodDesc, queryId, 0, 0, 0)) > 0)
						{
							if (noWindow)
								logger().debug(methodDesc,  "TimerId:[" + timerId + "]");
							else
							{
								if (timeBased)
								{
									maxFinishTime = test.stppdbHarness.getQueryCellAsInt(methodDesc, queryId, 0, 1);
									minFinishTime = test.stppdbHarness.getQueryCellAsInt(methodDesc, queryId, 0, 2);
									
									logger().debug(methodDesc,  "TimerId:[" + timerId + "], MaxFinishTime:[" + maxFinishTime + "], MinFinishTime:[" + minFinishTime + "]");
								}
								else if (eventBased)
								{
									timingsCount = test.stppdbHarness.getQueryCellAsInt(methodDesc, queryId, 0, 1);
									
									logger().debug(methodDesc,  "TimerId:[" + timerId + "], TimingsCount:[" + timingsCount + "]");
								}
							}
						}
					}
					test.stppdbHarness.destroyQuery(methodDesc, queryId);
					
					if (timerId > 0)
					{
						if (!noWindow && enforceWindow)
						{
							if (timeBased && maxFinishTime - minFinishTime < windowSize)
							{
								if (maxFinishTime == minFinishTime)
									throw new SCException(SCProtocol.DATA_ERR, "Insufficient timings data available - Specified time-based, aggregation window size is " + windowSize + "ms, but only 1 timing has been recorded so far.");
								else
									throw new SCException(SCProtocol.DATA_ERR, "Insufficient timings data available - Specified time-based, aggregation window size is " + windowSize + "ms, but difference between latest and earliest recorded timings is only " + (maxFinishTime - minFinishTime) + "ms");
							}
							else if (eventBased && timingsCount < windowSize)
								throw new SCException(SCProtocol.DATA_ERR, "Insufficient timings data available - Specified event-based, aggregation window size is " + windowSize + " timing" + (windowSize>1?"s":"") + ", but only " + timingsCount + " timing" + (timingsCount>1?"s have":" has") + " been recorded so far");
						}
						
						sql = new StringBuffer();
						
						sql.append("SELECT\n");
						sql.append(StppdbMetrics.getMetricSelectionClause(metric, aggregation, 1) + "\n");
						sql.append("FROM\n");
						sql.append("\tTimings\n");
						sql.append("WHERE\n");
						sql.append("\tTimerId=" + timerId);
						if (!noWindow)
						{
							if (timeBased)
							{
								sql.append("\n\tAND\n");
								if (aggregation == null || aggregation.equals(""))
									sql.append("\tFinishTime=" + maxFinishTime);
								else
									sql.append("\tFinishTime>=" + (maxFinishTime - windowSize));
							}
							else if (eventBased)
							{
								sql.append("\nORDER BY\n");
								sql.append("\tFinishTime DESC,\n");
								sql.append("\tTimingId DESC\n");
								sql.append("LIMIT " + windowSize);
							}
						}
						
						queryId = test.stppdbHarness.createQuery(methodDesc, sql.toString());
						measurement = test.stppdbHarness.getQueryCellAsFloat(methodDesc, queryId, 0, 0);
						test.stppdbHarness.destroyQuery(methodDesc, queryId);
						
						logger().log(methodDesc,  "Metric:[" + metric + "], Aggregation:[" + aggregation + "], Window:[" + windowSize + (timeBased?"ms":" events") + "] - " + "Result:[" + measurement + "]");
					}
					else
						throw new SCException(SCProtocol.DATA_ERR, "No timings data available");
				}
				else throw new SCException(SCProtocol.INTERNAL_ERR, "QueryId is " + queryId + " ???");
			}
			else
				throw new SCException(SCProtocol.USEAGE_ERR, "Unrecognised Window-Type:['" + windowType + "'] - Valid values are 'time' or 'event'");
		}
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Metric Identifier is empty");
		
		return measurement;
    }
    
    public float takeRuntimeMeasurement(String methodDesc, String modalityName, String timerName, String metric, String aggregation, String windowType, int windowSize, boolean enforceWindow) throws SCException
    {
    	float measurement = 0;
    	
    	eventCoordinator().canUpdateTest();

    	if (metric.length() > 0)
		{
    		if (windowSize >= 0)
    		{
	    		if ((aggregation == null || aggregation.equals("")) && (metric.equalsIgnoreCase("agents") || metric.equalsIgnoreCase("iterations") || metric.equalsIgnoreCase("iterations_failed")))
	    			aggregation = "cnt";
	    		
	    		// Initialise some useful things
	    		boolean noAggregation = aggregation == null || aggregation.equals("");
				boolean noWindow = !(windowSize > 0);
				boolean timeWindow = windowType.equalsIgnoreCase("time");
				boolean eventWindow = windowType.equalsIgnoreCase("event");
				
				int windowSizeValidator = Integer.MIN_VALUE;	// Default value of min int will mean that retrieving the windowSizeValidator value has not succeeded for some reason
	
				STCTest test = test();
				
				int runId = test.stppdbHarness.getRunId();
				int componentId = getModality(methodDesc, modalityName).getStppdbHarness().getStppdbComponentId();
				
				String sql = null;
				
				// Create the measurement query
				if (noAggregation)
					sql = getNoAggregationMeasurementSQL(runId, componentId, timerName, metric);
				else if (noWindow)
					sql = getNoWindowMeasurementSQL(runId, componentId, timerName, metric, aggregation);
				else if (timeWindow)
					sql = getTimeWindowMeasurementSQL(runId, componentId, timerName, metric, aggregation, windowSize, enforceWindow);
				else if (eventWindow)
					sql = getEventWindowMeasurementSQL(runId, componentId, timerName, metric, aggregation, windowSize, enforceWindow);
				else
					throw new SCException(SCProtocol.USEAGE_ERR, "Unrecognised Window-Type:['" + windowType + "'] - Valid values are 'time' or 'event'");
				
				// Run the query
				int queryId = test.stppdbHarness.createQuery(methodDesc, sql); 
				
				if (queryId > 0)
				{
					boolean cellIsNull = false;
					
					// Get the query results
					if (test.stppdbHarness.getQueryRowCount(methodDesc, queryId) > 0)
					{
						measurement = test.stppdbHarness.getQueryCellAsFloatWithDefault(methodDesc, queryId, 0, 0, Float.MIN_VALUE);
						
						if (!(cellIsNull = measurement == Float.MIN_VALUE))	// Check cell content is not null
							if (!noWindow && enforceWindow && test.stppdbHarness.getQueryColumnCount(methodDesc, queryId) > 1)
								windowSizeValidator = test.stppdbHarness.getQueryCellAsIntWithDefault(methodDesc, queryId, 0, 1, windowSizeValidator);
					}
					
					// Destroy the query
					test.stppdbHarness.destroyQuery(methodDesc, queryId);
					
					if (cellIsNull || (measurement == (float)0 && !noAggregation && aggregation.equalsIgnoreCase("cnt")))
					{
						// Probably means that the named Timer doesn't exist - For efficiency, we do the check only after the main query suggests that the timer might not exist
						
				    	StringBuffer timerCheckSql = new StringBuffer();
				    	timerCheckSql.append("SELECT\n");
				    	timerCheckSql.append(indent + "COUNT(TimerId)\n");
				    	timerCheckSql.append(getTimerIdLocationSQL(runId, componentId, timerName, ""));
				    	
				    	int tmpId = test.stppdbHarness.createQuery(methodDesc, timerCheckSql.toString());
				    	
				    	int timerCount = test.stppdbHarness.getQueryCellAsIntWithDefault(methodDesc, tmpId, 0, 0, Integer.MIN_VALUE);
				    	
				    	test.stppdbHarness.destroyQuery(methodDesc, tmpId);
				    	
				    	if (timerCount == 0)
				    		throw new SCException(SCProtocol.DATA_ERR, "No such Timer '" + timerName + "'.");
				    	else if (cellIsNull || timerCount == Integer.MIN_VALUE)
				    		throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected Error - Anomalous Timer '" + timerName + "' ???");
					}
				}
				else
					throw new SCException(SCProtocol.INTERNAL_ERR, "Unexpected Error - Failed to create/run query - Returned queryId (" + queryId + ") is invalid.");
				
				// Validate the results
				if (!noWindow && enforceWindow && windowSizeValidator < windowSize)
				{
					if (eventWindow)
					{
						if (windowSizeValidator == Integer.MIN_VALUE)
							throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to validate against specified event-based, aggregation window (size " + windowSize + ") - Failed to retrieve count of available events.");
						else
							throw new SCException(SCProtocol.DATA_ERR, "Insufficient timings data available - Specified event-based, aggregation window size is " + windowSize + " timing" + (windowSize>1?"s":"") + ", but only " + windowSizeValidator + " timing" + (windowSizeValidator>1?"s have":" has") + " been recorded so far");
					}
					else
					{
						if (windowSizeValidator == Integer.MIN_VALUE)
							throw new SCException(SCProtocol.INTERNAL_ERR, "Failed to validate against specified time-based, aggregation window (size " + windowSize + "ms) - Failed to retrieve time-span of available data.");
						else if (windowSizeValidator == 0)
							throw new SCException(SCProtocol.DATA_ERR, "Insufficient timings data available - Specified time-based, aggregation window size is " + windowSize + "ms, but only 1 timing has been recorded so far.");
						else
							throw new SCException(SCProtocol.DATA_ERR, "Insufficient timings data available - Specified time-based, aggregation window size is " + windowSize + "ms, but only " + windowSizeValidator + "ms of timings data has been recorded so far.");
					}
				}
    		}
    		else
    			throw new SCException(SCProtocol.USEAGE_ERR, "Aggregation window size " + windowSize + " is invalid - negative value not allowed.");
		}	
		else
			throw new SCException(SCProtocol.USEAGE_ERR, "Metric Identifier is empty");
		
		return measurement;
    }
    
    private String getNoAggregationMeasurementSQL(int runId, int componentId, String timerName, String metric) throws SCException
    {
    	return getTimeWindowMeasurementSQL(runId, componentId, timerName, metric, "", 0, false);
    }
    
    private String getNoWindowMeasurementSQL(int runId, int componentId, String timerName, String metric, String aggregation) throws SCException
    {
    	StringBuffer sql = new StringBuffer();
    	
		sql.append("SELECT\n");
		sql.append(indent + StppdbMetrics.getMetricSelectionClause(metric, aggregation, 1) + "\n");
		sql.append("FROM\n");
		sql.append(indent + "Timings\n");
		sql.append("WHERE\n");
		sql.append(getTimerIdSQL(runId, componentId, timerName, indent));
		
		return sql.toString();
    }
    
    public String getTimeWindowMeasurementSQL(int runId, int componentId, String timerName, String metric, String aggregation, int windowSize, boolean enforceWindow) throws SCException
    {
    	StringBuffer sql = new StringBuffer();

    	sql.append("SELECT\n");
		sql.append(indent + StppdbMetrics.getMetricSelectionClause(metric, aggregation, 1));
		sql.append(enforceWindow ? ",\n" + indent + "Latest - Earliest AS range\n" : "\n");
		sql.append("FROM\n");
		sql.append(indent + "(\n");
		sql.append(indentindent + "SELECT\n");
		sql.append(indentindentindent + "TimerId,\n");
		if (enforceWindow)
			sql.append(indentindentindent + "MIN(FinishTime) AS Earliest,\n");
		sql.append(indentindentindent + "MAX(FinishTime) AS Latest\n");
		sql.append(indentindent + "FROM\n");
		sql.append(indentindentindent + "Timings\n");
		sql.append(indentindent + "WHERE\n");
		sql.append(getTimerIdSQL(runId, componentId, timerName, indentindentindent));
		sql.append(indent + ")\n");
		sql.append(indent + "JOIN Timings USING (TimerId)\n");
		sql.append("WHERE\n");
		sql.append(indent + "Timings.FinishTime " + (windowSize > 0 ? "> Latest - " + windowSize : "= Latest") + "\n");
		if (!(windowSize > 0))
		{
			sql.append("ORDER BY\n");
			sql.append(indent + "Timings.StartTime DESC\n");
			sql.append("LIMIT 1\n");
		}
		
		return sql.toString();
    }
    
    private String getEventWindowMeasurementSQL(int runId, int componentId, String timerName, String metric, String aggregation, int windowSize, boolean enforceWindow) throws SCException
    {
    	StringBuffer sql = new StringBuffer();
    	
		sql.append("SELECT\n");
		sql.append(indent + StppdbMetrics.getMetricSelectionClause(metric, aggregation, 1));
		sql.append(enforceWindow ? ",\n" + indent + "COUNT(TimingId)\n" : "\n");
		sql.append("FROM\n");
		sql.append(indent + "(\n");
		sql.append(indentindent + "SELECT\n");
		if (enforceWindow) 
			sql.append(indentindentindent + "TimingId,\n");
		String [] fields = StppdbMetrics.getMetricFields(metric);
		for (int i=0; i<fields.length; i++)
			sql.append(indentindentindent + fields[i] + (i < fields.length - 1 ? "," : "") + "\n");
		sql.append(indentindent + "FROM\n");
		sql.append(indentindentindent + "Timings\n");
		sql.append(indentindent + "WHERE\n");
		sql.append(getTimerIdSQL(runId, componentId, timerName, indentindentindent));
		sql.append(indentindent+ "ORDER BY\n");
		sql.append(indentindentindent + "FinishTime DESC,\n");
		sql.append(indentindentindent + "TimingId DESC\n");
		sql.append(indentindent + "LIMIT " + windowSize + "\n");
		sql.append(indent + ") AS Timings\n");
		
		return sql.toString();
    }
    
    private String getTimerIdSQL(int runId, int componentId, String timerName, String base)
    {
    	StringBuffer sql = new StringBuffer();
    	
    	sql.append(base + "TimerId=\n");
		sql.append(base + "(\n");
		sql.append(base + indent + "SELECT\n");
		sql.append(base + indent + indent + "TimerId\n");
		sql.append(getTimerIdLocationSQL(runId, componentId, timerName, base + indent));
		
		/*
		sql.append(base + indent + "FROM\n");
		sql.append(base + indentindent + "Timers\n");
		sql.append(base + indentindent + "JOIN Sections USING (SectionId)\n");
		sql.append(base + indentindent + "JOIN SectionTypesLookup USING (SectionTypeId)\n");
		sql.append(base + indentindent + "JOIN Components USING (ComponentId)\n");
		sql.append(base + indentindent + "JOIN Runs USING (RunId)\n");
		sql.append(base + indent + "WHERE\n");
		sql.append(base + indentindent + "Runs.RunId=" + runId + "\n");
		sql.append(base + indentindent + "AND\n");
		sql.append(base + indentindent + "Components.ComponentId=" + componentId + "\n");
		sql.append(base + indentindent + "AND\n");
		sql.append(base + indentindent + "Timers.Name='" + (timerName.equals("") ? "Total" : timerName) + "'\n");
		sql.append(base + indentindent + "AND\n");
		sql.append(base + indentindent + "SectionTypesLookup.Name='Main Loop'\n");
		*/
		
		sql.append(base + ")\n");

		return sql.toString();
    }
    
    private String getTimerIdLocationSQL(int runId, int componentId, String timerName, String base)
    {
    	StringBuffer sql = new StringBuffer();
    	
		sql.append(base + "FROM\n");
		sql.append(base + indent + "Timers\n");
		sql.append(base + indent + "JOIN Sections USING (SectionId)\n");
		sql.append(base + indent + "JOIN SectionTypesLookup USING (SectionTypeId)\n");
		sql.append(base + indent + "JOIN Components USING (ComponentId)\n");
		sql.append(base + indent + "JOIN Runs USING (RunId)\n");
		sql.append(base + indent + "WHERE\n");
		sql.append(base + indent + "Runs.RunId=" + runId + "\n");
		sql.append(base + indent + "AND\n");
		sql.append(base + indent + "Components.ComponentId=" + componentId + "\n");
		sql.append(base + indent + "AND\n");
		sql.append(base + indent + "Timers.Name='" + (timerName.equals("") ? "Total" : timerName) + "'\n");
		sql.append(base + indent + "AND\n");
		sql.append(base + indent + "SectionTypesLookup.Name='Main Loop'\n");

    	return sql.toString();
    }

    public void awaitRuntimeMeasurement(String methodDesc, String modalityName, String timerName, String metricName, String aggregationName, String windowType, int windowSize, boolean enforceFullWindow, float threshold, boolean isUpper, int timeout) throws SCException
    {
    	int POLL_PERIOD = 3000;
    	boolean breached = false;
    	long startTimeStamp = System.currentTimeMillis();
    	long elapsedTime = 0;
    	
		while (!breached)
		{
			eventCoordinator().canUpdateTest();
			
			try
			{
				float measurement = takeRuntimeMeasurement(methodDesc, modalityName, timerName, metricName, aggregationName, windowType, windowSize, enforceFullWindow);
				
				if (!(breached = isUpper ? measurement >= threshold : measurement <= threshold))
				{
					if (((elapsedTime = System.currentTimeMillis() - startTimeStamp) >= timeout) && timeout > 0)
						throw new SCException(SCProtocol.TIMEOUT_ERR, "Timed-Out after " + elapsedTime + " ms");
					else
						try
						{
							long sleep = timeout > 0 ? (timeout - elapsedTime < POLL_PERIOD ? timeout - elapsedTime : POLL_PERIOD) : POLL_PERIOD;
							Thread.sleep(sleep);
						}catch(InterruptedException e){}
				}
			}
			catch (SCException e)
			{
				if (e.getType() != SCProtocol.DATA_ERR)
					throw e;
			}
		}
    }
}
