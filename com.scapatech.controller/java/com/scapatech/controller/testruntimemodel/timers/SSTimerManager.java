package com.scapatech.controller.testruntimemodel.timers;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Vector;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.scapatech.controller.SCException;
import com.scapatech.controller.testruntimemodel.Modality;
import com.scapatech.utils.document.DocumentHelper;

public class SSTimerManager
{
    protected Modality modality;
    
    /**
    * This Hashtable stores the <code>Timer</code> objects each of which corresponds to a sub-sequence
    * timer within the task (i.e. a matched pair of <time> elements). The Hashtable is keyed on the name
    * of the sub-sequence timer. The Hashtable is repopulated whenever the task is compiled by 
    * <code>XMLHolder</code>
    */
    protected Hashtable<String, SSTimer> timers;
    protected Hashtable indices;
    protected Hashtable<String, Preference> preferences;

    protected ColorMonitor colorMonitor;

    protected boolean recreateHistories;
        
    public SSTimerManager(Modality modality)
    {
        this.modality = modality;
        colorMonitor = new ColorMonitor();
                        
        timers = new Hashtable<String, SSTimer>();
        indices = new Hashtable();
        preferences = new Hashtable<String, Preference>();
    }
            
    public Modality getModality()
    {
        return modality;
    }    
    
    public class TimerComparator implements Comparator
    {
        public int compare(Object o1, Object o2) 
        {
        	int comparison = 0; // equal 
            try 
            {
            	SSTimer t1 = (SSTimer)o1;
            	SSTimer t2 = (SSTimer)o2;
            	
            	if ((comparison = t1.name.compareTo(t2.name)) == 0)
            		if ((comparison = new Boolean(t1.isScriptBased()).compareTo(new Boolean(t2.isScriptBased()))) == 0)
            			if ((comparison = new Boolean(t2.isEventBased()).compareTo(new Boolean(t1.isEventBased()))) == 0)
            				comparison = new Integer(t1.getScriptIndex()).compareTo(new Integer(t2.getScriptIndex()));
            	
        		/*
        		String s1 = ((SSTimer)o1).name;
        		String s2 = ((SSTimer)o2).name;
        		return s1.compareTo(s2);
        		*/
            }
            catch (Exception e) 
            {
                //return 0;                
            }
            
            return comparison;
        }
        
        public boolean equals(Object obj) 
        {
            return this == obj;
        }
    }

    class PreferenceComparator implements Comparator
    {
        public int compare(Object o1, Object o2)
        {
            try 
            {
                String s1 = (String) ((Vector)o1).firstElement();
                String s2 = (String) ((Vector)o2).firstElement();
                return s1.compareTo(s2);
            }
            catch (Exception e) 
            {
                return 0;                
            }
        }
        
        public boolean equals(Object obj)
        {
            return this == obj;
        }
    }
    
	public void setPreference(SSTimer sst)
	{
		String name = sst.getName();
		
        Preference preference = getPreference(name);

        if (preference == null)
        {
            preference = new Preference(name, colorMonitor);
            preferences.put(name, preference);
        }
	}

    public void setPreference(Element timerElement)
    {
        String name = timerElement.getAttribute("name");
        
        boolean scriptBased = DocumentHelper.getDomBooleanAttribute(timerElement, "script_based", false);
        boolean eventBased = DocumentHelper.getDomBooleanAttribute(timerElement, "event_based", true);
        int scriptIndex = DocumentHelper.getDomNumericAttribute(timerElement, "scriptIndex", -1);
        String scriptName = DocumentHelper.getDomAttribute(timerElement, "scriptName", "");

        // If timer doesn't exist it could be a runtime generated one - (a ThinClient script timer)
		if (getTimer(name, scriptBased, eventBased, scriptIndex) == null)
		{
			SSTimer timer = new SSTimer(name, scriptBased, eventBased, getTimerCount(), modality, scriptIndex, scriptName);
			putTimer(timer);
		}
		
		applyPreference(timerElement);
    }
    
    public void applyPreference(Element timerElement)
    {
    	String name = timerElement.getAttribute("name");
    	
        Preference preference = getPreference(name);

        if (preference == null)
        {
            preference = new Preference(name, colorMonitor);
            preferences.put(name, preference);
        }
                                        
        String graphStr = timerElement.getAttribute("graph");
        if (!graphStr.equals(""))
            preference.graph = Boolean.valueOf(graphStr).booleanValue();
                
        String indicateStr = timerElement.getAttribute("indicate");
        if (!indicateStr.equals(""))
            preference.indicate = Boolean.valueOf(indicateStr).booleanValue();
                
        String waitStr = timerElement.getAttribute("wait");
        if (!waitStr.equals(""))
            preference.showWait = Boolean.valueOf(waitStr).booleanValue();
                
        NodeList colors = timerElement.getElementsByTagName("color");
        Element color = (Element)(colors.item(0));
        int red = Integer.valueOf(color.getAttribute("red")).intValue();
        int green = Integer.valueOf(color.getAttribute("green")).intValue();
        int blue = Integer.valueOf(color.getAttribute("blue")).intValue();
        preference.setColor(new Color(red, green, blue));
                
        // Persist
        String averageStr = timerElement.getAttribute("average");
        if (!averageStr.equals(""))
        	preference.averagePeriod = Integer.valueOf(averageStr).intValue();
    }
        
    public void save(Element modalityElement, Document document)
    {
    	int scriptsCount = modality.getScriptsCount();
    	Element [] scriptElements = new Element[scriptsCount];
    	String scriptName;
    	Element element;
    	
    	for (int i=0; i<scriptsCount; i++)
    	{
    		scriptName = modality.getScript(i);
    		
           	element = scriptElements[i] = document.createElement("script");
           	
           	element.setAttribute("name", scriptName);
           	//element.setAttribute("cmd", script.cmd);
           	
           	modalityElement.appendChild(element);
    	}

        Enumeration e = timers.elements();
                
        while (e.hasMoreElements())
        	((SSTimer)e.nextElement()).save(modalityElement, document);
    }    

    public ColorMonitor getColorMonitor()
    {
        return colorMonitor;
    }    
    
    public void prepareToCompileTask()
    {
        timers = new Hashtable<String, SSTimer>();
        indices = new Hashtable();
    }
        
    public void putTimer(SSTimer timer)
    {
        //timers.put(timer.getName(), timer);
        timers.put(timerKey(timer), timer);
        indices.put(new Integer(timer.getIndex()), timer);
    }
    
    public SSTimer createTimer(String name, boolean scriptBased, boolean eventBased, int count, Modality modality, int scriptIndex, String scriptName)
    {
    	SSTimer timer = new SSTimer(name, scriptBased, eventBased, count, modality, scriptIndex, scriptName);
    	putTimer(timer);
    	
    	return timer;
    }
    
    public boolean timersFoundAtCompilation()
    {
        return (timers.size() != 0);
    }    

    public void taskCompilationCompleted()
    {
        // Loop through preferences and get rid of those for which there is no longer a timer
        Enumeration e = preferences.elements();
        while (e.hasMoreElements())
        {
            Preference preference = (Preference)e.nextElement();
            SSTimer timer = (SSTimer)timers.get(timerKey(preference.name, false, true, -1));

            if (timer == null)
            {
                colorMonitor.deregister(preference.color);
                preferences.remove(preference.name);
            }
        }

        // Loop through timers and create preferences where necessary
        e = timers.elements();
        while (e.hasMoreElements())
        {
            SSTimer timer = (SSTimer)e.nextElement();
            Preference preference = getPreference(timer.name);
            
            if (preference == null)
            {
                preferences.put(timer.name, new Preference(timer.name, colorMonitor));
            }
        }
    }

    /* 
     * Little used since Timers are not uniquely identifiable by name alone
     */
    public SSTimer getTimer(String name)
    {
    	SSTimer timer = getTimer(name, false, true, -1);
    	
    	if (timer == null)
    	{
        	Enumeration<String> keys = timers.keys();
        	String key;
        	name = name + "_SB";
        	
        	while (timer == null && keys.hasMoreElements())
        		if ((key = keys.nextElement()).startsWith(name))
        			timer = timers.get(key);
    	}

    	return timer;
    }
    
    public SSTimer getTimer(String name, boolean scriptBased, boolean eventBased, int scriptIndex)
    {
        return timers.get(timerKey(name, scriptBased, eventBased, scriptIndex));
    }

    public SSTimer getTimer(Integer index)
    {
        return (SSTimer)indices.get(index);
    }    

    public Preference getPreference(String name)
    {
        return (Preference)preferences.get(name);
    }

    public int getTimerCount() 
    {
        return timers.size();
    }

    public Hashtable getTimers()
    {
        return timers;
    }

    public Object[] getTimersAsArray() 
    {
        Object[] tmp_timers = timers.values().toArray();
        Arrays.sort(tmp_timers, new TimerComparator());
        return tmp_timers;
    }

    public Vector getTimersColors()
    {
        return colorMonitor.getColors();
    }
        
    public Vector getTimersModel()
    {
        Vector timersModel = new Vector();
                        
        Enumeration e = preferences.elements();
                        
        while (e.hasMoreElements())
        {
            timersModel.addElement(((Preference)e.nextElement()).getConfiguration());
        }
        
        Collections.sort(timersModel,new PreferenceComparator());

        return timersModel;
    }
        
    public void setTimersModel(javax.swing.table.AbstractTableModel tableModel)
    {
        recreateHistories = false;
                    
        for (int row=0; row<tableModel.getRowCount(); row++)
        {
            Vector values = new Vector();
                            
            for (int col=0; col<tableModel.getColumnCount(); col++)
            {
                values.addElement(tableModel.getValueAt(row, col));
            }    
            
            getPreference((String)values.firstElement()).setConfiguration(values);
        }
    }
    
    public void registerEmitterWithTimers(int ident)
    {
        Enumeration<SSTimer> e = timers.elements();
                
        while (e.hasMoreElements())
            e.nextElement().registerEmitter(ident);
    }
    
    public void deregisterAllEmitters()
    {
        Enumeration<SSTimer> e = timers.elements();
        
        while (e.hasMoreElements())
        	e.nextElement().deregisterAllEmitter();
    }
    
    public void emitterStartedTimer(String methodDesc, int ident, Object [] values, long timeStamp, int iteration) throws SCException
    {
        SSTimer timer = getTimer((Integer)values[0]);
        
        if (timer == null)
        {
			timer = createTimer("timer" + getTimerCount(), false, true, getTimerCount(), modality, -1, null);
			
			getModality().getStppdbHarness().emitterStartedTimer(methodDesc, timer);

			try 
			{
				setPreference(timer);
				prepareToRun(timer);
			}
			catch (Throwable t) 
			{
				getModality().warning(getClass().getSimpleName() + "::emitterStartedTimer", "Unexepected exception initialising timer", t);
			}
        }
        
        if (timer != null)
            timer.runtimeEmitterStarted(ident, timeStamp, "", iteration);
        else
        	getModality().warning(getClass().getSimpleName() + "::emitterStartedTimer", "Received emitter started notification event for unknown timer");
    }
    
    public void emitterFinishedTimer(String methodDesc, int ident, int agentId, String host, Object [] values, long timeStamp) throws SCException
    {
        SSTimer timer = getTimer((Integer)values[0]);
        
        if (timer != null)
            timer.runtimeEmitterFinished(methodDesc, ident, agentId, host, ((Integer)values[1]).intValue(), ((Integer)values[2]).intValue(), timeStamp);
        else
        	getModality().warning(getClass().getSimpleName() + "::emitterFinishedTimer", "Received emitter finished notification event for unknown timer");
    }
    
    public void emitterWrapperTimer(String methodDesc, int ident, int agentId, String host, String id, String name, int time, int thinks, int fails, long timeStamp, int iteration, boolean eventBased, boolean scriptBased, int scriptIndex, String scriptName) throws SCException
    {
    	if (id.startsWith("WRAPPER_TIMER"))
    	{
    		if (id.trim().length() == "WRAPPER_TIMER".length())
    			id = "";
    		else
    			id = id.trim().substring("WRAPPER_TIMER".length());
    	}
    	
    	SSTimer timer = getTimer(name, scriptBased, eventBased, scriptIndex); //     (SSTimer).get(name);
    	
    	if (timer == null)
    	{
    		timer = createTimer(name, scriptBased, eventBased, getTimerCount(), modality, scriptIndex, scriptName);
    		
    		getModality().getStppdbHarness().scriptStartedTimer(methodDesc, timer, id);

    		applicationCreateStatisticalModel(timer, id);
    		
    		applicationCreateStatisticalEHModel(timer, id);
    		
    		applicationUpdateStatisticalModel();
    		
    		getModality().getPerfmonHarness().addRuntimeTimerMPO(timer);
			
			try 
			{
				setPreference(timer);
				prepareToRun(timer);
			}
			catch (Exception ee) 
			{
				getModality().error(methodDesc, "Unexpected exception initialising timer '" + name + "'", ee);
			}
    	}
    	
        if (time >= 0)
        	timer.runtimeWrapperTime(methodDesc, ident, agentId, host, time, thinks, fails, timeStamp);
        else
        	timer.runtimeEmitterStarted(ident, timeStamp, id, iteration);
    }
    
    public void prepareForConfiguration()
    {
    }        
    
    public void prepareForCompilation()
    {
    }

    public void prepareToRun(SSTimer sst)
    {
    }
    
    public void prepareToRun()
    {
    }
    
    public void prepareForFinalisation()
    {
    }        
            
    public void initialiseAveragePeriods()
    {
	}
    
    public void updateTiedAveragePeriods()
    {
    }    
    
	public void reconfigureHistories(long min, long max, long increment)
	{
	}
    
    public void paintHistories(Graphics g)
    {
    }    
        
    public void updateHistories(Graphics g)
    {
    }
    
    public void deleteOldHistory(long timeStamp)
    {
    }
    
    public void indicate(int failsPeriod)
    {
    }
    
    /**
     * @return true if this SubSequenceTimerManager is equivalent (has the 
     * same state) as <code>sstm</code>
     * @param sstm the SubSequenceTimerManager submitted for comparison
     */
    public boolean equals(SSTimerManager sstm)
    {
        if (timers.size() != sstm.getTimers().size())
        {
            return false;
        }
        
        Enumeration<SSTimer> e = timers.elements();
        
        while (e.hasMoreElements())
        {
            SSTimer t1 = e.nextElement();
            SSTimer t2 = sstm.getTimer(t1.name, t1.scriptBased, t1.eventBased, t1.scriptIndex);

            if (t2 == null)
                return false;

            Preference p1 = getPreference(t1.name);
            Preference p2 = sstm.getPreference(t2.name);
            
            if ((p1 == null && p2 != null) || (p1 != null && p2 == null))
                return false;

            if (p1 != null)
                if (!p1.equals(p2))
                        return false;
        }
        return true;
    }
    
    public void applicationCreateStatisticalModel(SSTimer timer, String id)
    {
    	// Do nothing
    }
    
    public void applicationCreateStatisticalEHModel(SSTimer timer, String id)
    {
    	// Do nothing
    }
    
    public void applicationUpdateStatisticalModel()
    {
    	// Do nothing
    }

    String timerKey(SSTimer timer)
    {
    	return timerKey(timer.name, timer.scriptBased, timer.eventBased, timer.scriptIndex);
    }

    String timerKey(String name, boolean scriptBased, boolean eventBased, int scriptListIndex)
    {
    	return name + "_SB" + (scriptBased?"T":"F") + "_EB" + (eventBased?"T":"F") + (scriptListIndex >= 0 ? ("_" + scriptListIndex) : "");
    }
}