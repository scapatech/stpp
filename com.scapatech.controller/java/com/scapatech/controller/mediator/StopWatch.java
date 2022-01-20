/*
 * Created on 02-Oct-2003
 *
 * To change the template for this generated file go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
package com.scapatech.controller.mediator;

/**
 * @author stefan
 *
 * To change the template for this generated type comment go to
 * Window&gt;Preferences&gt;Java&gt;Code Generation&gt;Code and Comments
 */
public class StopWatch
{
	private long currStartTime = 0;
	private static StopWatch watch = new StopWatch();
	
	private StopWatch()
	{
	}
	
	public static void start()
	{
		watch.timerStart();
	}
	
	public static long stop()
	{
		return watch.timerStop();
	}
	
	private void timerStart()
	{
		currStartTime = System.currentTimeMillis();
	}

	private long timerStop()
	{
		return (System.currentTimeMillis() - currStartTime);
	}
}
