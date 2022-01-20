package com.scapatech.controller.datacollection;

import java.util.ArrayList;
import java.util.Hashtable;

import com.scapatech.controller.testeditmodel.TEMInvalidTestException;
import com.scapatech.controller.testeditmodel.testcomponent.TEMTestComponent;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMDeclareSection;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMGroup;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMParameter;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMSampled;
import com.scapatech.controller.testeditmodel.testcomponent.declare.TEMVariant;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecute;
import com.scapatech.controller.testeditmodel.testcomponent.execute.TEMExecuteSection;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMApiCall;
import com.scapatech.controller.testeditmodel.testcomponent.execute.call.TEMData;

public class DCTask
{
	public static final String CLIENT_CREATE_CALL							= "ScapaAPIClientCreate";
	public static final String CLIENT_LOGGING_CALL							= "ScapaAPIClientLogging";
	public static final String QUERY_CREATE_CALL							= "PerfmonQueryCreate";
	public static final String QUERY_SAMPLE_CALL							= "PerfmonQuerySample";
	public static final String QUERY_DESTROY_CALL							= "PerfmonQueryDestroy";
	public static final String CLIENT_DESTROY_CALL							= "ScapaAPIClientDestroy";
	
	static ArrayList<String>thinClientProcedureNames = new ArrayList<String>();
	static
	{
		thinClientProcedureNames.add(CLIENT_CREATE_CALL);
		thinClientProcedureNames.add(CLIENT_LOGGING_CALL);
		thinClientProcedureNames.add(QUERY_CREATE_CALL);
		thinClientProcedureNames.add(QUERY_SAMPLE_CALL);
		thinClientProcedureNames.add(QUERY_DESTROY_CALL);
		thinClientProcedureNames.add(CLIENT_DESTROY_CALL);
	}

	TEMParameter scapaAPIClientHandle, perfmonQueryHandle;
	protected TEMTestComponent scapaPapiComponent;
	transient protected int activeHandle = 0;
	protected String startupCall = CLIENT_CREATE_CALL;
	
	protected Hashtable<String, TEMApiCall> calls = new Hashtable<String, TEMApiCall>();
	
	public DCTask(String name, String[] hosts, String counters, int logLevel, boolean logToFile) throws TEMInvalidTestException
	{
		scapaPapiComponent = TEMTestComponent.emptyTask("com.scapatech.scapapapi", name);
		createTask(hosts, counters, logLevel, logToFile);
	}
	
	public TEMTestComponent getScapaPapiTestComponent()
	{
		return scapaPapiComponent;
	}

	protected void createTask(String[] hosts, String counters, int logLevel, boolean logToFile) throws TEMInvalidTestException
	{
		scapaPapiComponent.clear();
		
		TEMDeclareSection declare = scapaPapiComponent.getDeclare();
		
		TEMExecuteSection ini = scapaPapiComponent.getExecute().getSections()[TEMExecute.INITIALISE];
		TEMExecuteSection exe = scapaPapiComponent.getExecute().getSections()[TEMExecute.EXECUTE];
		TEMExecuteSection fin = scapaPapiComponent.getExecute().getSections()[TEMExecute.FINALISE];
		
		scapaAPIClientHandle = new TEMParameter(declare, "P_ScapaApiClient", "SCAPAAPI_CLIENT", getFreshHandleValue());
		scapaAPIClientHandle.setVariable(true);
		scapaAPIClientHandle.setSampledIntent(TEMSampled.OUT);
		declare.addParameter(scapaAPIClientHandle);
		
		perfmonQueryHandle = new TEMParameter(declare, "P_PerfmonQuery", "PERFMON_QUERY", getFreshHandleValue());
		perfmonQueryHandle.setVariable(true);
		perfmonQueryHandle.setSampledIntent(TEMSampled.OUT);
		declare.addParameter(perfmonQueryHandle);

		TEMGroup hostsGroup = new TEMGroup(declare, "G_Hosts");
		hostsGroup.setPicker(TEMGroup.INDEX);
		hostsGroup.setPickerWraps(true);
		declare.addGroup(hostsGroup);
		TEMParameter hostHandle = new TEMParameter(hostsGroup, "Host", "string", "");
		hostsGroup.addParameter(hostHandle);
		for (int i=0; i<hosts.length; i++)
			hostHandle.addVariant(new TEMVariant(hostHandle, hosts[i]));

		TEMParameter countersHandle = new TEMParameter(declare, "Counters", "string", counters);
		declare.addParameter(countersHandle);

		startupCall = CLIENT_CREATE_CALL;
		
		calls.put(startupCall, createCall(ini, startupCall, scapaAPIClientHandle, null, null));
		
		calls.put(CLIENT_LOGGING_CALL, createCall(ini, CLIENT_LOGGING_CALL, scapaAPIClientHandle, null, null));
		ArrayList<?> args = calls.get(CLIENT_LOGGING_CALL).getDatas();
		((TEMData)args.get(1)).getIn().setValue("" + logLevel);
		((TEMData)args.get(2)).getIn().setValue("true");
		((TEMData)args.get(3)).getIn().setValue("" + logToFile);
		((TEMData)args.get(4)).getIn().setValue("false");
		((TEMData)args.get(5)).getIn().setValue("false");
		((TEMData)args.get(6)).getIn().setValue("false");
		
		calls.put(QUERY_CREATE_CALL, createCall(ini, QUERY_CREATE_CALL, scapaAPIClientHandle, perfmonQueryHandle, null));
		args = calls.get(QUERY_CREATE_CALL).getDatas();
		((TEMData)args.get(2)).getIn().setParameter(hostHandle);
		((TEMData)args.get(3)).getIn().setParameter(countersHandle);
		
		calls.put(QUERY_SAMPLE_CALL, createCall(exe, QUERY_SAMPLE_CALL, scapaAPIClientHandle, perfmonQueryHandle, null));
		
		calls.put(QUERY_DESTROY_CALL, createCall(fin, QUERY_DESTROY_CALL, scapaAPIClientHandle, perfmonQueryHandle, null));
		
		calls.put(CLIENT_DESTROY_CALL, createCall(fin, CLIENT_DESTROY_CALL, scapaAPIClientHandle, null, null));
	}
	
	protected TEMApiCall createCall(TEMExecuteSection parent, String name, TEMParameter thinClientHandle, TEMParameter p1, TEMParameter p2) throws TEMInvalidTestException
	{
		TEMApiCall call = new TEMApiCall(parent, name);
		parent.addChild(call);
		
		parameteriseCall(call, thinClientHandle, p1, p2);

		return call;
	}

	void parameteriseCall(TEMApiCall call, TEMParameter thinClientHandle, TEMParameter p1, TEMParameter p2) throws TEMInvalidTestException
	{
		((TEMData)call.getDatas().get(0)).setParameter(thinClientHandle);
		
		if (p1 != null)
			((TEMData)call.getDatas().get(1)).setParameter(p1);
			
		if (p2 != null)
			((TEMData)call.getDatas().get(2)).setParameter(p2);
	}
	
	protected synchronized String getFreshHandleValue()
	{
		return pad(Integer.toHexString(activeHandle++), 8);
	}
	
	private String pad(String str, int len)
	{
		if (str != null)
			for(int i=str.length(); i<len; i++)
				str = "0" + str;
		
		return str;
	}
}