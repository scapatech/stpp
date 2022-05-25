package com.scapatech.controller.dataservice.telegraf;

import java.util.ArrayList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.SCProtocol;
import com.scapatech.controller.dataservice.stppdb.metrics.StppdbMetrics;
import com.scapatech.controller.dataservice.telegraf.inputs.TelegrafHttpListenerV2;
import com.scapatech.controller.dataservice.telegraf.inputs.TelegrafInfluxDbListener;
import com.scapatech.controller.dataservice.telegraf.inputs.TelegrafInfluxDbV2Listener;
import com.scapatech.controller.dataservice.telegraf.inputs.TelegrafServiceInputPlugin;
import com.scapatech.controller.dataservice.telegraf.inputs.TelegrafSocketListener;
import com.scapatech.controller.testcontroller.STCTest;
import com.scapatech.controller.testruntimemodel.ScapaTest;
import com.scapatech.utils.Utilities;

public class TelegrafWriter implements Runnable
{
	public static final String NONE = "<none>";
	
	static final byte [] ILLCHARS_TOKEN = new byte[]{' ',',','='};
	static final byte [] ILLCHARS_MEASURE = new byte[]{' ',','};
	static final byte [] ILLCHARS_FIELDVAL = new byte[]{'\"','\\'};

	static final String MEASUREMENT_TIMING	= "timing";
	static final String MEASUREMENT_WINPERF	= "winperf";
	
	static final String TAG_AGENT_HOST_NAME	= "agentHostName";
	static final String TAG_COMPONENT_NAME	= "componentName";
	static final String TAG_INSTANCE_NAME	= "instanceName";
	static final String TAG_OBJECT_NAME		= "objectName";
	static final String TAG_PARENT_RUN_ID	= "parentRunId";
	static final String TAG_PROJECT_NAME	= "projectName";
	static final String TAG_RESULTSDB_ID	= "resultsDbId";
	static final String TAG_RUN_ID			= "runId";
	static final String TAG_RUN_NAME		= "runName";
	static final String TAG_SECTION_NAME	= "sectionName";
	static final String TAG_SNAPSHOT_ID		= "snapshotId";
	static final String TAG_SNAPSHOT_NAME	= "snapshotName";
	static final String TAG_TIMER_NAME		= "timerName";
	static final String TAG_TIMER_TYPE		= "timerType";
	static final String TAG_SCRIPT_NAME		= "scriptName";

	static final String FIELD_AGENT					= escapeToken(StppdbMetrics.AGENT_NAME);
	static final String FIELD_ITERATION				= escapeToken(StppdbMetrics.ITERATION_NAME);
	static final String FIELD_RESPONSE_TIME			= escapeToken(StppdbMetrics.MET_RESP_TIME_NAME);
	static final String FIELD_SLEEP_TIME			= escapeToken(StppdbMetrics.MET_WAIT_TIME_NAME);
	//static final String FIELD_START_CONCURRENCY		= escapeToken(StppdbMetrics.MET_STRT_CONC_NAME);
	static final String FIELD_FINISH_CONCURRENCY	= escapeToken(StppdbMetrics.MET_FINI_CONC_NAME);
	static final String FIELD_API_FAILS				= escapeToken(StppdbMetrics.MET_APIS_FAIL_NAME);
	
	ScapaTest test;
	String name;
	public TelegrafServiceInputPlugin inputService = null;
	public int period = 0;
	public String timestampResolution = "ns";
	boolean running = false;
	StringBuffer mainPacketBuffer = new StringBuffer();
	ArrayList<PacketBuffer> bufferedPackets = new ArrayList<PacketBuffer>();
	boolean on = false;
	
	ArrayList<Integer> excludedComponents = new ArrayList<Integer>();

	ArrayList<Tag> timingTags = new ArrayList<Tag>();
	ArrayList<Tag> winperfTags = new ArrayList<Tag>();
	Object tagsSynch;
	
	int timingComponentNameIndex = -1;
	int timingHostIndex = -1;
	int timingTimerNameIndex = -1;
	int timingTimerTypeIndex = -1;
	int timingSectionNameIndex = -1;
	int timingScriptNameIndex = -1;
	
	int winperfComponentNameIndex = -1;
	int winperfHostIndex = -1;
	int winperfInstanceIndex = -1;
	int winperfObjectNameIndex = -1;
	int winperfSectionNameIndex = -1;
	int winperfScriptNameIndex = -1;
	
	public TelegrafWriter(ScapaTest test, String config, int period) throws SCException
    {
    	this.test = test;
    	this.period = period;
    	
    	name = getClass().getSimpleName() + "(" + test.getTitle() + ")";
    
    	tagsSynch = new Object();
    	
    	String [] lines = config.split("\n");
    	String line;
    	String [] operands;
    	String tmp;
    	
    	for (int i=0; i<lines.length; i++)
    	{
    		line = lines[i].trim();
    		
    		if (line.length() > 0 && !line.startsWith("#"))
    		{
    			if (line.startsWith("[[") && line.endsWith("]]"))
    			{
    				if (line.length() > 4)
    				{
    					tmp = line.substring(2, line.length() - 2).trim();
    					
    					if (tmp.equalsIgnoreCase("inputs." + TelegrafSocketListener.NAME))
    						inputService = new TelegrafSocketListener();
    					else if (tmp.equalsIgnoreCase("inputs." + TelegrafHttpListenerV2.NAME))
    						inputService = new TelegrafHttpListenerV2();
    					else if (tmp.equalsIgnoreCase("inputs." + TelegrafInfluxDbListener.NAME))
    						inputService = new TelegrafInfluxDbListener();
    					else if (tmp.equalsIgnoreCase("inputs." + TelegrafInfluxDbV2Listener.NAME))
    						inputService = new TelegrafInfluxDbV2Listener();
    					else
    						throw new SCException(SCProtocol.USEAGE_ERR, "Unsupported Telegraf Input '" + tmp + "'");
    				}
    			}
    			else if (inputService != null)
    			{
    				if ((operands = line.split("=")).length == 2)
    					inputService.addProperty(TelegrafServiceInputPlugin.cleanString(operands[0]), TelegrafServiceInputPlugin.cleanString(operands[1]));
    			}
    		}
    	}
    	
    	if (inputService == null)
    		throw new SCException(SCProtocol.USEAGE_ERR, "No Telegraf Input found in configuration");
    	else
    	{
    		inputService.initialise(test);
    		
    		timingTags.add(new Tag(TAG_AGENT_HOST_NAME,		null, true));
    		timingTags.add(new Tag(TAG_COMPONENT_NAME,		null, true));
    		timingTags.add(new Tag(TAG_PARENT_RUN_ID,		null, true));
    		timingTags.add(new Tag(TAG_PROJECT_NAME,		null, true));
    		timingTags.add(new Tag(TAG_RESULTSDB_ID,		null, false));
    		timingTags.add(new Tag(TAG_RUN_ID,				null, true));
    		timingTags.add(new Tag(TAG_RUN_NAME,			null, true));
    		timingTags.add(new Tag(TAG_SCRIPT_NAME,			null, true));
    		timingTags.add(new Tag(TAG_SECTION_NAME,		null, true));
    		timingTags.add(new Tag(TAG_SNAPSHOT_ID,			null, false));
    		timingTags.add(new Tag(TAG_SNAPSHOT_NAME,		null, false));
    		timingTags.add(new Tag(TAG_TIMER_NAME,			null, true));
    		timingTags.add(new Tag(TAG_TIMER_TYPE,			null, true));
    		
    		winperfTags.add(new Tag(TAG_AGENT_HOST_NAME, 	null, true));
    		winperfTags.add(new Tag(TAG_COMPONENT_NAME,		null, true));
    		winperfTags.add(new Tag(TAG_INSTANCE_NAME,		null, true));
    		winperfTags.add(new Tag(TAG_OBJECT_NAME,		null, true));
    		winperfTags.add(new Tag(TAG_PARENT_RUN_ID,		null, true));
    		winperfTags.add(new Tag(TAG_PROJECT_NAME,		null, true));
    		winperfTags.add(new Tag(TAG_RESULTSDB_ID,		null, false));
    		winperfTags.add(new Tag(TAG_RUN_ID,				null, true));
    		winperfTags.add(new Tag(TAG_RUN_NAME,			null, true));
    		winperfTags.add(new Tag(TAG_SCRIPT_NAME,		null, true));
    		winperfTags.add(new Tag(TAG_SECTION_NAME,		null, true));
    		winperfTags.add(new Tag(TAG_SNAPSHOT_ID,		null, false));
    		winperfTags.add(new Tag(TAG_SNAPSHOT_NAME,		null, false));
    		
    		resetTagIndices();
        	
        	(new Thread(null, this, name)).start();
    	}
    }
	
	public void run()
	{
		running = true;
		
		long ts = 0L;
		long maxSleep = 777L;
		long sleep = maxSleep;
		
		PacketBuffer [] tmpBufferedPackets = new PacketBuffer[0];
		String data = null;
		
		try
		{
			while (running)
			{
				ts = 0L;
				sleep = maxSleep;
				
				synchronized(bufferedPackets)
				{
					tmpBufferedPackets = new PacketBuffer[bufferedPackets.size()];

					for (int i=0; i<tmpBufferedPackets.length; i++)
						tmpBufferedPackets[i] = bufferedPackets.get(i);
					
					bufferedPackets.clear();
				}

				synchronized(mainPacketBuffer)
				{
					data = null;
					
					if (mainPacketBuffer.length() > 0)
					{
						data = mainPacketBuffer.toString();
						mainPacketBuffer = new StringBuffer();
					}
				}
				
				synchronized (this)
				{
					if (isOn())
					{
						for (int i=0; i<tmpBufferedPackets.length; i++)
						{
							if (ts == 0L)
								ts = System.currentTimeMillis();
		
							try
							{
								inputService.sendData(tmpBufferedPackets[i].buffer, tmpBufferedPackets[i].zipped);
							}
							catch(Exception e)
							{
								test.warning(name, e.getMessage());
							}
						}
						
						if (data != null)
						{
							if (ts == 0L)
								ts = System.currentTimeMillis();
							
							try
							{
								inputService.sendData(data, false);
							}
							catch(Exception e)
							{
								test.warning(name, e.getMessage());
							}
						}
					}
				}

				while (running && sleep > 0L)
				{
					Thread.sleep(sleep);
					
					if (ts == 0L)	
						sleep = mainPacketBuffer.length() > 0 || bufferedPackets.size() > 0 ? 0L : maxSleep;	// No data was received since last sleep cycle, so we're waiting purely for data at this point, rather than for a period timeout.
					else
					{
						sleep = period - (System.currentTimeMillis() - ts);	//	Timeout/Period remains
						
						if (sleep > maxSleep)
							sleep = maxSleep;
					}
				}
			}
		}
		catch(InterruptedException e)
		{
			running = false;
		}
	}
	
	public void bufferData(String data)
	{
		synchronized(mainPacketBuffer)
		{
			mainPacketBuffer.append(data);
		}
	}
	
	public void bufferPacket(String packet, boolean zipped)
	{
		synchronized(bufferedPackets)
		{
			bufferedPackets.add(new PacketBuffer(packet, zipped));
		}
	}
	
	class PacketBuffer
	{
		String buffer;
		boolean zipped;
		
		public PacketBuffer(String buffer, boolean zipped)
		{
			this.buffer = buffer;
			this.zipped = zipped;
		}
	}
	
	public boolean isOn()
	{
		return on && inputService != null;
	}
	
	public void setOn(boolean on)
	{
		this.on = on;
	}
	
	public void excludeComponent(int componentId, boolean exclude)
	{
		Integer key = new Integer(componentId);
		if (exclude)
		{
			if (!excludedComponents.contains(key))
				excludedComponents.add(key);
		}
		else
		{
			if (excludedComponents.contains(key))
				excludedComponents.remove(key);
		}
	}
	public boolean isComponentExcluded(int componentId)
	{
		return excludedComponents.contains(new Integer(componentId));
	}
	
	public void setTag(String tagName, String tagValue)
	{
		createTag(timingTags, tagName, tagValue);
		createTag(winperfTags, tagName, tagValue);
	}
	
	public void excludeTag(String tagName, boolean exclude)
	{
		Tag tag;
		
		if ((tag = getTag(timingTags, tagName)) != null)
			tag.on = !exclude;
		else if (!exclude)
			createTag(timingTags, tagName, null);

		if ((tag = getTag(winperfTags, tagName)) != null)
			tag.on = !exclude;
		else if (!exclude)
			createTag(winperfTags, tagName, null);
	}

	private void cacheStandardTag(String tagName, String tagValue)
	{
		Tag tag;
		
		tagValue = escapeToken(tagValue);

		if ((tag = getTag(timingTags, tagName)) != null)
			tag.setValue(tagValue);

		if ((tag = getTag(winperfTags, tagName)) != null)
			tag.setValue(tagValue);
	}
	
	public void cacheStandardRunTags()
	{
		cacheStandardTag(TAG_RUN_NAME, test.getTitle());
		
		if (test instanceof STCTest)
		{
			STCTest stcTest = (STCTest)test;
			
			String tmp;
			long tmp2;
			
			if (!Utilities.isBlank(tmp = stcTest.getProjectName()))
				cacheStandardTag(TAG_PROJECT_NAME, tmp);
			
			if (!Utilities.isBlank(tmp = stcTest.getProjectSnapshotId()))
				cacheStandardTag(TAG_SNAPSHOT_ID, tmp);

			if (!Utilities.isBlank(tmp = stcTest.getProjectSnapshotName()))
				cacheStandardTag(TAG_SNAPSHOT_NAME, tmp);

			if (!Utilities.isBlank(tmp = stcTest.getResultsDbId()))
				cacheStandardTag(TAG_RESULTSDB_ID, tmp);
			
			try
			{
				if (stcTest.stppdbHarness != null && (tmp2 = stcTest.stppdbHarness.getRunGuid(getClass().getSimpleName())) > 0)
					cacheStandardTag(TAG_RUN_ID, "" + tmp2);
			}
			catch (SCException ignore){}

			if ((tmp2 = stcTest.getParentRunGuid()) > 0)
				cacheStandardTag(TAG_PARENT_RUN_ID, "" + tmp2);
		}
	}
	
	public void timing(String methodDesc, String componentName, String sectionName, String scriptName, String timerName, String timerType, String host, int agentId, int runCount, long started, long timeStamp, int thinks, int fails, int startConcurrency, int finishConcurrency)
	{
		if (isOn())
		{
			StringBuffer buf = new StringBuffer(MEASUREMENT_TIMING);
	    	Tag tag;
	    	String val;
	    	
	    	// Tags
	    	synchronized(tagsSynch)
	    	{
				for (int i=0; i<timingTags.size(); i++)
					if ((tag = timingTags.get(i)).on)
					{
						if (Utilities.isBlank(tag.value))
						{
							if (i == timingTimerNameIndex)
								val = escapeToken(timerName);
							else if (i == timingTimerTypeIndex)
								val = escapeToken(timerType);
							else if (i == timingComponentNameIndex)
								val = escapeToken(componentName);
							else if (i == timingHostIndex)
								val = escapeToken(host).toLowerCase();
							else if (i == timingSectionNameIndex)
								val = escapeToken(sectionName);
							else if (i == timingScriptNameIndex)
								val = escapeToken(scriptName);
							else
								val = NONE;
							
							if (Utilities.isBlank(val))
								val = NONE;
						}
						else
							val = tag.value;
						
						buf.append("," + tag.name + "=" + val);
					}
	    	}
			
			// Fields
	    	buf.append(" " + FIELD_AGENT + "=" + agentId + "i");
	    	buf.append("," + FIELD_ITERATION + "=" + runCount + "i");
	    	buf.append("," + FIELD_RESPONSE_TIME + "=" + (timeStamp - started) + "i");
	    	buf.append("," + FIELD_SLEEP_TIME + "=" + thinks + "i");
	    	buf.append("," + FIELD_API_FAILS + "=" + fails + "i");
	    	//buf.append("," + FIELD_START_CONCURRENCY + "=" + startConcurrency + "i");
	    	buf.append("," + FIELD_FINISH_CONCURRENCY + "=" + finishConcurrency + "i");
	    	
	    	// Time-stamp
	    	buf.append(" " + resolveMillis(test.engine2ControllerTime(timeStamp)) + "\n");
	    	
	    	bufferData(buf.toString());
		}
	}
	
	public void winperf(String methodDesc, String componentName, String sectionName, String scriptName, String objectName, String instanceName, String host, String fields, long engineTimeStamp, int agentId, int iteration)
	{
		if (isOn())
		{
			StringBuffer buf = new StringBuffer(MEASUREMENT_WINPERF);
	    	Tag tag;
	    	String val;
	    	
	    	// Tags
	    	synchronized(tagsSynch)
	    	{
				for (int i=0; i<winperfTags.size(); i++)
					if ((tag = winperfTags.get(i)).on)
					{
						if (Utilities.isBlank(tag.value))
						{
							if (i == winperfObjectNameIndex)
								val = escapeToken(objectName);
							else if (i == winperfInstanceIndex)
								val = escapeToken(instanceName);
							else if (i == winperfComponentNameIndex)
								val = escapeToken(componentName);
							else if (i == winperfHostIndex)
								val = escapeToken(host).toLowerCase();
							else if (i == winperfSectionNameIndex)
								val = escapeToken(sectionName);
							else if (i == winperfScriptNameIndex)
								val = escapeToken(scriptName);
							else
								val = NONE;
							
							if (Utilities.isBlank(val))
								val = NONE;
						}
						else
							val = tag.value;
						
						buf.append("," + tag.name + "=" + val);
					}
	    	}
			
			// Fields
			buf.append(" " + fields);
			
			// Time-stamp
	    	buf.append(" " + resolveMillis(test.engine2ControllerTime(engineTimeStamp)) + "\n");
	    	
	    	bufferData(buf.toString());
		}
	}

    public boolean equals(Object obj)
    {
    	boolean equal = false;
    	
    	if (obj != null && obj instanceof TelegrafWriter)
    	{
    		TelegrafWriter tc = (TelegrafWriter)obj;
    		
    		if (tc.period == period)
    		{
    			if (Utilities.compareStrings(tc.timestampResolution, timestampResolution, true))
    			{
		    		if (tc.inputService == null && inputService == null)
		    			equal = true;
		    		else
		    			equal = tc.inputService != null && inputService != null && tc.inputService.equals(inputService);
    			}
    		}
    	}
    	
    	return equal;
    }
    
    public long resolveMillis(long ms)
    {
    	if (Utilities.compareStrings(timestampResolution, "ms", true))
    		return ms;
    	else if (Utilities.compareStrings(timestampResolution, "ns", true))
    		return ms * 1000 * 1000;
    	else if (Utilities.compareStrings(timestampResolution, "us", true))
    		return ms * 1000;
    	else if (Utilities.compareStrings(timestampResolution, "s", true))
    		return ms / 1000;
    	else if (Utilities.compareStrings(timestampResolution, "m", true))
    		return ms / (1000 * 60);
    	else if (Utilities.compareStrings(timestampResolution, "h", true))
    		return ms / (1000 * 60 * 60);
    	else
    		return ms;
    }
    
	public void stop()
	{
		on = false;
		running = false;
		
		synchronized(this)
		{
			if (inputService != null)
			{
				inputService.close();
				inputService = null;
			}
		}
	}
	
	protected static String escapeMeasurement(String raw)
	{
		return escapeString(raw, ILLCHARS_MEASURE);
	}

	protected static String escapeToken(String raw)
	{
		return escapeString(raw, ILLCHARS_TOKEN);
	}

	protected static String escapeFieldVal(String raw)
	{
		return escapeString(raw, ILLCHARS_FIELDVAL);
	}

	private static String escapeString(String raw, byte [] illegalChars)
	{
		StringBuffer escaped = new StringBuffer();
		
		if (raw != null)
		{
			byte [] bytes = raw.getBytes();
			
			for (int i=0; i<bytes.length; i++)
			{
				for (int j=0; j<illegalChars.length; j++)
					if (bytes[i] == illegalChars[j])
					{
						escaped.append("\\");
						break;
					}
				
				escaped.append((char)bytes[i]);
			}
		}
		
		return escaped.toString();
	}

	class Tag extends Object
	{
		String name;
		String value;
		boolean on;
		
		public Tag(String name, String value, boolean on)
		{
			this.name = name;
			this.value = value;
			this.on = on;
		}
		
		public void setValue(String value)
		{
			this.value = value;
			
			if (Utilities.isBlank(value) && test.isRunning())
			{
				// Reset run-level auto-tags
				
				if (name.equals(TAG_RUN_NAME))
					cacheStandardTag(name, test.getTitle());
				else if (test instanceof STCTest)
				{
					if (name.equals(TAG_PROJECT_NAME))
						cacheStandardTag(name, ((STCTest)test).getProjectName());
					else if (name.equals(TAG_SNAPSHOT_ID))
						cacheStandardTag(name, ((STCTest)test).getProjectSnapshotId());
					else if (name.equals(TAG_SNAPSHOT_NAME))
						cacheStandardTag(name, ((STCTest)test).getProjectSnapshotName());
					else if (name.equals(TAG_RESULTSDB_ID))
						cacheStandardTag(name, ((STCTest)test).getResultsDbId());
					else
					{
						long tmp;
						
						if (name.equals(TAG_RUN_ID))
						{
							try
							{
								if (((STCTest)test).stppdbHarness != null && (tmp = ((STCTest)test).stppdbHarness.getRunGuid(getClass().getSimpleName())) > 0)
									cacheStandardTag(name, "" + tmp);
							}
							catch (SCException ignore){}
						}
						else if (name.equals(TAG_PARENT_RUN_ID))
						{
							if ((tmp = ((STCTest)test).getParentRunGuid()) > 0)
								cacheStandardTag(name, "" + tmp);
						}
					}
				}
			}
		}
	}
	
	private Tag createTag(ArrayList<Tag> tags, String name, String value)
	{
		Tag tag;
		int insertIndex = -1;
		int lex = 0;
		
		for(int i=0; insertIndex < 0 && i<tags.size(); i++)
		{
			tag = tags.get(i);
			lex = tag.name.compareTo(name);
			
			if (lex == 0)
			{
				tag.setValue(value);
				return tag;
			}
			else if (lex > 0 && insertIndex < 0)
				insertIndex = i;
		}

		synchronized(tagsSynch)
		{
			tag = new Tag(name, value, true);
			
			if (insertIndex >= 0)
			{
				tags.add(insertIndex, tag);
				
				resetTagIndices();
			}
			else
				tags.add(tag);
		}

		return tag;
	}
	
	private Tag getTag(ArrayList<Tag> tags, String name)
	{
		for(int i=0; i<tags.size(); i++)
			if (tags.get(i).name.equals(name))
				return tags.get(i);
		return null;
	}
	
	private int getTagIndex(ArrayList<Tag> tags, String name)
	{
		for(int i=0; i<tags.size(); i++)
			if (tags.get(i).name.equals(name))
				return i;
		return -1;
	}
	
	private void resetTagIndices()
	{
    	timingHostIndex = getTagIndex(timingTags, TAG_AGENT_HOST_NAME);
    	timingComponentNameIndex = getTagIndex(timingTags, TAG_COMPONENT_NAME);
    	timingSectionNameIndex = getTagIndex(timingTags, TAG_SECTION_NAME);
    	timingTimerNameIndex = getTagIndex(timingTags, TAG_TIMER_NAME);
    	timingTimerTypeIndex = getTagIndex(timingTags, TAG_TIMER_TYPE);
    	timingScriptNameIndex = getTagIndex(timingTags, TAG_SCRIPT_NAME);

    	winperfHostIndex = getTagIndex(winperfTags, TAG_AGENT_HOST_NAME);
    	winperfComponentNameIndex = getTagIndex(winperfTags, TAG_COMPONENT_NAME);
    	winperfInstanceIndex = getTagIndex(winperfTags, TAG_INSTANCE_NAME);
    	winperfObjectNameIndex = getTagIndex(winperfTags, TAG_OBJECT_NAME);
    	winperfSectionNameIndex = getTagIndex(winperfTags, TAG_SECTION_NAME);
    	winperfScriptNameIndex = getTagIndex(winperfTags, TAG_SCRIPT_NAME);
    }
}
