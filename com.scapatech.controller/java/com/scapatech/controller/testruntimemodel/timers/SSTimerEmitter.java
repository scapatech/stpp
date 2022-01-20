package com.scapatech.controller.testruntimemodel.timers;

public class SSTimerEmitter
{
    public long started = SSTimer.NEVER;
    public int startConcurrency;
    public String ds;
    public int iteration;
    
    public void started(long timestamp, int startConcurrency, String ds, int iteration)
    {
    	started = timestamp;
    	this.startConcurrency = startConcurrency;        	
    	this.ds = ds;
    	this.iteration = iteration;
    }
}
