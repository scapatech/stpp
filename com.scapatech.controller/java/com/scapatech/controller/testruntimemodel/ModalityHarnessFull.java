package com.scapatech.controller.testruntimemodel;

import com.scapatech.controller.testruntimemodel.data.History;
import com.scapatech.controller.testruntimemodel.iface.IModalityHarness;
import com.scapatech.controller.testruntimemodel.iface.ITestHarness;

public class ModalityHarnessFull extends ModalityHarness implements IModalityHarness
{
    History [] history = new History[5];
    
    int population;
    double thinkTime;
	int artificialUserLimit;
	boolean useArtificialUserLimit = false;
    int drivingMetric;
    double drivingMetricValue;
    
    public ModalityHarnessFull(ITestHarness testHarness, Modality modality)
    {
        super(testHarness, modality);
        
        // Metric history buffers
	    history[Modality.USERCOUNT] = new History(Modality.getMetricColor(Modality.USERCOUNT), History.USERCOUNT, Modality.getMetricName(Modality.USERCOUNT));
	    history[Modality.THROUGHPUT] = new History(Modality.getMetricColor(Modality.THROUGHPUT), History.SUM, Modality.getMetricName(Modality.THROUGHPUT));
	    history[Modality.FAILS] = new History(Modality.getMetricColor(Modality.FAILS), History.SUM, Modality.getMetricName(Modality.FAILS));
	    history[Modality.RESPONSE_TIME] = new History(Modality.getMetricColor(Modality.RESPONSE_TIME), History.AVERAGE, Modality.getMetricName(Modality.RESPONSE_TIME));
	    history[Modality.THINK] = new History(Modality.getMetricColor(Modality.THINK), History.AVERAGE, Modality.getMetricName(Modality.THINK));
	    
	    /*
	    for (int i=0; i<5; i++)
	        history[i].getDisplay().setIncrement(modality.getAveragePeriod(i) * 1000);

	    // Specialisations required due to poor original design of History class
	    history[ApplicationModality.THROUGHPUT].getDisplay().setThroughput(true);
	    history[ApplicationModality.THINK].getDisplay().setPixelOffset(true);
	    */
	    
	    autoresonateSet();
	    
	    setThroughputUnits(Modality.TASKS_PER_SECOND, modality.getThroughputUnits()); 
        
        setArtificialUserLimit();
        
        population = modality.getCount();

        thinkTime = (double)(ScapaTest.millis2Secs(modality.getThinkTime()));

        setIndependentScale();
		
        prepareForConfiguration();
    }
    
    /**
     * Updates the graph and indicators with the latest data from the runtime engine.
     * This is the method called by the periodic graph updater thread running in the
     * <code>StresserPanel</code> at runtime.
     */
    public void updateGraph()
    {
        modality.checkConditions();
    }
    
    
    /**
     * The entry point into this <code>ModalityPanel</code> for metric update events
     * received from the runtime engine
     */
    public void metricUpdated(int metric, long timeStamp, float value, boolean fake)
    {
    	//history[metric].getStore().update(timeStamp, value, fake);
    }   
    
    /**
     * Get the metric history buffer for a particular metric
     * @param metric the metric identifier (<code>Modality.USERCOUNT</code>, 
     * <code>Modality.THROUGHPUT</code>, <code>Modality.RESPONSE_TIME</code>,
     * <code>FAILS</code>, or <code>THINK</code>).
     * @return the history buffer for the specified metric
     */
    public History getHistory(int metric)
    {
        return history[metric];
    }
    
    /**
     * Delete those sections of the metric history buffers whose timestamps are earlier
     * than a specified value
     * @param timeStamp the timestamp in the buffers before which all values should be deleted
     */
    public void deleteOldHistory(long timeStamp)
    {
        try
        {
            for (int i=0; i<history.length; i++)
                history[i].getStore().deleteOldHistory(timeStamp);
            
            modality.getSubSequenceTimerManager().deleteOldHistory(timeStamp);        
        }
        catch (NullPointerException e){}
    }
    
    /**
     * Each metric history buffer has its own averaging period (aka increment) expressed in seconds.
     * An averaging period value of zero indicates automatic averaging, i.e. the graph averaging period
     * is the tick width on the elapsed time scale. Each time a test is restarted all metric history 
     * buffers have their graph averaging re-initialised so that those buffers with automatic averaging
     * can query the elpased time scale to determine what their actual, initial averaging period should be.
     */
    /*
    public void initialiseAveragePeriods()
    {
        for (int i=0; i<history.length; i++)
            if (history[i].getDisplay().getIncrement() == 0)
                history[i].getDisplay().setIncrement(0);
        
        modality.getSubSequenceTimerManager().initialiseAveragePeriods();        
    }
    */

    /**
     * Toggle the driving metric
     */
    public void toggleMode()
    {
        setIndependentScale();
    }

	
    /**
     * Selects new driving metric and highlights its slider.
     */
    void setIndependentScale()
    {
        switch (modality.getMode())
        {
            case Modality.PERIOD_MODE:

                drivingMetric = Modality.THROUGHPUT;
                
                break;
                
            case Modality.NUMBER_MODE:
            
                drivingMetric = Modality.USERCOUNT;
                
                modality.getRamper().initialise(0);

                break;
        }        
    }    
    
    /**
     * Places the ModalityPanel in configuration mode (i.e. not running)
     */
    public void prepareForConfiguration()
    {
	    modality.getSubSequenceTimerManager().prepareForConfiguration();
    }
    
    /**
     * Places the ModalityPanel in compilation mode.
     * Compilation mode covers the period of time between the user pressing the play
     * button and the resulting runtime engine staring its initialisation sequence.
     */
    public void prepareForCompilation()
    {
        modality.getSubSequenceTimerManager().prepareForCompilation();
        
        for (int i=0; i<5; i++)
            history[i].clear();
    }
    
    /**
     * Places the ModalityPanel in initialisationCompleted mode (aka execution mode).
     * InitialisationCompleted mode covers the period of time between the runtime engine starting
     * and finishing its execution phase.
     */
   	public void initialisationCompleted()
	{
   		drivingMetricValue = 0;
    }
	
    /**
     * Places the ModalityPanel in prepareForFinalisation mode.
     * PrepareForFinalisation mode covers the period of time between the runtime engine starting
     * its finalisation sequence and the runtime engine being destructed.
     */
	public void prepareForFinalisation()
	{
        modality.getSubSequenceTimerManager().prepareForFinalisation();
    }
    
    /**
     * Responds to a driving metric toggle being confirmed by the runtime engine.
     */
    public void toggleCompleted()
    {
        setIndependentScale();
        
   		drivingMetricValue = 0;
    }    
    
    /**
     * @return the current driving metric value as indicated by the <code>independentBar</code>.
     * When the driving metric is <code>Modality.USERCOUNT</code> the returned value is simply the
     * current number of active tasks, in the case of <code>Modality.THROUGHPUT</code> however the 
     * returned value is the period in milliseconds.
     */
    public int getDrivingMetricValue()
    {
    	return drivingMetric == Modality.THROUGHPUT ? modality.calculatePeriod(drivingMetricValue) : (int)drivingMetricValue;
    }
    
    /**
     * Brings this ModalityPanel into line with the state values of its associated Modality.
     */
    public void setState()
    {
	    // Population
        population = modality.getCount();
        
        // Mode (driving metric)
        if (modality.getMode() != drivingMetric)
            toggleMode();
    }    
    
    /**
     * Bring the wait time bar and associated text field into line with the wait time (think time)
     * of the modality.
     */
    public void thinkTimeSet()
    {
        thinkTime = (double)(ScapaTest.millis2Secs(modality.getThinkTime()));
    }    
    
    /**
     * Bring the population size bar and associated text field into line with the population size
     * of the modality.
     */
    public void setPopulationSize()
    {
        population = modality.getCount();
        
        setArtificialUserLimit();
    }    

    /**
     * Bring the population size bar and associated text field into line with the population size
     * of the modality.
     */
    public void setArtificialUserLimit()
    {
    	useArtificialUserLimit = modality.getUseArtificialLimit(); 
        artificialUserLimit = modality.getArtificialUserLimit();
    }    
	
	public void drivingCntlSet()
	{
		if (modality.getMode() == Modality.PERIOD_MODE)
		{
			drivingMetricValue = modality.calculateThroughput(ScapaTest.millis2ThroughputPerSecond(modality.getDrivingCntl()));
		}
		else
		{
			drivingMetricValue = modality.getDrivingCntl();
		}
	}
}