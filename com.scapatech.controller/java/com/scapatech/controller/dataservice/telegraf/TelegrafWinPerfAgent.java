package com.scapatech.controller.dataservice.telegraf;

import java.util.Enumeration;
import java.util.Hashtable;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.system.SystemAgent;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.japi.ScapaJapi;
import com.scapatech.utils.HexData;
import com.scapatech.utils.Utilities;
import com.scapatech.utils.logger.Logger;

public class TelegrafWinPerfAgent extends SystemAgent
{
	TelegrafModalityHarness telegrafModalityHarness;
	Logger logger;
	
	protected Hashtable<Integer, String> hosts = new Hashtable<Integer, String>();
	protected Hashtable<Integer, Counter> uniqueCounters = new Hashtable<Integer, Counter>();
	protected Hashtable<Integer, String> instances = new Hashtable<Integer, String>();

	Hashtable<String, Measurement> measurementsReport = new Hashtable<String, Measurement>();
	
	public TelegrafWinPerfAgent(String code, String name, TelegrafModalityHarness telegrafModalityHarness) throws SCException
	{
		super(code, name);
		
		this.telegrafModalityHarness = telegrafModalityHarness;
		logger = telegrafModalityHarness.modality;
	}
	
	/**
	 * A structure-report contains multiple counter, instance, and/or host names as
	 * well as the unique integer ids assigned to each of them by the remote agent
	 * that generated them.
	 * We basically just have to register/remember these so that we can interpret
	 * the ids later, when we receive them in the values-reports. 
	 */
    public void structureReport(String methodDesc, String report, int duration) throws SCException
    {
		String [] counters = ScapaJapi.string2StringArray(report, ";");
		String tmp = null;
		int id = 0;
		long type = 0;
		int split = 0;
		
		for (int i=0; i<counters.length; i++)
		{
			tmp = counters[i];
			
			split = tmp.lastIndexOf(" ");
			
			if (split > 0)
			{
				try
				{
					id = Integer.parseInt(tmp.substring(split + 1));
					
					tmp = tmp.substring(0, split);
					
					if (duration == -1)	// Register an Instance;
						registerInstance(HexData.hexStringToString(tmp), id);
					else
					{
						split = tmp.lastIndexOf(" ");
						
						if (split > 0)	// Register a Counter
						{
							try
							{
								type = Long.parseLong(tmp.substring(split + 1));
								tmp = tmp.substring(0, split);
								
								registerCounter(HexData.hexStringToString(tmp), type, id);
							}
							catch (NumberFormatException e)
							{
								logger.error(methodDesc, "Invalid counter registration '" + counters[i] + "' - failed to parse counter type");
							}
							catch (SCException e)
							{
								if (e.getType() == SCProtocol.USERDEF_ERR)
									logger.error(methodDesc, "Invalid counter registration '" + counters[i] + "' - " + e.getMessage());
								else
									throw e;
							}
						}
						else if (duration == 0)	// Register a Host;
							registerHost(HexData.hexStringToString(tmp), id);
						else
							logger.error(methodDesc, "Report data fragment could not be parsed as a host or counter - Data:[" + counters[i] + "]");
					}
				}
				catch (NumberFormatException e)
				{
					logger.error(methodDesc, "Invalid " + (duration == -1 ? "instance":"counter (or host)") + " registration '" + counters[i] + "' - failed to parse counter (or host) id");
				}
				catch (SCException e)
				{
					if (e.getType() == SCProtocol.USERDEF_ERR)
						logger.error(methodDesc, "Invalid " + (duration == -1 ? "instance":"counter (or host)") + " registration '" + counters[i] + "' - " + e.getMessage());
					else
						throw e;
				}
			}
		}
    }
    
    public void valuesReport(String methodDesc, String report, int sectionId, int agentId, int iteration, int timeStamp, int duration, int sampleIndex, String scriptName) throws SCException
    {
    	if (telegrafModalityHarness.isOn())
    	{
			String counter = null;
			int split = 0;
			String path = null;
		
			String [] counters = ScapaJapi.string2StringArray(report, ";");
		
			// First loop through the counters, absorbing them all into the global 'measurementsReport' Hashtable,
			// which will organise them into groups called Measurements, each of which is essentially a unique
			// combination of host, object, instance, and timestamp. There may be multiple field values reported 
			// for a single Measurement, and we want to get them all on one line for efficient use of Telegraf.
			
			for (int i=0; i<counters.length; i++)
			{
				counter = counters[i];
				
				split = counter.lastIndexOf(" ");
				
				if (split > 0)
				{
					path = counter.substring(0, split);
					
					try
					{
						addMetricValueToReport(methodDesc, path, Double.parseDouble(counter.substring(split + 1)));
					}
					catch (NumberFormatException e)
					{
						logger.error(methodDesc, "Invalid sample '" + counter + "' - failed to parse counter value");
					}
					catch (SCException e)
					{
						if (e.getType() == SCProtocol.USERDEF_ERR)
							logger.error(methodDesc, "Invalid sample '" + counter + "' - " + e.getMessage());
						else
							throw e;
					}
				}
			}
			
			// Second, for each writer, loop through the 'measurementsReport' Hashtable, buffering lines of influxdb line-protocol for
			// each Measurement therein.
			
			Measurement measurement;
			Enumeration<String> keys;
			String key;
			String hostName;
			
			synchronized(telegrafModalityHarness)
			{
				for (int i=0; i<telegrafModalityHarness.modalityWriters.size(); i++)
				{
					keys = measurementsReport.keys();
	
					while (keys.hasMoreElements())
					{
						key = keys.nextElement();
						measurement = measurementsReport.get(key);
						
						if (measurement != null && measurement.fields.length() > 0)
						{
							if (!measurement.iterationSpecified)
							{
								measurement.fields.insert(0, TelegrafWriter.FIELD_ITERATION + "="+iteration+"i,");
								measurement.iterationSpecified = true;
							}
	
							if (!measurement.agentSpecified)
							{
								measurement.fields.insert(0, TelegrafWriter.FIELD_AGENT + "="+agentId+"i,");
								measurement.agentSpecified = true;
							}
	
							hostName = hosts.get(new Integer(measurement.hostId));
							if (Utilities.isBlank(hostName))
								hostName = TelegrafWriter.NONE;
							
							telegrafModalityHarness.modalityWriters.get(i).winperf(	methodDesc,
																					telegrafModalityHarness.modality.getNiceName(),
																					Modality.describeStage(telegrafModalityHarness.modality.getStage()),
																					scriptName,
																					measurement.objectName,
																					measurement.resolvedInstance,
																					hostName,
																					measurement.fields.toString(),
																					timeStamp, agentId, iteration);
							measurement.reset();
						}
					}
				}
			}
    	}
    }
    
    private void addMetricValueToReport(String methodDesc, String id, double value) throws NumberFormatException, SCException
    {
    	int hostIdAgent = 0;
    	int counterIdAgent = 0;
    	String instance = "";
    	int index = -1;
    	
    	if (id.endsWith(")"))
    	{
    		if ((index = id.indexOf("(")) >= 0)
    		{
    			instance = id.substring(index + 1, id.length() - 1);

    			id = id.substring(0, index);
    		}
    	}
    		
    	index = id.indexOf("\\");
    	
    	if (index > 0)
    	{
    		hostIdAgent = Integer.parseInt(id.substring(0, index));
    		counterIdAgent = Integer.parseInt(id.substring(index + 1));
    	}
    	else
    	{
    		hostIdAgent = new Integer(0);
    		counterIdAgent = Integer.parseInt(id);
    	}

		String objectName = null;
		String counterName = null;
		Counter counter = uniqueCounters.get(counterIdAgent);
		String [] bits = counter.name.split("\\\\");
		
		for (int i=0; i<bits.length; i++)
		{
			if (bits[i].length() > 0)
				if (objectName == null)
					objectName = bits[i];
				else
					counterName = bits[i];
		}
		
		
		// We should now know everything; the host, object, instance, counter, type and value.
		//
		// Together, the host, object and instance form a unique key into a Hashtable
		// of Measurement objects, each of which has a 'fields' StringBuffer into which
		// multiple influx fields can be written/concatenated.
		
		if (objectName != null && counterName != null)
		{
			String key = hostIdAgent+"." + objectName + (Utilities.isBlank(instance) ? "" : "." + instance);
			Measurement measurement = measurementsReport.get(key);
			if (measurement == null)
				measurementsReport.put(key, measurement = new Measurement(hostIdAgent, objectName, instance));

			measurement.fields.append((measurement.fields.length()>0?",":"") + TelegrafWriter.escapeToken(counterName) + "=" + value);
			
			/*
			if (counter.type <= Integer.MAX_VALUE && counter.type >= Integer.MIN_VALUE)
			{
				String typeString = WindowsPerfmonHelper.getType((int)counter.type);
				
				if (typeString.equalsIgnoreCase("integer") || typeString.equalsIgnoreCase("counter"))
					measurement.fields.append("i");
			}
			*/
				
			if (!measurement.agentSpecified && counterName.equals(TelegrafWriter.FIELD_AGENT))
				measurement.agentSpecified = true;
			
			if (!measurement.iterationSpecified && counterName.equals(TelegrafWriter.FIELD_ITERATION))
				measurement.iterationSpecified = true;
		}
    }

    class Measurement extends Object
    {
    	public int hostId;
    	public String hostName;
    	public String objectName;
    	public String instanceId;
    	public String resolvedInstance;
    	public StringBuffer fields;
    	
    	public boolean agentSpecified;
    	public boolean iterationSpecified;
    	
    	public Measurement(int hostId, String objectName, String instanceId)
    	{
    		this.hostId = hostId;
    		this.objectName = objectName;
    		this.instanceId = instanceId;
    		this.resolvedInstance = resolveInstance(instanceId);
    		hostName = hosts.get(new Integer(hostId));
    		
    		fields = new StringBuffer();
    	}
    	
    	public void reset()
    	{
    		fields = new StringBuffer();
    		agentSpecified = false;
    		iterationSpecified = false;
    	}
    }
    
	protected void registerHost(String host, int id) throws SCException
	{
		if (host != null)
		{
			if (!host.equals(""))
			{
	    		Integer hostIdAgent = new Integer(id);
	    		
	    		String tmp = hosts.get(hostIdAgent);
	    		
	    		if (tmp == null)
	    			hosts.put(hostIdAgent, host);
			}
			else
				throw new SCException(SCProtocol.USERDEF_ERR, "Host name is empty string");
		}
		else
			throw new SCException(SCProtocol.USERDEF_ERR, "Host name is null");
	}
	
	protected void registerCounter(String counter, long type, int id) throws SCException
	{
		if (counter != null)
		{
			if (!counter.equals(""))
			{
	    		Integer counterIdAgent = new Integer(id);
	    		Counter counterObj = uniqueCounters.get(counterIdAgent);

	    		if (counterObj == null)
	    			uniqueCounters.put(counterIdAgent, (counterObj = new Counter(counter, type)));
	    		else if (!counterObj.name.equals(counter))
	    			throw new SCException(SCProtocol.USERDEF_ERR, "Counter id " + id + " is already used by registered counter '" + counterObj.name + "'");
	    		else if (counterObj.type != type)
	    			throw new SCException(SCProtocol.USERDEF_ERR, "Type conflict - Counter '" + counter + "' (id " + id + ") is already registered as type " + counterObj.type);
			}
			else
				throw new SCException(SCProtocol.USERDEF_ERR, "Counter name is empty string");
		}
		else
			throw new SCException(SCProtocol.USERDEF_ERR, "Counter name is null");
	}

	
	protected void registerInstance(String instance, int id) throws SCException
	{
		if (instance != null)
		{
			if (!instance.equals(""))
			{
	    		Integer instanceIdAgent = new Integer(id);
	    		String  instanceDatabase = instances.get(instanceIdAgent);

	    		if (instanceDatabase == null)
	    			instances.put(instanceIdAgent, instance);
	    		else if (!instanceDatabase.equals(instance))
	    			throw new SCException(SCProtocol.USERDEF_ERR, "Instance id " + id + " is already used by registered instance '" + instanceDatabase + "'");
			}
			else
				throw new SCException(SCProtocol.USERDEF_ERR, "Instance name is empty string");
		}
		else
			throw new SCException(SCProtocol.USERDEF_ERR, "Instance name is null");
	}
	
	protected class Counter
    {
    	public String name;
    	public long type;
    	
    	public Counter(String name, long type)
    	{
    		this.name = name;
    		this.type = type;
    	}
    }
	
	protected String resolveInstance(String instanceId)
	{
		String resolvedInstance = TelegrafWriter.NONE;
		
		if (!Utilities.isBlank(instanceId))
		{
			try
			{
    			if (instanceId.indexOf("#") > 0)
				{
					String [] instanceParts = instanceId.split("#");
					
					if (instanceParts.length == 2)
					{
						resolvedInstance = instances.get(new Integer(instanceParts[0]));
						
						if (resolvedInstance != null)
						{
							int instanceIndex = Integer.parseInt(instanceParts[1]);
							
							if (instanceIndex > 0)
								resolvedInstance += "#" + instanceIndex;
						}
					}
				}
				else
					resolvedInstance = instances.get(new Integer(instanceId));
			}
			catch (Exception ignore){}
		}
		
		return resolvedInstance;
	}
}
